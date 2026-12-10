# Verification

## Release packaging for 0.1.19 (10 December 2026)

- The APK reports version 0.1.19 and version code 20. All 46 core and 105 Android
  JVM tests passed. Lint reported zero errors and 17 warnings.
- Installed the signed APK over the published 0.1.18 APK on an Android 17 ARM64
  emulator. The caregiver settings and database containing two synthetic peers
  and 112 events matched byte for byte before and after the update.
- The APK passed signature and alignment checks. Its signer and all 12 native
  libraries matched 0.1.18. Restoring the APK from all seven archive parts
  reproduced SHA-256 `2a7a75895f6d069d343b557c33d8fecfed1e411e22ef5f7a1634b57c3cadaccd`.

## Report ranges, monthly averages and all-days CSV (feature build, 10 December 2026)

- All 46 core and 105 Android JVM tests passed. Range and profile tests cover
  inclusive local dates, a 25-hour day, the repeated clock hour, unequal sample
  counts and hours with no readings.
- On an Android 17 ARM64 emulator, exported synthetic history spanning five
  observation dates in November and December. The all-dates PDF showed both
  monthly charts for each month. Selecting 4 through 7 December reduced the
  PDF to the two recorded days and 44 intervals in that range. Rendered and
  inspected all four full-report pages and both range-report pages.
- With that same PDF range selected, the default CSV contained all 112 saved
  records, including every wearable interval from all five observation dates,
  the phone battery event and the SMS.

## Release packaging for 0.1.18 (10 December 2026)

- The APK reports version 0.1.18 and version code 19. All 46 core and 103 Android
  JVM tests passed. Lint reported zero errors and 17 warnings.
- Updated the published 0.1.17 APK in place on an Android 17 ARM64 emulator.
  Its caregiver settings and database containing two synthetic peers and 90
  events matched byte for byte immediately before and after the install.
- The APK passed signature and alignment checks. Its signer matched 0.1.17,
  and all 12 packaged native libraries matched byte for byte. Restoring the APK
  from the seven archive parts reproduced SHA-256
  `2ae411de8cb009c6ec89bb7884d8e38c74b9c93698dedb58d7f5d0eae466aa91`.

## CSV and heart-rate PDF exports (feature build, 10 December 2026)

- All 46 core and 103 Android JVM tests passed. Export tests cover source and
  category selection, withdrawal, revocation, retention, weighted means, CSV
  escaping and spreadsheet formula prefixes. Lint finished with zero errors
  and 17 warnings. The debug APK passed signature and native alignment checks.
- Used Android’s Downloads picker from **Updates → Export data** in a separate
  caregiver profile on an Android 17 ARM64 emulator. A synthetic four-day
  fixture contained 88 heart-rate intervals, one phone battery event and one
  SMS. Selecting heart rate and phone battery produced exactly 89 CSV rows
  with 264 heart-rate readings represented and no SMS columns.
- Rendered and inspected both pages of the saved A4 PDF. It showed only the
  four recorded days, with interval ranges and means, a 57–103 bpm overall
  range and a 77.7 bpm weighted mean. Selecting a second phone with no data
  showed the empty-state message before the picker. This check used synthetic
  data and did not exercise a physical wearable.

## Release packaging for 0.1.17 (3 December 2026)

- The APK reports version 0.1.17 and version code 18. All 46 core and 99 Android
  JVM tests passed. Lint reported zero errors and 17 warnings.
- The 0.1.16 baseline matched the published APK digest. Updated a caregiver
  installation in place on an Android 17 ARM64 emulator. Its saved settings
  file matched before and after the upgrade. Denied the first-open Contacts
  request and reopened Messages. The inbox opened with names off and no
  repeated prompt.
- With permission granted in a separate emulator profile, the caregiver inbox
  test verified the default-on switch, a synthetic contact name beside its
  number, and an explicit off choice surviving an inbox close and reopen.
- Both APKs passed signature verification with certificate SHA-256
  `7e4f9088dfb6e1a7175ed42dc7a9d1f32717a21d28165cead7b6adfa04cbc302`.
  The 12 native libraries matched 0.1.16 byte for byte. The ABI and alignment
  checks passed. The seven archive parts reconstructed the tested APK with SHA-256
  `432f363652ab13892c5f7ec051d8f4a9d460f744e7f7fb26fa2368656dd4606f`.

### SMS text and contact names (feature build, 3 December 2026)

- All 46 core and 99 Android JVM tests passed. The text-policy tests cover dates,
  invoice references, ambiguous numbers, numeric verification codes and complete
  withholding for an unrecognized password format. The storage test confirms
  sender-only records survive changes to body sharing.
- On the Android 17 ARM64 emulator, the caregiver inbox test used two synthetic
  family phones and a local contact. It checked individual entries from repeated
  senders, live arrival, opening a conversation, displaying and hiding a contact
  name after granting Contacts permission, phone selection and removal.
- Debug APK and instrumentation builds passed. Lint reported zero errors and 17
  warnings. APK native packaging checks passed and the signature matched the
  published 0.1.16 certificate. Physical two-phone delivery was not exercised.

## Release packaging for 0.1.16 (28 November 2026)

- The APK reports version 0.1.16 and version code 17. All 46 core and 98
  Android JVM tests passed. Lint reported zero errors and 17 warnings.
- Verified the 0.1.15 APK against its published GitHub digest, selected the
  caregiver role on that version, and updated in place to 0.1.16 on an Android
  17 ARM64 emulator. The caregiver settings file matched after the update.
- Three targeted UI tests passed on the packaged build, covering the Messages
  inbox, daily summary navigation and live readings on the dashboard.
- Both APKs passed signature verification with certificate SHA-256
  `7e4f9088dfb6e1a7175ed42dc7a9d1f32717a21d28165cead7b6adfa04cbc302`.
  All 12 native libraries matched 0.1.15 byte for byte. The APK passed
  the ABI and alignment checks.
- Reconstructing the APK from the seven archive parts in an isolated
  directory produced SHA-256
  `a3b665f85453e1be3f6246573af472b6856dd53ccf16d01773db3d0bbb79cc9c`.

### Caregiver Messages tile (feature build, 28 November 2026)

- On the Android 17 ARM64 emulator, opened the tile with an empty inbox,
  received synthetic SMS from two senders, and read a prior-day message with
  its body withheld. A new SMS appeared while the sender conversation was open.
  Switching family phones showed the other phone’s inbox. Removing that phone
  closed the inbox. These UI checks used received-event fixtures.
- The daily summary navigation test and live readings dashboard test also
  passed. All 46 core and 98 Android JVM tests passed. Lint reported zero
  errors and 17 warnings, and APK native packaging checks passed.
- The local APK passed signature verification with the same certificate as
  published 0.1.15. Physical two-phone SMS delivery was not exercised.

## Release packaging for 0.1.15 (28 November 2026)

- The packaged APK reports version 0.1.15 and version code 16. All 46 core and
  98 Android JVM tests passed. Lint reported zero errors and 17 warnings.
- Restored the 0.1.14 APK from the archive and matched its SHA-256 to the
  published GitHub asset digest. Both APKs passed signature verification with
  certificate SHA-256
  `7e4f9088dfb6e1a7175ed42dc7a9d1f32717a21d28165cead7b6adfa04cbc302`.
- Installed and opened 0.1.14 on the Android 17 ARM64 emulator, then updated
  in place to 0.1.15. The new version opened and its saved settings file
  matched the one from before the update.
- Four targeted instrumentation tests passed on 0.1.15, covering SMS permission
  denial, Pause and the in-app update controls.
- All 12 native libraries matched 0.1.14 byte for byte. The APK passed the
  ABI and alignment checks. Reconstructing it from the seven archive parts in
  an isolated directory produced SHA-256
  `719b71bba54bc48074eb8f6559f46bae3ebc126913051c74466022d98ede6af2`.

### Incoming SMS sender choices (feature build, 28 November 2026)

- All 46 core and 98 Android JVM tests passed. Coverage includes decoding older
  sender settings, exact matching, a caregiver inbox receiving SMS from all
  senders, and withdrawal of excluded events and pending Telegram jobs.
- On an Android 17 ARM64 emulator, saved All senders, granted SMS permission
  and injected two synthetic incoming SMS. Both were stored with their bodies
  omitted, including the message from a number outside the selected list.
