package cloud.mike.divelog.ui.location.edit.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.R
import cloud.mike.divelog.data.dives.GeoCoordinates
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.map.mapBaseStyle
import cloud.mike.divelog.ui.common.map.toPosition
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.material3.Material3
import org.maplibre.compose.overlay.MapOverlay
import org.maplibre.compose.overlay.include

private const val PIN_ZOOM = 13.0
private val aboveAttribution = 80.dp

@Composable
fun PinMap(
    mapState: MapState,
    hasPin: Boolean,
    onAddPin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        MaplibreMap(state = mapState) {
            include(MapOverlay.Material3) // contains required attribution
        }
        if (hasPin) {
            Pin(Modifier.align(Alignment.Center))
            MoveMapHint(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = aboveAttribution),
            )
        } else {
            AddPinButton(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = aboveAttribution),
                onClick = onAddPin,
            )
        }
    }
}

@Composable
private fun Pin(modifier: Modifier = Modifier) {
    val pinSize = 48.dp
    Icon(
        modifier = modifier
            .size(pinSize)
            .offset(y = -pinSize / 2), // tip points at the middle
        imageVector = Icons.Default.LocationOn,
        contentDescription = stringResource(R.string.location_label_pin),
        tint = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun MoveMapHint(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        tonalElevation = 6.dp,
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            text = stringResource(R.string.location_label_move_map),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun AddPinButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(modifier = modifier, onClick = onClick) {
        Icon(Icons.Default.AddLocationAlt, contentDescription = null)
        Text(
            modifier = Modifier.padding(start = 8.dp),
            text = stringResource(R.string.location_button_add_pin),
        )
    }
}

@Composable
fun rememberPinMapState(coordinates: GeoCoordinates?): MapState =
    rememberMapState(
        baseStyle = mapBaseStyle(),
        initialCameraPosition = coordinates
            ?.let { CameraPosition(center = it.toPosition(), zoom = PIN_ZOOM) }
            ?: CameraPosition(), // the whole world
    )

private class PreviewProvider : PreviewParameterProvider<Boolean> {
    override val values = sequenceOf(true, false)
}

// MapLibre cannot run in the preview renderer, so the map shows as a gray placeholder.
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview(
    @PreviewParameter(PreviewProvider::class) hasPin: Boolean,
) {
    DiveTheme {
        PinMap(
            mapState = rememberPinMapState(coordinates = null),
            hasPin = hasPin,
            onAddPin = {},
        )
    }
}
