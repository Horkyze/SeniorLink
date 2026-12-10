package family.seniorlink

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.os.PowerManager
import android.Manifest
import android.content.pm.PackageManager
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import androidx.core.content.ContextCompat
import family.seniorlink.core.*
import family.seniorlink.mailbox.MailboxSettings
import family.seniorlink.export.ExportDialog
import family.seniorlink.data.StoredEvent
import family.seniorlink.location.LocationContent
import kotlinx.coroutines.launch
import family.seniorlink.pairing.ConnectionSetup
import family.seniorlink.pairing.ConnectionDialog
import family.seniorlink.pairing.PairingStep
import family.seniorlink.monitor.MonitorService
import family.seniorlink.updates.UpdateDialog
import family.seniorlink.updates.UpdateViewModel
import family.seniorlink.updates.UpdateSettings
import family.seniorlink.ui.CalmTheme
import family.seniorlink.ui.CalmAppBar
import family.seniorlink.ui.CalmNavigation
import family.seniorlink.dashboard.MessagesTile
import family.seniorlink.dashboard.DailyDashboard
import family.seniorlink.dashboard.ActivityDetails
import family.seniorlink.wearable.WearableContent
import family.seniorlink.wearable.WearableSettings
import family.seniorlink.wearable.WearableSummaryContent
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    private val model by viewModels<MainViewModel>()
    private val updates by viewModels<UpdateViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // SMS and location should not leak through screenshots or the recent-apps thumbnail.
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        setContent {
            CalmTheme { SeniorScreen(model, updates) }
        }
    }
    override fun onStart() { super.onStart(); model.foreground(true) }
    override fun onStop() { model.foreground(false); super.onStop() }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun SeniorScreen(model: MainViewModel, updates: UpdateViewModel) {
    val state by model.screen.collectAsStateWithLifecycle()
    val availableUpdate by updates.availableUpdate.collectAsStateWithLifecycle()
    val checkingUpdate by updates.checking.collectAsStateWithLifecycle()
    val updateResult by updates.manualResult.collectAsStateWithLifecycle()
    val pairingState by model.pairing.state.collectAsStateWithLifecycle()
    val activity by model.activityBrowser.state.collectAsStateWithLifecycle()
    val running by MonitorService.running.collectAsStateWithLifecycle()
    val locationDeferred by MonitorService.locationDeferred.collectAsStateWithLifecycle()
    val enabledRole by model.app.backgroundSession.role.collectAsStateWithLifecycle()
    val savingSettings by model.savingSettings.collectAsStateWithLifecycle()
    val sharingDraft by model.settingsDraft.collectAsStateWithLifecycle()
    val monitorStatus by model.app.monitorStatus.collectAsStateWithLifecycle()
    val telegramStatus by model.app.telegramStatus.collectAsStateWithLifecycle()
    val peerStatus by model.app.peerStatus.collectAsStateWithLifecycle()
    val wearableState by model.app.wearableState.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var exportSource by rememberSaveable { mutableStateOf<String?>(null) }
    var exportPhone by rememberSaveable { mutableStateOf("") }
    val exporting by model.exporting.collectAsStateWithLifecycle()
    var updatesSource by rememberSaveable { mutableStateOf<String?>(null) }
    var locationSource by rememberSaveable { mutableStateOf<String?>(null) }
    var locationSequence by rememberSaveable { mutableStateOf<Long?>(null) }
    val scroll = remember(tab) { ScrollState(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val permissionRequest by model.permissionRequest.collectAsStateWithLifecycle()
    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        model.permissionsUpdated()
    }
    LaunchedEffect(permissionRequest) {
        if (permissionRequest.isNotEmpty()) {
            permissions.launch(permissionRequest.toTypedArray())
            model.permissionsLaunched()
        }
    }
    val family = state.peers.firstOrNull { it.id == updatesSource } ?: state.peers.firstOrNull()
    val summarySource = if (state.settings.role == Role.SHARER) state.publicId else family?.id
    val selectSource: (String) -> Unit = { updatesSource = it; model.activityBrowser.source(it) }
    val extraLocation = state.inspectedLocation
    val mapState = if (extraLocation == null || state.locations.any { it.source == extraLocation.source && it.event.sequence == extraLocation.event.sequence }) state
        else state.copy(locations = state.locations + extraLocation)
    Scaffold(
        topBar = { CalmAppBar(if (state.settings.role == Role.CAREGIVER) family?.name?.take(1)?.uppercase() else null) },
        bottomBar = {
            if (state.ready && state.settings.role != Role.UNSET) CalmNavigation(tab) { tab = it }
        },
    ) { insets ->
        Column(Modifier.fillMaxSize().padding(insets).padding(horizontal = 20.dp)) {
            if (!state.ready) {
                Text(state.fatalError ?: "Opening secure local storage…")
            }
            if (state.ready && state.settings.role == Role.UNSET) {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Panel("Welcome") {
                        Text("Install this same app on each phone. Choose this phone's role. Background updates start after an approved phone connection.")
                        Text("Sharing setup selects phone battery, unlock activity and location. Review these in Settings before connecting a caregiver. Android will ask for location permission; SMS and wearable sharing stay off until you choose them.")
                        Button(onClick = { model.chooseRole(Role.SHARER) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Share my information")
                        }
                        OutlinedButton(onClick = { model.chooseRole(Role.CAREGIVER) }, modifier = Modifier.fillMaxWidth()) {
                            Text("I'm a caregiver")
                        }
                    }
                    Panel("Visible and voluntary") {
                        Text("The sharing phone approves every caregiver. Location, unlock activity and incoming SMS each have their own switch.")
                        Text("Background updates are on by default after connecting. You can pause them in Settings. Both phones must be reachable. This is not an emergency response service.")
                        Text("Use Android app settings → Storage → Clear data to reset the role and identity. Resetting requires pairing again.")
                    }
                }
            }
            if (state.ready && state.settings.role != Role.UNSET) {
                Column(
                    Modifier.weight(1f).verticalScroll(scroll).padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (tab) {
                        0 -> {
                            DailyDashboard(state, wearableState, activity, summarySource,
                                onSource = selectSource, onDay = model.activityBrowser::date, onToday = model.activityBrowser::today,
                                onOpen = model.activityBrowser::open, running = running,
                                onLatest = model.activityBrowser::openLatest,
                                enabled = enabledRole == state.settings.role,
                                status = if (state.settings.role == Role.SHARER) monitorStatus else peerStatus[summarySource].orEmpty(),
                                locationDeferred = locationDeferred, onCheckIn = model::checkIn,
                                messagesTile = { key(family?.id) { MessagesTile(model.app.store, family) } })
                            if (summarySource != null) OutlinedButton(onClick = {
                                exportPhone = if (state.settings.role == Role.SHARER) "This phone" else family?.name.orEmpty()
                                exportSource = summarySource
                            }, enabled = !exporting, modifier = Modifier.fillMaxWidth()) {
                                Text(if (exporting) "Saving export…" else "Export data")
                            }
                        }
                        1 -> LocationContent(mapState, running, locationSource, locationSequence,
                            onSettings = { tab = 3 },
                            onSelectLocation = { scope.launch { scroll.animateScrollTo(0) } })
                        2 -> Phones(state, model)
                        3 -> {
                            Panel("Background updates") {
                                Toggle(if (state.settings.role == Role.SHARER) "Sharing" else "Receive in background",
                                    enabledRole == state.settings.role, { enabled -> if (enabled) model.start() else model.pause() },
                                    description = if (state.settings.role == Role.SHARER)
                                    "On by default after connecting a caregiver. Shares only your selected features, including while this app is closed. Turn off to pause sharing."
                                    else "On by default after connecting a sharing phone. Receives updates while this app is closed. Turn off to receive only while the app is open.")
                                Note("A notification stays visible while active. A pause stays in effect until you turn this switch on again.")
                            }
                            UpdateSettings(checkingUpdate, updateResult, updates::checkForUpdates)
                            if (state.settings.role == Role.SHARER) {
                                SharingSettings(state, savingSettings, telegramStatus, model, sharingDraft ?: state.settings) { model.settingsDraft.value = it }
                            } else Panel("Caregiver mode") {
                                Text("This phone only receives family updates. It does not collect its own battery, wearable, location, unlock activity or SMS.")
                                Text("Background updates start after connecting a sharing phone. A connection invitation can stay active for up to 5 minutes.")
                            }
                            MailboxSettings(state, model)
                            BackgroundSettings(state, model)
                            Panel("Privacy and reliability") {
                                Note("History stays on these phones for up to 7 days, capped at 10,000 events per source. The daily summary groups retained records by type. Open full history to filter and load earlier updates.")
                                Note("The Location map shows up to 1,000 retained fixes per phone. Map tiles come from OpenStreetMap; the tile service sees your IP address and the map areas you view.")
                                Note("Wearable readings require the same updated SeniorLink version on both phones. Bluetooth collection works only within range; missed readings cannot be recovered later.")
                                Note("iroh encrypts connections end to end. Public discovery and relays may see connection metadata, not message contents.")
                                Note("Enabled sharing and background receiving resume after interruptions or reboot when Android allows. Sleep and network restrictions can delay updates. After Android Force stop, reopen SeniorLink. Pause in SeniorLink keeps background work off until you enable it again.")
                                OutlinedButton(onClick = {
                                    context.startActivity(Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
                                }) { Text("Android app settings") }
                            }
                        }
                        4 -> WearableContent(state, wearableState, onSettings = { tab = 3 },
                            selectedSource = updatesSource, onSelectSource = selectSource)
                    }
                }
            }
        }
    }
    exportSource?.let { ExportDialog(model, it, exportPhone) { exportSource = null } }
    ActivityDetails(state, activity, summarySource, model.activityBrowser) { stored ->
        model.inspectLocation(stored)
        locationSource = stored.source
        locationSequence = stored.event.sequence
        model.activityBrowser.close()
        tab = 1
    }
    ConnectionDialog(model)
    if (state.ready && exportSource == null && state.message == null && pairingState.step == PairingStep.IDLE && !activity.request.showing) {
        availableUpdate?.let { UpdateDialog(it, updates::dismiss) }
    }
    state.message?.let { text ->
        AlertDialog(onDismissRequest = { model.message(null) }, title = { Text("SeniorLink") },
            text = { Text(text) }, confirmButton = { TextButton(onClick = { model.message(null) }) { Text("OK") } })
    }
}

@Composable
private fun BackgroundSettings(state: ScreenState, model: MainViewModel) {
    val context = LocalContext.current
    val power = remember(context) { context.getSystemService(PowerManager::class.java) }
    var exempt by remember { mutableStateOf(power.isIgnoringBatteryOptimizations(context.packageName)) }
    var backgroundLocation by remember { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        exempt = power.isIgnoringBatteryOptimizations(context.packageName)
        backgroundLocation = Build.VERSION.SDK_INT < 29 || ContextCompat.checkSelfPermission(context,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
    }
    fun openSettings(intent: Intent) {
        try { context.startActivity(intent) }
        catch (_: Exception) { model.message("Open Android Settings, then Apps → SeniorLink, to review battery and location permissions.") }
    }
    Panel("Background reliability and battery") {
        Text("Android can delay updates during sleep. SeniorLink keeps saved history and reconnects when it can.")
        Text(if (exempt) "Battery optimization exemption is enabled." else "Android battery optimization is enabled and may delay connections.")
        Text("Allowing background operation can improve availability and use more battery. Check Android's Battery → App battery usage after an overnight run.")
        if (!exempt) OutlinedButton(onClick = {
            openSettings(Intent(AndroidSettings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${context.packageName}")))
        }) { Text("Allow background operation") }
        OutlinedButton(onClick = { openSettings(Intent(AndroidSettings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }) {
            Text("Battery optimization settings")
        }
        if (state.settings.role == Role.SHARER && state.settings.location && Build.VERSION.SDK_INT >= 29) {
            Text(if (backgroundLocation) "Location may resume after reboot with your existing location-sharing choice."
                else "To resume location after reboot without opening SeniorLink, optionally choose Permissions → Location → Allow all the time in Android app settings. Other enabled features can resume without this permission.")
            if (!backgroundLocation) OutlinedButton(onClick = {
                openSettings(Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
            }) { Text("Location permissions") }
        }
    }
}

@Composable
private fun Phones(state: ScreenState, model: MainViewModel) {
    var removing by remember { mutableStateOf<Peer?>(null) }
    Panel(if (state.settings.role == Role.SHARER) "Connect a caregiver" else "Connect to your family") {
        ConnectionSetup(state, model)
    }
    Panel("Paired phones") {
        if (state.peers.isEmpty()) Text("No paired phones")
        state.peers.forEach { peer ->
            Text(peer.name, style = MaterialTheme.typography.titleMedium)
            Note("Last receipt: ${formatTime(peer.lastContact)}")
            TextButton(onClick = { removing = peer }) { Text("Remove ${peer.name}") }
        }
        Note("Removing a caregiver stops future access. It cannot erase information already received on that phone.")
    }
    removing?.let { peer ->
        AlertDialog(onDismissRequest = { removing = null }, title = { Text("Remove ${peer.name}?") },
            text = { Text("You will need to approve this phone again to resume sharing. In caregiver mode, its cached history is also deleted here.") },
            confirmButton = { TextButton(onClick = { model.removePeer(peer.id); removing = null }) { Text("Remove") } },
            dismissButton = { TextButton(onClick = { removing = null }) { Text("Cancel") } })
    }
}

@Composable
private fun SharingSettings(state: ScreenState, saving: Boolean, telegramStatus: String, model: MainViewModel,
    draft: Settings, change: (Settings) -> Unit) {
    var token by remember { mutableStateOf("") }
    Panel("Choose what to share") {
        Text("Save changes to apply them while sharing. Android may ask for permission before enabling a feature.")
        Toggle("Share phone battery", draft.phoneBattery, { change(draft.copy(phoneBattery = it)) }, !saving,
            "Share this phone’s battery percentage and charging state about every 5 minutes while sharing is active.")
        Toggle("Observe phone unlocks", draft.unlock, { change(draft.copy(unlock = it)) }, !saving,
            "Best-effort Android unlock broadcasts, not a complete audit log.")
        Toggle("Share location", draft.location, { change(draft.copy(location = it)) }, !saving,
            "Approximately every 15 minutes when Android provides a fix. Network location is preferred to reduce battery use; GPS is a fallback.")
        Toggle("Share incoming SMS", draft.sms, { change(draft.copy(sms = it)) }, !saving)
        if (draft.sms) {
            SmsSenderSettings(draft, !saving, change, model::message)
            Toggle("Also share SMS message bodies", draft.smsBodies, { change(draft.copy(smsBodies = it)) }, !saving,
                "Shared text may contain private information. Likely codes and some numbers are hidden. Some sensitive messages are withheld in full.")
        }
    }
    WearableSettings(draft, !saving, model.wearableScanner, change)
    Panel("Optional Telegram output") {
        Toggle("Forward enabled updates to Telegram", draft.telegram, { change(draft.copy(telegram = it)) }, !saving,
            "Telegram bot/channel messages are NOT end-to-end encrypted. Only this sharing phone posts. Network retries can occasionally duplicate a post.")
        OutlinedTextField(token, { token = it.take(160) },
            label = { Text(if (state.tokenSaved) "New bot token (leave blank to keep saved)" else "Bot token") },
            visualTransformation = PasswordVisualTransformation(), enabled = !saving,
            modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(draft.telegramChat, { change(draft.copy(telegramChat = it.take(100))) },
            label = { Text("Chat/channel ID or @channel") }, enabled = !saving, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Note("The bot needs permission to post to the channel. Token is encrypted locally and never included in pairing codes.")
        Note("$telegramStatus • ${state.pendingTelegram} queued")
        OutlinedButton(onClick = model::testTelegram, enabled = state.tokenSaved && draft == state.settings && token.isBlank()) {
            Text("Send test to saved destination")
        }
    }
    Button(onClick = { model.save(draft, token); token = "" }, enabled = !saving, modifier = Modifier.fillMaxWidth()) {
        Text("Save settings")
    }
    Note("If Sharing is paused, saving keeps it paused. Turn Sharing on when you want to resume.")
}

@Composable
internal fun EventCard(stored: StoredEvent, peers: List<Peer>, onLocation: () -> Unit) {
    val event = stored.event
    Panel(when (event.kind) {
        Kind.PHONE_BATTERY -> "Phone battery"
        Kind.UNLOCK -> "Phone unlocked"
        Kind.LOCATION -> "Location update"
        Kind.SMS -> "Incoming SMS"
        Kind.CHECK_IN -> "I'm okay"
        Kind.WEARABLE -> "Wearable update"
    }) {
        Text("${peers.firstOrNull { it.id == stored.source }?.name ?: "This phone"} • ${formatTime(event.occurredAt)}")
        when (event.kind) {
            Kind.PHONE_BATTERY -> event.phoneBattery?.let {
                Text("${it.percent}% remaining" + when (it.charging) {
                    true -> " • Charging"; false -> " • Not charging"; null -> ""
                })
            }
            Kind.LOCATION -> {
                Text("${event.latitude}, ${event.longitude} • accuracy ±${event.accuracy?.toInt()} m")
                TextButton(onClick = onLocation) { Text("Show on location map") }
            }
            Kind.SMS -> {
                Text("From ${event.sender}")
                Text(event.body ?: "Message body not shared")
            }
            Kind.CHECK_IN -> Text("Manual check-in from the sharing phone.")
            Kind.UNLOCK -> Text("Android reported that the phone became available after unlocking.")
            Kind.WEARABLE -> {
                Text("Times are Bluetooth receipt times on the sharing phone.")
                event.wearable?.let { WearableSummaryContent(it) }
            }
        }
    }
}

@Composable
internal fun Panel(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), border = family.seniorlink.ui.Calm.Border) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}

@Composable
internal fun Toggle(label: String, checked: Boolean, change: (Boolean) -> Unit, enabled: Boolean = true, description: String? = null) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(
            value = checked, enabled = enabled, role = androidx.compose.ui.semantics.Role.Switch,
            onValueChange = change,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            description?.let { Note(it) }
        }
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

/** Supporting detail under a setting or statement. */
@Composable
internal fun Note(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

internal fun formatTime(time: Long): String = if (time == 0L) "Never" else
    DateTimeFormatter.ofPattern("d MMM, HH:mm").withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(time))
