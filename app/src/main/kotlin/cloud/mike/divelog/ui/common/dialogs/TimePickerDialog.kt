package cloud.mike.divelog.ui.common.dialogs

import android.content.res.Configuration
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerDisplayMode
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import cloud.mike.divelog.R
import cloud.mike.divelog.ui.DiveTheme
import java.time.LocalTime
import androidx.compose.material3.TimePickerDialog as MaterialTimePickerDialog

@Composable
fun TimePickerDialog(
    onCancel: () -> Unit,
    onConfirm: (LocalTime) -> Unit,
    modifier: Modifier = Modifier,
    initial: LocalTime? = null,
) {
    var mode by remember { mutableStateOf(TimePickerDisplayMode.Picker) }
    val state = rememberTimePickerState(
        initialHour = initial?.hour ?: 0,
        initialMinute = initial?.minute ?: 0,
    )

    MaterialTimePickerDialog(
        modifier = modifier,
        onDismissRequest = onCancel,
        title = { TimePickerDialogDefaults.Title(displayMode = mode) },
        modeToggleButton = {
            TimePickerDialogDefaults.DisplayModeToggle(
                displayMode = mode,
                onDisplayModeChange = {
                    mode = when (mode) {
                        TimePickerDisplayMode.Picker -> TimePickerDisplayMode.Input
                        else -> TimePickerDisplayMode.Picker
                    }
                },
            )
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.common_button_cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) {
                Text(stringResource(R.string.common_button_ok))
            }
        },
    ) {
        when (mode) {
            TimePickerDisplayMode.Input -> TimeInput(state = state)
            else -> TimePicker(state = state)
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview() {
    DiveTheme {
        TimePickerDialog(
            onCancel = {},
            onConfirm = {},
        )
    }
}
