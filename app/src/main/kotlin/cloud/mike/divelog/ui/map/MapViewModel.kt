package cloud.mike.divelog.ui.map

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
sealed interface DiveSitesState {
    data object Loading : DiveSitesState
    data class Content(val locations: List<DiveLocation>) : DiveSitesState
}

class MapViewModel(diveRepo: DiveRepository) : ViewModel() {

    val uiState: StateFlow<DiveSitesState> = diveRepo.getLocationsStream()
        .map { locations -> locations.filter { it.coordinates != null } }
        .map(DiveSitesState::Content)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DiveSitesState.Loading)
}
