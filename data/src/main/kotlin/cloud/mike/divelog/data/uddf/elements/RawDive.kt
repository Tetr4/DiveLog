package cloud.mike.divelog.data.uddf.elements

import cloud.mike.divelog.data.dives.DiveProfile
import cloud.mike.divelog.data.uddf.attribute
import cloud.mike.divelog.data.uddf.forEachChild
import cloud.mike.divelog.data.uddf.readNumber
import cloud.mike.divelog.data.uddf.readText
import org.xmlpull.v1.XmlPullParser
import kotlin.time.DurationUnit

internal class RawDive {
    var number = 0 // Number is optional in UDDF, so we use 0 as default.
    var dateTime: String? = null
    val links = mutableListOf<String>()
    var durationSeconds: Double? = null
    var maxDepthMeters: Double? = null
    var minTemperatureKelvin: Double? = null
    var airTemperatureKelvin: Double? = null
    val tanks = mutableListOf<Tank>()
    val notes = mutableListOf<String>()
    var profile: DiveProfile? = null
}

internal fun XmlPullParser.readDive() = RawDive().apply {
    val waypoints = mutableListOf<Waypoint>()
    forEachChild { section ->
        when (section) {
            "informationbeforedive" -> readInformationBeforeDive(this)
            "tankdata" -> tanks += readTank()
            "samples" -> forEachChild("waypoint") { waypoints += readWaypoint() }
            "informationafterdive" -> readInformationAfterDive(this)
        }
    }
    profile = waypoints.toProfile()
    durationSeconds = durationSeconds ?: waypoints.lastOrNull()?.time?.toDouble(DurationUnit.SECONDS)
    maxDepthMeters = maxDepthMeters ?: waypoints.maxOfOrNull { it.depthMeters }
    minTemperatureKelvin = minTemperatureKelvin ?: waypoints.mapNotNull { it.temperatureKelvin }.minOrNull()
}

private fun XmlPullParser.readInformationBeforeDive(dive: RawDive) = forEachChild { name ->
    when (name) {
        "link" -> attribute("ref")?.let(dive.links::add)
        "divenumber" -> dive.number = readNumber()?.toInt() ?: 0
        "datetime" -> dive.dateTime = readText()
        "airtemperature" -> dive.airTemperatureKelvin = readNumber()
    }
}

private fun XmlPullParser.readInformationAfterDive(dive: RawDive) = forEachChild { name ->
    when (name) {
        "diveduration" -> dive.durationSeconds = readNumber()
        "greatestdepth" -> dive.maxDepthMeters = readNumber()
        "lowesttemperature" -> dive.minTemperatureKelvin = readNumber()
        "notes" -> forEachChild("para") { readText()?.let(dive.notes::add) }
    }
}
