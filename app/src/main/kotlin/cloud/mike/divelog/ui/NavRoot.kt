package cloud.mike.divelog.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import cloud.mike.divelog.ui.dive.detail.DiveDetailRoute
import cloud.mike.divelog.ui.dive.detail.diveDetailScreen
import cloud.mike.divelog.ui.dive.edit.DiveEditRoute
import cloud.mike.divelog.ui.dive.edit.diveEditScreen
import cloud.mike.divelog.ui.home.HomeRoute
import cloud.mike.divelog.ui.home.homeScreen
import cloud.mike.divelog.ui.location.edit.LocationEditRoute
import cloud.mike.divelog.ui.location.edit.locationEditScreen
import cloud.mike.divelog.ui.location.map.LocationMapRoute
import cloud.mike.divelog.ui.location.map.locationMapScreen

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
            rememberResultEventBusNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            homeScreen(
                onShowDiveDetail = { backStack.add(DiveDetailRoute(it)) },
                onShowDiveEdit = { backStack.add(DiveEditRoute()) },
                onShowLocationMap = { backStack.add(LocationMapRoute()) },
            )
            diveDetailScreen(
                onNavigateUp = ::navigateUp,
                onShowDiveEdit = { backStack.add(DiveEditRoute(it)) },
                onShowLocationMap = { backStack.add(LocationMapRoute(it)) },
            )
            diveEditScreen(
                onNavigateUp = ::navigateUp,
                onShowDiveDetail = { backStack.add(DiveDetailRoute(it)) },
                onShowLocationEdit = { backStack.add(LocationEditRoute(it)) },
            )
            locationMapScreen(
                onNavigateUp = ::navigateUp,
                onShowLocationEdit = { backStack.add(LocationEditRoute(it)) },
            )
            locationEditScreen(
                onNavigateUp = ::navigateUp,
            )
        },
    )
}
