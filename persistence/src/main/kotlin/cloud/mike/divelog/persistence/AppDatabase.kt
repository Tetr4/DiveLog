package cloud.mike.divelog.persistence

import androidx.room3.AutoMigration
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import cloud.mike.divelog.persistence.converters.DurationConverter
import cloud.mike.divelog.persistence.converters.IntArrayConverter
import cloud.mike.divelog.persistence.converters.LocalDateConverter
import cloud.mike.divelog.persistence.converters.LocalTimeConverter
import cloud.mike.divelog.persistence.converters.UuidConverter
import cloud.mike.divelog.persistence.dives.DiveDto
import cloud.mike.divelog.persistence.dives.DiveLocationDto
import cloud.mike.divelog.persistence.dives.DiveProfileDto
import cloud.mike.divelog.persistence.dives.DivesDao

@Database(
    entities = [
        DiveDto::class,
        DiveLocationDto::class,
        DiveProfileDto::class,
    ],
    version = 2,
    autoMigrations = [
        AutoMigration(from = 1, to = 2), // Add buddy field
    ],
)
@ColumnTypeConverters(
    LocalDateConverter::class,
    LocalTimeConverter::class,
    DurationConverter::class,
    IntArrayConverter::class,
    UuidConverter::class,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun divesDao(): DivesDao

    companion object {
        const val FILE_NAME = "divelog.db"
    }
}
