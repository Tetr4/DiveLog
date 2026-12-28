package cloud.mike.divelog.data.uddf

import org.xmlpull.v1.XmlPullParser

internal fun XmlPullParser.forEachChild(name: String, action: () -> Unit) = forEachChild { if (it == name) action() }

internal fun XmlPullParser.forEachChild(action: (name: String) -> Unit) {
    val childDepth = depth + 1
    while (true) {
        when (next()) {
            XmlPullParser.END_TAG -> return
            XmlPullParser.END_DOCUMENT -> error("Unexpected end of file")
            XmlPullParser.START_TAG -> {
                action(name)
                while (eventType != XmlPullParser.END_TAG || depth > childDepth) {
                    if (next() == XmlPullParser.END_DOCUMENT) error("Unexpected end of file")
                }
            }
        }
    }
}

internal fun XmlPullParser.attribute(name: String): String? = getAttributeValue(null, name)?.trim()?.ifEmpty { null }

internal fun XmlPullParser.readText(): String? = nextText().trim().ifEmpty { null }

internal fun XmlPullParser.readNumber(): Double? = readText()?.let { text ->
    requireNotNull(text.toDoubleOrNull()?.takeIf { it.isFinite() }) { "Invalid number: $text" }
}
