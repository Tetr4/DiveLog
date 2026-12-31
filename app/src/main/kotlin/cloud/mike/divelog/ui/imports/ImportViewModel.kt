package cloud.mike.divelog.ui.imports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cloud.mike.divelog.data.dives.DiveRepository
import cloud.mike.divelog.data.dives.containsDiveAt
import cloud.mike.divelog.data.importer.DiveMini
import cloud.mike.divelog.data.importer.ImportConnectionState
import cloud.mike.divelog.data.importer.Importer
import cloud.mike.divelog.data.logging.logError
import cloud.mike.divelog.localization.errors.ErrorMessage
import cloud.mike.divelog.localization.errors.ErrorService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface TransferState {
    data object Idle : TransferState
    data class Loading(val progress: Float?) : TransferState
    data class Selecting(val dives: List<DiveMini>) : TransferState
    data class Error(val message: ErrorMessage) : TransferState
    data class Success(val importedDives: Int) : TransferState
}

data class ImportState(
    val connectionState: ImportConnectionState,
    val transferState: TransferState = TransferState.Idle,
    val connectionError: ErrorMessage? = null,
)

class ImportViewModel(
    private val importer: Importer,
    private val errorService: ErrorService,
    private val diveRepo: DiveRepository,
) : ViewModel() {

    private val transferState = MutableStateFlow<TransferState>(TransferState.Idle)
    private val errorFlow = importer.errorFlow
        .map<Exception, ErrorMessage?> { errorService.createMessage(it) }
        .onStart { emit(null) }

    // This is used to signal the import flow that user has selected dives for import
    private val diveSelection = MutableSharedFlow<List<DiveMini>>(extraBufferCapacity = 1)

    val uiState = combine(
        importer.connectionStateFlow,
        transferState,
        errorFlow,
        ::ImportState,
    ).stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ImportState(connectionState = importer.connectionState),
    )

    fun connect() = importer.connect()

    fun disconnect() = importer.disconnect()

    fun startImport() = viewModelScope.launch {
        try {
            transferState.update { TransferState.Loading(progress = null) }
            val dives = importer.fetchDives(
                selectDives = ::showAndWaitForDivesSelection,
                onProgress = { progress -> transferState.update { TransferState.Loading(progress) } },
            )
            diveRepo.importDives(dives)
            transferState.update { TransferState.Success(dives.size) }
        } catch (e: CancellationException) {
            throw e // Sheet was closed
        } catch (e: Exception) {
            logError(e)
            transferState.update { TransferState.Error(errorService.createMessage(e)) }
        }
    }

    private suspend fun showAndWaitForDivesSelection(allDives: List<DiveMini>): List<DiveMini> {
        val newDives = allDives
            .filter { !diveRepo.containsDiveAt(it.timestamp) }
            .sortedByDescending { it.timestamp }
        if (newDives.isEmpty()) return emptyList() // Nothing to select, so finish import right away
        transferState.update { TransferState.Selecting(newDives) }
        return waitForDivesSelection()
    }

    private suspend fun waitForDivesSelection(): List<DiveMini> {
        // Wait for user to select dives or throw if connection was lost.
        val connectionLoss = importer.connectionStateFlow
            .filter { it !is ImportConnectionState.Connected }
            .map { error("Connection lost") }
        return merge(diveSelection, connectionLoss).first()
    }

    fun selectDives(dives: List<DiveMini>) = diveSelection.tryEmit(dives)
}
