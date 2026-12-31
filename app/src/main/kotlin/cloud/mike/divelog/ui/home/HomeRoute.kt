package cloud.mike.divelog.ui.home

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.paging.compose.collectAsLazyPagingItems
import cloud.mike.divelog.data.dives.Dive
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable
data object HomeRoute : NavKey

fun EntryProviderScope<NavKey>.homeScreen(
    onShowDiveDetail: (Dive) -> Unit,
    onShowDiveEdit: () -> Unit,
    onShowLocationMap: () -> Unit,
) {
    entry<HomeRoute> {
        val viewModel: HomeViewModel = koinViewModel()
        val diveItems = viewModel.dives.collectAsLazyPagingItems()
        val canShowMap by viewModel.canShowMap.collectAsStateWithLifecycle()
        HomeScreen(
            diveItems = diveItems,
            canShowMap = canShowMap,
            onShowDiveDetail = onShowDiveDetail,
            onShowDiveEdit = onShowDiveEdit,
            onShowLocationMap = onShowLocationMap,
            onSearch = viewModel::search,
        )
    }
}
