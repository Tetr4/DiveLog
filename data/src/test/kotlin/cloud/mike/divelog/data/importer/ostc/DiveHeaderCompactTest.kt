package cloud.mike.divelog.data.importer.ostc

import cloud.mike.divelog.data.importer.DiveSummary
import cloud.mike.divelog.data.importer.ostc.frames.parseCompactHeaders
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import kotlin.time.Duration.Companion.seconds

class DiveHeaderCompactTest {

    @Test
    fun parses_example_and_skips_empty_banks() {
        // given
        val header = "2C180015020C0C0C401A210034010224".chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val emptyBank = ByteArray(16) { -1 }
        val expected = DiveSummary(
            timestamp = LocalDateTime.of(2021, 2, 12, 12, 12),
            number = 513,
            duration = 2032.seconds,
        )

        // when
        val headers = (emptyBank + header).parseCompactHeaders()

        // then
        val summaries = headers.map { it.toSummary().copy(payload = null) }
        assertEquals(listOf(expected), summaries)
    }
}
