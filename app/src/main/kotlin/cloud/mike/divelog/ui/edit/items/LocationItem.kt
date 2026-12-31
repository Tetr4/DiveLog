package cloud.mike.divelog.ui.edit.items

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import cloud.mike.divelog.R
import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.dialogs.LocationPickerDialog
import cloud.mike.divelog.ui.common.form.FormIcon
import cloud.mike.divelog.ui.common.form.FormTextButton
import cloud.mike.divelog.ui.edit.FormState
import cloud.mike.divelog.ui.edit.rememberFormState

@Composable
fun LocationItem(
    formState: FormState,
    locations: List<DiveLocation>,
    onCreateLocation: () -> Unit,
    onEditLocation: (DiveLocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val location = formState.location

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        FormIcon(Icons.Default.LocationOn)
        FormTextButton(
            modifier = Modifier.weight(1f),
            onClick = { showPicker = true },
            value = location?.name.orEmpty(),
            placeholder = stringResource(R.string.edit_dive_placeholder_add_location),
        )
        if (location != null) {
            IconButton(onClick = { onEditLocation(location) }) {
                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.location_title_update))
            }
        }
    }

    if (showPicker) {
        LocationPickerDialog(
            locations = locations,
            selected = location,
            onCancel = { showPicker = false },
            onSelect = {
                formState.location = it
                showPicker = false
            },
            onCreate = {
                showPicker = false
                onCreateLocation()
            },
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewEmpty() {
    DiveTheme {
        LocationItem(
            formState = rememberFormState(dive = null),
            locations = emptyList(),
            onCreateLocation = {},
            onEditLocation = {},
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewFilled() {
    DiveTheme {
        LocationItem(
            formState = rememberFormState(dive = Dive.sample),
            locations = listOf(DiveLocation.sample),
            onCreateLocation = {},
            onEditLocation = {},
        )
    }
}
