package cloud.mike.divelog.ui.location.edit.states

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import cloud.mike.divelog.R
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.form.FormIcon
import cloud.mike.divelog.ui.common.form.FormTextField
import cloud.mike.divelog.ui.location.edit.FormState
import cloud.mike.divelog.ui.location.edit.map.PinMap
import cloud.mike.divelog.ui.location.edit.rememberFormState

@Composable
fun ContentState(
    formState: FormState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row {
            FormIcon(Icons.Default.LocationOn)
            FormTextField(
                modifier = Modifier.weight(1f),
                state = formState.name,
                placeholder = stringResource(R.string.location_placeholder_name),
                lineLimits = TextFieldLineLimits.SingleLine,
            )
        }
        HorizontalDivider()
        PinMap(
            modifier = Modifier.weight(1f),
            mapState = formState.mapState,
            hasPin = formState.hasPin,
            onAddPin = { formState.hasPin = true },
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview() {
    DiveTheme {
        Surface {
            ContentState(
                formState = rememberFormState(DiveLocation.sample),
            )
        }
    }
}
