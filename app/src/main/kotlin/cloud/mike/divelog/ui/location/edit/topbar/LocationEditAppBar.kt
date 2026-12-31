package cloud.mike.divelog.ui.location.edit.topbar

import android.content.res.Configuration
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.R
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.topbar.CloseButton
import cloud.mike.divelog.ui.common.topbar.DeleteButton
import cloud.mike.divelog.ui.location.edit.LocationState

@Composable
fun LocationEditAppBar(
    locationState: LocationState,
    saveEnabled: Boolean,
    saving: Boolean,
    onClose: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        modifier = modifier,
        navigationIcon = { CloseButton(onClick = onClose) },
        title = { Title(locationState) },
        actions = {
            if (locationState is LocationState.Update) {
                DeleteButton(
                    confirmationMessage = stringResource(R.string.location_dialog_deletion_title),
                    onDelete = onDelete,
                )
            }
            when (locationState) {
                is LocationState.Error, is LocationState.Loading -> Unit
                is LocationState.Create, is LocationState.Update -> SaveButton(
                    enabled = saveEnabled,
                    loading = saving,
                    onClick = onSave,
                )
            }
        },
    )
}

@Composable
private fun Title(locationState: LocationState) {
    when (locationState) {
        is LocationState.Create -> Text(stringResource(R.string.location_title_create))
        is LocationState.Update -> Text(stringResource(R.string.location_title_update))
        is LocationState.Loading, is LocationState.Error -> Unit
    }
}

@Composable
private fun SaveButton(
    enabled: Boolean,
    loading: Boolean,
    onClick: () -> Unit,
) {
    IconButton(
        modifier = if (loading) Modifier.progressSemantics() else Modifier,
        enabled = enabled && !loading,
        onClick = onClick,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(24.dp))
        } else {
            Icon(Icons.Default.Check, contentDescription = stringResource(R.string.common_button_save))
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewLoading() {
    DiveTheme {
        LocationEditAppBar(
            locationState = LocationState.Loading,
            saveEnabled = false,
            saving = false,
            onClose = {},
            onSave = {},
            onDelete = {},
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewUpdate() {
    DiveTheme {
        LocationEditAppBar(
            locationState = LocationState.Update(DiveLocation.sample),
            saveEnabled = true,
            saving = false,
            onClose = {},
            onSave = {},
            onDelete = {},
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewCreate() {
    DiveTheme {
        LocationEditAppBar(
            locationState = LocationState.Create,
            saveEnabled = false,
            saving = false,
            onClose = {},
            onSave = {},
            onDelete = {},
        )
    }
}
