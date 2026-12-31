package cloud.mike.divelog.ui.map.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.DiveLocationSaver
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.material3.Material3
import org.maplibre.compose.overlay.MapOverlay
import org.maplibre.compose.overlay.include
import java.util.UUID

private const val INITIAL_SITE_ZOOM = 12.0

@Composable
fun DiveSiteMap(
    initialLocationId: UUID?,
    locations: List<DiveLocation>,
    onEditLocation: (DiveLocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val initialSite = locations.find { it.id == initialLocationId }

    // Sites layer
    var selectedSite by rememberSaveable(stateSaver = DiveLocationSaver) { mutableStateOf(initialSite) }
    val mapState = rememberMapState(
        baseStyle = mapBaseStyle(),
        initialCameraPosition = initialSite?.coordinates
            ?.let { CameraPosition(center = it.toPosition(), zoom = INITIAL_SITE_ZOOM) }
            ?: CameraPosition(), // the whole world
    ) {
        DiveSiteLayer(
            sites = locations,
            onSiteClick = { selectedSite = it },
        )
    }

    MaplibreMap(
        modifier = modifier,
        state = mapState,
        interactions = MapInteractions {
            onUnhandledClick {
                selectedSite = null
                ClickResult.Pass
            }
        },
    ) {
        include(MapOverlay.Material3) // contains required attribution
        selectedSite?.let { site ->
            val position = site.coordinates?.toPosition() ?: error("location has no coordinates")
            DiveSiteTooltip(
                modifier = Modifier
                    .placedAt(position, alignment = Alignment.BottomCenter)
                    .padding(bottom = 14.dp), // sit above the marker
                site = site,
                onClick = {
                    selectedSite = null
                    onEditLocation(site)
                },
            )
        }
    }
}

// MapLibre cannot run in the preview renderer, so the map shows as a gray placeholder.
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview() {
    DiveTheme {
        DiveSiteMap(
            initialLocationId = null,
            locations = listOf(DiveLocation.sample),
            onEditLocation = {},
        )
    }
}
