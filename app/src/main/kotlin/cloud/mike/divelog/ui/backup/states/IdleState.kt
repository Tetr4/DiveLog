package cloud.mike.divelog.ui.backup.states

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import cloud.mike.divelog.R
import cloud.mike.divelog.ui.DiveTheme
import java.time.LocalDate

private const val MIME_TYPE_OCTET_STREAM = "application/octet-stream"
private const val MIME_TYPE_XML = "text/xml"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupIdleView(
    onStartBackup: (Uri) -> Unit,
    onRestoreBackup: (Uri) -> Unit,
    onExportUddf: (Uri) -> Unit,
    onImportUddf: (Uri) -> Unit,
    modifier: Modifier = Modifier,
    itemColors: ListItemColors = ListItemDefaults.colors(
        containerColor = BottomSheetDefaults.ContainerColor,
    ),
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CreateBackupItem(onStartBackup = onStartBackup, colors = itemColors)
        RestoreBackupItem(onRestoreBackup = onRestoreBackup, colors = itemColors)
        ExportUddfItem(onExportUddf = onExportUddf, colors = itemColors)
        ImportUddfItem(onImportUddf = onImportUddf, colors = itemColors)
    }
}

@Composable
private fun CreateBackupItem(
    onStartBackup: (Uri) -> Unit,
    colors: ListItemColors,
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(MIME_TYPE_OCTET_STREAM),
        onResult = { uri -> uri?.let(onStartBackup) },
    )
    ListItem(
        modifier = Modifier.clickable { launcher.launch("divelog-${LocalDate.now()}.db") },
        leadingContent = { Icon(Icons.Default.Save, contentDescription = null) },
        content = { Text(stringResource(R.string.backup_button_create_backup)) },
        colors = colors,
    )
}

@Composable
private fun RestoreBackupItem(
    onRestoreBackup: (Uri) -> Unit,
    colors: ListItemColors,
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> uri?.let(onRestoreBackup) },
    )
    ListItem(
        modifier = Modifier.clickable { launcher.launch(arrayOf(MIME_TYPE_OCTET_STREAM)) },
        leadingContent = { Icon(Icons.Default.Restore, contentDescription = null) },
        content = { Text(stringResource(R.string.backup_button_restore_backup)) },
        colors = colors,
    )
}

@Composable
private fun ExportUddfItem(
    onExportUddf: (Uri) -> Unit,
    colors: ListItemColors,
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(MIME_TYPE_XML),
        onResult = { uri -> uri?.let(onExportUddf) },
    )
    ListItem(
        modifier = Modifier.clickable { launcher.launch("divelog-${LocalDate.now()}.uddf") },
        leadingContent = { Icon(Icons.Default.FileUpload, contentDescription = null) },
        content = { Text(stringResource(R.string.backup_button_export_uddf)) },
        colors = colors,
    )
}

@Composable
private fun ImportUddfItem(
    onImportUddf: (Uri) -> Unit,
    colors: ListItemColors,
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> uri?.let(onImportUddf) },
    )
    ListItem(
        modifier = Modifier.clickable { launcher.launch(arrayOf(MIME_TYPE_XML)) },
        leadingContent = { Icon(Icons.Default.FileDownload, contentDescription = null) },
        content = { Text(stringResource(R.string.backup_button_import_uddf)) },
        colors = colors,
    )
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview() {
    DiveTheme {
        BackupIdleView(
            onStartBackup = {},
            onRestoreBackup = {},
            onExportUddf = {},
            onImportUddf = {},
        )
    }
}
