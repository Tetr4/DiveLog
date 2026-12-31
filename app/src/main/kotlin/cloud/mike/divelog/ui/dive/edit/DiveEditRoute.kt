package cloud.mike.divelog.ui.dive.edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.result.ResultEffect
import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.location.edit.LocationEditResult
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.util.UUID

/** Edits the given dive, or creates a new one if there is none. */
@Serializable
data class DiveEditRoute(private val id: String? = null) : NavKey {
    constructor(dive: Dive) : this(dive.id.toString())

    val diveId: UUID? get() = id?.let(UUID::fromString)
}

fun EntryProviderScope<NavKey>.diveEditScreen(
    onNavigateUp: () -> Unit,
    onShowDiveDetail: (Dive) -> Unit,
    onShowLocationEdit: (DiveLocation?) -> Unit,
) {
    entry<DiveEditRoute> { route ->
        val viewModel: DiveEditViewModel = koinViewModel { parametersOf(route) }
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        var locationResult by remember { mutableStateOf<LocationEditResult?>(null) }
        ResultEffect<LocationEditResult> { locationResult = it }
        DiveEditScreen(
            uiState = uiState,
            onFetchDiveData = viewModel::fetchDiveData,
            locationResult = locationResult,
            onShowLocationEdit = onShowLocationEdit,
            onShowDiveDetail = onShowDiveDetail,
            onClose = onNavigateUp,
            onSave = viewModel::save,
        )
    }
}
