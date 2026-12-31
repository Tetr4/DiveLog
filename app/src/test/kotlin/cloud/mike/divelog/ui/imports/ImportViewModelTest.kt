package cloud.mike.divelog.ui.imports

import cloud.mike.divelog.data.dives.Dive
import cloud.mike.divelog.data.dives.DiveRepository
import cloud.mike.divelog.data.importer.DiveMini
import cloud.mike.divelog.data.importer.ImportConnectionState.Connected
import cloud.mike.divelog.data.importer.Importer
import cloud.mike.divelog.ui.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
class ImportViewModelTest {

    @get:Rule
    var mainDispatcherRule = MainDispatcherRule()

    @Test
    fun imports_only_selected_dives() = runTest {
        // given
        val dives = List(3) { index -> Dive.sample.copy(number = index) }
        val diveMinis = dives.map { DiveMini.sample.copy(number = it.number) }
        val importer: Importer = mock {
            on { connectionState } doReturn Connected(deviceName = null)
            on { connectionStateFlow } doReturn flowOf(Connected(deviceName = null))
            on { errorFlow } doReturn MutableSharedFlow()
            on { fetchDives(any(), any()) } doSuspendableAnswer { call ->
                val selectDives = call.getArgument<suspend (List<DiveMini>) -> Set<DiveMini>>(0)
                val selectedNumbers = selectDives(diveMinis).map { it.number }
                dives.filter { it.number in selectedNumbers }
            }
        }
        val diveRepo: DiveRepository = mock {
            on { containsDiveAt(any(), any()) } doReturn false
        }
        val viewModel = ImportViewModel(
            importer = importer,
            errorService = mock(),
            diveRepo = diveRepo,
        )

        // when
        viewModel.startImport()
        advanceUntilIdle() // Wait for dive selection
        viewModel.selectDives(listOf(diveMinis[0], diveMinis[2]))
        advanceUntilIdle()

        // then
        verify(diveRepo).importDives(listOf(dives[0], dives[2]))
    }
}
