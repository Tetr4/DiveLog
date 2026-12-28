package cloud.mike.divelog.data.uddf.elements

import cloud.mike.divelog.data.uddf.attribute
import cloud.mike.divelog.data.uddf.forEachChild
import cloud.mike.divelog.data.uddf.readNumber
import org.xmlpull.v1.XmlPullParser

internal data class Mix(
    val id: String,
    val oxygen: Double,
)

internal fun XmlPullParser.readMix(): Mix? {
    val id = attribute("id") ?: return null
    var oxygen: Double? = null
    forEachChild("o2") { oxygen = readNumber() }
    return oxygen?.let { Mix(id = id, oxygen = it) }
}
