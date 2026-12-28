package cloud.mike.divelog.ui.map.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.data.dives.DiveLocation
import cloud.mike.divelog.ui.DiveTheme

@Composable
fun DiveSiteTooltip(
    site: DiveLocation,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.inverseSurface,
    ) {
        Text(
            modifier = Modifier
                .widthIn(max = 200.dp)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            text = site.name,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview() {
    DiveTheme {
        DiveSiteTooltip(
            site = DiveLocation.sample,
        )
    }
}