- Switched to Selected senders and used the Android system contact picker to
  add a second number. Saving kept the prior SMS from the listed number and
  removed the one from the unlisted number. Sent another SMS from the unlisted
  number and one from the newly picked number. Only the latter was stored.
- The targeted live-settings instrumentation test passed on the emulator. It
  covers denial of SMS permission and pausing during a settings change.
- Debug and instrumentation APKs built. Lint reported zero errors and 17
  warnings. The APK signature matches the recorded 0.1.14 signing certificate.
  APK native-library and alignment checks passed. Physical two-phone
  SMS delivery remains an acceptance check.

## Release packaging — 0.1.14 (11 November 2026)

- Version 0.1.14 (version code 15) passes **46 core and 97 Android JVM tests**,
  without failures or skips. Debug and instrumentation APK builds pass; lint
  reports zero errors and 17 warnings, unchanged from 0.1.13.
- The JVM test for the caregiver receiver covers the five-minute background wait
  and the immediate check when the app opens.
- **Instrumentation suite on the Android 17 ARM64 emulator: 45 of 49 tests pass
  and four are skipped** because they need fixture arguments that were not
  supplied (caregiver background delivery, daily summary groups, mailbox
  settings opt-in and approved-connection start). In the full run, 43 passed
  and two failed for reasons of test environment: the fresh-install permission
  test ran against an installation that already had a role, and the pairing
  camera test did not close in time. Each passes when run alone, the permission
  test in a fresh temporary user that was removed afterwards.
- The baseline 0.1.13 APK matches the published digest
  `025f60c5aeb7fa984c93845ccf54a4d0ca5411e5475ded6f9706106f112ed350`.
  Both APK signatures verify with certificate SHA-256
  `7e4f9088dfb6e1a7175ed42dc7a9d1f32717a21d28165cead7b6adfa04cbc302`.
  Installing 0.1.13 then updating in place to 0.1.14 succeeds on the emulator.
- All 12 native libraries are byte-identical to 0.1.13. All supported ABI and
  16 KB ELF/ZIP alignment checks pass. Seven archive parts reconstruct the tested
  APK exactly in an isolated temporary directory. APK SHA-256:
  `6b9c8abcf517cf75d0d2b39b092cebfeaa8e80ab725c0f69dd0c838af89dae87`.
- **Not established:** no battery measurement was made, on an emulator or a
  phone. Mailbox and Telegram timing were not exercised against live services.
  The low-power Bluetooth request was not exercised with a physical wearable.
  The restyled screens were exercised by the UI tests but not reviewed by eye,
  because the app blocks screenshots. See the 0.1.14 section of
  [acceptance.md](acceptance.md).

Commands performed:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
python3 scripts/verify-apk.py
# Verified both APK certificates using Android build-tools apksigner.
adb install -r dist/SeniorLink-0.1.13-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:connectedDebugAndroidTest --continue
adb shell am instrument -w -e class family.seniorlink.PairingCameraTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
# In a temporary user with both APKs installed:
adb shell am instrument --user 13 -w -e class family.seniorlink.DefaultSharingPermissionTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
python3 scripts/package-pilot.py
# Ran unpack-pilot.py in a temporary copy containing only SHA256SUMS and seven parts.
git diff --check
```

## Release packaging — 0.1.13 (23 September 2026)

- Version 0.1.13 (version code 14) passes **46 core and 97 Android JVM tests**,
  without failures or skips. Nine local Worker tests and TypeScript checking pass.
  Debug and instrumentation APK builds pass; lint reports zero errors and 17
  warnings.
- **Six selected final-APK instrumentation tests pass**, without skips, on the
  Android 17 ARM64 emulator: native mailbox/direct ALPN coexistence, Android HPKE
  and native signatures, access withdrawal, two-caregiver retained-history sync,
  Keystore persistence, mailbox settings opt-in, and caregiver background delivery
  without caregiver collection. Tests ran in temporary users 10 and 11.
- The baseline 0.1.12 APK matches the published GitHub asset digest
  `ca6e347aceee9efe1683ca3226958ebf70629bfe3ef896fcc7717f0618aee19d`.
  Both APK signatures verify with certificate SHA-256
  `7e4f9088dfb6e1a7175ed42dc7a9d1f32717a21d28165cead7b6adfa04cbc302`.
  Installing 0.1.12 then updating in place to 0.1.13 succeeds.
- All 12 native libraries are byte-identical to 0.1.12. All supported ABI and
  16 KB ELF/ZIP alignment checks pass. Seven archive parts reconstruct the tested
  APK exactly in an isolated temporary directory. APK SHA-256:
  `025f60c5aeb7fa984c93845ccf54a4d0ca5411e5475ded6f9706106f112ed350`.
- Worker credentials, the service private key and local tools are excluded from
  the commit. The checked-in setup code contains only the service origin/public
  key. Real phones still need admission and a physical two-phone mailbox check;
  publishing an APK does not authorize devices or establish that end-to-end check.

Commands performed:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
npm --prefix mailbox run check
npm --prefix mailbox test
python3 scripts/verify-apk.py
# Verified both APK certificates using Android build-tools apksigner.
adb install --user 10 -r dist/SeniorLink-0.1.12-debug.apk
adb install --user 10 -r app/build/outputs/apk/debug/app-debug.apk
adb install --user 10 -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument --user 10 -w -r -e class family.seniorlink.MailboxDeviceTest,family.seniorlink.IrohDeviceTest,family.seniorlink.MailboxSettingsUiTest -e seniorlink.mailboxFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb shell am instrument --user 11 -w -r -e class family.seniorlink.CaregiverBackgroundServiceTest -e seniorlink.caregiverFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
python3 scripts/package-pilot.py
# Ran unpack-pilot.py in a temporary copy containing only SHA256SUMS and seven parts.
git diff --check
```

Direct sync remains protocol 3. Mailbox setup uses a separate version-1 ALPN and
requires 0.1.13 on both phones. Database schema 2→3 migration preserves existing
history and pairing. The release remains a debug-signed family pilot prerelease.

## First private mailbox deployment (23 September 2026)

- Created `seniorlink-mailbox` in the authenticated personal Cloudflare account,
  including the `SourceMailbox` SQLite Durable Object migration. Public HTTPS
  origin: `https://seniorlink-mailbox.liquid-rock.workers.dev`.
- Active deployment after secret configuration: `732c526c-9d21-4cc7-b451-2dab532fa3aa`.
- Created a new service Ed25519 signing key. Uploaded `ORIGIN`,
  `SERVICE_PUBLIC_KEY`, `SERVICE_PRIVATE_KEY` and `ALLOWED_IDENTITIES` as Worker
  secrets. The local private `.dev.vars` has mode 0600 and is Git-ignored. The
  public setup code is in [mailbox/setup-code.txt](../mailbox/setup-code.txt).
- Type checking, Wrangler dry-run and all nine local Worker tests passed before
  deployment. Live HTTPS checks used temporary synthetic identities and an opaque
  synthetic envelope: signed info/storage receipt verification, SQLite queue
  upload/fetch, duplicate PUT, recipient-only access, ACK and receipt confirmation,
  replay rejection, Pause and revoked-grant registration rejection all passed.
- The synthetic route was closed and its payload consumed. Restored the empty
  admission list and verified signed requests from the temporary identities now
  receive HTTP 403 `NOT_ADMITTED`. No real phones are admitted yet.
- This verifies the deployed Worker contract; the synthetic envelope was not
  decrypted by an Android phone. Install the mailbox-capable build on both phones,
  admit their public IDs and perform the initial setup/offline-delivery check before
  treating family delivery as verified. No Android release was published.

Commands performed:

```sh
cd mailbox
npx wrangler whoami
npm run check
npm test
npm run deploy
npm run keys -- https://seniorlink-mailbox.liquid-rock.workers.dev
npx wrangler secret bulk .dev.vars
# Temporary synthetic admission was installed for a live signed-request smoke check,
# then .dev.vars was reapplied to restore the empty admission list.
npx wrangler deployments list
npx wrangler secret list
```

## Encrypted serverless mailbox — source build (22 September 2026)

