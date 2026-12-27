package cloud.mike.divelog.data.importer.shearwater

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Test

class DecompressionTest {

    @Test
    fun decompresses_block() = runBlocking {
        // given
        val block = "8287E0200000000000".chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val expected = byteArrayOf(5) + ByteArray(31) + byteArrayOf(4)

        // when
        val decompressed = flowOf(block).decompress()

        // then
        assertArrayEquals(expected, decompressed)
    }
}
