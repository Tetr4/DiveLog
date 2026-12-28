package cloud.mike.divelog.data.uddf

import android.util.Xml
import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.uddf.elements.Buddy
import cloud.mike.divelog.data.uddf.elements.RawDive
import cloud.mike.divelog.data.uddf.elements.Site
import cloud.mike.divelog.data.uddf.elements.readBuddy
import cloud.mike.divelog.data.uddf.elements.readDive
import cloud.mike.divelog.data.uddf.elements.readSite
import java.io.InputStream

internal fun readUddf(input: InputStream): List<Dive> {
    val parser = Xml.newPullParser()
    parser.setInput(input, null)
    parser.nextTag()
    require(parser.name.equals("uddf", ignoreCase = true)) { "Not a UDDF file" }

    val buddies = mutableMapOf<String, Buddy>()
    val sites = mutableMapOf<String, Site>()
    val dives = mutableListOf<RawDive>()
    parser.forEachChild { section ->
        when (section) {
            "diver" -> parser.forEachChild("buddy") { parser.readBuddy()?.let { buddies[it.id] = it } }
            "divesite" -> parser.forEachChild("site") { parser.readSite()?.let { sites[it.id] = it } }
            "profiledata" -> parser.forEachChild("repetitiongroup") {
                parser.forEachChild("dive") { dives += parser.readDive() }
            }
        }
    }

    return dives.map { dive ->
        dive.toDive(
            buddies = dive.links.mapNotNull(buddies::get),
            site = dive.links.firstNotNullOfOrNull(sites::get),
        )
    }
}
