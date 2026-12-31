package cloud.mike.divelog.ui.location.edit

import android.content.res.Configuration
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.data.dives.GeoCoordinates
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.states.ErrorState
import cloud.mike.divelog.ui.common.states.LoadingState
import cloud.mike.divelog.ui.location.edit.states.ContentState
import cloud.mike.divelog.ui.location.edit.topbar.LocationEditAppBar

@Composable
fun LocationEditScreen(
    uiState: LocationEditState,
    onFetchLocation: () -> Unit,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    onSave: (name: String, coordinates: GeoCoordinates?) -> Unit,
    onDismissSaveError: () -> Unit,
    onResult: (LocationEditResult) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val formState = when (val state = uiState.locationState) {
        is LocationState.Loading, is LocationState.Error -> null
        is LocationState.Create -> rememberFormState(location = null)
        is LocationState.Update -> rememberFormState(state.location)
    }

    fun onSaveClicked() {
        check(formState?.canBeSaved == true)
        onSave(formState.name.text.trim().toString(), formState.coordinates)
    }

    LaunchedEffect(uiState.saveState) {
        when (uiState.saveState) {
            is SaveState.Idle, is SaveState.Saving -> Unit
            is SaveState.Error -> {
                snackbarHostState.showSnackbar(uiState.saveState.message.content)
                onDismissSaveError()
            }
            is SaveState.Updated -> onResult(LocationEditResult.Updated(uiState.saveState.location))
            is SaveState.Created -> onResult(LocationEditResult.Created(uiState.saveState.location))
            is SaveState.Deleted -> onResult(LocationEditResult.Deleted(uiState.saveState.location))
        }
    }

    Scaffold(
        modifier = Modifier.imePadding(), // fab and snackbars over keyboard
        topBar = {
            LocationEditAppBar(
                locationState = uiState.locationState,
                saveEnabled = formState?.canBeSaved == true,
                saving = uiState.saveState is SaveState.Saving,
                onClose = onClose,
                onSave = ::onSaveClicked,
                onDelete = onDelete,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Content(
            uiState = uiState,
            formState = formState,
            innerPadding = innerPadding,
            onFetchLocation = onFetchLocation,
        )
    }
}

@Composable
private fun Content(
    uiState: LocationEditState,
    formState: FormState?,
    innerPadding: PaddingValues,
    onFetchLocation: () -> Unit,
) {
    val fullPaddingModifier = Modifier
        .consumeWindowInsets(innerPadding)
        .padding(innerPadding)
    when (val state = uiState.locationState) {
        is LocationState.Loading -> LoadingState(
            modifier = fullPaddingModifier,
        )
        is LocationState.Error -> ErrorState(
            modifier = fullPaddingModifier,
            message = state.message,
            onRetry = onFetchLocation,
        )
        is LocationState.Create, is LocationState.Update -> ContentState(
            modifier = fullPaddingModifier,
            formState = formState ?: error("Form not initialized"),
        )
    }
}

private class PreviewProvider : PreviewParameterProvider<LocationEditState> {
    override val values = sequenceOf(
        LocationEditState(),
        LocationEditState(locationState = LocationState.Update(DiveLocation.sample)),
        LocationEditState(locationState = LocationState.Create),
        LocationEditState(locationState = LocationState.Update(DiveLocation.sample), saveState = SaveState.Saving),
    )
}

@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview(
    @PreviewParameter(PreviewProvider::class) uiState: LocationEditState,
) {
    DiveTheme {
        LocationEditScreen(
            uiState = uiState,
            onFetchLocation = {},
            onClose = {},
            onResult = {},
            onSave = { _, _ -> },
            onDelete = {},
            onDismissSaveError = {},
        )
    }
}
