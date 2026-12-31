package cloud.mike.divelog.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import cloud.mike.divelog.ui.detail.DetailRoute
import cloud.mike.divelog.ui.detail.detailScreen
import cloud.mike.divelog.ui.edit.EditRoute
import cloud.mike.divelog.ui.edit.editScreen
import cloud.mike.divelog.ui.home.HomeRoute
import cloud.mike.divelog.ui.home.homeScreen
import cloud.mike.divelog.ui.location.LocationRoute
import cloud.mike.divelog.ui.location.locationScreen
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
            rememberResultEventBusNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            homeScreen(
                onShowDetail = { backStack.add(DetailRoute(it)) },
                onShowAdd = { backStack.add(EditRoute()) },
                onShowMap = { backStack.add(MapRoute()) },
            )
            mapScreen(
                onNavigateUp = ::navigateUp,
                onEditLocation = { backStack.add(LocationRoute(it)) },
            )
            detailScreen(
                onShowEdit = { backStack.add(EditRoute(it)) },
                onShowOnMap = { backStack.add(MapRoute(it)) },
                onNavigateUp = ::navigateUp,
            )
            locationScreen(
                onNavigateUp = ::navigateUp,
            )
            editScreen(
                onNavigateUp = ::navigateUp,
                onShowDetail = { backStack.add(DetailRoute(it)) },
                onCreateLocation = { backStack.add(LocationRoute()) },
                onEditLocation = { backStack.add(LocationRoute(it)) },
            )
        },
    )
}
