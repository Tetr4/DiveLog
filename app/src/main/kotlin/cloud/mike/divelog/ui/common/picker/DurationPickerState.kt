package cloud.mike.divelog.ui.common.picker

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.ui.text.TextRange
import cloud.mike.divelog.localization.primaryLocale
import java.text.NumberFormat
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@Stable
class DurationPickerState(
    val hoursText: TextFieldState,
    val minutesText: TextFieldState,
) {
    val duration: Duration
        get() {
            val hours = hoursText.text.toString().toIntOrNull() ?: 0
            val minutes = minutesText.text.toString().toIntOrNull() ?: 0
            return hours.hours + minutes.minutes
        }
}

@Composable
fun rememberDurationPickerState(initial: Duration = Duration.ZERO): DurationPickerState {
    val initialHours = initial.inWholeHours
    val initialMinutes = initial.inWholeMinutes - initial.inWholeHours * 60
    val initialHoursFormatted = initialHours.formatDurationField(digits = 1)
    val initialMinutesFormatted = initialMinutes.formatDurationField(digits = 2)
    return DurationPickerState(
        // Cursor at the start, so that typing replaces the initial value
        hoursText = rememberTextFieldState(initialHoursFormatted, initialSelection = TextRange.Zero),
        minutesText = rememberTextFieldState(initialMinutesFormatted, initialSelection = TextRange.Zero),
    )
}

@Composable
@ReadOnlyComposable
private fun Long.formatDurationField(digits: Int): String = NumberFormat
    .getIntegerInstance(primaryLocale)
    .apply {
        isGroupingUsed = false
        minimumIntegerDigits = digits
    }
    .format(this)
