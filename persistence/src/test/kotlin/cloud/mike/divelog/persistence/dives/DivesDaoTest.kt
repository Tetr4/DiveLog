package cloud.mike.divelog.persistence.dives

import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import cloud.mike.divelog.persistence.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID
import kotlin.time.Duration.Companion.minutes

@RunWith(AndroidJUnit4::class)
class DivesDaoTest {

    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder<AppDatabase>(
            context = ApplicationProvider.getApplicationContext(),
        ).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `write and read dive`() = runTest {
        // given
        val dao = database.divesDao()
        val locationId = UUID.randomUUID()
        val expected = DiveWithLocationAndProfile(
            dive = DiveDto(
                id = UUID.randomUUID(),
                number = 1,
                locationId = locationId,
                startDate = LocalDate.now(),
                startTime = LocalTime.now(),
                duration = 30.minutes,
                maxDepthMeters = null,
                minTemperatureCelsius = null,
                buddy = null,
                notes = null,
            ),
            location = DiveLocationDto(
                id = locationId,
                name = "Test",
                latitude = 24.262363202339,
                longitude = 35.51645954667073,
            ),
            profile = null,
        )

        dao.upsertLocation(expected.location!!)

        // when
        dao.upsertDive(expected)
        val actual = dao.getDiveStream(expected.dive.id).first()

        // then
        assertEquals(expected, actual)
    }

    @Test
    fun `finds existing dive without start time`() = runTest {
        // given
        val dao = database.divesDao()
        val date = LocalDate.of(2024, 5, 1)
        val dive = DiveDto(
            id = UUID.randomUUID(),
            number = 1,
            locationId = null,
            startDate = date,
            startTime = null,
            duration = 30.minutes,
            maxDepthMeters = null,
            minTemperatureCelsius = null,
            buddy = null,
            notes = null,
        )

        dao.upsertDiveHeader(dive)

        // when
        val exists = dao.diveExists(startDate = date, startTime = null)

        // then
        assertTrue(exists)
    }

    @Test
    fun `imported dives share the location with the same name`() = runTest {
        // given
        val dao = database.divesDao()
        val location1 = location(name = "Blue Hole", latitude = null, longitude = null)
        val location2 = location(name = "Blue Hole", latitude = 28.57, longitude = 34.53)

        // when
        dao.importDives(listOf(diveAt(location1), diveAt(location2)))
        val locations = dao.getLocationsStream().first()

        // then
        assertEquals(listOf(location1.copy(latitude = 28.57, longitude = 34.53)), locations)
    }

    @Test
    fun `location stays when its dive is deleted`() = runTest {
        // given
        val dao = database.divesDao()
        val location = location(name = "Blue Hole")
        val dive = diveAt(location)
        dao.upsertLocation(location)
        dao.upsertDive(dive)

        // when
        dao.deleteDive(dive.dive)
        val locations = dao.getLocationsStream().first()

        // then
        assertEquals(listOf(location), locations)
    }

    @Test
    fun `location changes apply to all its dives`() = runTest {
        // given
        val dao = database.divesDao()
        val location = location(name = "Blue Hol")
        dao.upsertLocation(location)
        dao.upsertDive(diveAt(location))
        dao.upsertDive(diveAt(location))
        val changed = location.copy(name = "Blue Hole", latitude = 28.57, longitude = 34.53)

        // when
        dao.upsertLocation(changed)
        val locations = dao.getDives().map { it.location }

        // then
        assertEquals(listOf(changed, changed), locations)
    }

    @Test
    fun `dive is kept without location when its location is deleted`() = runTest {
        // given
        val dao = database.divesDao()
        val location = location(name = "Blue Hole")
        val dive = diveAt(location)
        dao.upsertLocation(location)
        dao.upsertDive(dive)

        // when
        dao.deleteLocation(location)
        val actual = dao.getDives().single()

        // then
        assertEquals(dive.copy(dive = dive.dive.copy(locationId = null), location = null), actual)
    }

    @Test
    fun `location names are unique`() = runTest {
        // given
        val dao = database.divesDao()
        val canyon = location(name = "Canyon")
        dao.upsertLocation(location(name = "Blue Hole"))
        dao.upsertLocation(canyon)

        // when
        val result = runCatching { dao.upsertLocation(canyon.copy(name = "Blue Hole")) }

        // then
        assertTrue(result.isFailure)
    }
}

private fun diveAt(location: DiveLocationDto) = DiveWithLocationAndProfile(
    dive = DiveDto(
        id = UUID.randomUUID(),
        number = 1,
        locationId = location.id,
        startDate = LocalDate.of(2024, 5, 1),
        startTime = null,
        duration = 30.minutes,
        maxDepthMeters = null,
        minTemperatureCelsius = null,
        buddy = null,
        notes = null,
    ),
    location = location,
    profile = null,
)

private fun location(name: String, latitude: Double? = null, longitude: Double? = null) =
    DiveLocationDto(id = UUID.randomUUID(), name = name, latitude = latitude, longitude = longitude)
