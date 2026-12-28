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
    onShowDetail: (Dive) -> Unit,
    onShowAdd: () -> Unit,
    onShowDiveSpots: () -> Unit,
) {
    entry<HomeRoute> {
        val viewModel: HomeViewModel = koinViewModel()
        val diveItems = viewModel.dives.collectAsLazyPagingItems()
        val hasDiveSites by viewModel.hasDiveSites.collectAsStateWithLifecycle()
        HomeScreen(
            diveItems = diveItems,
            hasDiveSites = hasDiveSites,
            onShowDetail = onShowDetail,
            onShowAdd = onShowAdd,
            onShowDiveSpots = onShowDiveSpots,
            onSearch = viewModel::search,
        )
    }
}
