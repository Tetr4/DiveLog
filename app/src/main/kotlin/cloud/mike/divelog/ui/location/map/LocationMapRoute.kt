package cloud.mike.divelog.ui.location.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.result.ResultEffect
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.location.edit.LocationEditResult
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
    onShowLocationEdit: (DiveLocation?) -> Unit,
) {
    entry<LocationMapRoute> { route ->
        val viewModel: LocationMapViewModel = koinViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        var locationResult by remember { mutableStateOf<LocationEditResult?>(null) }
        ResultEffect<LocationEditResult> { locationResult = it }
        LocationMapScreen(
            initialLocationId = route.initialLocationUuid,
            uiState = uiState,
            locationResult = locationResult,
            onNavigateUp = onNavigateUp,
            onShowLocationEdit = onShowLocationEdit,
        )
    }
}
