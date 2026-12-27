package cloud.mike.divelog.ui.imports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cloud.mike.divelog.data.dives.DiveRepository
import cloud.mike.divelog.data.importer.DiveMini
import cloud.mike.divelog.data.importer.ImportConnectionState
import cloud.mike.divelog.data.importer.Importer
import cloud.mike.divelog.data.logging.logError
import cloud.mike.divelog.localization.errors.ErrorMessage
import cloud.mike.divelog.localization.errors.ErrorService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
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

    fun fetchDiveList() = viewModelScope.launch {
        try {
            transferState.update { TransferState.Loading(progress = null) }
            val connection = importer.connection ?: error("Not connected")
            val newDives = connection.fetchDiveList()
                .filter { !diveRepo.containsDiveAt(it.timestamp) }
                .sortedByDescending { it.timestamp }
            if (newDives.isNotEmpty()) {
                // User needs to select dives to import
                transferState.update { TransferState.Selecting(newDives) }
            } else {
                // Nothing to import
                connection.cleanup()
                transferState.update { TransferState.Success(importedDives = 0) }
            }
        } catch (e: Exception) {
            logError(e)
            transferState.update { TransferState.Error(errorService.createMessage(e)) }
        }
    }

    fun importDives(dives: List<DiveMini>) = viewModelScope.launch {
        try {
            transferState.update { TransferState.Loading(progress = null) }
            val connection = importer.connection ?: error("Not connected")
            for ([index, dive] in dives.withIndex()) {
                transferState.update { TransferState.Loading(progress = index.toFloat() / dives.size) }
                val diveWithDetails = connection.fetchDiveDetails(dive)
                diveRepo.addDive(diveWithDetails)
            }
            connection.cleanup()
            transferState.update { TransferState.Success(importedDives = dives.size) }
        } catch (e: Exception) {
            logError(e)
            transferState.update { TransferState.Error(errorService.createMessage(e)) }
        }
    }
}
