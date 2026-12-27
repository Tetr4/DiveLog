package cloud.mike.divelog.data.importer.shearwater.frames

import cloud.mike.divelog.data.importer.uInt16B
import cloud.mike.divelog.data.importer.uInt32B
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val TYPE_DIVE = 0xA5C4
private const val TYPE_DELETED = 0x5A23

internal sealed interface ManifestRecord {
    data object Unknown : ManifestRecord
    data object Deleted : ManifestRecord
    data class Dive(
        val diveNumber: Int,
        val timestamp: LocalDateTime,
        val duration: Duration,
        val diveAddress: Long,
    ) : ManifestRecord

    companion object {
        const val SIZE_BYTES = 32
    }
}

internal fun ByteArray.parseManifestRecords(): List<ManifestRecord> = this.toList()
    .chunked(ManifestRecord.SIZE_BYTES)
    .map { chunk -> chunk.toByteArray().parseManifestRecord() }

// Example:
//  0: A5 C4       # Record type
//  2: 0B 66       # Dive number
//  4: 64 DC B7 E8 # Start (epoch seconds)
//  8: 64 DC C5 4D # End (epoch seconds)
// 12: 00 00 0D 6A # Duration in seconds
// 16: 00 BC       # Max depth in 1/10 m or ft
// 18: 00 CC       # Index on device
// 20: 00 29 E8 A0 # Pointer to dive records
// 24: 00 2A 22 40 # Pointer to end of dive records (?)
// 28: 00          # Depth unit (0 = meters, 1 = feet)
// 29: ??          # Unknown data
private fun ByteArray.parseManifestRecord(): ManifestRecord = when (uInt16B(0)) {
    TYPE_DELETED -> ManifestRecord.Deleted
    TYPE_DIVE -> ManifestRecord.Dive(
        diveNumber = uInt16B(2),
        timestamp = uInt32B(4).seconds.toUtcLocalDate(),
        duration = uInt32B(12).seconds,
        diveAddress = uInt32B(20),
    )
    else -> ManifestRecord.Unknown
}

internal fun Duration.toUtcLocalDate() = Instant
    .ofEpochMilli(this.inWholeMilliseconds)
    .atZone(ZoneOffset.UTC)
    .toLocalDateTime()
