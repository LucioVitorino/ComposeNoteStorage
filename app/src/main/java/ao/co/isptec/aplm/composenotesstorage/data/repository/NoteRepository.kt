
package ao.co.isptec.aplm.composenotesstorage.data.repository

import ao.co.isptec.aplm.composenotesstorage.data.dao.NoteDao
import ao.co.isptec.aplm.composenotesstorage.data.model.Note
import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao
) {

    val allNotes: Flow<List<Note>> =
        noteDao.getAllNotes()

    suspend fun insert(note: Note) {
        noteDao.insertNote(note)
    }

    suspend fun delete(note: Note) {
        noteDao.deleteNote(note)
    }
}
