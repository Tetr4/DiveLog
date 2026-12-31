package cloud.mike.divelog.persistence.dives

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

@Dao
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
@Suppress("TooManyFunctions")
interface DivesDao {

    @Transaction
    @Query("SELECT * FROM dives ORDER BY startDate, startTime, number")
    suspend fun getDives(): List<DiveWithLocationAndProfile>

    @Transaction
    @Query(
        """
            SELECT dives.* FROM dives
            LEFT JOIN locations on dives.locationId = locations.id
            WHERE
                locations.name LIKE '%' || :query || '%'
                OR notes LIKE '%' || :query || '%'
                OR buddy LIKE '%' || :query || '%'
                OR STRFTIME('%d.%m.%Y', startDate) LIKE '%' || :query || '%'
            ORDER BY startDate DESC, startTime DESC, number DESC
        """,
    )
    fun getDivesPages(query: String): PagingSource<Int, DiveWithLocationAndProfile>

    @Transaction
    @Query("SELECT * FROM dives WHERE id=:id")
    fun getDiveStream(id: UUID): Flow<DiveWithLocationAndProfile?>

    @Query("SELECT EXISTS(SELECT * FROM dives WHERE startDate = :startDate AND startTime IS :startTime)")
    suspend fun diveExists(startDate: LocalDate, startTime: LocalTime?): Boolean

    @Query("SELECT MAX(number) FROM dives")
    suspend fun getMaxDiveNumber(): Int?

    @Transaction
    suspend fun upsertDive(data: DiveWithLocationAndProfile) {
        upsertDiveHeader(data.dive)
        // The location itself is not written.
        if (data.profile != null) upsertDiveProfile(data.profile)
    }

    @Transaction
    suspend fun importDives(dives: List<DiveWithLocationAndProfile>) {
        dives.forEach { data ->
            // Merge locations based on name only
            val location = data.location?.let { imported ->
                val existing = getLocationByName(imported.name) ?: imported
                // Existing coordinates win, imported ones only fill a gap.
                existing.copy(
                    latitude = existing.latitude ?: imported.latitude,
                    longitude = existing.longitude ?: imported.longitude,
                )
            }
            if (location != null) upsertLocation(location)
            upsertDiveHeader(data.dive.copy(locationId = location?.id))
            if (data.profile != null) upsertDiveProfile(data.profile)
        }
    }

    @Query("SELECT * FROM locations ORDER BY name COLLATE NOCASE")
    fun getLocationsStream(): Flow<List<DiveLocationDto>>

    @Query("SELECT * FROM locations WHERE id = :id")
    suspend fun getLocation(id: UUID): DiveLocationDto

    @Query("SELECT * FROM locations WHERE name = :name LIMIT 1")
    suspend fun getLocationByName(name: String): DiveLocationDto?

    @Delete
    suspend fun deleteLocation(location: DiveLocationDto)

    @Upsert
    suspend fun upsertLocation(location: DiveLocationDto)

    @Upsert
    suspend fun upsertDiveHeader(dive: DiveDto)

    @Upsert
    suspend fun upsertDiveProfile(profile: DiveProfileDto)

    @Delete
    suspend fun deleteDive(dive: DiveDto)
}
