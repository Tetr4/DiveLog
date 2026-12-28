package cloud.mike.divelog.data.uddf

import android.util.Xml
import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.data.dives.DiveProfile
import org.xmlpull.v1.XmlSerializer
import java.io.OutputStream
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.DurationUnit

private const val VERSION = "3.2.3"
private const val NAMESPACE = "http://www.streit.cc/uddf/3.2/"

internal fun writeUddf(dives: List<Dive>, output: OutputStream) = with(Xml.newSerializer()) {
    val buddyIds = dives.buddyIds
    setOutput(output, "UTF-8")
    startDocument("UTF-8", null)
    tag("uddf", "xmlns" to NAMESPACE, "version" to VERSION) {
        tag("generator") {
            textTag("name", "Dive Log")
            textTag("type", "logbook")
        }
        tag("diver") {
            tag("owner", "id" to "owner") {
                writePersonal(firstName = "", lastName = "") // Mandatory, but the app does not know the name
            }
            buddyIds.forEach { [name, id] ->
                tag("buddy", "id" to id) {
                    writePersonal(firstName = name.substringBefore(' '), lastName = name.substringAfter(' ', ""))
                }
            }
        }
        tag("divesite") {
            dives.mapNotNull { it.location }.distinctBy { it.id }.forEach { writeSite(it) }
        }
        if (dives.isNotEmpty()) {
            tag("profiledata") {
                dives.forEach { dive ->
                    tag("repetitiongroup", "id" to "group-${dive.id}") {
                        writeDive(dive, buddyIds)
                    }
                }
            }
        }
    }
    endDocument()
}

private fun XmlSerializer.writePersonal(firstName: String, lastName: String) = tag("personal") {
    textTag("firstname", firstName)
    textTag("lastname", lastName)
}

private fun XmlSerializer.writeSite(location: DiveLocation) = tag("site", "id" to "site-${location.id}") {
    textTag("name", location.name)
    tag("geography") {
        textTag("location", location.name)
        location.coordinates?.let {
            textTag("latitude", it.latitude.toString())
            textTag("longitude", it.longitude.toString())
        }
    }
}

private fun XmlSerializer.writeDive(dive: Dive, buddyIds: Map<String, String>) =
    tag("dive", "id" to "dive-${dive.id}") {
        tag("informationbeforedive") {
            dive.buddyNames.forEach { tag("link", "ref" to buddyIds.getValue(it)) }
            dive.location?.let { tag("link", "ref" to "site-${it.id}") }
            if (dive.number > 0) textTag("divenumber", dive.number.toString())
            // Time is mandatory, so unknown times are written as midnight
            val startTime = dive.startDate.atTime(dive.startTime ?: LocalTime.MIDNIGHT)
            textTag("datetime", startTime.format(DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss", Locale.ROOT)))
        }
        dive.profile
            ?.takeIf { it.depthCentimeters.isNotEmpty() }
            ?.let { writeSamples(it) }
        tag("informationafterdive") {
            dive.maxDepthMeters?.let { textTag("greatestdepth", it.toString()) }
            textTag("diveduration", dive.duration.inWholeSeconds.toString())
            dive.minTemperatureCelsius?.let { textTag("lowesttemperature", (it + KELVIN_OFFSET).toString()) }
            dive.notes?.let { notes -> tag("notes") { textTag("para", notes) } }
        }
    }

private fun XmlSerializer.writeSamples(profile: DiveProfile) = tag("samples") {
    profile.depthCentimeters.forEachIndexed { index, centimeters ->
        tag("waypoint") {
            textTag("depth", (centimeters / 100.0).toString())
            textTag("divetime", (profile.samplingRate * index).toDouble(DurationUnit.SECONDS).toString())
        }
    }
}

private val Dive.buddyNames
    get() = buddy.orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }.distinct()

private val List<Dive>.buddyIds: Map<String, String>
    get() = flatMap { it.buddyNames }
        .distinct()
        .withIndex()
        .associate { [index, name] -> name to "buddy-$index" }
