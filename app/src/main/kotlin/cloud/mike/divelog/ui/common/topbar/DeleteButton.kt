package cloud.mike.divelog.ui.common.topbar

import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import cloud.mike.divelog.R
import cloud.mike.divelog.ui.DiveTheme

/** Asks with [confirmationMessage] before deleting. */
@Composable
fun DeleteButton(
    confirmationMessage: String,
    onDelete: () -> Unit,
) {
    var showDeletionDialog by rememberSaveable { mutableStateOf(false) }

    IconButton(onClick = { showDeletionDialog = true }) {
        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.common_button_delete))
    }
    if (showDeletionDialog) {
        DeletionDialog(
            message = confirmationMessage,
            onDismiss = { showDeletionDialog = false },
            onConfirm = {
                showDeletionDialog = false
                onDelete()
            },
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview() {
    DiveTheme {
        DeleteButton(confirmationMessage = "Delete?", onDelete = {})
    }
}
