package cloud.mike.divelog.ui.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import cloud.mike.divelog.R
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.states.LoadingState
import cloud.mike.divelog.ui.map.map.DiveSiteMap
import java.util.UUID

@Composable
fun MapScreen(
    initialLocationId: UUID?,
    uiState: DiveSitesState,
    onNavigateUp: () -> Unit,
    onEditLocation: (DiveLocation) -> Unit,
) {
    Scaffold(
        topBar = { MapAppBar(onNavigateUp = onNavigateUp) },
    ) { innerPadding ->
        val modifier = Modifier
            .consumeWindowInsets(innerPadding)
            .padding(innerPadding)
        when (uiState) {
            is DiveSitesState.Loading -> LoadingState(modifier)
            is DiveSitesState.Content -> DiveSiteMap(
                modifier = modifier,
                initialLocationId = initialLocationId,
                locations = uiState.locations,
                onEditLocation = onEditLocation,
            )
        }
    }
}

@Composable
private fun MapAppBar(onNavigateUp: () -> Unit) {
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

private class PreviewProvider : PreviewParameterProvider<DiveSitesState> {
    override val values = sequenceOf(
        DiveSitesState.Loading,
        DiveSitesState.Content(emptyList()),
        DiveSitesState.Content(listOf(DiveLocation.sample)),
    )
}

@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview(
    @PreviewParameter(PreviewProvider::class) uiState: DiveSitesState,
) {
    DiveTheme {
        MapScreen(
            uiState = uiState,
            initialLocationId = null,
            onNavigateUp = {},
            onEditLocation = {},
        )
    }
}
