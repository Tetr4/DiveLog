package cloud.mike.divelog.data.uddf

import android.content.Context
import android.net.Uri
import cloud.mike.divelog.data.dives.Dive
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Universal Dive Data Format (https://streit.cc/dive/).
 *
 * @param detailedNotes Adds gas mixes, tank pressures and air temperature to the notes when importing.
 */
class UddfService(
    private val context: Context,
    private val detailedNotes: Boolean = false,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    suspend fun exportDives(uri: Uri, dives: List<Dive>) = withContext(dispatcher) {
        val stream = context.contentResolver.openOutputStream(uri, "wt") ?: error("Could not open file")
        stream.use { writeUddf(dives, it) }
    }

    suspend fun importDives(uri: Uri): List<Dive> = withContext(dispatcher) {
        val stream = context.contentResolver.openInputStream(uri) ?: error("Could not open file")
        stream.use { readUddf(it, detailedNotes) }
    }
}
