package cloud.mike.divelog.data.importer.shearwater

import cloud.mike.divelog.bluetooth.connector.Connection
import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.importer.DiveSummary
import cloud.mike.divelog.data.importer.ImportConnection
import cloud.mike.divelog.data.importer.shearwater.frames.DiveData
import cloud.mike.divelog.data.importer.shearwater.frames.ManifestRecord
import cloud.mike.divelog.data.importer.shearwater.frames.parseDiveData
import cloud.mike.divelog.data.importer.shearwater.frames.parseManifestRecords

private const val MANIFEST_ADDRESS_START = 0xE0000000
private const val MANIFEST_SIZE_BYTES = 1536
private const val DIVE_ADDRESS_BASE = 0x80000000
private const val MAX_DIVE_SIZE_BYTES = 0xFFFFFF
private const val RECORDS_PER_MANIFEST = MANIFEST_SIZE_BYTES / ManifestRecord.SIZE_BYTES

/**
 * Shearwater API is not public, so this is based on code in
 * [libdivecomputer](https://github.com/libdivecomputer/libdivecomputer/blob/master/src/shearwater_petrel.c).
 *
 * This only supports the "Petrel Native Format".
 */
internal class ShearwaterConnection(
    private val connection: Connection,
) : ImportConnection {

    override suspend fun initialize() = Unit

    override suspend fun fetchDiveSummaries(): List<DiveSummary> = connection.fetchManifestRecords()
        .filterIsInstance<ManifestRecord.Dive>()
        .map { it.toSummary() }

    override suspend fun fetchDiveDetails(summary: DiveSummary): Dive {
        val record = summary.payload as ManifestRecord.Dive
        return connection.fetchDiveData(record).toDive(record.diveNumber)
    }

    override suspend fun cleanup() = Unit
}

private suspend fun Connection.fetchManifestRecords(): List<ManifestRecord> = buildList {
    do {
        // Device returns the next page every time we download this address
        val page = fetchManifestPage()
        addAll(page)
    } while (page.size == RECORDS_PER_MANIFEST) // last page is only partially filled or empty
}

private suspend fun Connection.fetchManifestPage(): List<ManifestRecord> =
    downloadMemory(MANIFEST_ADDRESS_START, MANIFEST_SIZE_BYTES, compressed = false)
        .parseManifestRecords()
        .takeWhile { it != ManifestRecord.Unknown } // Unused records at the end of the page

private suspend fun Connection.fetchDiveData(record: ManifestRecord.Dive): DiveData =
    downloadMemory(DIVE_ADDRESS_BASE + record.diveAddress, MAX_DIVE_SIZE_BYTES, compressed = true).parseDiveData()
