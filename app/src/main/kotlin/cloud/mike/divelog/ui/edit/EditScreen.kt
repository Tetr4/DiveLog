package cloud.mike.divelog.ui.edit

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
import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.localization.errors.ErrorMessage
import cloud.mike.divelog.localization.primaryLocale
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.states.ErrorState
import cloud.mike.divelog.ui.common.states.LoadingState
import cloud.mike.divelog.ui.edit.states.ContentState
import cloud.mike.divelog.ui.edit.topbar.EditDiveAppBar
import cloud.mike.divelog.ui.location.LocationResult

@Composable
fun EditScreen(
    uiState: EditState,
    onFetchDiveData: () -> Unit,
    locationResult: LocationResult?,
    onCreateLocation: () -> Unit,
    onEditLocation: (DiveLocation) -> Unit,
    onShowDetail: (Dive) -> Unit,
    onClose: () -> Unit,
    onSave: (DiveData) -> Unit,
) {
    val locale = primaryLocale
    val snackbarHostState = remember { SnackbarHostState() }
    val formState = when (val diveState = uiState.diveState) {
        is DiveState.Loading, is DiveState.Error -> null
        is DiveState.Create -> rememberFormState(dive = null, defaultNumber = diveState.nextDiveNumber)
        is DiveState.Update -> rememberFormState(dive = diveState.dive)
    }

    suspend fun showError(message: ErrorMessage) {
        snackbarHostState.showSnackbar(message.content)
    }

    fun onSaveClicked() {
        check(formState?.canBeSaved == true) // Form must be loaded and fields filled
        onSave(formState.toDiveData(locale))
    }

    LaunchedEffect(locationResult) {
        if (locationResult != null) formState?.applyLocationResult(locationResult)
    }

    LaunchedEffect(uiState.saveState) {
        when (uiState.saveState) {
            is SaveState.Error -> showError(uiState.saveState.message)
            is SaveState.Idle, is SaveState.Saving -> Unit
            is SaveState.Updated -> onClose()
            is SaveState.Created -> {
                onClose()
                onShowDetail(uiState.saveState.dive)
            }
        }
    }

    Scaffold(
        // TODO show confirmation dialog if unsaved data
        topBar = {
            EditDiveAppBar(
                diveState = uiState.diveState,
                saveEnabled = formState?.canBeSaved == true,
                saving = uiState.saveState is SaveState.Saving,
                onClose = onClose,
                onSave = ::onSaveClicked,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Content(
            uiState = uiState,
            formState = formState,
            innerPadding = innerPadding,
            onFetchDiveData = onFetchDiveData,
            onCreateLocation = onCreateLocation,
            onEditLocation = onEditLocation,
        )
    }
}

@Composable
private fun Content(
    uiState: EditState,
    formState: FormState?,
    innerPadding: PaddingValues,
    onFetchDiveData: () -> Unit,
    onCreateLocation: () -> Unit,
    onEditLocation: (DiveLocation) -> Unit,
) {
    val fullPaddingModifier = Modifier
        .consumeWindowInsets(innerPadding)
        .padding(innerPadding)
    when (uiState.diveState) {
        is DiveState.Loading -> LoadingState(
            modifier = fullPaddingModifier,
        )
        is DiveState.Error -> ErrorState(
            modifier = fullPaddingModifier,
            message = uiState.diveState.message,
            onRetry = onFetchDiveData,
        )
        is DiveState.Create, is DiveState.Update -> ContentState(
            modifier = Modifier
                .imePadding()
                .consumeWindowInsets(innerPadding),
            contentPadding = innerPadding,
            formState = formState ?: error("Form not initialized"),
            locations = uiState.allLocations,
            onCreateLocation = onCreateLocation,
            onEditLocation = onEditLocation,
        )
    }
}

private fun FormState.applyLocationResult(result: LocationResult) {
    when (result) {
        is LocationResult.Created -> location = result.location
        is LocationResult.Updated -> if (location?.id == result.location.id) location = result.location
        is LocationResult.Deleted -> if (location?.id == result.location.id) location = null
    }
}

@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewCreate() {
    DiveTheme {
        EditScreen(
            uiState = EditState(),
            onClose = {},
            onShowDetail = {},
            onFetchDiveData = {},
            onSave = {},
            locationResult = null,
            onCreateLocation = {},
            onEditLocation = {},
        )
    }
}

@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewUpdate() {
    DiveTheme {
        EditScreen(
            uiState = EditState(
                diveState = DiveState.Update(dive = Dive.sample),
            ),
            onClose = {},
            onShowDetail = {},
            onFetchDiveData = {},
            onSave = {},
            locationResult = null,
            onCreateLocation = {},
            onEditLocation = {},
        )
    }
}
