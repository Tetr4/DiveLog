package cloud.mike.divelog.ui.home

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.paging.compose.collectAsLazyPagingItems
import cloud.mike.divelog.data.dives.Dive
import org.koin.androidx.compose.koinViewModel

const val HOME_ROUTE = "home"

fun NavGraphBuilder.homeScreen(
    onShowDetail: (Dive) -> Unit,
    onShowAdd: () -> Unit,
) {
    composable(HOME_ROUTE) {
        val viewModel: HomeViewModel = koinViewModel()
        val diveItems = viewModel.dives.collectAsLazyPagingItems()
        HomeScreen(
            diveItems = diveItems,
            onShowDetail = onShowDetail,
            onShowAdd = onShowAdd,
            onSearch = viewModel::search,
        )
    }
}
