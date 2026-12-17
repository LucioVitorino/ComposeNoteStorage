
package ao.co.isptec.aplm.composenotesstorage.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import ao.co.isptec.aplm.composenotesstorage.data.model.Note
import ao.co.isptec.aplm.composenotesstorage.data.repository.SupabaseNoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.composenotesstorage.ui.components.NoteItem
import ao.co.isptec.aplm.composenotesstorage.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteScreen(
    noteViewModel: NoteViewModel = viewModel()
) {
    val notes by noteViewModel.notes.collectAsState()
    val title by noteViewModel.title.collectAsState()
    val content by noteViewModel.content.collectAsState()
    val remoteNotes by noteViewModel.remoteNotes.collectAsState()

    LaunchedEffect(Unit) {
        noteViewModel.loadRemoteNotes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Minhas Notas")
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            // Campos para criar uma nota
            OutlinedTextField(
                value = title,
                onValueChange = noteViewModel::updateTitle,
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = content,
                onValueChange = noteViewModel::updateContent,
                label = { Text("Conteúdo") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    noteViewModel.saveNote()
                },
                enabled = title.isNotBlank() && content.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar nota")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Notas locais
            Text(
                text = "Notas locais (Room)",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Total: ${notes.size}",
                style = MaterialTheme.typography.bodyMedium
            )

            if (notes.isEmpty()) {
                Text("Ainda não existem notas locais.")
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(
                        items = notes,
                        key = { it.id }
                    ) { note ->
                        NoteItem(
                            note = note,
                            onDelete = {
                                noteViewModel.deleteNote(note)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Notas remotas
            Text(
                text = "Notas na nuvem (Supabase)",
                style = MaterialTheme.typography.titleLarge
            )

            if (remoteNotes.isEmpty()) {
                Text("Nenhuma nota encontrada no Supabase.")
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(
                        items = remoteNotes,
                        key = { "remote_${it.id}" }
                    ) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
