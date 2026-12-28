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
@Suppress("TooManyFunctions") // One function per query
interface DivesDao {

    @Transaction
    @Query("SELECT * FROM dives ORDER BY startDate, startTime, number")
    suspend fun getDives(): List<DiveWithLocationAndProfile>

    @Transaction
    @Query("SELECT * FROM dives WHERE id=:id")
    fun getDiveStream(id: UUID): Flow<DiveWithLocationAndProfile?>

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

    /** Locations with valid coordinates, which are used by at least one dive. */
    @Query(
        """
            SELECT * FROM locations
            WHERE id IN (SELECT locationId FROM dives)
                AND latitude BETWEEN -90 AND 90
                AND longitude BETWEEN -180 AND 180
        """,
    )
    fun getDiveSites(): Flow<List<DiveLocationDto>>

    @Query("SELECT EXISTS(SELECT * FROM dives WHERE startDate = :startDate AND startTime IS :startTime)")
    suspend fun diveExists(startDate: LocalDate, startTime: LocalTime?): Boolean

    @Query("SELECT MAX(number) FROM dives")
    suspend fun getMaxDiveNumber(): Int?

    @Delete
    suspend fun deleteDive(dive: DiveDto)

    @Upsert
    suspend fun upsertDiveHeader(dive: DiveDto)

    @Upsert
    suspend fun upsertProfile(profile: DiveProfileDto)

    @Upsert
    suspend fun upsertLocation(location: DiveLocationDto)

    @Transaction
    suspend fun upsertDives(dives: List<DiveWithLocationAndProfile>) = dives.forEach { upsertDive(it) }

    @Transaction
    suspend fun upsertDive(data: DiveWithLocationAndProfile) {
        if (data.location != null) upsertLocation(data.location)
        upsertDiveHeader(data.dive)
        if (data.profile != null) upsertProfile(data.profile)
    }
}
