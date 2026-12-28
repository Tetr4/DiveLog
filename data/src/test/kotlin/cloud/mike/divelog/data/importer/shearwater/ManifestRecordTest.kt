package cloud.mike.divelog.data.importer.shearwater

import cloud.mike.divelog.data.importer.shearwater.frames.ManifestRecord
import cloud.mike.divelog.data.importer.shearwater.frames.parseManifestRecords
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import kotlin.time.Duration.Companion.seconds

class ManifestRecordTest {

    @Test
    fun parses_dive_and_unused_record() {
        // given
        val dive = "A5C40B6664DCB7E864DCC54D00000D6A00BC00CC0029E8A0002A224000020602"
            .chunked(2)
            .map { it.toInt(16).toByte() }
            .toByteArray()
        val unused = ByteArray(ManifestRecord.SIZE_BYTES)
        val expected = ManifestRecord.Dive(
            diveNumber = 2918,
            timestamp = LocalDateTime.of(2023, 8, 16, 11, 50),
            duration = 3434.seconds,
            diveAddress = 0x29E8A0,
        )

        // when
        val records = (dive + unused).parseManifestRecords()

        // then
        assertEquals(listOf(expected, ManifestRecord.Unknown), records)
    }
}
