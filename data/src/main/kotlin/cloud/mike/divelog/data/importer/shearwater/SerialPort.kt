package cloud.mike.divelog.data.importer.shearwater

import cloud.mike.divelog.bluetooth.connector.Connection
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.flow.receiveAsFlow
import java.util.UUID

private val serialPort = UUID.fromString("27b7570b-359e-45a3-91bb-cf7e70049bd2") // WRITE / NOTIFY

/** Facilitates communication over Shearwater [serialPort]. */
internal class SerialPort(
    private val connection: Connection,
    private val notifications: ReceiveChannel<ByteArray>,
) {
    suspend fun write(bytes: ByteArray) = connection.write(serialPort, bytes)

    fun read(): Flow<ByteArray> = notifications.receiveAsFlow()
}

/** Subscribes only once for all commands in [block]. */
internal suspend fun <T> Connection.useSerialPort(block: suspend SerialPort.() -> T): T = coroutineScope {
    val subscribed = CompletableDeferred<Unit>()
    val notifications = setupNotification(serialPort, onSetupCompleted = { subscribed.complete(Unit) })
        .buffer(Channel.UNLIMITED)
        .produceIn(this)
    subscribed.await()
    val port = SerialPort(this@useSerialPort, notifications)
    return@coroutineScope port.block().also { notifications.cancel() }
}
