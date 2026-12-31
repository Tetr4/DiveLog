package cloud.mike.divelog.ui.location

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
data class LocationRoute(private val id: String? = null) : NavKey {
    constructor(location: DiveLocation) : this(location.id.toString())

    val locationId: UUID? get() = id?.let(UUID::fromString)
}

sealed interface LocationResult {
    data class Created(val location: DiveLocation) : LocationResult
    data class Updated(val location: DiveLocation) : LocationResult
    data class Deleted(val location: DiveLocation) : LocationResult
}

fun EntryProviderScope<NavKey>.locationScreen(
    onNavigateUp: () -> Unit,
) {
    entry<LocationRoute> { route ->
        val viewModel: LocationViewModel = koinViewModel { parametersOf(route) }
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val resultBus = LocalResultEventBus.current
        LocationScreen(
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
