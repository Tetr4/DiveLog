package cloud.mike.divelog.ui.dive.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.localization.format
import cloud.mike.divelog.localization.toIntegerOrNull
import cloud.mike.divelog.localization.toNumberOrNull
import cloud.mike.divelog.ui.common.DiveLocationSaver
import cloud.mike.divelog.ui.common.DurationSaver
import cloud.mike.divelog.ui.common.LocalDateSaver
import cloud.mike.divelog.ui.common.LocalTimeSaver
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

@Stable
@Suppress("LongParameterList") // Form has lots of fields
class FormState(
    val number: TextFieldState,
    startDate: MutableState<LocalDate?>,
    startTime: MutableState<LocalTime?>,
    duration: MutableState<Duration?>,
    location: MutableState<DiveLocation?>,
    val maxDepthMeters: TextFieldState,
    val buddy: TextFieldState,
    val notes: TextFieldState,
) {
    var startDate by startDate
    var startTime by startTime
    var duration by duration
    var location by location

    val canBeSaved
        get() = startDate != null && duration != null && number.text.isNotEmpty()
}

@Composable
fun rememberFormState(
    dive: Dive?,
    defaultNumber: Int? = null,
    defaultDate: LocalDate? = LocalDate.now(),
    defaultDuration: Duration? = 1.hours,
): FormState = FormState(
    number = rememberTextFieldState((dive?.number ?: defaultNumber)?.format().orEmpty()),
    startDate = rememberSaveable(stateSaver = LocalDateSaver) {
        mutableStateOf(dive?.startDate ?: defaultDate)
    },
    startTime = rememberSaveable(stateSaver = LocalTimeSaver) {
        mutableStateOf(dive?.startTime)
    },
    duration = rememberSaveable(stateSaver = DurationSaver) {
        mutableStateOf(dive?.duration ?: defaultDuration)
    },
    location = rememberSaveable(stateSaver = DiveLocationSaver) {
        mutableStateOf(dive?.location)
    },
    maxDepthMeters = rememberTextFieldState(dive?.maxDepthMeters?.format().orEmpty()),
    buddy = rememberTextFieldState(dive?.buddy.orEmpty()),
    notes = rememberTextFieldState(dive?.notes.orEmpty()),
)

fun FormState.toDiveData(locale: Locale) = DiveData(
    // Format validation is done by text fields, so no need to check here.
    number = number.trimmedOrNull()?.toIntegerOrNull(locale) ?: error("Number is required"),
    startDate = startDate ?: error("Start date is required"),
    startTime = startTime,
    duration = duration ?: error("Duration is required"),
    location = location,
    maxDepthMeters = maxDepthMeters.trimmedOrNull()?.toNumberOrNull(locale)?.toFloat(),
    buddy = buddy.trimmedOrNull(),
    notes = notes.trimmedOrNull(),
)

private fun TextFieldState.trimmedOrNull(): String? = text.trim().toString().ifEmpty { null }
