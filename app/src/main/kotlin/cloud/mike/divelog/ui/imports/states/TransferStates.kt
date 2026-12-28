package cloud.mike.divelog.ui.imports.states

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.R
import cloud.mike.divelog.data.importer.DiveMini
import cloud.mike.divelog.localization.errors.ErrorMessage
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.imports.selection.DiveSelectionView
import cloud.mike.divelog.ui.spacing

@Composable
fun TransferIdleView(
    onStartImport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        modifier = modifier.padding(MaterialTheme.spacing.sheetPadding),
        onClick = onStartImport,
    ) {
        Text(stringResource(R.string.import_button_download_dives))
    }
}

@Composable
fun TransferLoadingView(
    progress: Float?,
    modifier: Modifier = Modifier,
) {
    if (progress == null) {
        CircularProgressIndicator(
            modifier = modifier.padding(MaterialTheme.spacing.sheetPadding),
        )
    } else {
        CircularProgressIndicator(
            modifier = modifier.padding(MaterialTheme.spacing.sheetPadding),
            progress = { progress },
            trackColor = MaterialTheme.colorScheme.onSurfaceVariant
                .copy(alpha = 0.4f), // This matches the sheets drag handle
        )
    }
}

@Composable
fun TransferSelectingView(
    dives: List<DiveMini>,
    onSelectDives: (List<DiveMini>) -> Unit,
    modifier: Modifier = Modifier,
) = DiveSelectionView(
    modifier = modifier,
    dives = dives,
    onConfirm = onSelectDives,
)

@Composable
fun TransferErrorView(
    message: ErrorMessage,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(MaterialTheme.spacing.sheetPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message.content,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = onRetry) {
            Text(stringResource(R.string.common_button_retry))
        }
    }
}

@Composable
fun TransferSuccessView(
    importedDives: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier.padding(MaterialTheme.spacing.sheetPadding),
        text = if (importedDives == 0) {
            stringResource(R.string.import_status_no_new_dives)
        } else {
            pluralStringResource(R.plurals.import_status_success, importedDives, importedDives)
        },
        textAlign = TextAlign.Center,
    )
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewIdle() {
    DiveTheme {
        Surface {
            TransferIdleView(onStartImport = {})
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewLoading() {
    DiveTheme {
        Surface {
            TransferLoadingView(progress = 0.66f)
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewSelecting() {
    DiveTheme {
        Surface {
            TransferSelectingView(
                dives = DiveMini.samples,
                onSelectDives = {},
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewError() {
    DiveTheme {
        Surface {
            TransferErrorView(
                message = ErrorMessage("Lorem Ipsum"),
                onRetry = {},
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewSuccess() {
    DiveTheme {
        Surface {
            TransferSuccessView(importedDives = 20)
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PreviewSuccessNoNewDives() {
    DiveTheme {
        Surface {
            TransferSuccessView(importedDives = 0)
        }
    }
}
