package cloud.mike.divelog.ui.location.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.R
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.states.LoadingState
import cloud.mike.divelog.ui.location.edit.LocationEditResult
import cloud.mike.divelog.ui.location.map.map.LocationMap
import java.util.UUID

@Composable
fun LocationMapScreen(
    initialLocationId: UUID?,
    uiState: LocationMapState,
    locationResult: LocationEditResult?,
    onNavigateUp: () -> Unit,
    onShowLocationEdit: (DiveLocation?) -> Unit,
) {
    Scaffold(
        topBar = { LocationMapAppBar(onNavigateUp = onNavigateUp) },
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.padding(bottom = 64.dp), // Don't overlap attribution
                onClick = { onShowLocationEdit(null) },
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.location_title_create),
                )
            }
        },
    ) { innerPadding ->
        val modifier = Modifier
            .consumeWindowInsets(innerPadding)
            .padding(innerPadding)
        when (uiState) {
            is LocationMapState.Loading -> LoadingState(modifier)
            is LocationMapState.Content -> LocationMap(
                modifier = modifier,
                initialLocationId = initialLocationId,
                locations = uiState.locations,
                locationResult = locationResult,
                onShowLocationEdit = onShowLocationEdit,
            )
        }
    }
}

@Composable
private fun LocationMapAppBar(onNavigateUp: () -> Unit) {
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onNavigateUp) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.common_button_navigate_up),
                )
            }
        },
        title = { Text(stringResource(R.string.home_button_dive_spots)) },
    )
}

private class PreviewProvider : PreviewParameterProvider<LocationMapState> {
    override val values = sequenceOf(
        LocationMapState.Loading,
        LocationMapState.Content(emptyList()),
        LocationMapState.Content(listOf(DiveLocation.sample)),
    )
}

@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview(
    @PreviewParameter(PreviewProvider::class) uiState: LocationMapState,
) {
    DiveTheme {
        LocationMapScreen(
            uiState = uiState,
            initialLocationId = null,
            locationResult = null,
            onNavigateUp = {},
            onShowLocationEdit = {},
        )
    }
}
