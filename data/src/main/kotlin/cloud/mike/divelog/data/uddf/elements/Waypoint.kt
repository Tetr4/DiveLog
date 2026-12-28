package cloud.mike.divelog.data.uddf.elements

import cloud.mike.divelog.data.dives.DiveProfile
import cloud.mike.divelog.data.uddf.forEachChild
import cloud.mike.divelog.data.uddf.readNumber
import org.xmlpull.v1.XmlPullParser
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val MAX_INTERVAL = 10.seconds // Manually added dives only have a few points
private const val MAX_SAMPLES = 100_000 // Database can not read rows larger than 2 MB

internal data class Waypoint(
    val time: Duration,
    val depthMeters: Double,
    val temperatureKelvin: Double?,
)

internal fun XmlPullParser.readWaypoint(): Waypoint {
    var depth: Double? = null
    var time: Duration? = null
    var temperature: Double? = null
    forEachChild { name ->
        when (name) {
            "depth" -> depth = readNumber()
            "divetime" -> time = readNumber()?.seconds
            "temperature" -> temperature = readNumber()
        }
    }
    return Waypoint(
        time = time ?: error("Waypoint has no time"),
        depthMeters = depth ?: error("Waypoint has no depth"),
        temperatureKelvin = temperature,
    )
}

/** Waypoints can have any distance, but our [DiveProfile]s have a fixed sampling rate, so we interpolate. */
internal fun List<Waypoint>.toProfile(): DiveProfile? {
    if (size < 2 || none { it.depthMeters > 0 }) return null
    val waypoints = startingAtSurface()
    val samplingRate = waypoints.mostCommonInterval().coerceAtMost(MAX_INTERVAL)
    return DiveProfile(
        id = UUID.randomUUID(),
        samplingRate = samplingRate,
        depthCentimeters = waypoints.interpolateDepths(samplingRate),
    )
}

private fun List<Waypoint>.startingAtSurface(): List<Waypoint> {
    val surface = Waypoint(time = Duration.ZERO, depthMeters = 0.0, temperatureKelvin = null)
    return (listOf(surface) + this).associateBy { it.time }.values.sortedBy { it.time }
}

private fun List<Waypoint>.mostCommonInterval(): Duration = this
    .zipWithNext { current, next -> next.time - current.time }
    .groupingBy { it }
    .eachCount()
    .maxBy { it.value }
    .key

private fun List<Waypoint>.interpolateDepths(samplingRate: Duration): IntArray {
    val lastIndex = last().time / samplingRate
    require(lastIndex < MAX_SAMPLES) { "Profile is too long" }
    var nextIndex = 1
    return IntArray(lastIndex.toInt() + 1) { index ->
        val time = samplingRate * index
        while (this[nextIndex].time < time) nextIndex++
        val previous = this[nextIndex - 1]
        val next = this[nextIndex]
        val progress = (time - previous.time) / (next.time - previous.time)
        val depthMeters = previous.depthMeters + (next.depthMeters - previous.depthMeters) * progress
        (depthMeters * 100).roundToInt()
    }
}
