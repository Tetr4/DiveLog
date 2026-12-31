package cloud.mike.divelog.ui.detail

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
data class DetailRoute(private val id: String) : NavKey {
    constructor(dive: Dive) : this(dive.id.toString())

    val diveId: UUID get() = UUID.fromString(id)
}

fun EntryProviderScope<NavKey>.detailScreen(
    onNavigateUp: () -> Unit,
    onShowEdit: (Dive) -> Unit,
    onShowOnMap: (DiveLocation) -> Unit,
) {
    entry<DetailRoute> { route ->
        val viewModel: DetailViewModel = koinViewModel { parametersOf(route) }
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        DetailScreen(
            uiState = uiState,
            onNavigateUp = onNavigateUp,
            onShowEdit = onShowEdit,
            onShowOnMap = onShowOnMap,
            onFetchDive = viewModel::fetchDive,
            onDeleteDive = viewModel::deleteDive,
            onDismissDeleteError = viewModel::dismissDeleteError,
        )
    }
}
