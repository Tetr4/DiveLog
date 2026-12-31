package cloud.mike.divelog.ui.location.edit

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.result.LocalResultEventBus
import cloud.mike.divelog.data.dives.DiveLocation
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.util.UUID

/** Edits the given location, or creates a new one if there is none. */
@Serializable
data class LocationEditRoute(private val id: String? = null) : NavKey {
    constructor(location: DiveLocation?) : this(location?.id?.toString())

    val locationId: UUID? get() = id?.let(UUID::fromString)
}

sealed interface LocationEditResult {
    val location: DiveLocation
    data class Created(override val location: DiveLocation) : LocationEditResult
    data class Updated(override val location: DiveLocation) : LocationEditResult
    data class Deleted(override val location: DiveLocation) : LocationEditResult
}

fun EntryProviderScope<NavKey>.locationEditScreen(
    onNavigateUp: () -> Unit,
) {
    entry<LocationEditRoute> { route ->
        val viewModel: LocationEditViewModel = koinViewModel { parametersOf(route) }
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val resultBus = LocalResultEventBus.current
        LocationEditScreen(
            uiState = uiState,
            onFetchLocation = viewModel::fetchLocation,
            onClose = onNavigateUp,
            onDelete = viewModel::delete,
            onSave = viewModel::save,
            onDismissSaveError = viewModel::dismissSaveError,
            onResult = {
                resultBus.sendResult(it)
                onNavigateUp()
            },
        )
    }
}
