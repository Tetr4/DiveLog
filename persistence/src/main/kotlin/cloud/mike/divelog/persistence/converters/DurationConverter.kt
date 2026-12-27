package cloud.mike.divelog.persistence.converters

import androidx.room3.ColumnTypeConverter
import kotlin.time.Duration

class DurationConverter {
    @ColumnTypeConverter
    fun encode(value: Duration) = value.toIsoString()

    @ColumnTypeConverter
    fun decode(value: String) = Duration.parseIsoString(value)
}
