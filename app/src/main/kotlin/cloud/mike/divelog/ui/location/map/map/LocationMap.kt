package cloud.mike.divelog.ui.location.map.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import cloud.mike.divelog.ui.common.map.mapBaseStyle
import cloud.mike.divelog.ui.common.map.toPosition
import cloud.mike.divelog.ui.location.edit.LocationEditResult
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.material3.Material3
import org.maplibre.compose.overlay.MapOverlay
import org.maplibre.compose.overlay.include
import java.util.UUID

private const val INITIAL_ZOOM = 7.0

@Composable
fun LocationMap(
    initialLocationId: UUID?,
    locations: List<DiveLocation>,
    locationResult: LocationEditResult?,
    onShowLocationEdit: (DiveLocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val initialLocation = locations.find { it.id == initialLocationId }

    // Locations layer
    var selectedLocation by rememberSaveable(stateSaver = DiveLocationSaver) { mutableStateOf(initialLocation) }
    val mapState = rememberMapState(
        baseStyle = mapBaseStyle(),
        initialCameraPosition = initialLocation?.coordinates
            ?.let { CameraPosition(center = it.toPosition(), zoom = INITIAL_ZOOM) }
            ?: CameraPosition(), // the whole world
    ) {
        LocationLayer(
            locations = locations,
            onLocationClick = { selectedLocation = it },
        )
    }

    // Show a dive spot that was just created or updated
    LaunchedEffect(locationResult) {
        if (locationResult == null || locationResult is LocationEditResult.Deleted) return@LaunchedEffect
        val location = locationResult.location
        val position = location.coordinates?.toPosition() ?: return@LaunchedEffect
        selectedLocation = location
        mapState.animateCamera(CameraUpdate(center = position, zoom = INITIAL_ZOOM))
    }

    MaplibreMap(
        modifier = modifier,
        state = mapState,
        interactions = MapInteractions {
            onUnhandledClick {
                selectedLocation = null
                ClickResult.Pass
            }
        },
    ) {
        include(MapOverlay.Material3) // contains required attribution
        selectedLocation?.let { location ->
            val position = location.coordinates?.toPosition() ?: error("location has no coordinates")
            LocationTooltip(
                modifier = Modifier
                    .placedAt(position, alignment = Alignment.BottomCenter)
                    .padding(bottom = 14.dp), // sit above the marker
                location = location,
                onClick = {
                    selectedLocation = null
                    onShowLocationEdit(location)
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
        LocationMap(
            initialLocationId = null,
            locations = listOf(DiveLocation.sample),
            locationResult = null,
            onShowLocationEdit = {},
        )
    }
}
