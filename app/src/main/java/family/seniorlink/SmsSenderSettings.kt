package family.seniorlink

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract.CommonDataKinds.Phone
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import family.seniorlink.core.Settings
import family.seniorlink.core.SmsPolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun SmsSenderSettings(draft: Settings, enabled: Boolean, change: (Settings) -> Unit, message: (String) -> Unit) {
    Column(Modifier.selectableGroup()) {
        for ((all, label) in listOf(false to "Selected senders", true to "All senders")) {
            val selected = draft.smsAllSenders == all
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .selectable(selected, enabled, Role.RadioButton) { change(draft.copy(smsAllSenders = all)) },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RadioButton(selected, onClick = null, enabled = enabled)
                Text(label)
            }
        }
    }
    if (draft.smsAllSenders) return
    val resolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    val currentDraft by rememberUpdatedState(draft)
    val canEdit by rememberUpdatedState(enabled)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        scope.launch {
            val number = withContext(Dispatchers.IO) { pickedNumber(resolver, result.data?.data) }
            if (!canEdit) return@launch
            if (number == null) {
                message("Couldn’t read that phone number. You can enter it below.")
                return@launch
            }
            val settings = currentDraft
            if (SmsPolicy.permits(number, settings)) return@launch
            val existing = settings.smsSenders.trimEnd()
            val senders = if (existing.isEmpty()) number else "$existing\n$number"
            if (senders.length <= SmsPolicy.MAX_SENDERS_LENGTH) change(settings.copy(smsSenders = senders))
            else message("The sender list is full. Remove a sender before adding another.")
        }
    }
    OutlinedButton(enabled = enabled, onClick = {
        try {
            val intent = Intent(Intent.ACTION_PICK).setType(Phone.CONTENT_TYPE)
                // Intent.EXTRA_USE_SYSTEM_CONTACTS_PICKER is available starting with SDK 37.
                .putExtra("android.intent.extra.USE_SYSTEM_CONTACTS_PICKER", true)
            picker.launch(intent)
        } catch (_: ActivityNotFoundException) {
            message("No contact picker is available. You can enter a number below.")
        }
    }) { Text("Add from contacts") }
    OutlinedTextField(draft.smsSenders, {
        if (it.length <= SmsPolicy.MAX_SENDERS_LENGTH) change(draft.copy(smsSenders = it))
        else message("The sender list is full.")
    }, label = { Text("Phone numbers or sender names, one per line") },
        enabled = enabled, modifier = Modifier.fillMaxWidth())
    Note("Use the number as it appears on incoming SMS, including the country code when shown.")
}

private fun pickedNumber(resolver: ContentResolver, uri: Uri?): String? {
    if (uri?.scheme != ContentResolver.SCHEME_CONTENT) return null
    return try {
        resolver.query(uri, arrayOf(Phone.NUMBER, Phone.NORMALIZED_NUMBER), null, null, null)?.use { rows ->
            if (!rows.moveToFirst()) return@use null
            val number = rows.getString(1)?.takeIf { it.isNotBlank() } ?: rows.getString(0)
            number?.trim()?.takeIf { it.length in 1..100 && it.lineSequence().count() == 1 && it.any(Char::isDigit) }
        }
    } catch (_: RuntimeException) {
        null
    }
}
