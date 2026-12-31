package cloud.mike.divelog.persistence.migrations

import androidx.room3.migration.Migration
import androidx.sqlite.execSQL

/** This merges locations with the same name and makes names unique. */
val MIGRATION_2_3 = Migration(startVersion = 2, endVersion = 3) { connection ->
    connection.execSQL(
        """
            UPDATE dives SET locationId = (
                SELECT canonical.id FROM locations canonical, locations current
                WHERE current.id = dives.locationId AND TRIM(canonical.name) = TRIM(current.name)
                ORDER BY (canonical.latitude IS NULL OR canonical.longitude IS NULL), canonical.id
                LIMIT 1
            )
            WHERE locationId IS NOT NULL
        """,
    )
    connection.execSQL(
        "DELETE FROM locations WHERE id NOT IN (SELECT locationId FROM dives WHERE locationId IS NOT NULL)",
    )
    connection.execSQL("UPDATE locations SET name = TRIM(name)")
    connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_locations_name` ON `locations` (`name`)")
}
