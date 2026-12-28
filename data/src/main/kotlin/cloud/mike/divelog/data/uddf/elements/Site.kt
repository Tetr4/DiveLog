package cloud.mike.divelog.data.uddf.elements

import cloud.mike.divelog.data.dives.GeoCoordinates
import cloud.mike.divelog.data.uddf.attribute
import cloud.mike.divelog.data.uddf.forEachChild
import cloud.mike.divelog.data.uddf.readNumber
import cloud.mike.divelog.data.uddf.readText
import org.xmlpull.v1.XmlPullParser

internal data class Site(
    val id: String,
    val name: String,
    val coordinates: GeoCoordinates?,
)

internal fun XmlPullParser.readSite(): Site? {
    val id = attribute("id") ?: return null
    var siteName: String? = null
    var latitude: Double? = null
    var longitude: Double? = null
    forEachChild { child ->
        when (child) {
            "name" -> siteName = readText()
            "geography" -> forEachChild { name ->
                when (name) {
                    "latitude" -> latitude = readNumber()
                    "longitude" -> longitude = readNumber()
                }
            }
        }
    }
    return Site(
        id = id,
        name = siteName ?: error("Dive site has no name"),
        coordinates = GeoCoordinates.fromNullable(latitude, longitude),
    )
}
