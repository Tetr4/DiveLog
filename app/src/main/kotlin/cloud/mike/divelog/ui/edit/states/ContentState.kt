package cloud.mike.divelog.ui.edit.states

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.edit.FormState
import cloud.mike.divelog.ui.edit.items.BuddyItem
import cloud.mike.divelog.ui.edit.items.DurationItem
import cloud.mike.divelog.ui.edit.items.LocationItem
import cloud.mike.divelog.ui.edit.items.MaxDepthItem
import cloud.mike.divelog.ui.edit.items.NotesItem
import cloud.mike.divelog.ui.edit.items.NumberItem
import cloud.mike.divelog.ui.edit.items.StartDateItem
import cloud.mike.divelog.ui.edit.items.StartTimeItem
import cloud.mike.divelog.ui.edit.rememberFormState

@Composable
fun ContentState(
    formState: FormState,
    locations: List<DiveLocation>,
    onCreateLocation: () -> Unit,
    onEditLocation: (DiveLocation) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
    ) {
        NumberItem(formState)
        HorizontalDivider(Modifier.padding(vertical = 4.dp))
        StartDateItem(formState)
        StartTimeItem(formState)
        HorizontalDivider(Modifier.padding(vertical = 4.dp))
        DurationItem(formState)
        HorizontalDivider(Modifier.padding(vertical = 4.dp))
        LocationItem(
            formState = formState,
            locations = locations,
            onCreateLocation = onCreateLocation,
            onEditLocation = onEditLocation,
        )
        HorizontalDivider(Modifier.padding(vertical = 4.dp))
        MaxDepthItem(formState)
        HorizontalDivider(Modifier.padding(vertical = 4.dp))
        BuddyItem(formState)
        HorizontalDivider(Modifier.padding(vertical = 4.dp))
        NotesItem(formState)
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview() {
    DiveTheme {
        Surface {
            ContentState(
                formState = rememberFormState(dive = Dive.sample),
                locations = listOf(DiveLocation.sample),
                onCreateLocation = {},
                onEditLocation = {},
                contentPadding = PaddingValues(),
            )
        }
    }
}
