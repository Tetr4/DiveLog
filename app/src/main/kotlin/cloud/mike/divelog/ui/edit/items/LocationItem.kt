package cloud.mike.divelog.ui.edit.items

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import cloud.mike.divelog.R
import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.form.FormIcon
import cloud.mike.divelog.ui.common.form.FormTextField
import cloud.mike.divelog.ui.edit.FormState
import cloud.mike.divelog.ui.edit.rememberFormState

@Composable
fun LocationItem(
    formState: FormState,
    locationSuggestions: List<String>,
    onSearchLocations: (query: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val query = formState.location.text.toString().trim()
    val suggestions = locationSuggestions.filterNot { it == query }
    var dismissedQuery by remember { mutableStateOf(query) }

    LaunchedEffect(query) {
        onSearchLocations(query)
    }

    LocationItem(
        modifier = modifier,
        formState = formState,
        suggestions = suggestions,
        expanded = suggestions.isNotEmpty() && query != dismissedQuery,
        onDismiss = { dismissedQuery = query },
        onSelect = { name ->
            formState.location.setTextAndPlaceCursorAtEnd(name)
            dismissedQuery = name
        },
    )
}

@Composable
private fun LocationItem(
    formState: FormState,
    suggestions: List<String>,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelect: (name: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        FormIcon(Icons.Default.LocationOn)
        ExposedDropdownMenuBox(
            modifier = Modifier.weight(1f),
            expanded = expanded,
            onExpandedChange = { if (!it) onDismiss() },
        ) {
            FormTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
                state = formState.location,
                placeholder = stringResource(R.string.edit_dive_placeholder_add_location),
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = onDismiss,
            ) {
                suggestions.forEach { name ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = { onSelect(name) },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewEmpty() {
    DiveTheme {
        LocationItem(
            formState = rememberFormState(dive = null),
            locationSuggestions = emptyList(),
            onSearchLocations = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 300, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true, heightDp = 300, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewFilled() {
    DiveTheme {
        LocationItem(
            formState = rememberFormState(dive = Dive.sample),
            suggestions = listOf("Sha'ab Hamam, Egypt", "Sha'ab Claudia, Egypt", "Sha'ab Maksur, Egypt"),
            expanded = true,
            onDismiss = {},
            onSelect = {},
        )
    }
}
