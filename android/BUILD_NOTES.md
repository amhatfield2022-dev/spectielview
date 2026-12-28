# BUILD_NOTES.md — SpectielView M1 build record

## v3 — SpectielView3.apk (M1-live: real LiveKit connection)

- **APK:** `~/workspace/muse-call/SpectielView3.apk` (bare filename)
- **SHA-256:** `f8d3642363226aa2259b58c728c378f51544199aef41f8a48feee25bf1672bb6`
- **Badging (aapt2 dump badging on the delivered file):** package
  `com.spectrix.spectielview`, versionCode 3, versionName `0.2.0-m1live`,
  minSdk 26, targetSdk 35; RECORD_AUDIO among the merged permissions;
  launchable activity MainActivity. `apksigner verify` passes (same local
  debug key as v1/v2; SpectielView1/2.apk left untouched on disk).
- **What changed:**
  - `livekit/CallEngine.kt` rewritten: the M1 stub object is now a
    `CallSession` class (162 lines) owning a LiveKit Room + coroutine scope.
    `start(url, token)` connects and publishes the microphone
    (`setMicrophoneEnabled(true)`); connection outcome is exposed as
    StateFlows (`phase` Idle/Connecting/Connected/Failed, `failureReason`,
    `micEnabled`, `connectedAtMillis`). Room events are watched:
    FailedToConnect and an unexpected Disconnected land in Failed with a
    plain-words reason; Reconnecting/Reconnected map back to
    Connecting/Connected. `setMic()` toggles the real microphone;
    `end()` disconnects. Nothing throws to the UI.
  - `screens/CallScreen.kt` is driven by that real state when a server is
    saved: entering the screen requests RECORD_AUDIO (plain Android flow);
    denied → a plain-words "Microphone permission needed" state with a
    Try again button, never a crash. Connecting… → Connected (green chip),
    timer counts from `connectedAtMillis` (the actual connect moment).
    Mic toggles the real mic while connected. End disconnects (plus a
    DisposableEffect safety disconnect on leaving the screen) and returns
    to Contacts. Connect failure → Broken banner with the plain-words
    reason + Try again / Back to Contacts. With NO server saved the screen
    is byte-for-byte the M1 preview behaviour ("Not connected to a server
    yet", local toggles, counting timer). Share Screen keeps its M1 local
    confirmation/banner behaviour (real screen track is M2).
  - MainActivity: the M1 "warm up the engine" stub on Call Muse is gone;
    the Call screen receives the SettingsStore and drives everything.
  - Queued v2 phone flaws fixed: (a) `shared/Components.kt` InfoChip and
    TypeBadge text is now single-line (`maxLines = 1, softWrap = false`)
    and the Contacts chip rows are FlowRows, so "Can see screen", "Video"
    and "Room" can no longer stack letter-by-letter — a chip that doesn't
    fit moves down whole. (b) Settings About reads the version from the
    package (`PackageManager.getPackageInfo().versionName`) — it shows
    0.2.0-m1live, and can never go stale again. The stale Settings line
    "real calls come in the next build step" now says calls connect for
    real.
  - No server URL, token, or key exists anywhere in the source tree
    (grep-verified); Settings fields remain their only home. The repo also
    gained a `private/` .gitignore entry this stage.
- **Verification evidence (static, on the delivered APK):**
  - Build guard fired green during the build ("guard ok: app R class
    present in dex") — the v2 R-class lesson held.
  - All 3 dexes parse cleanly under dexdump; 26,846 classes defined with
    zero duplicates (v2: 26,829). All 13 R outer + 46 R inner classes
    defined, including `com.spectrix.spectielview.R$drawable`.
  - LiveKit connect classes present (Room, LiveKit, RoomEvent$FailedToConnect,
    CallSession, CallPhase). Bytecode audit of the compiled CallSession
    (javap): `LiveKit.create` → `Room.connect(url, token, ConnectOptions)`
    → `LocalParticipant.setMicrophoneEnabled(true)` in start; setMic calls
    setMicrophoneEnabled; end calls Room.disconnect.
  - Launch path re-audited: MainActivity → Contacts touches no LiveKit code
    (CallSession is only constructed when the Call screen opens, and its
    constructor creates no Room; LiveKit.create runs only inside start(),
    which runs only after the user enters a call with a server saved and
    grants the microphone permission).
  - Connect path audited in code end to end: permission check/request →
    session.start → Connecting → (connect + mic publish) → Connected /
    Failed-with-reason → End/dispose disconnects.
  - Build note: the full pipeline run took ~19 minutes wall-clock this
    time (vs ~8 for v2) because the machine was shared with Jarvis builds;
    d8 is the long pole under contention. No pipeline changes resulted.
- **What is NOT proven:** still no Android emulator in this machine's SDK,
  so no instrumented launch or live call was possible here. Whether the
  connect actually completes against Airen's LiveKit Cloud project, whether
  the saved token is accepted, and real two-way audio are **phone-only**
  checks — the agreed first live test (phone + PC, same room, voice both
  ways) decides them. Non-Muse contacts (Wife / Living Room PC / Family
  Room) still show the preview snackbar: the saved token is a single room
  token for the Muse call flow, and per-contact rooms were out of this
  stage's frozen scope.

## M1 LAUNCH FAILURE (v1) — root cause found and fixed in v2

**Failure (reported by Airen from his phone, 2026-12-28):** SpectielView1.apk
installed fine and showed in the app list, but every tap to open it showed
the launch zoom and immediately closed again. Deterministic, every tap.
No logcat was available; the diagnosis below is from the built APK itself.

**Root cause — every R class was missing from the dex (pipeline bug, not app
code).** `build-apk.sh` generated the R sources (aapt2 `--java` for the app,
`gen_lib_r.py` for the libraries — 13 R.java files) and fed them to the
embeddable Kotlin compiler along with the app sources. K2JVMCompiler only
*reads* .java files for symbol resolution; it emits **no bytecode** for them
(Gradle normally pairs it with a javac step — this pipeline had none, and no
javac step existed anywhere in the script). Result, verified on the shipped
v1 APK: 26,770 classes across classes/classes2/classes3.dex, and **zero** R
classes among them — no `com.spectrix.spectielview.R`, no library R either.

**Why it killed the launch:** the first screen is Contacts, and
`ContactsScreen.kt` draws the header eye mark with
`painterResource(R.drawable.eye_mark)`. The first composition therefore
touched `com.spectrix.spectielview.R$drawable` → `NoClassDefFoundError`
before the first frame — window opens, app dies, every time. (Library code
would have hit the same wall next: e.g. Compose UI's own `R$id` view tags.)

**Suspects checked and cleared on the v1 APK (evidence, not vibes):**
multi-dex present and correct (3 dexes, MainActivity in classes2.dex, fine
at minSdk 26 native multidex); all three dexes parse cleanly end-to-end
under dexdump; no duplicate class definitions across dexes; MainActivity,
ComponentActivity, Compose runtime, kotlin-stdlib, lifecycle, savedstate,
LiveKit classes all present; manifest valid for targetSdk 35 (theme
`Theme.SpectielView` resolves to a platform parent, activity name matches);
native libs Stored uncompressed and zipalign-verified page-aligned
(manifest leaves extractNativeLibs at its default false); no Application
class and no ContentProvider in the manifest, so no provider/startup init
runs at launch; CallEngine/LiveKit is not touched on the launch path.
A constant-pool scan of every packaged jar confirmed the complete set of
referenced R packages (app + androidx.activity, compose.foundation,
compose.material3, compose.ui, compose.ui.graphics, core,
customview.poolingcontainer, lifecycle.runtime, lifecycle.viewmodel,
savedstate, startup) — exactly the set gen_lib_r.py had generated sources
for. The generation was right; the compilation to bytecode never happened.

**Fix (in `build-apk.sh`, committed):**
1. New pipeline step: the generated R sources are compiled with
   `javac --release 17` into `r-classes.jar`, placed FIRST in the d8 inputs.
2. New build guard: after d8, the build FAILS unless
   `Lcom/spectrix/spectielview/R$drawable;` is present in the dex output.
3. Version bumped to versionCode 2 / versionName `0.1.1-m1fix`
   (also updated in `app/build.gradle.kts`).

## v2 — SpectielView2.apk (the fix build)

- **APK:** `~/workspace/muse-call/SpectielView2.apk` (bare filename)
- **SHA-256:** `aa19860e4b904aae6b3d5abf5addb318079c29ab668b3bd778f0fcba965e3cf2`
- **Badging (aapt2 dump badging on the delivered file):** package
  `com.spectrix.spectielview`, versionCode 2, versionName `0.1.1-m1fix`,
  minSdk 26, targetSdk 35. `apksigner verify` passes on the delivered file
  (same local debug key as v1; SpectielView1.apk left untouched on disk).
- **Verification evidence (static, on the delivered APK):**
  - All 3 dex files the build produced are inside the APK, byte-size
    identical to the d8 output; all parse cleanly under dexdump.
  - 26,829 classes defined (v1: 26,770). All 13 R outer classes and 47 R
    inner classes are now defined, including
    `com.spectrix.spectielview.R$drawable`.
  - R field VALUES match the packaged resources: `R$drawable.eye_mark =
    0x7f040000` = `drawable/eye_mark` in resources.arsc; Compose UI's
    `R$id.androidx_compose_ui_view_composition_context = 0x7f050026` =
    packaged id. Zero duplicate classes across the dex set.
  - MainActivity, ComponentActivity, Compose Recomposer/AndroidComposeView,
    kotlin-stdlib, InitializationProvider all findable in the dex set.
  - Launch path re-audited end to end (Application → MainActivity.onCreate
    → SettingsStore/PermissionsStore (SharedPreferences only) → setContent
    → SpectielViewTheme → ContactsScreen first composition): every class
    and resource that path touches is now present in the package; nothing
    loads LiveKit/WebRTC native code before the first frame.
- **What is NOT proven:** no Android emulator exists in this machine's SDK
  (no emulator binary, no system-images, no AVDs — checked), so no
  instrumented launch was possible here. The launch itself is proven only
  by the static evidence above; **Airen's phone is still the deciding
  test.** If v2 still fails to open, the next step is a logcat capture —
  do not guess-ship a v3.

## v1 record (superseded — kept for the failure history above)

## Deliverable

- **APK:** `~/workspace/muse-call/SpectielView1.apk` (bare filename, per AGENTS.md)
- **SHA-256:** `359639ec2e8825985d87b19ccddaa54550829d6b5ea8e7be1727c9485549016a`
- **Size:** 58,770,724 bytes (~57 MB — includes LiveKit/WebRTC native libraries
  for all ABIs, unshrunk debug build)
- **Badging (aapt2 dump badging, verified):**
  - package `com.spectrix.spectielview`
  - versionName `0.1.0-m1`, versionCode `1`
  - minSdk 26, targetSdk 35, compileSdk 35
  - launchable activity `com.spectrix.spectielview.MainActivity`, label "SpectielView"
  - permissions: INTERNET, RECORD_AUDIO, CAMERA, ACCESS_NETWORK_STATE,
    BLUETOOTH, FOREGROUND_SERVICE, FOREGROUND_SERVICE_MEDIA_PROJECTION,
    MODIFY_AUDIO_SETTINGS (app-declared + merged from library manifests)
- **Signing:** debug key only (`android/signing/debug.keystore`, generated
  locally, git-ignored). The Jarvis signing keystore was never touched.
  `apksigner verify` passes.
- **Launch path audit (in code):** `MainActivity` initialises
  `route = Route.Contacts` — the app opens straight to the Contacts screen,
  no tap needed. Every screen works with no server configured; where a real
  call would start, the UI shows the plain-words "Not connected to a server
  yet" state instead.

## How it was built (and why not plain Gradle)

This sandbox blocks Gradle's client↔daemon localhost socket, and its egress
proxy breaks Java HTTP clients (Maven/Gradle downloads fail; curl works).
So the build mirrors the Jarvis project's proven manual pipeline:

1. `build-manual/resolve.py` — a small curl-based Maven resolver
   (Gradle-style highest-version conflict resolution, multiplatform variant
   collapse foo → foo-android/foo-jvm, POM packaging honoured, JitPack for
   LiveKit's `com.github.*` deps). Output: `build-manual/deps/` +
   `build-manual/deps-list.txt` (74 artifacts).
2. `build-apk.sh` — aapt2 compile/link of app + library resources
   (library permissions merged into the manifest), library R classes
   regenerated with final ids by `build-manual/gen_lib_r.py`, Kotlin
   compiled with the embeddable Kotlin 2.0.20 compiler + embeddable Compose
   compiler plugin (the standalone kotlinc's plugin API mismatches in this
   toolchain), duplicate classes across old ktx jars removed by
   `build-manual/dedupe_jars.py`, then d8, zipalign, apksigner.

On a normal machine, `gradle assembleDebug` in this directory builds the
same app from the committed Gradle files; the manual pipeline is only a
sandbox workaround. Full clean rebuild from committed sources:
`python3 build-manual/resolve.py && ./build-apk.sh` (~8 minutes here).

## What is UI shell vs functional (M1 scope)

Functional:
- Navigation Contacts → Muse → Permissions → Call Muse → Call screen;
  bottom tabs Contacts/Calls/Settings.
- Permissions screen toggles + sharing-mode choice persist via
  `data/PermissionsStore.kt` (registry keys); server URL/token persist via
  `data/SettingsStore.kt` (registry keys `server_url`/`server_token`).
- Share Screen opens the share-confirmation card; "Not now" dismisses;
  "Start sharing" flips the call banner to the sharing state; Pause/Stop
  sharing states work. Mic/Camera buttons toggle their local state.
- LiveKit Android SDK 2.10.0 is a declared dependency and `livekit/CallEngine.kt`
  creates/releases a Room object when a server is configured — it never
  connects in M1.

UI shell only (no real media yet, by design):
- No real call audio/video, no MediaProjection capture (M2), no Muse
  bridge (M3). Non-Muse Call buttons and the Call Muse button (when no
  server is set) show "Not connected to a server yet — add one in Settings".
- Call timer, caption card text, and presence labels are static samples
  matching the approved previews.
