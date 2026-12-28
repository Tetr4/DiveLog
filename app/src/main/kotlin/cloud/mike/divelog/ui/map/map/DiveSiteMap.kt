package cloud.mike.divelog.ui.map.map

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.DiveTheme
import org.maplibre.compose.camera.CameraFit
import org.maplibre.compose.camera.DpPadding
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.material3.Material3
import org.maplibre.compose.overlay.MapOverlay
import org.maplibre.compose.overlay.include
import org.maplibre.compose.style.BaseStyle

private const val STYLE_LIGHT = "https://tiles.openfreemap.org/styles/liberty"
private const val STYLE_DARK = "https://tiles.openfreemap.org/styles/dark"
private const val MAX_INITIAL_ZOOM = 12.0
private val initialPadding = DpPadding(left = 48.dp, top = 64.dp, right = 48.dp, bottom = 48.dp)

@Composable
fun DiveSiteMap(
    sites: List<DiveLocation>,
    modifier: Modifier = Modifier,
) {
    // Sites layer
    var selectedSite by remember { mutableStateOf<DiveLocation?>(null) }
    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri(if (isSystemInDarkTheme()) STYLE_DARK else STYLE_LIGHT),
    ) {
        DiveSiteLayer(
            sites = sites,
            onSiteClick = { selectedSite = it },
        )
    }

    // Camera
    var cameraInitialized by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(mapState, sites) {
        if (cameraInitialized) return@LaunchedEffect
        val positions = sites.mapNotNull { it.coordinates?.toPosition() }
        if (positions.isEmpty()) return@LaunchedEffect
        val camera = mapState.cameraForCoordinates(
            coordinates = positions,
            fit = CameraFit(margin = initialPadding),
        )
        if (camera != null) {
            mapState.moveCamera(camera.copy(zoom = camera.zoom.coerceAtMost(MAX_INITIAL_ZOOM)).toCameraUpdate())
        }
        cameraInitialized = true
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
            val position = site.coordinates?.toPosition() ?: return@let
            DiveSiteTooltip(
                modifier = Modifier
                    .placedAt(position, alignment = Alignment.BottomCenter)
                    .padding(bottom = 14.dp), // sit above the marker
                site = site,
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
            sites = listOf(DiveLocation.sample),
        )
    }
}