- **46 core and 97 Android JVM tests pass**, without failures or skips. The new
  persistence cases run at Android API 26 and 35: atomic outbox/receipt state,
  restart, duplicate/conflicting events, independent direct cursor, withdrawal,
  Pause, stale upload responses, service changes, retention accounting and schema
  2→3 migration. Existing identity, pairing and event history are preserved.
- Core crypto tests check HPKE against the public RFC 9180 A.2 vector, tampering,
  recipient isolation, fresh encapsulation and bounded clock skew. A shared
  synthetic HTTP-signature vector matches Kotlin/BC and Node/Worker byte for byte.
- **Nine Worker tests pass** against local workerd/SQLite Durable Objects:
  authentication, authorization, nonce replay, duplicate PUT/ACK, signed receipts,
  receipt pagination/confirmation, Pause response-loss retry, stale policies,
  revocation before registration, quarantine, ACK after purge, and persistence of
  ciphertext/receipts/nonces across runtime restarts. Type checking and Wrangler's
  deployment dry run pass. No Cloudflare deployment was performed.
- **Six selected instrumentation tests pass** without skips on the Android 17
  ARM64 emulator. They cover real native iroh control/direct ALPN coexistence,
  Android HPKE plus native identity signatures, Pause/access checks, existing
  multi-caregiver retained-history sync, Keystore persistence, mailbox settings
  opt-in, and existing caregiver background receiving without local collection.
  Settings tests use synthetic data in temporary users, with a screenshot inspected.
- Debug and instrumentation APK builds pass; lint reports zero errors and 17
  warnings. ABI, ELF and APK 16 KB alignment verification passes for all three
  supported ABIs. The iroh Kotlin/native versions and libraries were not changed.

Commands performed from the repository root:

```sh
npm --prefix mailbox run check
npm --prefix mailbox test
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
python3 scripts/verify-apk.py
# Dedicated temporary emulator users, installed and unlocked before each UI fixture:
adb shell am instrument --user 10 -w -r -e class family.seniorlink.MailboxDeviceTest,family.seniorlink.IrohDeviceTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb shell am instrument --user 13 -w -r -e class family.seniorlink.MailboxSettingsUiTest -e seniorlink.mailboxFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb shell am instrument --user 11 -w -r -e class family.seniorlink.CaregiverBackgroundServiceTest -e seniorlink.caregiverFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
git diff --check
```

This establishes local component interoperability and the existing background
path, not full two-phone delivery through a deployed Cloudflare service. Physical
phone Doze/Force stop, offline lease expiry, live deployment persistence and
end-to-end cloud setup/delivery remain staging checks in
[the mailbox operator guide](../mailbox/README.md). Static recipient keys do not
provide forward secrecy; key-descriptor renewal currently needs both phones to
repeat opt-in setup. No release, native rebuild, public mailbox, push notification
service or automatic remote activation is included.

## Heart-rate and battery charts — 0.1.12 (18 September 2026)

- Version 0.1.12 (version code 13) passes all **41 core and 83 Android JVM
  tests**, without failures or skips. Debug and instrumentation APK builds pass;
  lint reports zero errors and 17 warnings.
- **Twelve selected instrumentation tests pass**, without skips, on the Android
  17 ARM64 emulator with 16 KB pages: health/dashboard UI, immediate graph updates
  for new live and synced pulses, battery percentage/time/charging selection,
  chart gestures, family switching/revocation, daily battery detail/history and
  phone-battery collection with opt-in and Pause. The daily-history fixture ran
  in an isolated temporary emulator user because the existing user had a sharing
  configuration. A first launch before that temporary user unlocked failed in
  setup; rerunning after unlock passed.
- The dashboard arrival regression test also passes with **1.5x font scale**.
  Normal-font dashboard, interactive battery chart and 1.5x dashboard screenshots
  were inspected. The shared chart height accommodates all three axis labels.
- The local 0.1.11 APK matches the published asset digest
  `568c1c6df51ccb11110f12617fece9b58ed3fd2bd6a5a48ed3f6d0aedaa6b7ca`.
  Both APK signatures verify with certificate SHA-256
  `7e4f9088dfb6e1a7175ed42dc7a9d1f32717a21d28165cead7b6adfa04cbc302`.
  Installing 0.1.11 followed by 0.1.12 using `adb install -r` succeeds.
- All 12 native libraries are byte-identical to published 0.1.11. ABI and 16 KB
  ELF/ZIP alignment checks pass. Six archive parts reconstruct the tested APK
  byte for byte in an isolated temporary directory. SHA-256:
  `ca6e347aceee9efe1683ca3226958ebf70629bfe3ef896fcc7717f0618aee19d`.

Commands performed:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
python3 scripts/verify-apk.py
adb install -r dist/SeniorLink-0.1.11-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r -e class family.seniorlink.HealthOverviewUiTest,family.seniorlink.HeartGraphUiTest,family.seniorlink.PhoneBatteryServiceTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
# Final daily-history fixture used temporary user 12, after installation and unlock:
adb shell am instrument --user 12 -w -r -e class family.seniorlink.DailySummaryUiTest -e seniorlink.dashboardFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb shell settings put system font_scale 1.5
adb shell am instrument -w -r -e class family.seniorlink.HealthOverviewUiTest#dashboardPlotsNewLiveAndSyncedReadingsImmediatelyWithoutWaitingForClockTick family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
python3 scripts/package-pilot.py
# Ran unpack-pilot.py in a temporary copy containing only SHA256SUMS and six parts.
git diff --check
```

Protocol 3, collection cadence, consent gates and the stored database format are
unchanged. Charging labels describe the last recorded sample, not the current
physical charger connection. Physical phones and wearables still need the
[acceptance checks](acceptance.md); emulator results do not establish compatibility.

## Release packaging — 0.1.11 (17 September 2026)

- Version 0.1.11 (version code 12) passes all **41 core and 79 Android JVM
  tests**, without failures or skips. Debug and instrumentation APK builds pass;
  lint reports zero errors and 17 warnings.
- **Fourteen final-APK instrumentation tests pass**, without skips, on the
  Android 17 ARM64 emulator: live settings, backgrounded edits and deferred
  location, phone-battery collection and delivery, battery/health UI, wearable
  service lifecycle, native catch-up/access withdrawal and public discovery.
- The local 0.1.10 APK matches the published release asset digest
  `250ad5310efe52b85b9bfb743a0b389e860fa23a14146693171b6800408fbfa6`.
  Both APK signatures verify with certificate SHA-256
  `7e4f9088dfb6e1a7175ed42dc7a9d1f32717a21d28165cead7b6adfa04cbc302`.
  Installing 0.1.10 followed by 0.1.11 using `adb install -r` succeeds.
- All 12 native libraries are byte-identical to published 0.1.10. ABI and 16 KB
  ELF/ZIP alignment checks pass. Six archive parts reconstruct the tested APK
  byte for byte in an isolated temporary directory. SHA-256:
  `568c1c6df51ccb11110f12617fece9b58ed3fd2bd6a5a48ed3f6d0aedaa6b7ca`.

Commands performed:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
python3 scripts/verify-apk.py
adb install -r dist/SeniorLink-0.1.10-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r -e class family.seniorlink.LiveSettingsDeviceTest,family.seniorlink.PhoneBatteryServiceTest,family.seniorlink.HealthOverviewUiTest,family.seniorlink.WearableServiceTest,family.seniorlink.IrohDeviceTest,family.seniorlink.PublicDiscoveryTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
python3 scripts/package-pilot.py
# Ran unpack-pilot.py in a temporary copy containing only SHA256SUMS and six parts.
git diff --check
```

Protocol 3 remains compatible with 0.1.7–0.1.10; both phones need 0.1.11 for
connection reuse. Physical-phone Wi-Fi performance, battery behavior and wearable
compatibility remain on the acceptance checklist.

## Battery visibility and live settings — source build (17 September 2026)

- New sharing setup selects phone battery, unlock activity and location with an
  explanation before pairing. Caregiver defaults collect nothing; SMS, wearable
  and Telegram setup remain separate. Legacy JSON defaults and explicitly saved
  choices are unchanged, so updating does not re-enable disabled features.
- Settings can be saved while sharing. Collectors are replaced without changing
  the sharing authorization or sync endpoint. Permission requests for proposed
  settings happen before committing; denial retains the running configuration.
  Pause cancels a pending edit and cannot be undone by a late permission callback.
  The service observes saved settings independently of the editing Activity;
  newly enabled background location is deferred when Android requires it.
