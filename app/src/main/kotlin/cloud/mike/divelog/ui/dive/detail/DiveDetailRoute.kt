package cloud.mike.divelog.ui.dive.detail

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.dives.DiveLocation
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.util.UUID

@Serializable
data class DiveDetailRoute(private val id: String) : NavKey {
    constructor(dive: Dive) : this(dive.id.toString())

    val diveId: UUID get() = UUID.fromString(id)
}

fun EntryProviderScope<NavKey>.diveDetailScreen(
    onNavigateUp: () -> Unit,
    onShowDiveEdit: (Dive) -> Unit,
    onShowLocationMap: (DiveLocation) -> Unit,
) {
    entry<DiveDetailRoute> { route ->
        val viewModel: DiveDetailViewModel = koinViewModel { parametersOf(route) }
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        DiveDetailScreen(
            uiState = uiState,
            onNavigateUp = onNavigateUp,
            onShowDiveEdit = onShowDiveEdit,
            onShowLocationMap = onShowLocationMap,
            onFetchDive = viewModel::fetchDive,
            onDeleteDive = viewModel::deleteDive,
            onDismissDeleteError = viewModel::dismissDeleteError,
        )
    }
}
