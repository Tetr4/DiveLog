package cloud.mike.divelog.persistence.migrations

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cloud.mike.divelog.persistence.AppDatabase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Migration2To3Test {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = instrumentation,
        file = instrumentation.targetContext.getDatabasePath("migration-test.db"),
        driver = AndroidSQLiteDriver(),
        databaseClass = AppDatabase::class,
    )

    @Test
    fun `merges locations with the same name`() = runTest {
        // given: one location per dive, as created by old versions
        helper.createDatabase(version = 2).use { connection ->
            connection.insertDiveAt(number = 1, locationId = "a", name = "Blue Hole", latitude = null)
            connection.insertDiveAt(number = 2, locationId = "b", name = " Blue Hole ", latitude = 28.57)
            connection.insertDiveAt(number = 3, locationId = "c", name = "Canyon", latitude = null)
        }

        // when
        val migrated = helper.runMigrationsAndValidate(version = 3, migrations = listOf(MIGRATION_2_3))

        // then: both Blue Hole dives share the location that has coordinates
        migrated.use { connection ->
            val locations = connection.queryStrings("SELECT locationId FROM dives ORDER BY number")
            val names = connection.queryStrings("SELECT name FROM locations ORDER BY id")
            assertEquals(listOf("b", "b", "c"), locations)
            assertEquals(listOf("Blue Hole", "Canyon"), names)
        }
    }
}

private fun SQLiteConnection.insertDiveAt(number: Int, locationId: String, name: String, latitude: Double?) {
    execSQL(
        """
            INSERT INTO locations (id, name, latitude, longitude)
            VALUES ('$locationId', '$name', $latitude, $latitude)
        """,
    )
    execSQL(
        """
            INSERT INTO dives (id, number, locationId, startDate, duration)
            VALUES ('dive-$number', $number, '$locationId', '2024-05-01', 1800)
        """,
    )
}

private fun SQLiteConnection.queryStrings(sql: String): List<String> = prepare(sql).use { statement ->
    buildList { while (statement.step()) add(statement.getText(0)) }
}
