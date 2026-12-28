package cloud.mike.divelog.data.importer.shearwater

import cloud.mike.divelog.data.importer.uInt8
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.runningReduce
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.isActive

// Shearwater devices use a single serialPort characteristic for receiving (NOTIFY) and sending (WRITE) messages.
//
// Messages send to the device or received from the device are split into multiple frames and look like this:
// <Frame header> (eg. frame number)
// <Packet header> (e.g. payload size)
// <Command header> (e.g. command byte and parameters)
// <Command payload> (e.g. a block of memory)
// 0xC0 (only on the last frame, this will be escaped in data between frame header an end of frame)
//
// Note: The device tries to send up to 77 bytes per packet, which is larger than the 20 bytes MTU limit, so we have to
// negotiate a higher MTU after connecting:
// https://www.b4x.com/android/forum/threads/ble2-dataavailable-buffer-truncated-after-20-bytes.110344/

private const val END = 0xC0.toByte()
private const val ESC = 0xDB.toByte()
private const val ESC_END = 0xDC.toByte()
private const val ESC_ESC = 0xDD.toByte()
private const val MAX_FRAME_SIZE = 32

/**
 * @param sizeBytes Only an upper limit for [compressed] downloads, because compressed data contains an end marker.
 */
internal suspend fun SerialPort.downloadMemory(address: Long, sizeBytes: Int, compressed: Boolean): ByteArray {
    startDownload(address = address, sizeBytes = sizeBytes, compressed = compressed)
    val blocks = fetchBlocks()
    val bytes = if (compressed) {
        blocks.decompress()
    } else {
        blocks
            .runningReduce { accumulator, block -> accumulator + block }
            .first { it.size >= sizeBytes }
    }
    endDownload()
    return bytes
}

/** Fetches blocks until the collector has enough. */
private fun SerialPort.fetchBlocks(): Flow<ByteArray> = flow {
    var block = 1
    while (currentCoroutineContext().isActive) {
        emit(fetchBlock(block))
        block = (block + 1) and 0xFF // Block number is a single byte and wraps around
    }
}

private suspend fun SerialPort.startDownload(address: Long, sizeBytes: Int, compressed: Boolean) {
    // 0: 35          # Set compression
    // 1: CC          # 10 = enabled, 00 = disabled
    // 2: 34          # Set address and size
    // 3: AA AA AA AA # Address
    // 7: SS SS SS    # Size
    val request = byteArrayOf(
        0x35,
        if (compressed) 0x10 else 0x00,
        0x34,
        (address shr 24).toByte(),
        (address shr 16).toByte(),
        (address shr 8).toByte(),
        (address).toByte(),
        (sizeBytes shr 16).toByte(),
        (sizeBytes shr 8).toByte(),
        (sizeBytes).toByte(),
    )
    // 0: 75 # Command echo
    // 1: 10 # ?
    // 2: PP # Command size
    val response = sendCommand(request)
    response.run {
        require(size == 3)
        require(uInt8(0) == 0x75)
        require(uInt8(1) == 0x10)
    }
}

private suspend fun SerialPort.fetchBlock(block: Int): ByteArray {
    // 0: 36 # Fetch block
    val request = byteArrayOf(0x36, block.toByte())
    // 0: 76 # Command echo
    // 1: BB # Block number
    // <Block data>
    val response = sendCommand(request)
    response.run {
        require(size >= 2)
        require(uInt8(0) == 0x76)
        require(uInt8(1) == block)
    }
    return response.drop(2).toByteArray() // Drop command header
}

private suspend fun SerialPort.endDownload() {
    // 0: 37 # End download
    val request = byteArrayOf(0x37)
    // 0: 77 # Command echo
    // 1: 00 # ?
    val response = sendCommand(request)
    response.run {
        require(size == 2)
        require(uInt8(0) == 0x77)
        require(uInt8(1) == 0x00)
    }
}

private suspend fun SerialPort.sendCommand(payload: ByteArray): ByteArray {
    // 0: FF # ?
    // 1: 01 # ?
    // 2: SS # Packet size
    // 3: 00 # ?
    // <Packet data>
    val request = byteArrayOf(
        0xFF.toByte(),
        0x01,
        (payload.size + 1).toByte(),
        0x00,
    ) + payload
    writeFrames(request)
    // 0: 01 # ?
    // 1: FF # ?
    // 2: SS # Packet size
    // 3: 00 # ?
    // <Packet data>
    val response = readFrames().also {
        require(it.size >= 4)
        require(it.uInt8(0) == 0x01)
        require(it.uInt8(1) == 0xFF)
        require(it.uInt8(3) == 0x00)
    }
    // Drop packet header
    val packetLength = response.uInt8(2)
    return response.copyOfRange(4, 4 + packetLength - 1).also {
        // 0: 7F # Command rejected
        // 1: CC # Rejected command
        // 2: EE # Error code
        check(it.firstOrNull() != 0x7F.toByte()) { "Command rejected: ${it.toHexString()}" }
    }
}

private suspend fun SerialPort.writeFrames(payload: ByteArray) {
    val withDelimiter = payload.escaped() + END
    val chunks = withDelimiter.toList()
        .chunked(MAX_FRAME_SIZE - 2) // Frames have 2 extra header bytes
        .map { it.toByteArray() }
    val frames = chunks.mapIndexed { index, chunk ->
        // 0: TT # Total frames
        // 1: CC # Current frame
        // <Payload>
        byteArrayOf(
            chunks.size.toByte(),
            index.toByte(),
        ) + chunk
    }
    frames.forEach { write(it) }
}

@OptIn(ExperimentalCoroutinesApi::class)
private suspend fun SerialPort.readFrames(): ByteArray = read()
    .map { it.drop(2) } // Drop frame header
    .flatMapConcat { it.asFlow() } // Unflatten to Flow<Byte>
    .dropWhile { it == END } // Skip empty packets
    .takeWhile { it != END }
    .toList()
    .toByteArray()
    .unescaped()

private fun ByteArray.escaped() = flatMap { byte ->
    when (byte) {
        END -> listOf(ESC, ESC_END)
        ESC -> listOf(ESC, ESC_ESC)
        else -> listOf(byte)
    }
}.toByteArray()

private fun ByteArray.unescaped(): ByteArray = buildList {
    var escape = false
    for (byte in this@unescaped) {
        when {
            byte == ESC -> escape = true
            escape -> {
                add(byte.unescaped())
                escape = false
            }
            else -> add(byte)
        }
    }
}.toByteArray()

private fun Byte.unescaped() = when (this) {
    ESC_END -> END
    ESC_ESC -> ESC
    else -> this
}
