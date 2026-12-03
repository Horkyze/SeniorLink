package family.seniorlink.dashboard

import android.database.SQLException
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import family.seniorlink.R
import family.seniorlink.Toggle
import family.seniorlink.core.Event
import family.seniorlink.core.Peer
import family.seniorlink.data.Store
import family.seniorlink.formatTime
import family.seniorlink.ui.Calm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

@Composable
internal fun MessagesTile(store: Store, peer: Peer?) {
    var open by rememberSaveable { mutableStateOf(false) }
    // The dashboard needs a single indexed row. Read conversations only while the inbox is open.
    val latestOnly = !open
    val query = remember(store, peer?.id, latestOnly) {
        store.changes.map {
            try {
                val messages = peer?.let { store.receivedSms(it.id, latestOnly) }.orEmpty()
                Result.success(messages)
            } catch (error: SQLException) {
                Result.failure(error)
            }
        }.flowOn(Dispatchers.IO)
    }
    // Changing query scope must discard the previous result, including another phone's preview.
    val result by key(query) { query.collectAsStateWithLifecycle(initialValue = null) }
    val messages = result?.getOrNull().orEmpty()
    val latest = messages.firstOrNull()
    val status = when {
        peer == null -> "Connect a family phone to see shared messages."
        result == null -> "Loading shared messages…"
        result?.isFailure == true -> "Couldn’t load shared messages."
        latest == null -> "No shared messages yet."
        else -> "From ${latest.sender} · ${formatTime(latest.occurredAt)}"
    }
    Card(onClick = { open = true }, modifier = Modifier.fillMaxWidth().testTag("messages-tile"), border = Calm.Border) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(painterResource(R.drawable.ic_message_outline), null, Modifier.size(24.dp), tint = Calm.Green)
            Column(Modifier.weight(1f)) {
                Text("Messages", fontWeight = FontWeight.SemiBold)
                Text(status, style = MaterialTheme.typography.bodySmall, color = Calm.Muted)
            }
            Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(20.dp), tint = Calm.Muted)
        }
    }
    if (open) MessagesInbox(peer, messages, status) { open = false }
}

@Composable
private fun MessagesInbox(peer: Peer?, messages: List<Event>, status: String, close: () -> Unit) {
    // Restore the conversation across rotation without copying message text or senders into saved state.
    var anchor by rememberSaveable { mutableStateOf<Long?>(null) }
    val sender = remember(messages, anchor) {
        anchor?.let { seq -> messages.firstOrNull { it.sequence == seq }?.sender }
    }
    val thread = remember(messages, sender) {
        if (sender == null) emptyList() else messages.filter { it.sender == sender }
    }
    val back = { if (sender == null) close() else anchor = null }
    Dialog(onDismissRequest = back, properties = DialogProperties(
        usePlatformDefaultWidth = false, decorFitsSystemWindows = false, securePolicy = SecureFlagPolicy.SecureOn,
    )) {
        Surface(Modifier.fillMaxSize(), color = Calm.Background) {
            Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 16.dp)) {
                val names = rememberContactNamePreference()
                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(sender?.let { senderLabel(it, names.lookup) } ?: "Messages", style = MaterialTheme.typography.headlineSmall)
                        peer?.let { Text(it.name, style = MaterialTheme.typography.bodySmall, color = Calm.Muted) }
                    }
                    TextButton(onClick = back) { Text(if (sender == null) "Close" else "Back") }
                }
                if (sender == null) {
                    Toggle("Show names from this phone’s contacts", names.lookup != null, names.change)
                    if (names.denied) Text("To show names, allow Contacts in Android’s app settings for SeniorLink.")
                }
                if (messages.isEmpty()) Text(status)
                else if (sender == null) {
                    LazyColumn {
                        items(messages, key = { it.sequence }) { message ->
                            Column(Modifier.fillMaxWidth().clickable(onClickLabel = "Open sender conversation") {
                                anchor = message.sequence
                            }.padding(vertical = 12.dp)) {
                                Text(senderLabel(requireNotNull(message.sender), names.lookup), fontWeight = FontWeight.SemiBold)
                                Text(message.body ?: "Message body not shared")
                                Text(formatTime(message.occurredAt), style = MaterialTheme.typography.bodySmall, color = Calm.Muted)
                            }
                            HorizontalDivider(color = Calm.Line)
                        }
                    }
                } else {
                    LazyColumn(reverseLayout = true, verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)) {
                        items(thread, key = { it.sequence }) { message ->
                            Card(border = Calm.Border) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(message.body ?: "Message body not shared")
                                    Text(formatTime(message.occurredAt), style = MaterialTheme.typography.bodySmall, color = Calm.Muted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
