package cloud.mike.divelog.data.uddf

import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.data.uddf.elements.Buddy
import cloud.mike.divelog.data.uddf.elements.Mix
import cloud.mike.divelog.data.uddf.elements.RawDive
import cloud.mike.divelog.data.uddf.elements.Site
import cloud.mike.divelog.data.uddf.elements.toNote
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.seconds

internal const val KELVIN_OFFSET = 273.15

internal fun RawDive.toDive(
    buddies: List<Buddy>,
    site: Site?,
    mixes: Map<String, Mix>,
    detailedNotes: Boolean,
): Dive {
    // Our dives use local date, but this is xs:dateTime, so we ignore offsets.
    val start = DateTimeFormatter.ISO_DATE_TIME
        .parse(dateTime ?: error("Dive $number has no date"))
        .let(LocalDateTime::from)
    return Dive(
        id = UUID.randomUUID(),
        number = number,
        startDate = start.toLocalDate(),
        // xs:dateTime requires a date with time. Other apps use midnight for an unknown time.
        startTime = start.toLocalTime().takeIf { it != LocalTime.MIDNIGHT },
        // TODO Check if we can make duration optional
        duration = durationSeconds?.seconds ?: error("Dive $number has no duration"),
        maxDepthMeters = maxDepthMeters?.toFloat(),
        minTemperatureCelsius = minTemperatureKelvin?.let { ((it - KELVIN_OFFSET) * 100).roundToInt() / 100f },
        // TODO Check if we can merge this with existing ones to prevent duplicates.
        location = site?.let { DiveLocation(id = UUID.randomUUID(), name = it.name, coordinates = it.coordinates) },
        profile = profile,
        buddy = buddies.joinToString { it.name }.ifEmpty { null },
        notes = fullNotes(mixes, detailedNotes),
    )
}

private fun RawDive.fullNotes(mixes: Map<String, Mix>, detailedNotes: Boolean): String? {
    val text = notes.joinToString("\n").ifEmpty { null }
    if (!detailedNotes) return text

    // Note: Not localized yet
    val tanks = tanks.mapNotNull { it.toNote(mixes[it.mixId]) }.map { "Flasche: $it" }
    val temperature = airTemperatureKelvin?.let { "Luft: ${(it - KELVIN_OFFSET).roundToInt()} °C" }
    val details = (tanks + listOfNotNull(temperature)).joinToString("\n").ifEmpty { null }
    return listOfNotNull(text, details).joinToString("\n\n").ifEmpty { null }
}
