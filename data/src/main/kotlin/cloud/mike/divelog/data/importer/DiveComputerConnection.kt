package cloud.mike.divelog.data.importer

import cloud.mike.divelog.data.dives.Dive

/**
 * This represents the stateful dive computer connection for importing dives.
 *
 * Workflow:
 * 1. [initialize] to start the transfer (e.g. start transfer mode)
 * 2. [fetchDiveList] for a lightweight overview of dives
 * 3. [fetchDiveDetails] for each dive that should be downloaded in full
 * 4. [finish] to finalize (e.g. to end bluetooth mode on dive computer)
 */
internal interface DiveComputerConnection {
    suspend fun initialize() = Unit

    suspend fun fetchDiveList(): List<DiveMini>

    suspend fun fetchDiveDetails(dive: DiveMini): Dive

    suspend fun finish() = Unit
}
