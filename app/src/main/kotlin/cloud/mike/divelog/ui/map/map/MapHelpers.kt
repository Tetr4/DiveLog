package cloud.mike.divelog.ui.map.map

import cloud.mike.divelog.data.dives.GeoCoordinates
import org.maplibre.spatialk.geojson.Position

fun GeoCoordinates.toPosition() = Position(longitude = longitude, latitude = latitude)
