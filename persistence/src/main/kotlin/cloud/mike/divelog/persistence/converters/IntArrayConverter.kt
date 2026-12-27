package cloud.mike.divelog.persistence.converters

import androidx.room3.ColumnTypeConverter
import java.nio.ByteBuffer

class IntArrayConverter {
    @ColumnTypeConverter
    fun encode(value: IntArray): ByteArray {
        val buffer = ByteBuffer.allocate(value.size * Int.SIZE_BYTES)
        buffer.asIntBuffer().put(value)
        return buffer.array()
    }

    @ColumnTypeConverter
    fun decode(value: ByteArray): IntArray {
        val buffer = ByteBuffer.wrap(value).asIntBuffer()
        val array = IntArray(buffer.limit())
        buffer.get(array)
        return array
    }
}
