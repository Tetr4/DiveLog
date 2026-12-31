package cloud.mike.divelog.ui.common.dialogs

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.R
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.form.FormTextField
import cloud.mike.divelog.ui.spacing

@Composable
fun LocationPickerDialog(
    locations: List<DiveLocation>,
    selected: DiveLocation?,
    onCancel: () -> Unit,
    onSelect: (DiveLocation?) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filter = rememberTextFieldState()
    val filtered = locations.filter { it.name.contains(filter.text.trim(), ignoreCase = true) }

    PickerDialog(
        modifier = modifier,
        onDismissRequest = onCancel,
        title = {
            Text(stringResource(R.string.location_picker_title))
        },
        buttons = {
            TextButton(onClick = onCreate) {
                Text(stringResource(R.string.location_picker_button_new))
            }
            Spacer(Modifier.weight(1f))
            if (selected != null) {
                TextButton(onClick = { onSelect(null) }) {
                    Text(stringResource(R.string.common_button_clear))
                }
            }
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.common_button_cancel))
            }
        },
    ) {
        FormTextField(
            modifier = Modifier
                .width(320.dp)
                .padding(horizontal = 12.dp), // aligns the icon with the list
            state = filter,
            placeholder = stringResource(R.string.location_picker_placeholder_filter),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        HorizontalDivider()
        Column(
            modifier = Modifier
                .width(320.dp)
                .heightIn(max = 400.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 8.dp),
        ) {
            if (locations.isEmpty()) {
                Text(
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.dialogPadding, vertical = 12.dp),
                    text = stringResource(R.string.location_picker_label_empty),
                )
            }
            filtered.forEach { location ->
                LocationRow(
                    location = location,
                    selected = location.id == selected?.id,
                    onClick = { onSelect(location) },
                )
            }
        }
    }
}

@Composable
private fun LocationRow(
    location: DiveLocation,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = MaterialTheme.spacing.dialogPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = location.name,
        )
        if (selected) {
            Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview() {
    DiveTheme {
        LocationPickerDialog(
            locations = listOf(DiveLocation.sample, DiveLocation.sample.copy(name = "Sha'ab Claudia, Egypt")),
            selected = DiveLocation.sample,
            onCancel = {},
            onSelect = {},
            onCreate = {},
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewEmpty() {
    DiveTheme {
        LocationPickerDialog(
            locations = emptyList(),
            selected = null,
            onCancel = {},
            onSelect = {},
            onCreate = {},
        )
    }
}
