# SeniorLink

SeniorLink is an Android app for voluntary family check-ins. Your family member
chooses which updates to share from their phone and approves each caregiver.
Caregivers open the same app on their own phones to see check-ins, recent phone
activity, locations, incoming SMS and readings from compatible wearables. Updates
travel over an encrypted phone-to-phone connection; you don't need to run a server.

**[Download the Android app](https://github.com/Horkyze/SeniorLink/releases/tag/v0.1.19)**
· [Release notes](docs/releases/v0.1.19.md)
· [Wearable setup](docs/wearables.md)
· [Build from source](#building-and-contributing)

For example, your grandfather can share an “I'm okay” check-in and readings from a
nearby Bluetooth band. His phone saves the updates, and your phone catches up when
both apps are reachable and sharing/background receiving is enabled. Opening
SeniorLink also receives updates. Other approved family members can catch up
independently on their own phones.

This is an early **family pilot**, not a medical device or emergency-response
service. It does not send emergency alerts or guarantee continuous monitoring.

## What's new in 0.1.19

In **Updates → Export data**, the heart-rate PDF now supports an inclusive
date range and monthly charts of daily and hourly averages. It defaults to all
saved dates. CSV includes all saved days and starts with all categories selected.
[How to export saved data](#export-saved-data).

### Previous CSV and PDF exports (0.1.18)

Open **Updates → Export data** to save selected history as a CSV or create a
heart-rate PDF for a cardiologist. The PDF summarizes each wearable and charts
only days with saved heart-rate readings. Update the phone you want to export
from. [How to export saved data](#export-saved-data).

### Previous caregiver inbox improvements (0.1.17)

The caregiver inbox shows each shared SMS, newest first. Contact names are on by
default. Open **Updates → Messages** and allow Contacts to see a matching name
beside its number. On the sharing phone, the updated SMS filter keeps more of
the text around likely verification codes.

### Previous caregiver Messages inbox (0.1.16)

Caregivers can open **Updates → Messages**, directly below **Phone battery**,
to read shared SMS by sender. The tile appears even before the first message
arrives. Update the caregiver phone to use it. The sharing phone can stay on 0.1.15.

### Previous SMS sender choices (0.1.15)

On the sharing phone, **Settings → Share incoming SMS** now lets you choose
**All senders** or **Selected senders**. Pick contact numbers or enter them
manually. Existing sender lists carry over. [Choose which SMS to share](#choose-which-sms-to-share).

### Previous background and interface improvements (0.1.14)

- **Less background battery use.** SeniorLink now waits for an actual change
  instead of checking every 15 seconds. Mailbox uploads, mailbox cleanup and
  Telegram forwarding run when there is something to send. Pause and revocation
  still reach the mailbox at once while online.
- **Caregiver phones check about every five minutes while the app is closed**,
  instead of every minute. Opening the app checks at once.
- **Wearable connections ask Android for a low-power Bluetooth link**, and an
  out-of-range band is retried at most every five minutes instead of every minute.
- **A more consistent look**: one card style, one type scale, switch rows with
  their explanation attached, and clearer day navigation.
- These savings are covered by automated tests but have not been measured on
  phones. Direct sync and the mailbox remain compatible with 0.1.13.

### Previous queued delivery (0.1.13)

- **Optional encrypted queued delivery** lets approved phones connect at different
  times. Configure a mailbox and enable each other in Settings; keep both phones
  online with sharing on for the initial setup.
- Updates stay encrypted for each caregiver. Settings distinguishes pending upload,
  mailbox storage and caregiver-confirmed receipt. Direct sync continues to work.
- Pause and revocation persist pending deletion while offline. Retrieval can
  continue until the source's existing 24-hour authorization lease expires;
  queued messages expire seven days after their original storage time.
- The private Cloudflare mailbox is deployed, but an operator must admit each
  phone's public ID. See [setup instructions](mailbox/README.md). Both phones need
  0.1.13 for queued delivery; direct sync remains compatible with 0.1.7 and newer.

### Previous chart improvements (0.1.12)

- The heart-rate graph includes the latest received reading before its summary is
  saved and refreshes its time window when data arrives. The number and graph no
  longer disagree during that interval. Older readings keep their original times.
- **Phone battery now has a timeline** using the same chart as heart rate. The
  dashboard shows the last hour; tap it for the selected reading's day. The Wearable
  screen also offers one-hour and 24-hour battery views.
- Battery charts show **percentage, exact recording time and charging status**
  when you select a point. The card shows the latest recorded charging status;
  unavailable status stays unknown. Gaps in collection stay visible.

### Interactive charts

Expanded **heart-rate and phone-battery charts** support touch controls. Tap a
dashboard reading card for its recorded day, or the wearable group for the selected
day. Open **Wearable** for the one-hour or 24-hour views.

- **Pinch to zoom** down to a one-minute window.
- **Move two fingers** to browse earlier or later times.
- **Tap or drag one finger** to move a dotted marker between readings. The
  label shows BPM or battery percentage and the full recorded date and time,
  including seconds. Battery points also show their recorded charging status.
- Tap **Reset chart** to return to the full time range.

The marker snaps to actual readings; it does not fill in missing data.
Vertical swipes still scroll the page. Chart accessibility actions support zoom,
time movement and stepping through readings.

The **Updates** dashboard continues to show compact latest readings and batteries,
followed by daily groups. Tap a group for a preview, or **Open full history** for
date/type filters and **Load earlier**. Sharing and background receiving start
automatically after an approved phone connection; saved pauses remain in effect.

### Dashboard and batteries

The **Calm** design uses soft green surfaces, a compact pink
**heart-rate graph** for the last hour, and separate **phone battery** and
**smartwatch battery** cards. Phone battery includes a matching timeline. The
wearable group opens a chart for the selected day. The bottom navigation opens Updates, Location, Wearable, Phones and Settings.
Larger text stacks each chart below its reading and wraps navigation into two rows.

The heart graph uses the last recorded pulse from each two-minute summary, plus
the sharing phone's latest received pulse while waiting for its summary. It is not
an ECG.
Missing readings stay missing; percentages and pulse readings keep their own times.

To share phone battery, enable **Settings → Share phone battery** and save while
Sharing is on. It is selected by default for new sharing setups; existing saved
choices stay unchanged after an update. Collection records the percentage and
available charging state immediately after starting and about every five minutes. Smartwatch battery appears when
the selected wearable exposes standard Bluetooth battery data; otherwise it shows
**Unknown**. One wearable is selected per sharing phone; caregivers can switch
between family phones. Physical Galaxy Fit3 battery support is still unverified.

Version 0.1.19 uses sync protocol 3 and can sync directly with 0.1.7–0.1.18. All paired
phones must use **0.1.7 or newer**; 0.1.6 and older cannot sync with these versions. The
published APK uses the same signing key as earlier releases; update in place to
preserve identity, pairing and history.

## Get started

You need **Android 8.0 or newer** on the sharing phone and every caregiver phone.
Both roles use the same APK (the Android installation file).

1. **Install SeniorLink on each phone.** Open the release page above, download
   **SeniorLink-0.1.19-debug.apk** from **Assets**, and open it.
   Android may ask you to allow installation from the browser or file app.
2. **Choose each phone's role.** Your family member chooses **Share my information**;
   everyone receiving updates chooses **I'm a caregiver**. New sharing setups select
   phone battery, unlock activity and location. Review them in **Settings** before
   connecting a caregiver; SMS, wearables and Telegram require separate setup.
3. **Connect a caregiver.** Keep both apps open and online. On the sharing phone,
   open **Phones → Connect a caregiver**. On the caregiver phone, open
   **Phones → Scan QR** and scan the code.
4. **Confirm together.** Compare the four-character code on both phones. If it
   matches, tap **Codes match — connect** on the sharing phone. Repeat for each
   caregiver. Approval gives access to retained history for enabled features while
   sharing is on. Background updates start automatically after approval; grant
   the requested Android permissions to continue.
5. **Change what to share.** On the sharing phone, open **Settings**, select
   features and tap **Save settings**. Sharing can stay on. Android asks for new
   permissions before applying changes; denial keeps the previous settings.
   If Sharing is paused, saving does not turn it back on.
6. **Try a check-in.** Tap **I'm okay — check in** on the sharing phone. Open the
   caregiver app to see it arrive.

A notification stays visible while sharing, including when the app screen is
closed. Sharing remains enabled across ordinary process interruptions and
reboot; Android decides when restart is allowed. Turn off **Settings → Sharing**
or use the notification's **Pause sharing** action to stop collecting and sharing.
The pause stays in effect until you turn Sharing on again, even after another
phone connects. You can edit and save collection settings while sharing is on.
Removing a caregiver stops future access, but cannot erase updates already received.

On caregiver phones, **Settings → Receive in background** turns on by default
when a sharing phone is connected. Turn it off to pause background receiving;
opening the caregiver app still fetches updates. This does not collect any of
the caregiver's own information.

**Updating an existing installation?** Install 0.1.19. It can sync directly with
0.1.7–0.1.18, but paired phones running 0.1.6 or older must also be updated. The published
APK uses the same signing key as versions 0.1.0–0.1.18, so install it as an update
without uninstalling to keep pairing and history. Versions 0.1.3 onward check for
updates when opened; 0.1.5 onward also offers **Settings → App updates → Check for updates**.
If an older version's direct download is blocked, open the release page above
manually. Update prompts in 0.1.8 and newer open the release page.
The release includes `SHA256SUMS` if you want to verify the download.

## What can be shared?

Your family member controls the optional features. Caregiver mode only receives
updates; it does not monitor the caregiver's own phone or wearable.

| Update | What caregivers see |
| --- | --- |
| **“I'm okay” check-in** | A timestamped message sent by your family member tapping a button. |
| **Phone battery** | Battery percentage, available charging state and recording time, approximately every five minutes while enabled and sharing. |
| **Phone activity** | When Android reports that the phone was unlocked; this is a best-effort signal. |
| **Location** | The latest saved location and previous fixes on a map, with times and accuracy. Updates are approximately every 15 minutes when available. |
| **Incoming SMS** | Sender and time for new messages from selected senders or all senders. Message bodies are off by default. |
| **Wearable readings** | Supported Bluetooth measurements, receipt times and summaries. Available data depends on the device. |

Open **Updates** for the daily summary, **Location** for the map and **Wearable**
for wearable readings. Select a family phone and date, then tap a daily group to
inspect recorded updates. Tap a record to expand its details. Always check the
timestamps: saved information may be old.

### Export saved data

On either phone, open **Updates → Export data** below the daily groups. On a
caregiver phone, first select the family phone at the top of Updates.

- **Save heart-rate PDF** uses all saved dates by default.
  Use **Choose date range** to set inclusive start and end dates, or **Use all
  dates** to reset. Each wearable has its own overview with the reading count,
  minimum, maximum and average. Each represented month shows the mean for each
  recorded day and an average 24-hour profile. The profile gives each day with
  readings in a given hour equal weight. Daily detail plots keep the original
  interval means and ranges. Intervals use their last receipt time in the
  exporting phone’s time zone. Missing readings stay blank.
- **Save CSV** covers all saved days for the selected phone, including days
  outside the PDF range. Every category starts checked.
  Uncheck any you want to leave out, including locations or messages. Wearable
  rows preserve the saved interval statistics and first and last receipt times.
  CSV timestamps use UTC.

Choose **Downloads** or another destination in Android’s file picker. Saved
copies stay there independently of the app’s seven-day retention and sharing
settings. A caregiver can export only history already received on that phone.

### Choose which SMS to share

On the sharing phone, open **Settings → Share incoming SMS**. Choose **All senders**
to include every incoming SMS while sharing is active, including messages from
numbers outside your contacts. Or choose **Selected senders** and tap **Add from
contacts** to pick a phone number. Repeat to add another number, or type a full
number or sender name on its own line. You can edit or remove entries in the list.

Turn on **Also share SMS message bodies** if caregivers should see the text, then
tap **Save settings**. Likely verification codes are withheld even with bodies on.
Existing installations keep their selected senders. This choice applies on the
sharing phone and uses the existing caregiver update format.

On the caregiver phone, open **Updates** and tap **Messages** directly
below **Phone battery**. Choose a sender to read their shared SMS across all
retained days. The tile also appears before the first shared SMS arrives.
Use the family phone selector at the top of Updates to switch inboxes.

The caregiver inbox lists **each retained SMS**, newest first. Tap a message
to open its sender’s conversation. **Show names from this phone’s contacts** is
on by default. Allow Contacts when you first open Messages to see a matching
local name beside the sender’s number. Denying permission leaves numbers visible.
SeniorLink remembers an explicit off choice and keeps contact names on the caregiver phone.

With 0.1.17 on the sharing phone, many SMS that previously displayed
“Sensitive-looking message body withheld” keep their surrounding text. The
filter masks likely numeric codes, preserves common numeric dates and labeled
order or invoice references, and can still withhold a whole sensitive message.
Previously withheld text is unavailable in SeniorLink. SMS sharing covers new
incoming SMS while sharing is active. RCS conversations stay in the messaging app.

### Connect a wearable

On the sharing phone, open **Settings → Bluetooth wearable → Choose wearable**.
Select the nearby band, enable **Share wearable readings** and save. If Sharing
is paused, turn it on to collect readings. Allow Nearby devices permission when asked; Android
8–11 require Location permission and the system Location setting for scanning.

The band sends readings directly to the sharing phone over Bluetooth. The phone
forwards summaries to caregivers. Samsung Health and Health Connect are not part of this
collection path. Supported standard measurements include heart rate, skin contact,
battery, temperature, oxygen saturation and blood pressure **where the device
exposes them**. This does not replace initial band setup or firmware management.

**Galaxy Fit3 compatibility still needs testing on a physical band.** Heart rate
and skin contact are the expected first useful readings; standard battery data may
not be available. Proprietary sleep, steps, stress, ECG and stored history are not
collected. The band must stay within Bluetooth range of the sharing phone; readings
missed during a disconnection cannot be recovered later.

See [wearable setup, supported data and the real-device checklist](docs/wearables.md).

### Optional Telegram forwarding

The sharing phone can also forward enabled updates to a Telegram chat or channel.
Create a bot through Telegram's BotFather, give it permission to post to the
destination, and enter its token and chat/channel ID in SeniorLink's settings.
Save, use **Send test to saved destination**, then enable forwarding if wanted.
Only newly collected updates are queued; disabling forwarding clears the queue.

Telegram bot messages are **not end-to-end encrypted**. Keep sensitive SMS bodies
disabled; the app's verification-code filtering cannot catch every secret. Network
retries can occasionally duplicate a Telegram post.

## Optional encrypted queued delivery

Version 0.1.13 includes optional delivery through a Cloudflare Workers mailbox.
An operator must configure the service and admit the participating phones.
Configure the same public setup code on both phones under **Settings → Encrypted
queued delivery**, enable each other, and keep both apps open with sharing on to
finish initial setup. Existing caregiver approval is still required.

After setup, the sharing phone can upload encrypted updates while the caregiver
is offline. The caregiver retrieves them later, even when the source is offline,
within the source's **24-hour authorization lease**. Sharing renews that lease;
messages expire seven days after their original local storage. Settings distinguishes
pending uploads, server-stored copies and caregiver-confirmed receipts.

Pause or revocation while offline cannot immediately notify the mailbox. Deletion
remains pending until the app connects; retrieval may continue until the lease
expires. Already received copies cannot be recalled. Android background restrictions
still apply. No public service address, server push or automatic deployment is included.
See [mailbox setup and operation](mailbox/README.md).

## When will updates arrive?

- **Direct delivery needs both phones reachable at the same time.** The sharing app must be
  sharing, and the caregiver app must be open or have background updates enabled.
  Caregivers check about every 15 seconds while open and about every five minutes
  in the background when Android permits execution, to save battery. Opening the
  app checks at once. A caregiver cannot remotely activate
  sharing or wake a stopped phone. There are no server push alerts.
- **Missed deliveries can catch up.** Collected history stays on the phones for up
  to seven days, capped at 10,000 events per source. Each caregiver catches up
  independently. Events that were never collected cannot be recovered.
- **Android can interrupt background work.** Enabled sessions request system
  restart after a process interruption and resume after reboot or app replacement
  when allowed. A periodic recovery job is a best-effort fallback, not an exact
  timer. Pause stays off after restart. Android Force stop requires reopening the
  app; the recovery job also respects observed Android user stops. Some Android
  versions/manufacturers classify a task dismissal or update as a user stop, so
  reopening may still be necessary. Revoked required permissions pause the session.
- **Sleep and offline periods delay delivery.** Network work waits through Doze
  and blocked/offline connections, then reconnects on a usable network window.
  Direct delivery needs overlapping windows. With the optional mailbox, each
  phone can connect separately within the source's authorization lease. SeniorLink does not hold an
  always-on CPU wake lock or manufacture readings that were missed during sleep.
- **Location after reboot needs extra permission.** Without Android's optional
  **Allow all the time** location grant, fresh background recovery resumes other
  enabled features and defers location until SeniorLink is opened. Normal sharing
  started while the app is visible can continue location with foreground location
  permission. Settings explains the optional grant; location sharing must still
  be enabled separately.
- **Offline views show saved data.** Read the recorded times and connection status.
  Map tiles need internet for uncached areas; saved coordinates remain readable.

Test behavior and battery use on your family's actual devices before using it for
routine check-ins. See the [real-phone acceptance checklist](docs/acceptance.md)
and [completed verification](docs/verification.md).

**Settings → Background reliability and battery** shows battery-optimization
status and offers Android's background-operation exemption dialog. This can
improve availability and use more battery; it does not remove every restriction.
Check Android's per-app battery usage and compare similar overnight runs with
sharing on and paused. Optional phone-battery sharing reports the whole phone's
percentage and charging state, not SeniorLink's own energy consumption.

## Privacy and control

Phone-to-phone sharing uses **iroh** with end-to-end encryption and explicit
caregiver approval. Public discovery and relay services help phones connect;
relays cannot read the updates and do not store messages for offline phones.
Connection metadata is not hidden, and public infrastructure has no availability
guarantee. The optional mailbox stores end-to-end encrypted copies on Cloudflare;
it can see delivery metadata but does not hold event-decryption keys. Its recipient
encryption keys are static, so captured ciphertext is not forward-secret. The optional
Telegram output has different privacy properties, as noted above.

History is stored in each app's private database. Cloud/device-transfer backups
are disabled, and the UI blocks screenshots and recent-app thumbnails. Clearing
app storage or uninstalling deletes local identity, pairing and history.
Disabling a feature withdraws its retained local events and queued Telegram output;
copies already delivered to caregivers cannot be recalled.

Maps use OpenStreetMap tiles. The tile service receives the viewer's IP address
and requested map areas; family names, timestamps and the location history are
rendered on the phone. Maps need no API key or Google Play Services. See the
[OpenStreetMap tile policy](https://operations.osmfoundation.org/policies/tiles/).

## Troubleshooting

| Problem | What to try |
| --- | --- |
| No updates arrive | Check Settings → Sharing on the sharing phone and Settings → Receive in background on the caregiver. Direct sync needs both phones online; configured queued delivery can arrive while the source is offline. A caregiver with background updates paused can receive while open. Open SeniorLink on both phones if Android restricted restart. Check permissions, battery restrictions and compatible app versions. |
| Camera is unavailable for pairing | Use **Copy invitation / Share invitation** on the sharing phone and **Use a shared invitation instead** on the caregiver. Compare the verification code through a trusted conversation. |
| Pairing expired or the codes differ | Start a new invitation on the sharing phone and keep both apps open. Invitations expire after five minutes. |
| Wearable is connected but has no readings | Enable measurement on the band, check skin contact and inspect **Wearable → Available Bluetooth data**. Follow the [device checklist](docs/wearables.md#fit3-expectations-and-verification). |
| An APK cannot update the installed app | It may use a different signing key. Use the published APK; do not uninstall merely to bypass a signing mismatch if you need to keep history and pairing. |

## Building and contributing

Project instructions are in [AGENTS.md](AGENTS.md). The main components are
[`app/`](app/) (Android UI, storage, collection and networking), [`core/`](core/)
(protocol, validation and Bluetooth decoding) and [`native/`](native/) (iroh native
build). See [pairing internals](docs/pairing.md) and [native build notes](native/README.md).

<details>
<summary><strong>Build, test and package the Android app</strong></summary>

The build uses JDK 21, Android SDK 35, build tools 35.0.0, NDK 28.2.13676358 and
Rust 1.94.0. Gradle and native dependencies are pinned. ARM64, ARMv7 and x86-64
are included in the normal APK.

On an Apple Silicon Mac, run from the repository root:

```sh
# Installs tools into ignored .build-tools/ and accepts the Android SDK terms.
sh scripts/bootstrap-macos.sh
. ./scripts/env.sh
sh scripts/build-native.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
python3 scripts/verify-apk.py
```

The native script needs `rustup` on PATH or in `~/.cargo/bin`. It installs its Rust
toolchains and dependencies inside `.build-tools/`. On Linux, provide JDK 21,
`ANDROID_HOME`, the NDK and rustup, then run the native build, Gradle and APK checks.
The installable output is `app/build/outputs/apk/debug/app-debug.apk`.

For Android UI, service and native transport checks, connect an emulator or an
authorized test device and run:

```sh
./gradlew :app:connectedDebugAndroidTest
```

Use synthetic data in tests and never put real Telegram credentials in fixtures.
Some transport tests require internet and the public iroh discovery/relay services.
Record actual results separately from unverified physical-device behavior in
[docs/verification.md](docs/verification.md).

`sh scripts/build-pilot.sh` builds, checks and packages the APK into `dist/`.
The checkout carries small archive parts of the published pilot APK, which can
also be restored without an Android toolchain using Python 3:

```sh
python3 scripts/unpack-pilot.py
```

This reconstructs and checksum-verifies `dist/SeniorLink-0.1.19-debug.apk`.
The archive parts are not themselves installable. Full APKs, signing material and
build output remain ignored. CI builds an APK and uploads test reports; it does
not publish a release automatically.

These are **debug-signed pilot builds**. An APK built on another machine or in CI
may have a different signing key and cannot update an existing installation.
Preserve the original signing key for compatible updates. Keep the Kotlin iroh API
and native FFI versions aligned; follow [native/README.md](native/README.md) when
changing either.

</details>
