package cloud.mike.divelog.data.uddf.elements

import cloud.mike.divelog.data.uddf.attribute
import cloud.mike.divelog.data.uddf.forEachChild
import cloud.mike.divelog.data.uddf.readNumber
import org.xmlpull.v1.XmlPullParser
import kotlin.math.roundToInt

private const val PASCAL_PER_BAR = 100_000
private const val AIR_OXYGEN_PERCENT = 21

internal data class Tank(
    val mixId: String?,
    val beginPascal: Double?,
    val endPascal: Double?,
)

internal fun XmlPullParser.readTank(): Tank {
    var mixId: String? = null
    var begin: Double? = null
    var end: Double? = null
    forEachChild { name ->
        when (name) {
            "link" -> mixId = attribute("ref")
            "tankpressurebegin" -> begin = readNumber()
            "tankpressureend" -> end = readNumber()
        }
    }
    return Tank(mixId = mixId, beginPascal = begin, endPascal = end)
}

internal fun Tank.toNote(mix: Mix?): String? {
    val oxygenPercent = mix?.let { (it.oxygen * 100).roundToInt() }
    val hasPressure = beginPascal != null || endPascal != null
    if (!hasPressure && (oxygenPercent == null || oxygenPercent == AIR_OXYGEN_PERCENT)) return null
    val gas = oxygenPercent?.let { "$it% O₂" }
    val pressure = if (hasPressure) "${beginPascal.formatBar()} → ${endPascal.formatBar()} bar" else null
    return listOfNotNull(gas, pressure).joinToString()
}

private fun Double?.formatBar(): String = this?.let { (it / PASCAL_PER_BAR).roundToInt().toString() } ?: "?"
