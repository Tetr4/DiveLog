package cloud.mike.divelog.data.importer

import cloud.mike.divelog.data.dives.Dive
import java.time.LocalDateTime
import kotlin.time.Duration

/** Dive info that is available without downloading the whole dive. */
data class DiveSummary(
    val timestamp: LocalDateTime,
    val number: Int?,
    val duration: Duration?,

    /** Dive computer connections can pass arbitrary payloads to themselves with this  */
    internal val payload: Any? = null,
)

/**
 * Workflow:
 *
 * 1. [initialize]
 * 2. [fetchDiveSummaries] for a lightweight overview of dives
 * 3. [fetchDiveDetails] for each dive that should be downloaded in full
 * 4. [cleanup]
 */
interface ImportConnection {
    suspend fun initialize() = Unit

    suspend fun fetchDiveSummaries(): List<DiveSummary>

    suspend fun fetchDiveDetails(summary: DiveSummary): Dive

    suspend fun cleanup() = Unit
}
