package cloud.mike.divelog.data.importer.shearwater

import cloud.mike.divelog.data.importer.uInt16B
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.transform
import kotlin.experimental.xor

private const val XOR_BLOCK_SIZE_BYTES = 32

/** Collects and decompresses downloaded blocks until the end of the compressed data is reached. */
internal suspend fun Flow<ByteArray>.decompress(): ByteArray = this
    .transform { block -> block.toNineBitValues().forEach { emit(it) } }
    .takeWhile { it != 0 } // End of stream
    .toList()
    .decompressRunLength()
    .decompressXor()

/** Compressed data is a stream of 9 bit values. */
private fun ByteArray.toNineBitValues(): List<Int> {
    val bitCount = size * Byte.SIZE_BITS
    require(bitCount % 9 == 0) { "Invalid compressed block size: $size" }
    return (0 until bitCount step 9).map { offset ->
        val shift = 7 - offset % Byte.SIZE_BITS
        (uInt16B(offset / Byte.SIZE_BITS) shr shift) and 0x1FF
    }
}

/**
 * - 1xxxxxxxx: Literal byte
 * - 0xxxxxxxx: Run of x zero bytes
 * - 000000000: End of stream
 */
private fun List<Int>.decompressRunLength(): ByteArray = this
    .flatMap { value ->
        val isLiteral = value and 0x100 != 0
        if (isLiteral) listOf(value.toByte()) else List(value) { 0.toByte() }
    }
    .toByteArray()

/** Each 32 byte block is XORed with the previous (already decoded) block. */
private fun ByteArray.decompressXor(): ByteArray = copyOf().also { result ->
    for (i in XOR_BLOCK_SIZE_BYTES until result.size) {
        result[i] = result[i] xor result[i - XOR_BLOCK_SIZE_BYTES]
    }
}
