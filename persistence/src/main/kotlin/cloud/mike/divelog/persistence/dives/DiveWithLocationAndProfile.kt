package cloud.mike.divelog.persistence.dives

import androidx.room3.Embedded
import androidx.room3.Relation

data class DiveWithLocationAndProfile(
    @Embedded val dive: DiveDto,
    @Relation(parentColumns = ["locationId"], entityColumns = ["id"]) val location: DiveLocationDto?,
    @Relation(parentColumns = ["id"], entityColumns = ["diveId"]) val profile: DiveProfileDto?,
)
