package cloud.mike.divelog.ui.location.map.map

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.common.map.toPosition
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import org.maplibre.compose.MaplibreComposable
import org.maplibre.compose.expression.dsl.const
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layer.CircleLayer
import org.maplibre.compose.source.GeoJsonData
import org.maplibre.compose.source.rememberGeoJsonSource
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import java.util.UUID

private const val PROPERTY_ID = "id"

@Composable
@MaplibreComposable
fun LocationLayer(
    locations: List<DiveLocation>,
    onLocationClick: (location: DiveLocation) -> Unit,
) {
    val features = remember(locations) { locations.toFeatures() }
    val markerColor = MaterialTheme.colorScheme.primary
    val markerStrokeColor = MaterialTheme.colorScheme.onPrimary

    CircleLayer(
        id = "locations",
        source = rememberGeoJsonSource(GeoJsonData.Features(features)),
    ) {
        radius = const(8.dp)
        color = const(markerColor)
        strokeWidth = const(2.dp)
        strokeColor = const(markerStrokeColor)
        interactions {
            hitPadding = 16.dp // 48 dp touch target
            onClick { event ->
                val properties = event.hits.first().feature.properties
                val id = properties?.get(PROPERTY_ID)?.jsonPrimitive?.contentOrNull
                val location = locations.first { it.id == UUID.fromString(id) }
                onLocationClick(location)
                ClickResult.Consume
            }
        }
    }
}

private fun List<DiveLocation>.toFeatures() = FeatureCollection(
    mapNotNull { location ->
        val position = location.coordinates?.toPosition() ?: return@mapNotNull null
        Feature(
            geometry = Point(position),
            properties = JsonObject(
                mapOf(
                    PROPERTY_ID to JsonPrimitive(location.id.toString()),
                ),
            ),
        )
    },
)
