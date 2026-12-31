package cloud.mike.divelog.ui.location.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.data.dives.GeoCoordinates
import cloud.mike.divelog.ui.common.map.toGeoCoordinates
import cloud.mike.divelog.ui.location.edit.map.rememberPinMapState
import org.maplibre.compose.map.MapState

@Stable
class FormState(
    val name: TextFieldState,
    hasPin: MutableState<Boolean>,
    val mapState: MapState,
) {
    var hasPin by hasPin
    val canBeSaved get() = name.text.isNotBlank()
    val coordinates: GeoCoordinates?
        get() = if (hasPin) mapState.cameraPosition.center.toGeoCoordinates() else null
}

@Composable
fun rememberFormState(location: DiveLocation?) = FormState(
    name = rememberTextFieldState(location?.name.orEmpty()),
    hasPin = rememberSaveable { mutableStateOf(location?.coordinates != null) },
    mapState = rememberPinMapState(location?.coordinates),
)
