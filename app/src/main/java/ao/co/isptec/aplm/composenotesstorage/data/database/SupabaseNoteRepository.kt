
package ao.co.isptec.aplm.composenotesstorage.data.repository

import ao.co.isptec.aplm.composenotesstorage.data.model.Note
import ao.co.isptec.aplm.composenotesstorage.data.model.NewNote
import ao.co.isptec.aplm.composenotesstorage.data.remote.SupabaseClientProvider
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SupabaseNoteRepository {

    private val notesTable =
        SupabaseClientProvider.client.from("notes")

    fun getAllNotes(): Flow<List<Note>> = flow {
        val result = notesTable
            .select()
            .decodeList<Note>()

        emit(result)
    }

    suspend fun insert(note: NewNote) {
        notesTable.insert(note)
    }

    suspend fun delete(note: Note) {
        notesTable.delete {
            filter {
                eq("id", note.id)
            }
        }
    }
}
