package cloud.mike.divelog.persistence

import androidx.room3.Room
import androidx.room3.RoomDatabase
import cloud.mike.divelog.persistence.migrations.MIGRATION_2_3
import org.koin.dsl.module

val persistenceModule = module {
    single {
        Room.databaseBuilder<AppDatabase>(
            context = get(),
            name = AppDatabase.FILE_NAME,
        )
            // Disable Write-Ahead Logging, so backups only require a single file.
            // This is okay, as concurrent reading and writing is not a bottleneck. Alternatively we could force a
            // checkpoint before creating or restoring a backup: https://stackoverflow.com/a/51560124
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .addMigrations(MIGRATION_2_3)
            .build()
    }
    single { get<AppDatabase>().divesDao() }
}