- Unsaved switches survive tab navigation and rotation. Compact battery cards
  explain missing data and show charging state. A reconnect merges new wearable
  metrics with saved metrics by timestamp, and the first supported battery
  reading is saved promptly. Missing watch percentages are never inferred.
- All **41 core and 79 Android JVM tests** pass. Debug/instrumentation builds,
  lint and APK ABI/16 KB alignment checks pass. Fourteen selected instrumentation
  tests passed on the Android 17 ARM64 emulator; after the final service observer
  change, all five live-settings/battery/wearable service tests passed again.
  Checks include actual Android battery sampling, dashboard display, delivery
  through the production caregiver receiver, active feature changes, permission
  denial, Pause, saved settings applied after backgrounding and deferred location.
- Two additional fresh-install checks passed in a temporary emulator user:
  default selected features and approval-triggered startup, plus the real Android
  notification permission denial/grant flow. The temporary test user's app data
  was reset between those checks; the original emulator user's data was not used
  for these fresh-install scenarios. Lint reports zero errors and 17 warnings.
- Visually inspected the compact missing-battery cards with synthetic data at
  normal font size. These checks do not establish physical watch compatibility
  or manufacturer-specific service behavior. No release was published.

Commands performed include:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=family.seniorlink.LiveSettingsDeviceTest,family.seniorlink.PhoneBatteryServiceTest,family.seniorlink.HealthOverviewUiTest,family.seniorlink.WearableServiceTest,family.seniorlink.IrohDeviceTest,family.seniorlink.PublicDiscoveryTest
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=family.seniorlink.LiveSettingsDeviceTest,family.seniorlink.PhoneBatteryServiceTest,family.seniorlink.WearableServiceTest
python3 scripts/verify-apk.py
git diff --check
# In a temporary emulator user with a fresh app installation for each check:
adb shell am instrument --user 10 -w -r -e class family.seniorlink.DefaultSharingPermissionTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb shell am instrument --user 10 -w -r -e class family.seniorlink.MonitoringUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
```

## Faster retained-history sync — source build (17 September 2026)

- History catch-up reuses its encrypted connection across 20-record pages without
  an inter-page sleep. Each page retains its timeout, approval/Pause checks,
  validation and durable save before ACK. Polling intervals are unchanged.
- Wire version, payloads and ALPN remain protocol 3. Older caregivers can close
  after each page; new caregivers reconnect from their saved cursor when an older
  sharing phone closes. Both phones need the source update for connection reuse.
- All 40 core and 76 Android JVM tests pass. Seven new catch-up tests cover 10,000
  events, legacy-style connection closure, reconnect failures, page timeouts,
  histories lasting over 35 seconds, cancellation and failed persistence.
- Four native instrumentation tests pass on the Android 17 ARM64 emulator:
  multi-page connection reuse, Pause/revocation during catch-up, independent
  caregivers, older client behavior, Keystore persistence and public discovery.
  The synthetic 1,000-event loopback comparison measured **6,261 ms / 50
  connections** for the old client pattern and **1,754 ms / one connection** for
  reuse. These are emulator measurements, not physical-phone Wi-Fi results.
- Debug/instrumentation builds, lint and APK ABI/16 KB alignment checks pass.
  Native libraries and stored data formats are unchanged. No release was published.

Commands performed:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=family.seniorlink.IrohDeviceTest,family.seniorlink.PublicDiscoveryTest
python3 scripts/verify-apk.py
git diff --check
```

## Release packaging — 0.1.10 (17 September 2026)

- Version 0.1.10 (version code 11) passes all **40 core and 69 Android JVM tests**,
  with no failures or skips. Debug and instrumentation APK builds pass. Lint
  reports zero errors and 17 warnings.
- **Eight final-APK instrumentation tests pass**, with no skips, on the Android
  17 / API 37 ARM64 emulator with 16 KB pages: three chart gesture tests, four
  health-overview tests and the daily-summary workflow with sheet scrubbing.
- Downloaded published 0.1.9 and verified its SHA-256 against its checksum manifest
  and GitHub asset digest. Both APK signatures verify with certificate SHA-256
  `7e4f9088dfb6e1a7175ed42dc7a9d1f32717a21d28165cead7b6adfa04cbc302`.
  Installing published 0.1.9 and then 0.1.10 using `adb install -r` succeeds on
  the test emulator. This does not establish physical family-device behavior.
- All 12 native libraries are byte-identical to published 0.1.9. ABI and 16 KB
  ELF/ZIP alignment checks pass. Six archive parts reconstruct the tested APK
  byte for byte in a temporary directory. SHA-256:
  `250ad5310efe52b85b9bfb743a0b389e860fa23a14146693171b6800408fbfa6`.

Commands included:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
python3 scripts/verify-apk.py
# Installed the downloaded 0.1.9 APK first, then updated in place:
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r -e class family.seniorlink.HeartGraphUiTest,family.seniorlink.HealthOverviewUiTest,family.seniorlink.DailySummaryUiTest -e seniorlink.dashboardFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
python3 scripts/package-pilot.py
# Ran unpack-pilot.py in a temporary copy containing only the manifest and parts.
git diff --check
```

Protocol 3 remains compatible with 0.1.7–0.1.9. Physical touch and TalkBack checks
remain on the acceptance checklist. Earlier source-build checks below cover
2× text size and visual review of synthetic chart screenshots.

## Interactive heart-rate charts — source build (17 September 2026)

- Expanded Wearable and daily-history charts support pinch zoom down to a
  one-minute window, two-finger time panning, and one-finger tap/drag inspection.
  The dotted marker selects an actual saved reading and displays its full local
  date and time including seconds. Reset chart restores the original range.
  Compact dashboard previews still open the daily-history sheet.
- All **40 core and 69 Android JVM tests** pass, including four new tests for
  zoom anchoring, pan/zoom limits, missing readings and a stable time window during
  refresh. Debug and instrumentation APK builds pass. Lint reports zero errors
  and 17 warnings. APK ABI and native ELF/ZIP alignment checks pass.
- **Eight instrumentation tests pass with no skips** on the Android 17 / API 37
  ARM64 emulator with 16 KB pages: three new chart gesture tests, four existing
  health-overview tests and the daily-summary workflow. The daily-summary test
  then passed again with an added assertion for scrubbing inside its preview
  sheet. The three gesture tests also pass at 2× system text size.
- Gesture checks cover actual timestamp/value selection, pinch, two-finger pan,
  reset, selection removal when its reading disappears, and vertical scrolling
  through the chart. Synthetic-data screenshots of the selected marker, zoomed
  chart, daily-history sheet and large-text chart were visually reviewed.
- Physical finger gestures on family phones and TalkBack behavior still need
  the acceptance checks. No physical wearable compatibility was established.
  These checks preceded the 0.1.10 release packaging above.

Commands included:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
python3 scripts/verify-apk.py
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=family.seniorlink.HeartGraphUiTest,family.seniorlink.HealthOverviewUiTest,family.seniorlink.DailySummaryUiTest -Pandroid.testInstrumentationRunnerArguments.seniorlink.dashboardFixture=true
# After adding the sheet-scrubbing assertion, rebuilt and installed the test APK:
./gradlew :app:assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r -e class family.seniorlink.DailySummaryUiTest -e seniorlink.dashboardFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
# Gesture tests also ran at font_scale 2.0; the original setting was restored.
adb shell am instrument -w -r -e class family.seniorlink.HeartGraphUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
git diff --check
```

## Release packaging — 0.1.9 (13 September 2026)

- Version 0.1.9 (version code 10) passes all **40 core and 65 Android JVM tests**,
  with no failures or skips. Debug and instrumentation APK builds pass. Lint
  reports zero errors and 17 warnings.
- **Six final-APK instrumentation tests pass**, with no skips, on an isolated
  Android 17 ARM64 emulator with 16 KB pages: the daily-summary workflow, two
  background recovery tests, caregiver background receiving over real iroh,
  automatic sharing/check-in with Settings pause, and notification permission
  denial followed by grant and automatic startup. Each class used a fresh
  synthetic installation. Earlier source-build checks below cover the dashboard
  at 2× text size and adb-driven process, reboot, user-stop and Doze scenarios.
