package cloud.mike.divelog.ui.location.map

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.data.dives.DiveRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Immutable
sealed interface LocationMapState {
    data object Loading : LocationMapState
    data class Content(val locations: List<DiveLocation>) : LocationMapState
}

class LocationMapViewModel(diveRepo: DiveRepository) : ViewModel() {

    val uiState: StateFlow<LocationMapState> = diveRepo.getLocationsStream()
        .map { locations -> locations.filter { it.coordinates != null } }
        .map(LocationMapState::Content)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LocationMapState.Loading)
}
