package cloud.mike.divelog.persistence.converters

import androidx.room3.ColumnTypeConverter
import java.util.UUID

class UuidConverter {
    @ColumnTypeConverter
    fun encode(value: UUID) = value.toString()

    @ColumnTypeConverter
    fun decode(value: String): UUID = UUID.fromString(value)
}
