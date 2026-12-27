package cloud.mike.divelog.persistence.dives

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID
import kotlin.time.Duration

@Entity(
    tableName = "dives",
    foreignKeys = [
        ForeignKey(
            entity = DiveLocationDto::class,
            parentColumns = arrayOf("id"),
            childColumns = arrayOf("locationId"),
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class DiveDto(
    @PrimaryKey val id: UUID,
    val number: Int,
    @ColumnInfo(index = true) val locationId: UUID?,
    val startDate: LocalDate,
    val startTime: LocalTime?,
    val duration: Duration,
    val maxDepthMeters: Float?,
    val minTemperatureCelsius: Float?,
    val buddy: String?,
    val notes: String?,
)
