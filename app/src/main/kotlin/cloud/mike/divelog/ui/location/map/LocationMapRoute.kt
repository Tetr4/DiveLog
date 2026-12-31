package cloud.mike.divelog.ui.location.map

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import cloud.mike.divelog.data.dives.DiveLocation
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import java.util.UUID

@Serializable
data class LocationMapRoute(private val initialLocationId: String? = null) : NavKey {
    constructor(location: DiveLocation) : this(location.id.toString())

    val initialLocationUuid: UUID? get() = initialLocationId?.let(UUID::fromString)
}

fun EntryProviderScope<NavKey>.locationMapScreen(
    onNavigateUp: () -> Unit,
    onShowLocationEdit: (DiveLocation) -> Unit,
) {
    entry<LocationMapRoute> { route ->
        val viewModel: LocationMapViewModel = koinViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        LocationMapScreen(
            initialLocationId = route.initialLocationUuid,
            uiState = uiState,
            onNavigateUp = onNavigateUp,
            onShowLocationEdit = onShowLocationEdit,
        )
    }
}
