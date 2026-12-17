
package ao.co.isptec.aplm.composenotesstorage.data.model

import kotlinx.serialization.Serializable

@Serializable
data class NewNote(
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