- Downloaded the published 0.1.8 APK and verified its SHA-256 against its checksum
  manifest and GitHub's asset digest. Both APK signatures verify with certificate
  SHA-256 `7e4f9088dfb6e1a7175ed42dc7a9d1f32717a21d28165cead7b6adfa04cbc302`.
  Installing 0.1.9 over 0.1.8 with `adb install -r` succeeds. This release-stage
  install check used a fresh fixture, not a physical family's existing history.
- All 12 bundled native libraries are byte-identical to published 0.1.8. Native
  ABI and 16 KB ELF/ZIP alignment checks pass. Six archive parts reconstruct the
  APK in an isolated temporary directory; the restored bytes match the tested
  APK. SHA-256:
  `8a54d3858ebcdc1235b99f9e8d95b1545ad9e6b8d17d71b739ab532cc49440ae`.

Commands included:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
python3 scripts/verify-apk.py
adb -s emulator-5556 install -r app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5556 install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
# Each class ran separately on a fresh synthetic installation.
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.DailySummaryUiTest -e seniorlink.dashboardFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.BackgroundRecoveryServiceTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.CaregiverBackgroundServiceTest -e seniorlink.caregiverFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.MonitoringUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.DefaultSharingPermissionTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
python3 scripts/package-pilot.py
# Also ran unpack-pilot.py with only the manifest and six parts in a temporary copy.
git diff --check
```

Protocol 3 remains compatible with 0.1.7 and 0.1.8. Physical-device battery drain,
manufacturer-specific recovery, natural overnight reliability and wearable
compatibility remain on the [device checklist](acceptance.md).

## Daily summary dashboard — source build (13 September 2026)

- Implemented selected concept B: compact latest readings and device batteries,
  daily counts grouped by update type, a four-record preview sheet, and full
  history with date/type filters and explicit 40-record loading. The dashboard
  no longer appends the mixed event feed or loads its latest 100 records.
- Counts query all retained records for the selected source and recorded local
  day. Six new storage tests cover busy feeds, source/day isolation, stable
  pagination with equal timestamps, expiry/withdrawal, 23/25-hour daylight-saving
  days, revocation/reapproval, and lookup of locations outside the latest 1,000.
- All **40 core and 65 Android JVM tests pass**. Debug and instrumentation APK
  builds pass. Lint has zero errors and 17 warnings. Native ABI/16 KB alignment
  checks and `git diff --check` pass.
- **Seven distinct Android instrumentation tests pass**, with eight executions:
  the new daily-summary workflow at both 1× and 2× text size, four existing
  health/navigation checks, automatic sharing with Settings pause, and permission
  denial followed by automatic startup after grant. Each class ran on a fresh
  isolated Android 17 emulator installation; no tests were skipped in these runs.
- The daily-summary workflow checks more than 100 same-day events, group counts,
  the wearable preview/chart, filtering, loading 40 then 80 unique records without
  losing the visible position, opening a saved fix on the map, day changes,
  family selection across recreation, and removal of the selected peer.
- Normal and large-text views were visually reviewed. Battery cards stack and
  navigation wraps at large text; controls and history remain scrollable. The
  fixture asserts secure window flags and renders its own synthetic Android view
  trees for previews, rather than disabling production screenshot protection.
  Preview renders are linked from the [selected design](design/dashboard-concepts/README.md).
- Debug APK SHA-256:
  `2e5550f7bc3ed7d80b6d0d1ed181b26a8f3df29fd6bec7a870c0f60d3fc1db63`.

Commands included:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
# Each class used a fresh synthetic installation on the isolated test emulator.
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.DailySummaryUiTest -e seniorlink.dashboardFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell settings put system font_scale 2.0
# Repeat DailySummaryUiTest, then restore font_scale to 1.0.
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.HealthOverviewUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.MonitoringUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.DefaultSharingPermissionTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
python3 scripts/verify-apk.py
git diff --check
```

No physical family device or wearable was used. This change adds no collection,
changes no background sampling interval, and preserves protocol 3, stored identity,
pairing and history. No release was published.

## Automatic background defaults and Settings controls — source build (13 September 2026)

- An approved phone connection now enables sharing/background receiving by default.
  Existing paired installations with no saved background choice adopt the default
  when opened. A stored Pause or permission-denial pause survives further
  connections and reopening. Optional collection settings remain unchanged.
- Dashboard Start/Resume/Pause/Enable controls are replaced by small Settings
  switches: **Sharing** on the sharing phone and **Receive in background** on
  caregivers. Pairing screens explain the default before approval. Granting the
  required Android permissions continues startup without a second tap.
- All **40 core and 59 Android JVM tests pass**. New policy tests cover both roles,
  no activation before approval, existing paired installations, and durable pauses
  made before or after pairing. Lint has zero errors and 17 warnings.
- **Six Android instrumentation tests pass** on an isolated Android 17 emulator:
  automatic sharing/check-in and Settings pause across reopening/additional peers;
  real notification-permission denial followed by grant and automatic startup;
  real iroh pairing rejection/approval; two service recovery tests; and automatic
  caregiver background delivery. Each class used a fresh synthetic installation
  so the default checks ran rather than skipping an already configured session.
- The caregiver test received a synthetic check-in over real iroh transport while
  its activity was stopped, collected no local caregiver events, and retained its
  Settings pause after recreation. Recovery tests verify deferred location and
  visible resumption, saved-session restoration, and that Pause prevents recovery.
- Debug and instrumentation APK builds, native ABI/16 KB alignment checks, and
  `git diff --check` pass. Debug APK SHA-256:
  `80cb1a1a504b93bee314466ed351161ce08392dbe7e3421b350f60c453058632`.

Commands included:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
# Each class ran separately on the isolated emulator with a fresh test installation.
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.DefaultSharingPermissionTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.MonitoringUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.ConnectionFlowUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.BackgroundRecoveryServiceTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.CaregiverBackgroundServiceTest -e seniorlink.caregiverFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
python3 scripts/verify-apk.py
git diff --check
```

These checks do not measure physical-device battery drain. Polling/collection
intervals and Android restart limits are unchanged from the background-recovery
source build below. Protocol 3, identity, pairing and stored history are preserved.
No release was published.

## Background recovery — source build (13 September 2026)

- Start sharing and Enable background updates persist local authorization for the
  selected role. The visible foreground service requests sticky recreation,
  recovers from boot/app replacement when permitted, and schedules a best-effort
  recovery job. Pause closes the collection gate and cancels recovery. Observed
  Android user stops suppress automatic recovery until visible reopening.
- All **40 core and 57 Android JVM tests pass**. New checks cover durable enable/
  Pause state, user-stop suppression across process recreation, location restart
  permission rules, a single caregiver receiver across screen/service handoffs,
  slower background polling, and network validation/blocking/handover/idle changes.
- **Eight distinct Android instrumentation tests pass** on an isolated Android 17
  emulator: two background-service tests, monitoring UI, phone-battery service,
  unavailable-wearable service, two native transport/storage tests, and caregiver
  background delivery. The caregiver test receives a synthetic check-in over real
  iroh discovery/transport with its activity stopped and verifies that it collects
  no local caregiver events. Its fixture must be explicitly selected on an
  isolated installation; it does not change a sharing installation's role.
- Runtime location checks verify that a fresh recovery without background location
  permission defers location, and visible reopening starts it without replacing
  the collection session. They do not establish physical location accuracy.
- Manual adb checks killed the app process without Force stop and observed a new
  foreground-service process with the screen closed, for both roles. Reboot/
  unlock recovery and Force stop followed by visible reopening were checked.
  Android Active apps Stop suppressed the recovery job; reinstalling the APK in
  place did not undo the persisted suppression.
- Forced **deep and light Doze** deferred the sharing transport while leaving the
  service active. Stepping into maintenance windows and exiting idle restored
  endpoint readiness. These checks used adb and state-only service diagnostics;
  they do not establish natural overnight timing or end-to-end delivery between
  two independently sleeping physical phones. An initial reboot harness race was
  corrected to wait for a changed kernel boot ID before testing post-boot state.
- Core/JVM tests, lint, debug and instrumentation APK builds pass. Lint has zero
  errors and 17 warnings, including the battery-exemption API's policy reminder.
  The exemption remains a user-operated Android dialog for this family check-in
  use case. All native ABIs and 16 KB ELF/ZIP alignment checks pass. Debug APK
  SHA-256: `e6a86ed676da13d0a29eec8f61c3786a4d6583af5affbc18363dd039dd53cf85`.

Commands included:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=family.seniorlink.BackgroundRecoveryServiceTest,family.seniorlink.MonitoringUiTest,family.seniorlink.PhoneBatteryServiceTest,family.seniorlink.WearableServiceTest,family.seniorlink.IrohDeviceTest
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=family.seniorlink.BackgroundRecoveryServiceTest
# The next command used a separate, isolated caregiver fixture on the test emulator.
adb -s emulator-5556 shell am instrument -w -r -e class family.seniorlink.CaregiverBackgroundServiceTest -e seniorlink.caregiverFixture true family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 shell dumpsys activity service family.seniorlink/.monitor.MonitorService
python3 scripts/verify-apk.py
git diff --check
```

