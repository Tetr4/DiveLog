package cloud.mike.divelog.data.importer

import cloud.mike.divelog.data.dives.Dive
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

/**
 * This represents the stateful dive import process and lifecycle.
 *
 * Workflow:
 *
 * 1. [fetchDiveList] for a lightweight overview of dives
 * 2. [fetchDiveDetails] for each dive that should be downloaded in full
 * 3. [cleanup] to finalize (e.g. to end bluetooth mode on dive computer)
 */
interface ImportConnection {
    suspend fun fetchDiveList(): List<DiveMini>

    suspend fun fetchDiveDetails(dive: DiveMini): Dive

    suspend fun cleanup() = Unit
}
