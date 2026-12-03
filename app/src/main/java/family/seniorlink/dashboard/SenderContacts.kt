package family.seniorlink.dashboard

import android.Manifest
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.database.SQLException
import android.net.Uri
import android.provider.ContactsContract.PhoneLookup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.core.content.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async

/** Only visible sender numbers are looked up. Names live in this inbox session. */
internal class SenderContacts(private val resolver: ContentResolver, private val scope: CoroutineScope) {
    private val names = mutableMapOf<String, Deferred<String?>>()

    suspend fun name(number: String): String? {
        if (!number.any(Char::isDigit) || number.any { it !in "+0123456789()-. " }) return null
        return names.getOrPut(number) {
            scope.async(Dispatchers.IO) {
                val uri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
                try {
                    resolver.query(uri, arrayOf(PhoneLookup.DISPLAY_NAME), null, null, null)?.use {
                        if (it.moveToFirst()) it.getString(0)?.takeIf(String::isNotBlank) else null
                    }
                } catch (_: SecurityException) { null }
                catch (_: SQLException) { null }
            }
        }.await()
    }
}

internal class ContactNamePreference(val lookup: SenderContacts?, val denied: Boolean, val change: (Boolean) -> Unit)

@Composable
internal fun rememberContactNamePreference(): ContactNamePreference {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("caregiver-display", Context.MODE_PRIVATE) }
    var requested by remember { mutableStateOf(prefs.getBoolean("contactNames", true)) }
    fun setRequested(value: Boolean) {
        requested = value
        prefs.edit { putBoolean("contactNames", value) }
    }
    fun permitted() = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
    var granted by remember { mutableStateOf(permitted()) }
    var resume by remember { mutableIntStateOf(0) }
    var denied by remember { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = permitted(); resume++ }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        granted = allowed
        denied = !allowed
        setRequested(allowed)
    }
    LaunchedEffect(prefs) {
        if (!prefs.contains("contactNames")) {
            // Remember the first visit before launching so reopening the inbox never repeats the prompt.
            setRequested(true)
            if (!permitted()) permission.launch(Manifest.permission.READ_CONTACTS)
        }
    }
    val lookup = if (requested && granted) key(resume) {
        val scope = rememberCoroutineScope()
        remember(context, scope) { SenderContacts(context.contentResolver, scope) }
    } else null
    return ContactNamePreference(lookup, denied && !granted) { enable ->
        denied = false
        if (enable && !permitted()) permission.launch(Manifest.permission.READ_CONTACTS)
        else { granted = permitted(); setRequested(enable) }
    }
}

@Composable
internal fun senderLabel(sender: String, contacts: SenderContacts?): String {
    val name by key(sender, contacts) { produceState<String?>(null) { value = contacts?.name(sender) } }
    return name?.takeIf { it != sender }?.let { "$it · $sender" } ?: sender
}
