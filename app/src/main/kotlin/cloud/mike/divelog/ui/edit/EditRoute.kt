package cloud.mike.divelog.ui.edit

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import cloud.mike.divelog.data.dives.Dive
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.util.UUID

/** Edits the given dive, or creates a new one if there is none. */
@Serializable
data class EditRoute(private val id: String? = null) : NavKey {
    constructor(dive: Dive) : this(dive.id.toString())

    val diveId: UUID? get() = id?.let(UUID::fromString)
}

fun EntryProviderScope<NavKey>.editScreen(
    onNavigateUp: () -> Unit,
    onShowDetail: (Dive) -> Unit,
) {
    entry<EditRoute> { route ->
        val viewModel: EditViewModel = koinViewModel { parametersOf(route) }
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        EditScreen(
            uiState = uiState,
            onClose = onNavigateUp,
            onShowDetail = onShowDetail,
            onFetchDiveData = viewModel::fetchDiveData,
            onSave = viewModel::save,
            onSearchLocations = viewModel::searchLocations,
        )
    }
}
