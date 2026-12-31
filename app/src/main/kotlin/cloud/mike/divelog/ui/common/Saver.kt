package cloud.mike.divelog.ui.common

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.saveable.mapSaver
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.data.dives.GeoCoordinates
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data object LocalDateSaver : Saver<LocalDate?, String> {
    override fun restore(value: String): LocalDate = LocalDate.parse(value)
    override fun SaverScope.save(value: LocalDate?) = value?.toString()
}

data object LocalTimeSaver : Saver<LocalTime?, String> {
    override fun restore(value: String): LocalTime = LocalTime.parse(value)
    override fun SaverScope.save(value: LocalTime?) = value?.toString()
}

data object DurationSaver : Saver<Duration?, Long> {
    override fun restore(value: Long) = value.milliseconds
    override fun SaverScope.save(value: Duration?) = value?.inWholeMilliseconds
}

val DiveLocationSaver = mapSaver<DiveLocation?>(
    save = { location ->
        mapOf(
            "id" to location?.id?.toString(),
            "name" to location?.name,
            "latitude" to location?.coordinates?.latitude,
            "longitude" to location?.coordinates?.longitude,
        )
    },
    restore = { map ->
        DiveLocation(
            id = (map["id"] as String?)?.let(UUID::fromString) ?: return@mapSaver null,
            name = map["name"] as String,
            coordinates = GeoCoordinates.fromNullable(
                map["latitude"] as Double?,
                map["longitude"] as Double?,
            ),
        )
    },
)
