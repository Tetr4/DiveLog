package cloud.mike.divelog.ui.common.map

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import cloud.mike.divelog.data.dives.GeoCoordinates
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

private const val STYLE_LIGHT = "https://tiles.openfreemap.org/styles/liberty"
private const val STYLE_DARK = "https://tiles.openfreemap.org/styles/dark"

@Composable
fun mapBaseStyle() = BaseStyle.Uri(if (isSystemInDarkTheme()) STYLE_DARK else STYLE_LIGHT)

fun GeoCoordinates.toPosition() = Position(longitude = longitude, latitude = latitude)

fun Position.toGeoCoordinates() = GeoCoordinates(
    latitude = latitude.coerceIn(-90.0, 90.0),
    longitude = (longitude + 180.0).mod(360.0) - 180.0, // Map can be panned around the world several times.
)
