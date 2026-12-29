package cloud.mike.divelog.data.dives

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import cloud.mike.divelog.persistence.dives.DivesDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

private const val PAGE_SIZE = 50

class DiveRepository(
    private val divesDao: DivesDao,
) {

    fun getDiveStream(id: UUID): Flow<Dive?> = divesDao.getDiveStream(id).map { it?.toEntity() }
    fun getDivesPages(query: String): Flow<PagingData<Dive>> {
        val pager = Pager(
            config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
            pagingSourceFactory = { divesDao.getDivesPages(query) },
        )
        return pager.flow.map { diveDtos -> diveDtos.map { it.toEntity() } }
    }

    suspend fun getDives(): List<Dive> = divesDao.getDives().map { it.toEntity() }
    suspend fun addDive(dive: Dive) = addDives(listOf(dive))
    suspend fun addDives(dives: List<Dive>) = divesDao.upsertDives(dives.map(Dive::toDto))
    suspend fun updateDive(dive: Dive) = divesDao.upsertDive(dive.toDto())
    suspend fun deleteDive(dive: Dive) = divesDao.deleteDive(dive.toDto().dive)
    suspend fun getNextDiveNumber(): Int = (divesDao.getMaxDiveNumber() ?: 0) + 1
    suspend fun containsDiveAt(startDate: LocalDate, startTime: LocalTime?) = divesDao.diveExists(startDate, startTime)

    fun getLocationsStream(): Flow<List<DiveLocation>> = divesDao.getLocationsStream()
        .map { location -> location.map { it.toEntity() } }

    fun getLocationSuggestionsStream(query: String): Flow<List<String>> = divesDao.getLocationSuggestionsStream(query)
}

suspend fun DiveRepository.containsDiveAt(timestamp: LocalDateTime) =
    containsDiveAt(startDate = timestamp.toLocalDate(), startTime = timestamp.toLocalTime())
