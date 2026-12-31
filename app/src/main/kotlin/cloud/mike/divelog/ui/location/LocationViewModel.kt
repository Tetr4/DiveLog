package cloud.mike.divelog.ui.location

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.data.dives.DiveRepository
import cloud.mike.divelog.data.dives.GeoCoordinates
import cloud.mike.divelog.data.logging.logError
import cloud.mike.divelog.localization.errors.ErrorMessage
import cloud.mike.divelog.localization.errors.ErrorService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@Immutable
sealed interface LocationState {
    data object Loading : LocationState
    data class Error(val message: ErrorMessage) : LocationState
    data object Create : LocationState
    data class Update(val location: DiveLocation) : LocationState
}

@Immutable
sealed interface SaveState {
    data object Idle : SaveState
    data object Saving : SaveState
    data class Error(val message: ErrorMessage) : SaveState
    data class Updated(val location: DiveLocation) : SaveState
    data class Created(val location: DiveLocation) : SaveState
    data class Deleted(val location: DiveLocation) : SaveState
}

@Immutable
data class LocationUiState(
    val locationState: LocationState = LocationState.Loading,
    val saveState: SaveState = SaveState.Idle,
)

class LocationViewModel(
    private val route: LocationRoute,
    private val diveRepo: DiveRepository,
    private val errorService: ErrorService,
) : ViewModel() {

    private val locationState = MutableStateFlow<LocationState>(LocationState.Loading)
    private val saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val uiState = combine(locationState, saveState, ::LocationUiState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LocationUiState())

    init {
        fetchLocation()
    }

    fun fetchLocation() = viewModelScope.launch {
        try {
            locationState.update { LocationState.Loading }
            // If locationId is given, we are editing an existing location. Otherwise we are creating a new location.
            val locationId = route.locationId
            if (locationId != null) {
                val location = diveRepo.getLocation(locationId)
                locationState.update { LocationState.Update(location) }
            } else {
                locationState.update { LocationState.Create }
            }
        } catch (e: Exception) {
            logError(e)
            locationState.update { LocationState.Error(errorService.createMessage(e)) }
        }
    }

    fun save(name: String, coordinates: GeoCoordinates?) = viewModelScope.launch {
        try {
            saveState.update { SaveState.Saving }
            when (val state = locationState.value) {
                is LocationState.Loading, is LocationState.Error -> error("Location not yet loaded")
                is LocationState.Create -> {
                    val location = DiveLocation(id = UUID.randomUUID(), name = name, coordinates = coordinates)
                    diveRepo.saveLocation(location)
                    saveState.update { SaveState.Created(location) }
                }
                is LocationState.Update -> {
                    val location = state.location.copy(name = name, coordinates = coordinates)
                    diveRepo.saveLocation(location)
                    saveState.update { SaveState.Updated(location) }
                }
            }
        } catch (e: Exception) {
            logError(e)
            saveState.update { SaveState.Error(errorService.createMessage(e)) }
        }
    }

    fun delete() {
        viewModelScope.launch {
            try {
                saveState.update { SaveState.Saving }
                val state = locationState.value as? LocationState.Update ?: error("Location not stored")
                diveRepo.deleteLocation(state.location)
                saveState.update { SaveState.Deleted(state.location) }
            } catch (e: Exception) {
                logError(e)
                saveState.update { SaveState.Error(errorService.createMessage(e)) }
            }
        }
    }

    fun dismissSaveError() = saveState.update { SaveState.Idle }
}
