package cloud.mike.divelog.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import cloud.mike.divelog.ui.detail.DetailRoute
import cloud.mike.divelog.ui.detail.detailScreen
import cloud.mike.divelog.ui.edit.EditRoute
import cloud.mike.divelog.ui.edit.editScreen
import cloud.mike.divelog.ui.home.HomeRoute
import cloud.mike.divelog.ui.home.homeScreen
import cloud.mike.divelog.ui.map.MapRoute
import cloud.mike.divelog.ui.map.mapScreen

@Composable
fun NavRoot() {
    val backStack = rememberNavBackStack(HomeRoute)

    fun navigateUp() {
        if (backStack.size > 1) backStack.removeLastOrNull()
    }

    NavDisplay(
        backStack = backStack,
        onBack = ::navigateUp,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            homeScreen(
                onShowDetail = { backStack.add(DetailRoute(it)) },
                onShowAdd = { backStack.add(EditRoute()) },
                onShowDiveSpots = { backStack.add(MapRoute) },
            )
            mapScreen(
                onNavigateUp = ::navigateUp,
            )
            detailScreen(
                onShowEdit = { backStack.add(EditRoute(it)) },
                onNavigateUp = ::navigateUp,
            )
            editScreen(
                onNavigateUp = ::navigateUp,
                onShowDetail = { backStack.add(DetailRoute(it)) },
            )
        },
    )
}
