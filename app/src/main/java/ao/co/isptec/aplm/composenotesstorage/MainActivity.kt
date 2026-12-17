
package ao.co.isptec.aplm.composenotesstorage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ao.co.isptec.aplm.composenotesstorage.ui.screens.NoteScreen
import ao.co.isptec.aplm.composenotesstorage.ui.theme.ComposeNotesStorageTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            ComposeNotesStorageTheme {
                NoteScreen()
            }
        }
    }
}
