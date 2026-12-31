package cloud.mike.divelog.ui.dive.detail.items

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.R
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.common.card.CardHeadline
import cloud.mike.divelog.ui.spacing

@Composable
fun LocationItem(
    location: DiveLocation,
    onShowLocationMap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardDefaults.shape)
            .then(
                if (location.coordinates != null) {
                    Modifier.clickable(onClick = onShowLocationMap)
                } else {
                    Modifier
                },
            ),
    ) {
        Row(
            modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                CardHeadline(
                    imageVector = Icons.Default.Place,
                    title = stringResource(R.string.dive_detail_label_location),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = location.name,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (location.coordinates != null) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = stringResource(R.string.dive_detail_button_show_on_map),
                )
            }
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview() {
    DiveTheme {
        LocationItem(
            location = DiveLocation.sample,
            onShowLocationMap = {},
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewWithoutCoordinates() {
    DiveTheme {
        LocationItem(
            location = DiveLocation.sample.copy(coordinates = null),
            onShowLocationMap = {},
        )
    }
}
