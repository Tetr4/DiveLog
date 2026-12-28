package cloud.mike.divelog.ui.map

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable
data object MapRoute : NavKey

fun EntryProviderScope<NavKey>.mapScreen(
    onNavigateUp: () -> Unit,
) {
    entry<MapRoute> {
        val viewModel: MapViewModel = koinViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        MapScreen(
            uiState = uiState,
            onNavigateUp = onNavigateUp,
        )
    }
}
