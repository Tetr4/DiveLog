package cloud.mike.divelog.data.importer

import java.time.LocalDateTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/** Minimal dive representation that is available without downloading the whole dive. */
data class DiveMini(
    val timestamp: LocalDateTime,
    val number: Int?,
    val duration: Duration?,

    /** Dive computer connections can pass arbitrary payloads back to themselves with this  */
    internal val payload: Any? = null,
) {
    companion object {
        val sample = DiveMini(
            timestamp = LocalDateTime.now(),
            number = 1,
            duration = 45.minutes,
        )
        val samples = List(20) { index -> sample.copy(number = index + 1) }
            .reversed()
    }
}