No physical family phone or wearable was used. Manufacturer task-killing behavior,
Android 14/15-specific location recovery, natural overnight reliability and actual
battery drain remain device checks in [acceptance.md](acceptance.md). This change
does not alter protocol 3 or stored identity/history and does not publish a release.

## Release packaging — 0.1.8 (13 September 2026)

- Version 0.1.8 (version code 9) passes the core/Android JVM checks: 40 core and
  48 Android tests, with no failures. Debug and instrumentation APK builds pass;
  lint reports zero errors and 14 warnings.
- The final APK passes all six update-dialog/Settings checks on the Android 17
  emulator and all three dialog checks at 2× text size. The large-text prompt was
  visually checked and font scale restored to 1.0. Browser intents were intercepted
  using synthetic release data; physical-browser download behavior remains a
  device check.
- Downloaded the published 0.1.7 APK and verified its SHA-256 against both GitHub's
  release digest and its checksum manifest. Both APK signatures verify and have
  certificate SHA-256
  `7e4f9088dfb6e1a7175ed42dc7a9d1f32717a21d28165cead7b6adfa04cbc302`.
  All 12 bundled native libraries are byte-identical to that published APK.
- Native ABI and 16 KB ELF/ZIP alignment checks pass. Packaged six archive parts
  and reconstructed the APK with `scripts/unpack-pilot.py` in an isolated temporary
  directory. Its bytes match both the tested APK and the release asset. SHA-256:
  `7c6294c7e977261d3b491f8e75bfda452c0db030c1def6ab94a195e9b431c7c5`.

The update-link change does not alter sync protocol 3, consent, identity, pairing,
settings or history. Version 0.1.8 remains compatible with 0.1.7.

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
python3 scripts/verify-apk.py
adb -e install -r app/build/outputs/apk/debug/app-debug.apk
adb -e install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -e shell am instrument -w -r -e class family.seniorlink.UpdateUiTest,family.seniorlink.UpdateSettingsUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
adb -e shell settings put system font_scale 2.0
trap 'adb -e shell settings put system font_scale 1.0 >/dev/null' EXIT
adb -e shell am instrument -w -r -e class family.seniorlink.UpdateUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
python3 scripts/package-pilot.py
```

## Update prompt release-page link — source build (13 September 2026)

- The update prompt opens the GitHub page for the newest detected release,
  including published pilot prereleases. The button says **View release** and
  explains how to download the APK from Assets. The missing-browser fallback
  provides the same release-page link.
- All 48 Android JVM tests pass. All six update-dialog and Settings tests pass
  on the Android 17 emulator, including the exact browser URL after acceptance,
  dismissal and missing-browser fallback. Browser intents use synthetic release
  data and are intercepted; these checks do not download an APK.
- All three dialog tests also pass at 2× system font scale. The captured prompt
  was visually checked: the instructions and both buttons fit. Font scale was
  restored to 1.0 afterwards.
- Debug and instrumentation APK builds pass. Lint reports zero errors and 14
  warnings. Native ABI and 16 KB ELF/ZIP alignment checks pass.

```sh
. ./scripts/env.sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=family.seniorlink.UpdateUiTest,family.seniorlink.UpdateSettingsUiTest
python3 scripts/verify-apk.py
adb -e install -r app/build/outputs/apk/debug/app-debug.apk
adb -e install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -e shell settings put system font_scale 2.0
trap 'adb -e shell settings put system font_scale 1.0 >/dev/null' EXIT
adb -e shell am instrument -w -r -e class family.seniorlink.UpdateUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
git diff --check
```

## Release packaging — 0.1.7 (12 September 2026)

- Rechecked the core/Android JVM tests, lint and debug build using the commands
  below; all pass. The final APK is the same artifact used for the final Calm
  screen checks. Its SHA-256 is
  `9bec31235857e61428c48f9d12a8ae558f9bab3277b4cc5332d249cd0b1a93af`.
- Downloaded the published 0.1.6 APK, verified its release digest and signature,
  and compared certificates with 0.1.7. Both signatures verify and use certificate
  SHA-256 `7e4f9088dfb6e1a7175ed42dc7a9d1f32717a21d28165cead7b6adfa04cbc302`.
  All bundled native libraries are byte-identical to the verified 0.1.6 APK.
- Packaged six archive parts with `scripts/package-pilot.py`, reconstructed them
  with `scripts/unpack-pilot.py` in an isolated temporary directory, and verified
  byte equality with the tested APK and `dist/SHA256SUMS`. Signing material and
  full APKs remain ignored.

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
python3 scripts/verify-apk.py
python3 scripts/package-pilot.py
```

## Selected Calm design — 0.1.7 source build (12 September 2026)

- Implemented proposal 1 with the green app header, pink heart-rate chart, separate
  phone/watch battery cards and five bottom navigation destinations. Low battery,
  missing readings and recording times remain explicit. The family selection is
  shared between Updates and Wearable.
- All 40 core and 48 Android JVM tests pass. Debug and instrumentation APKs build;
  lint reports zero errors and 14 warnings. Native ABI and 16 KB ELF/ZIP alignment
  checks pass for all three supported ABIs.
- All 13 selected Android 17 / API 37.1 ARM64 emulator tests pass: four dashboard
  checks, five wearable UI checks, three update/Settings checks and the existing
  Start/check-in/background/Pause workflow. Navigation coverage reaches every tab,
  switches family members, retains selection across tabs and removes withdrawn
  peers' displayed readings.
- After the final shared family-selection change, all nine dashboard/wearable
  tests pass again. All four dashboard tests also pass at 2× system font scale,
  including every navigation destination and Settings access. Large-text captures
  were visually inspected: battery cards stack, navigation wraps into two rows,
  and content remains scrollable. The emulator's font scale was restored to 1.0.
- Normal-size captures use synthetic visible state and were visually inspected.
  The heart-rate chart and both battery cards fit above the navigation bar on the
  test emulator. Tests leave stored family data intact, and production screenshot
  protection remains enabled.

The design changes are included in the 0.1.7 pilot release.

Additional Calm UI commands performed after installing both APKs:

```sh
adb shell am instrument -w -r -e class family.seniorlink.HealthOverviewUiTest,family.seniorlink.WearableUiTest,family.seniorlink.UpdateSettingsUiTest,family.seniorlink.MonitoringUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
# Final family-selection check:
adb shell am instrument -w -r -e class family.seniorlink.HealthOverviewUiTest,family.seniorlink.WearableUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
# Large-text check:
adb shell settings put system font_scale 2.0
trap 'adb shell settings put system font_scale 1.0 >/dev/null' EXIT
adb shell am instrument -w -r -e class family.seniorlink.HealthOverviewUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
```

## Heart-rate graph and device batteries — 0.1.7 source build (12 September 2026)

- All 40 core and 48 Android JVM tests pass. Coverage includes phone battery
  validation and opt-in defaults, legacy settings/event decoding, durable receipt,
  independent source lookup despite a busy feed, expiry and consent/peer withdrawal.
  The sampler tests cover missing/invalid Android values, percentage conversion,
  cadence, Pause, withdrawal during a read and cancellation before publication.
- Graph tests cover receipt-time ordering, disconnected gaps, contact-loss summary
  intervals, replacement watches, separate family sources and caregiver isolation
  from local live values. Charts show saved pulse values, not an ECG.
