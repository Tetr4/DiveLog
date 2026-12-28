package cloud.mike.divelog.data.uddf

import androidx.test.ext.junit.runners.AndroidJUnit4
import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.data.dives.DiveProfile
import cloud.mike.divelog.data.dives.GeoCoordinates
import cloud.mike.divelog.data.uddf.elements.Waypoint
import cloud.mike.divelog.data.uddf.elements.toProfile
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID
import kotlin.time.Duration.Companion.seconds

private val id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")

private val fullDive = Dive(
    id = id,
    number = 7,
    startDate = LocalDate.of(2020, 5, 1),
    startTime = LocalTime.of(10, 15, 30),
    duration = 45.seconds,
    maxDepthMeters = 5.2f,
    minTemperatureCelsius = 18.5f,
    location = DiveLocation(id = id, name = "House Reef", coordinates = GeoCoordinates(27.5, 33.9)),
    profile = DiveProfile(id = id, samplingRate = 10.seconds, depthCentimeters = intArrayOf(0, 200, 400, 500, 0)),
    buddy = "Jane van Doe, Bob",
    notes = "Nice & warm",
)

private val minimalDive = Dive(
    id = id,
    number = 0,
    startDate = LocalDate.of(2020, 5, 2),
    startTime = null,
    duration = 60.seconds,
    maxDepthMeters = null,
    minTemperatureCelsius = null,
    location = null,
    profile = null,
    buddy = null,
    notes = null,
)

@RunWith(AndroidJUnit4::class) // We use Android XML classes
class UddfTest {

    @Test
    fun reads_dive() {
        // given
        val xml = """
            <uddf xmlns="http://www.streit.cc/uddf/3.2/" version="3.2.0">
              <diver>
                <buddy id="b1"><personal><firstname>Jane</firstname><lastname>van Doe</lastname></personal></buddy>
                <buddy id="b2"><personal><firstname>Bob</firstname></personal></buddy>
              </diver>
              <divesite>
                <site id=" 1a2b3c4">
                  <name>House Reef</name>
                  <geography><latitude>27.5</latitude><longitude>33.9</longitude></geography>
                </site>
              </divesite>
              <profiledata><repetitiongroup><dive>
                <informationbeforedive>
                  <link ref="b1"/><link ref="b2"/><link ref=" 1a2b3c4"/>
                  <divenumber>7</divenumber>
                  <datetime>2020-05-01T10:15:30</datetime>
                </informationbeforedive>
                <samples>
                  <waypoint><depth>2</depth><divetime>10</divetime><temperature>294.15</temperature></waypoint>
                  <waypoint><depth>4</depth><divetime>20</divetime><temperature>291.65</temperature></waypoint>
                  <waypoint><depth>4.5</depth><divetime>25</divetime><alarm>ascent</alarm></waypoint>
                  <waypoint><depth>5</depth><divetime>30</divetime></waypoint>
                  <waypoint><depth>0</depth><divetime>40</divetime></waypoint>
                </samples>
                <informationafterdive>
                  <greatestdepth>5.2</greatestdepth>
                  <diveduration>45</diveduration>
                  <notes><para>Nice &amp; warm</para></notes>
                </informationafterdive>
              </dive></repetitiongroup></profiledata>
            </uddf>
        """.trimIndent()

        // when
        val dives = readUddf(xml.byteInputStream())

        // then
        assertEquals(listOf(fullDive), dives.withSameIds())
    }

    @Test
    fun reads_dive_without_optional_values() {
        // given
        val xml = """
            <uddf><profiledata><repetitiongroup><dive>
              <informationbeforedive>
                <link ref=""/><divenumber/><datetime>2020-05-02T00:00:00</datetime>
              </informationbeforedive>
              <samples/>
              <informationafterdive><diveduration>60</diveduration><notes><para/></notes></informationafterdive>
            </dive></repetitiongroup></profiledata></uddf>
        """.trimIndent()

        // when
        val dives = readUddf(xml.byteInputStream())

        // then
        assertEquals(listOf(minimalDive), dives.withSameIds())
    }

    @Test
    fun adds_details_to_notes() {
        // given
        val xml = """
            <uddf>
              <gasdefinitions>
                <mix id="air"><o2>0.21</o2></mix>
                <mix id="ean32"><o2>0.32</o2></mix>
              </gasdefinitions>
              <profiledata><repetitiongroup><dive>
                <informationbeforedive>
                  <datetime>2020-05-02T00:00:00</datetime><airtemperature>299.15</airtemperature>
                </informationbeforedive>
                <tankdata>
                  <link ref="ean32"/>
                  <tankpressurebegin>22000000</tankpressurebegin><tankpressureend>19000000</tankpressureend>
                </tankdata>
                <tankdata><link ref="air"/></tankdata>
                <informationafterdive>
                  <diveduration>60</diveduration><notes><para>Nice</para></notes>
                </informationafterdive>
              </dive></repetitiongroup></profiledata>
            </uddf>
        """.trimIndent()

        // when
        val dives = readUddf(xml.byteInputStream(), detailedNotes = true)

        // then
        val expected = """
            Nice

            Flasche: 32% O₂, 220 → 190 bar
            Luft: 26 °C
        """.trimIndent()
        assertEquals(expected, dives.single().notes)
    }

    @Test
    fun writes_dives_that_can_be_read_again() {
        // given
        val dives = listOf(fullDive, minimalDive)
        val output = ByteArrayOutputStream()

        // when
        writeUddf(dives, output)

        // then
        val actual = readUddf(output.toByteArray().inputStream())
        assertEquals(dives, actual.withSameIds())
    }

    @Test
    fun interpolates_profile_with_few_waypoints() {
        // given
        val waypoints = listOf(
            Waypoint(time = 0.seconds, depthMeters = 0.0, temperatureKelvin = null),
            Waypoint(time = 30.seconds, depthMeters = 6.0, temperatureKelvin = null),
            Waypoint(time = 60.seconds, depthMeters = 0.0, temperatureKelvin = null),
        )

        // when
        val profile = waypoints.toProfile()

        // then
        val expected = DiveProfile(id, samplingRate = 10.seconds, intArrayOf(0, 200, 400, 600, 400, 200, 0))
        assertEquals(expected, profile?.copy(id = id))
    }
}

/** Parser generates random IDs. We replace these, so comparison works. */
private fun List<Dive>.withSameIds() = map {
    it.copy(id = id, location = it.location?.copy(id = id), profile = it.profile?.copy(id = id))
}
