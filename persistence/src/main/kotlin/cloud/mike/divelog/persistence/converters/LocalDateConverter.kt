package cloud.mike.divelog.persistence.converters

import androidx.room3.ColumnTypeConverter
import java.time.LocalDate

class LocalDateConverter {
    @ColumnTypeConverter
    fun encode(value: LocalDate) = value.toString() //  ISO-8601

    @ColumnTypeConverter
    fun decode(value: String): LocalDate = LocalDate.parse(value)
}
