package cloud.mike.divelog.ui.home.search

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.R
import cloud.mike.divelog.ui.DiveTheme
import cloud.mike.divelog.ui.spacing
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SearchView(
    placeholder: String,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Value based state hoisting is not supported, so we use this pattern:
    // https://developer.android.com/develop/ui/compose/text/migrate-state-based
    val state = rememberTextFieldState()
    val currentOnSearch by rememberUpdatedState(onSearch)
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collectLatest { currentOnSearch(it) }
    }
    val keyboard = LocalSoftwareKeyboardController.current
    // We don't use a Material SearchBar, as does not support filtering the list in place.
    TextField(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.screenPadding)
            .padding(top = 8.dp)
            .semantics { contentDescription = placeholder },
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = if (state.text.isNotBlank()) {
            { ClearButton(onClick = state::clearText) }
        } else {
            null
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { keyboard?.hide() },
        shape = SearchBarDefaults.inputFieldShape,
        colors = SearchBarDefaults.inputFieldColors(
            focusedContainerColor = SearchBarDefaults.colors().containerColor,
            unfocusedContainerColor = SearchBarDefaults.colors().containerColor,
        ).copy(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
private fun ClearButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.Default.Clear,
            contentDescription = stringResource(R.string.common_button_clear),
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun Preview() {
    DiveTheme {
        SearchView(
            onSearch = {},
            placeholder = "lorem ipsum",
        )
    }
}
