package cloud.mike.divelog.ui.backup

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cloud.mike.divelog.data.backup.BackupService
import cloud.mike.divelog.data.dives.DiveRepository
import cloud.mike.divelog.data.logging.logError
import cloud.mike.divelog.data.uddf.UddfService
import cloud.mike.divelog.localization.errors.ErrorMessage
import cloud.mike.divelog.localization.errors.ErrorService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface BackupState {
    data object Idle : BackupState
    data object InProgress : BackupState
    data class Error(val message: ErrorMessage) : BackupState
    data object BackupCreated : BackupState
    data object BackupRestored : BackupState
}

class BackupViewModel(
    private val backupService: BackupService,
    private val uddfService: UddfService,
    private val errorService: ErrorService,
    private val diveRepo: DiveRepository,
) : ViewModel() {

    val uiState = MutableStateFlow<BackupState>(BackupState.Idle)

    fun startBackup(uri: Uri) = launchWithProgress {
        backupService.createBackup(uri)
        BackupState.BackupCreated
    }

    fun restoreBackup(uri: Uri) = launchWithProgress {
        backupService.restoreBackup(uri)
        BackupState.BackupRestored
    }

    fun exportUddf(uri: Uri) = launchWithProgress {
        uddfService.exportDives(uri, diveRepo.getDives())
        BackupState.BackupCreated
    }

    fun importUddf(uri: Uri) = launchWithProgress {
        val dives = uddfService.importDives(uri)
        val newDives = dives.filter { !diveRepo.containsDiveAt(it.startDate, it.startTime) }
        diveRepo.importDives(newDives)
        BackupState.BackupRestored
    }

    private fun launchWithProgress(action: suspend () -> BackupState) {
        viewModelScope.launch {
            try {
                uiState.update { BackupState.InProgress }
                val result = action()
                uiState.update { result }
            } catch (e: CancellationException) {
                throw e // Sheet was closed
            } catch (e: Exception) {
                logError(e)
                uiState.update { BackupState.Error(errorService.createMessage(e)) }
            }
        }
    }
}