- All 12 selected tests pass on the Android 17 / API 37.1 ARM64 emulator: three new
  dashboard checks, five wearable UI checks, the opt-in phone battery service,
  Start/check-in/background/Pause, and two native transport/Keystore checks. The
  native test delivers a synthetic phone battery event and wearable summary to two
  independent caregivers and rejects unapproved/revoked peers.
- All eight dashboard/wearable UI tests also pass at 2× system font scale.
  Synthetic captures at normal and large text sizes were visually inspected;
  battery cards stack at large sizes. Font scale was restored to 1.0 afterwards.
  Production screenshot protection remains enabled.
- Debug and instrumentation APKs build, lint has zero errors (14 warnings), and
  ABI plus 16 KB ELF/ZIP alignment checks pass for all three supported ABIs. The
  final APK was installed in place on the test emulator.

This is version code 8. Install it on **all paired
phones**: protocol 3 cannot synchronize with the published 0.1.6/protocol-2 pilot.
Existing settings, identity, pairing and event history remain readable. Phone
battery sharing stays off until explicitly enabled. Physical smartwatch battery
support, including Galaxy Fit3, and real-phone background/battery behavior remain
unverified; follow [the device checklist](acceptance.md#heart-rate-graph-and-batteries).

Commands performed:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=family.seniorlink.HealthOverviewUiTest,family.seniorlink.WearableUiTest,family.seniorlink.PhoneBatteryServiceTest,family.seniorlink.MonitoringUiTest,family.seniorlink.IrohDeviceTest
# After the final build, install both APKs and repeat the selected tests:
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r -e class family.seniorlink.HealthOverviewUiTest,family.seniorlink.WearableUiTest,family.seniorlink.PhoneBatteryServiceTest,family.seniorlink.MonitoringUiTest,family.seniorlink.IrohDeviceTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
# Large-text UI check; restore the emulator's original setting on exit:
adb shell settings put system font_scale 2.0
trap 'adb shell settings put system font_scale 1.0 >/dev/null' EXIT
adb shell am instrument -w -r -e class family.seniorlink.HealthOverviewUiTest,family.seniorlink.WearableUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
python3 scripts/verify-apk.py
git diff --check
```

## Direct Bluetooth wearable collection — 0.1.6

- 39 core and 37 Android unit tests pass. New coverage includes Fit3-shaped HR
  packets, every HR/PLX/BP optional-field combination and truncation, signed
  IEEE-11073 decimal floats and special values, contact loss, invalid quality
  indicators, normalized units, bounded summaries and protocol-2 validation.
- Simulated-peripheral collector tests cover known service/characteristic pairs,
  optional read failures, malformed notifications, reconnect with a fresh link,
  permission revocation, and discarding buffered data on Pause. Permission tests
  exercise Android 11 and Android 15 rules. SQLite tests cover durable wearable
  catch-up, busy-feed isolation, consent withdrawal, Telegram queue removal and
  replacement-device IDs without exposing Bluetooth addresses.
- Nine selected Android 17 / API 37.1 ARM64 emulator tests pass: five wearable UI
  checks, the connected-device service's unavailable-band/background/Pause flow,
  two native iroh/Keystore checks and the existing Start/check-in/background/Pause
  workflow. Real native encrypted connections deliver a synthetic wearable event
  independently to two caregivers and reject unapproved/revoked peers.
- All five wearable UI tests also pass at 2× font scale. Normal and large-text
  captures were visually inspected. They use synthetic data; production screenshot
  protection remains enabled. The emulator's font scale was restored afterwards.
- Debug and instrumentation APK builds and lint pass (zero errors). The APK's
  debug signing certificate matches the existing 0.1.5 APK. Native ABI and 16 KB
  ELF/ZIP alignment verification passes for ARM64, ARMv7 and x86-64.
- Reconstructed the 0.1.6 APK from six archive parts in an isolated directory.
  Its bytes and SHA-256 match the tested APK; `dist/SHA256SUMS` records the hash.

Update **all paired phones** to the protocol-2 build. Existing settings, identity,
pairing and history remain readable; no database reset or migration is needed.
Physical Fit3 service discovery, actual sensor readings, background reliability and battery impact have
**not** been verified: no physical band/phone was connected to this workspace.
Follow the [real-device checklist](wearables.md#fit3-expectations-and-verification).

Commands:

```sh
. ./scripts/env.sh
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
# Install both built APKs on the emulator, then:
adb shell am instrument -w -r -e class family.seniorlink.WearableUiTest,family.seniorlink.WearableServiceTest,family.seniorlink.IrohDeviceTest,family.seniorlink.MonitoringUiTest family.seniorlink.test/androidx.test.runner.AndroidJUnitRunner
python3 scripts/verify-apk.py
```

## Version and manual update checks in Settings — 0.1.5

- Core: 23 passing tests. Android unit tests: 28 passing tests. Update checks
  distinguish newer releases, successful checks without an update, and network,
  HTTP or invalid-response failures. Tests cover retrying, checking again after
  Later, duplicate taps during startup/manual checks, retained state and cancellation.
- Android 17 / API 37.1 ARM64 emulator: six Settings and update-dialog tests pass
  at normal and 2× font scale. The actual Settings screen shows version 0.1.5 and
  the check button in both roles. Tests verify checking/disabled state, failure
  feedback, retry, the existing download prompt, explicit approval and browser
  fallback. Result scenarios use synthetic responses and intercepted download
  intents; no future APK is downloaded or installed by tests.
- Settings captures at normal and large font sizes were visually inspected.
  Screenshots use synthetic visible state and leave stored settings/history intact;
  production screenshot protection remains enabled.
- Debug and instrumentation APK builds and lint pass. The version 0.1.5 APK
  (version code 6) matches the published 0.1.4 signing certificate. Native ABI,
  16 KB ELF/ZIP alignment and checksum-verified reconstruction from six archive
  parts pass. The update is installed on the Android 17 emulator.

No new collection permissions or storage migration are required. Physical-phone
verification remains outstanding.

## Location map — 0.1.4

- Core: 23 passing tests. Android unit tests: 23 passing tests. New SQLite
  checks verify that location history survives a busy mixed feed, uses fix time
  rather than receipt order, stays separate per source, expires and is removed
  with consent/peer withdrawal. A version-1 database migrates in place while
  preserving events, paired phones, cursors, Telegram jobs and sequence counters.
- Android 17 / API 37.1 ARM64 emulator with 16 KB pages: five location UI tests
  cover the embedded map, history selection, switching phones, an older-update
  link with matching sequence numbers on different phones, missing data, peer
  removal, background/resume and offline selection. Wi-Fi/mobile data settings
  are restored after the offline test. The selection workflow also passes at
  font scale 2.0; map controls wrap for large text.
- Visually inspected real raster tiles and the latest/previous selection markers
  using synthetic locations in Bratislava, plus the offline message and large
  text layout. Production screenshot protection remains enabled.
- Debug and instrumentation APKs build successfully. Lint has zero errors;
  APK signature and native ABI/16 KB ELF and ZIP alignment checks pass, including
  the new MapLibre native library on all three supported ABIs.
- Updated the AndroidX UI test dependencies to stable Espresso 3.7.0 and matching
  runner/rules to fix the old runner's removed InputManager reflection on Android 17.
  No collection permissions were added; caregiver maps use only received fixes.
- The 0.1.4 APK (version code 5) has the same signing certificate as the published
  0.1.3 APK. The unchanged iroh binaries match that release on all three ABIs.
  Reconstructed the APK from its six archive parts in an isolated directory and
  verified that its bytes and SHA-256 match the tested APK.

This build is installed on the Android 17 test emulator. Map tiles require internet
for uncached areas; saved coordinates and history remain available offline.
Physical-phone verification remains outstanding.

## Startup update check — 0.1.3

- Core: 23 passing tests. Android unit tests: 20 passing tests, including 11 new
  checks for semantic version ordering, published pilot prereleases, APK selection,
  trusted download URLs, HTTP/offline/timeout failures, bounded responses,
  cancellation, asynchronous startup and dismissal across activity recreation.
- Android 15 / API 35 ARM64 emulator: all four selected tests pass (three update
  prompt tests and the existing Start/check-in/Pause workflow). The update tests
  verify that only accepting opens the exact APK URL, Later dismisses, and a missing
  browser leaves a copyable download link. All three update tests also pass with
  Android's system font scale set to 2.0. Normal and large-font captures were
  inspected; the text fits and both actions remain accessible.
- Debug APK and instrumentation APK build successfully. Lint has zero errors and
  the same 17 existing warnings; native ABI and 16 KB alignment packaging checks pass.
- The 0.1.3 APK (version code 4) has the same signing certificate as the published
  0.1.2 APK. An in-place emulator update preserves settings, encrypted identity and
  synthetic check-in history; a new check-in uses the same permanent identity.
- Reconstructed the 0.1.3 APK from its five synced archive parts in a separate
  directory and verified that its bytes and SHA-256 match the tested APK.
- The public GitHub release list was reachable without authentication and contained
  the existing 0.1.0–0.1.2 pilot prereleases and their APK download assets. The newer
  version UI scenarios use synthetic releases and intercepted browser intents;
  they do not download or install a future release.

## Single-scan pairing — 0.1.2

- Core: 23 passing tests, including 16 connection tests with real Ed25519 signatures.
  Coverage includes matching codes, QR nonce commitments, signature/identity/request
  tampering, request pinning, host and caregiver rejection, late cancellation, expiry,
  lost replies, failed persistence, and revocation during a retry.
- Android unit tests: 9 passing tests, including offline decoding of the larger,
  temporary invitation QR, scanner configuration and the existing SQLite coverage.
- Android 15 / API 35 ARM64 emulator: the full 10-test suite passes. The native
  pairing test keeps synchronization on separate permanent endpoints, refuses access
  before approval, recovers after lost pairing responses, and receives a check-in
  after a single invitation. Existing sync, camera and monitoring tests also pass.
- The full UI connection test uses the production controllers on both sides and
  real iroh networking. It rejects one request, creates a fresh invitation, compares
  both displayed codes, rotates the sharing activity, then confirms and verifies
  both databases have the connection.
- A separate fresh caregiver-mode run passes scanner cancellation, invalid/legacy
  QR handling, camera denial, manual fallback and form recreation.
- Four pairing UI tests also pass with Android's system font scale set to 2.0,
  including the complete connection flow. Screenshots were inspected: the code
  stays on one line and the confirmation/rejection buttons remain separate.
  Captures use synthetic data and temporarily permit screenshots only in test code.
- Lint has zero errors (17 existing dependency/style/resource warnings). APK build,
  native ABI/16 KB alignment checks and APK signature verification pass.
- Native libraries were reused unchanged from the checksum-verified, checked-in
  0.1.1 pilot APK. The iroh dependency and native transport versions were not changed.
- Installed the published 0.1.1 APK, created a synthetic check-in and peer, then
  installed 0.1.2 in place. Settings, encrypted identity, paired phone and history
  survived; the updated app added another check-in using the same permanent identity.
- Reconstructed the 0.1.2 APK from its five archive parts in an isolated directory;
  its bytes and SHA-256 match the tested, originally signed APK.

The release APK uses the original pilot signing key. Its certificate matches the
published 0.1.0 and 0.1.1 APKs, allowing in-place installation without clearing data.
Signing material remains local and is not included in the repository or release.
Physical phone-to-phone optical scans, manufacturer-specific behavior and network
transitions still require the real-phone acceptance checklist.

## QR pairing update — 0.1.1

- Core: 7 passing tests, including shared scanned/pasted-code validation and rejection
  of self, unrelated and malformed codes.
- Android unit tests: 9 passing tests, including the bundled QR decoder reading
  the existing pairing-code format from a synthetic camera-luminance frame, and
  scanner options restricting decoding to QR without saving images.
- Android 15 / API 35 ARM64 emulator: all 6 instrumented tests pass. New tests
  cover scan result delivery, explicit approval, manual code edits resetting
  approval, cancellation, invalid/self QR, permission-denied recovery, draft
  restoration after recreation, and real camera preview shutdown on background/cancel.
- The pairing UI test also passes in a separate fresh caregiver-mode run:
  `:app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=family.seniorlink.PairingUiTest -Pandroid.testInstrumentationRunnerArguments.pairingRole=CAREGIVER`.
- The caregiver cold-start run exposed a Compose slot-table failure. Loading,
  role setup and main content now use explicit branches instead of early returns
  from an inline composable; both role workflows pass after that change.
- Manually exercised the actual Android Camera prompt: deny returns to the form
  with settings/manual fallback; retry and allow opens the embedded scanner.
- Verified APK ABI/alignment packaging and signature. The signing certificate is
  identical to the published 0.1.0 APK.
- Installed 0.1.0 on the emulator, chose a role, seeded a synthetic peer/check-in,
  then installed 0.1.1 in place. Settings, encrypted identity, public pairing code,
  peer and history survived without uninstalling.
- Reconstructed the 0.1.1 APK from its synced parts in a separate directory and
  verified its checksum. Invalid manifests, a missing part and checksum mismatch
  are rejected.

UI tests inject synthetic scan results; the decoder and actual camera lifecycle
are tested separately. Optical phone-to-phone QR capture, camera behavior on
physical family phones, low-light performance, and landscape/large-font usability
remain on the real-phone acceptance checklist. The APK and checksum are available
in the [v0.1.1 prerelease](https://github.com/Horkyze/SeniorLink/releases/tag/v0.1.1).

## Initial 0.1.0 pilot — build and automated checks

Environment: Apple Silicon macOS, JDK 21, Android SDK 35, Rust 1.94.0 and NDK
28.2.13676358. Native libraries built for ARM64, ARMv7 and x86-64.

- `:core:test`: 6 passing tests.
- `:app:testDebugUnitTest`: 7 passing Android SQLite/Robolectric tests.
- `:app:connectedDebugAndroidTest`: 4 passing tests on an Android 15 / API 35
  ARM64 emulator with 4 KB pages.
- `:app:lintDebug`: zero errors. Remaining warnings are newer dependency-version
  suggestions and optional Kotlin extension-style suggestions.
- `scripts/verify-apk.py`: all required ABIs and both native libraries present;
  16 KB ELF alignment for 64-bit libraries; 16 KB APK entry alignment;
  no bundled desktop native resources.
- Android `apksigner verify`: APK signature verified.
- Reconstructed the APK from the five synced archive parts in a separate directory;
  its bytes and SHA-256 match the tested APK. A missing archive part is rejected.

The on-device tests cover native FFI initialization, real QUIC streams, public-key-only
discovery using public iroh infrastructure, independent history for two caregivers,
restart/deduplication behavior, rejection of unapproved/revoked identities, encrypted
Keystore-backed storage, and the real UI/foreground-service check-in and pause flow.

## Manual emulator workflows

On the same emulator, using only synthetic data:

- Installed and launched the APK through Android's normal application entry point.
- Configured unlock, location and selected-sender SMS through the UI.
- Injected an SMS from allowed sender `12345` and one from unapproved sender `99999`.
  Only the allowed sender was stored, with a null body while body sharing was off.
- Injected an Android network-provider location (`50.08, 14.43`, accuracy 12 m).
  The actual service callback saved the coordinates and accuracy.
- Enabled the emulator's keyguard, locked the screen, and dismissed keyguard.
  Verified an `UNLOCK` event in the on-device database. This caught and fixed the
  registration flag issue where a non-exported receiver missed SystemUI broadcasts.
- Paused sharing through the UI, injected another allowed-sender SMS, and verified
  that no additional event was collected.
- Restored the emulator's temporary keyguard and mock-provider settings.

## Not established by these checks

- No physical family phones were attached. Manufacturer-specific battery behavior,
  overnight reliability, mobile-network transitions, ARMv7/x86-64 runtime behavior,
  and operation on a 16 KB-page device still need the acceptance checklist.
- Telegram has no supplied credentials, so no real bot/channel message was sent.
  Use the app's explicit test button after entering credentials on the sharing phone.
- No claim of guaranteed unlock capture, instant delivery, emergency detection,
  medical reliability, or complete filtering of sensitive SMS content.

The delivered APK is a debug-signed pilot. Production signing/key stewardship and
long-term deployment validation remain separate from this initial working build.
