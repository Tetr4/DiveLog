package cloud.mike.divelog.data.uddf.elements

import cloud.mike.divelog.data.uddf.attribute
import cloud.mike.divelog.data.uddf.forEachChild
import cloud.mike.divelog.data.uddf.readText
import org.xmlpull.v1.XmlPullParser

internal data class Buddy(
    val id: String,
    val name: String,
)

internal fun XmlPullParser.readBuddy(): Buddy? {
    val id = attribute("id") ?: return null
    var firstName: String? = null
    var lastName: String? = null
    forEachChild("personal") {
        forEachChild { name ->
            when (name) {
                "firstname" -> firstName = readText()
                "lastname" -> lastName = readText()
            }
        }
    }
    val fullName = listOfNotNull(firstName, lastName).joinToString(" ")
    return if (fullName.isEmpty()) null else Buddy(id = id, name = fullName)
}
