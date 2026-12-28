package cloud.mike.divelog.data.uddf

import org.xmlpull.v1.XmlSerializer

internal fun XmlSerializer.tag(name: String, vararg attributes: Pair<String, String>, content: () -> Unit = {}) {
    startTag(null, name)
    attributes.forEach { [key, value] -> attribute(null, key, value) }
    content()
    endTag(null, name)
}

internal fun XmlSerializer.textTag(name: String, text: String) = tag(name) { text(text) }
