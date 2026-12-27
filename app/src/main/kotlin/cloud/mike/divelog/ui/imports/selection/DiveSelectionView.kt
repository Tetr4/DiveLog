package cloud.mike.divelog.ui.imports.selection

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview
import cloud.mike.divelog.R
import cloud.mike.divelog.data.importer.DiveMini
import cloud.mike.divelog.localization.format
import cloud.mike.divelog.localization.formatDiveNumber
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.spacing

@Composable
fun DiveSelectionView(
    dives: List<DiveMini>,
    onImportDives: (List<DiveMini>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selected by remember(dives) { mutableStateOf(dives.toSet()) }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SelectAllItem(
            state = when (selected.size) {
                dives.size -> ToggleableState.On
                0 -> ToggleableState.Off
                else -> ToggleableState.Indeterminate
            },
            onClick = { selected = if (selected.size == dives.size) emptySet() else dives.toSet() },
        )
        HorizontalDivider()
        LazyColumn(Modifier.weight(1f, fill = false)) {
            items(dives) { dive ->
                DiveItem(
                    dive = dive,
                    selected = dive in selected,
                    onSelectedChange = { selected = if (it) selected + dive else selected - dive },
                )
            }
        }
        HorizontalDivider()
        Button(
            modifier = Modifier.padding(MaterialTheme.spacing.sheetPadding),
            enabled = selected.isNotEmpty(),
            onClick = { onImportDives(selected.toList()) },
        ) {
            Text(pluralStringResource(R.plurals.import_button_import_selection, selected.size, selected.size))
        }
    }
}

@Composable
private fun SelectAllItem(
    state: ToggleableState,
    onClick: () -> Unit,
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .triStateToggleable(state = state, role = Role.Checkbox, onClick = onClick),
        leadingContent = { TriStateCheckbox(state = state, onClick = null) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent), // Use color of sheet
    ) {
        Text(stringResource(R.string.import_label_select_all))
    }
}

@Composable
private fun DiveItem(
    dive: DiveMini,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = onSelectedChange),
        leadingContent = { Checkbox(checked = selected, onCheckedChange = null) },
        trailingContent = dive.number?.let { { Text(it.formatDiveNumber()) } },
        supportingContent = dive.duration?.let { { Text(it.format()) } },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent), // Use color of sheet
    ) {
        Text(dive.timestamp.format())
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewSelection() {
    DiveTheme {
        Surface {
            DiveSelectionView(
                dives = DiveMini.samples,
                onImportDives = {},
            )
        }
    }
}
