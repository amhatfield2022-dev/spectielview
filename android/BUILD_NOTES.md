# BUILD_NOTES.md — SpectielView M1 build record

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
