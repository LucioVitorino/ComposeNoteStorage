
package ao.co.isptec.aplm.composenotesstorage.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.composenotesstorage.data.database.NoteDatabase
import ao.co.isptec.aplm.composenotesstorage.data.model.Note
import ao.co.isptec.aplm.composenotesstorage.data.repository.NoteRepository
import ao.co.isptec.aplm.composenotesstorage.data.repository.SupabaseNoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ao.co.isptec.aplm.composenotesstorage.data.model.NewNote

class NoteViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository: NoteRepository
    private val supabaseRepository = SupabaseNoteRepository()

    val notes: StateFlow<List<Note>>

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title

    private val _content = MutableStateFlow("")
    val content: StateFlow<String> = _content

    private val _remoteNotes = MutableStateFlow<List<Note>>(emptyList())
    val remoteNotes = _remoteNotes.asStateFlow()

    init {
        val noteDao = NoteDatabase
            .getDatabase(application)
            .noteDao()

        repository = NoteRepository(noteDao)

        notes = repository.allNotes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun updateTitle(value: String) {
        _title.value = value
    }

    fun updateContent(value: String) {
        _content.value = value
    }

    fun saveNote() {
        val currentTitle = _title.value.trim()
        val currentContent = _content.value.trim()

        if (currentTitle.isNotBlank() && currentContent.isNotBlank()) {
            viewModelScope.launch {
                val newNote = NewNote(
                    title = currentTitle,
                    content = currentContent
                )

                // Primeiro: guardar localmente
                repository.insert(
                    Note(
                        title = currentTitle,
                        content = currentContent
                    )
                )

                // Segundo: enviar para o Supabase
                try {
                    supabaseRepository.insert(newNote)
                    loadRemoteNotes()
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                _title.value = ""
                _content.value = ""
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.delete(note)
        }
    }

    fun loadRemoteNotes() {
        viewModelScope.launch {
            try {
                supabaseRepository.getAllNotes().collect { remoteList ->
                    _remoteNotes.value = remoteList
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
