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
    suspend fun upsertDive(data: DiveWithLocationAndProfile) = upsertDives(listOf(data))

    @Transaction
    suspend fun upsertDives(dives: List<DiveWithLocationAndProfile>) {
        dives.forEach { dive ->
            val location = dive.location?.let { resolveLocation(diveId = dive.dive.id, new = it) }
            if (location != null) upsertLocation(location)
            upsertDiveHeader(dive.dive.copy(locationId = location?.id))
            if (dive.profile != null) upsertDiveProfile(dive.profile)
        }
        deleteUnusedLocations()
    }

    @Transaction
    suspend fun deleteDive(dive: DiveDto) {
        deleteDiveHeader(dive)
        deleteUnusedLocations()
    }

    @Query("SELECT * FROM locations")
    fun getLocationsStream(): Flow<List<DiveLocationDto>>

    @Query(
        """
            SELECT name FROM locations
            WHERE name LIKE '%' || :query || '%'
            ORDER BY name COLLATE NOCASE
            LIMIT 5
        """,
    )
    fun getLocationSuggestionsStream(query: String): Flow<List<String>>

    @Query("DELETE FROM locations WHERE id NOT IN (SELECT locationId FROM dives WHERE locationId IS NOT NULL)")
    suspend fun deleteUnusedLocations()

    @Query("SELECT * FROM locations WHERE name = :name LIMIT 1")
    suspend fun getLocationByName(name: String): DiveLocationDto?

    @Query(
        """
            SELECT * FROM locations
            WHERE id = (SELECT locationId FROM dives WHERE id = :diveId)
                AND (SELECT COUNT(*) FROM dives WHERE locationId = locations.id) = 1
        """,
    )
    suspend fun getLocationOnlyUsedBy(diveId: UUID): DiveLocationDto?

    @Upsert
    suspend fun upsertLocation(location: DiveLocationDto)

    @Upsert
    suspend fun upsertDiveHeader(dive: DiveDto)

    @Upsert
    suspend fun upsertDiveProfile(profile: DiveProfileDto)

    @Delete
    suspend fun deleteDiveHeader(dive: DiveDto)
}

/**
 * Locations are shared between dives. This prevents:
 * - creating duplicates
 * - renaming locations for other dives
 * - losing coordinates.
 */
private suspend fun DivesDao.resolveLocation(diveId: UUID, new: DiveLocationDto): DiveLocationDto {
    val sameName = getLocationByName(new.name)
    val own = getLocationOnlyUsedBy(diveId)
    val existing = sameName ?: own ?: new
    return DiveLocationDto(
        id = existing.id,
        name = new.name,
        latitude = existing.latitude ?: new.latitude,
        longitude = existing.longitude ?: new.longitude,
    )
}
