package cloud.mike.divelog.persistence.converters

import androidx.room3.ColumnTypeConverter
import java.time.LocalTime

class LocalTimeConverter {
    @ColumnTypeConverter
    fun encode(value: LocalTime) = value.toString() //  ISO-8601

    @ColumnTypeConverter
    fun decode(value: String): LocalTime = LocalTime.parse(value)
}
