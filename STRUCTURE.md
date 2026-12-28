# STRUCTURE.md — SpectielView, the plain-words map

Kept current after every stage. Read this second (after AGENTS.md).

## What the app is

SpectielView (brand: Spectrix) is a calling app where contacts can be people,
AI agents, devices, or rooms. Its defining flow: call an AI contact, tap
Share Screen, and the agent sees your screen — with permission, visibly, and
stoppable at any time — while you talk. First user: Airen. First AI contact:
Muse. Full product spec: SPEC.md. Design contract: DESIGN_NAME_BRIEF.md +
the approved previews in assets/design-previews/.

## How the parts fit

- **android/** — the Android app (Kotlin + Jetpack Compose).
  - `screens/` — one file per screen (Contacts, Call, Permissions, Settings).
  - `shared/` — pieces used on many screens, one copy each (glass card, chip,
    toggle row, call controls, eye mark).
  - `data/` — the only place that saves and loads (server settings,
    permissions, contacts).
  - Call transport is LiveKit (open source, Apache-2.0): rooms that people,
    devices, and AI agents join as participants. Screen capture uses Android
    MediaProjection. The Muse bridge (screen frames to Muse, guidance back
    as voice/text) is our own piece, built at M3.
- **assets/** — the brand: locked Spectrix logo, brand emblem, SpectielView
  app icon, and every logo/design round, including Airen's own references.
- **Root docs** — SPEC.md (what we're building, MVP ladder M0–M5),
  DESIGN_NAME_BRIEF.md (name + design + logo state), README / AUTHORS /
  NOTICE / CITATION.cff / PROVENANCE.md (the ownership pack), AGENTS.md
  (the rules + registries).

## Where we are

- M0 paper product: DONE (spec, brief, ownership pack, public GitHub repo
  github.com/amhatfield2022-dev/spectielview, release v0.1.0).
- Brand: Spectrix logo LOCKED 2026-12-27; SpectielView app icon DECIDED
  (glass S + orbit + eye).
- Design: four screens approved (Contacts, Call, AI permissions, Share
  confirmation).
- M1: DONE 2026-12-28. App skeleton built and verified: `SpectielView1.apk`
  (package com.spectrix.spectielview, 0.1.0-m1, code 1; SHA-256 in
  android/BUILD_NOTES.md). Opens straight to Contacts; all four approved
  screens work server-free; LiveKit SDK declared, room object created but
  never connected; permissions and server settings persist via data/.
  Build note: this sandbox blocks Gradle's daemon socket, so the APK is
  produced by a manual aapt2 + kotlinc + d8 pipeline (android/build-apk.sh +
  android/build-manual/) mirroring the Jarvis project's; on a normal
  machine `gradle assembleDebug` does the same job.
  File-size note (rule 5): screens/CallScreen.kt is 316 lines, 16 over the
  ~300 target — the share-confirmation card was already split into its own
  file (ShareConfirmCard.kt, 114 lines); what remains is the call-state
  machine, banner, caption card, and five-button control row of a single
  screen, kept together as one job. All other files are ≤258 lines.
  First live test (Airen's pick, Muse's recommendation): phone + PC in
  one room, two-way voice.
- M1-live: DONE 2026-12-28 (build side). `SpectielView3.apk` (0.2.0-m1live,
  code 3; SHA-256 in android/BUILD_NOTES.md). Airen's LiveKit Cloud project
  exists (free tier); when the server URL + token are saved in Settings,
  entering the call screen now connects for real — microphone permission
  asked in the plain Android flow, mic published, Connecting… → Connected
  with a timer that counts from the actual connect, Mic toggles the real
  microphone, End disconnects back to Contacts, and a failed connect shows
  a plain-words Broken state with Try again / Back to Contacts instead of
  crashing or hanging. No server saved = the exact M1 preview behaviour.
  The connection itself lives in livekit/CallEngine.kt as a CallSession
  class (the M1 create-only stub is gone). Also folded in from Airen's v2
  phone screenshots: capability chips and type badges can no longer wrap
  letter-by-letter (single-line chip text + FlowRow chip rows), and the
  Settings About version is read from the package, never hardcoded.
  File-size note (rule 5): screens/CallScreen.kt is now 464 lines — it
  grew because one screen now carries two modes (server-free preview and
  the real connection) with four live states (connecting, connected,
  broken, permission-denied) on top of the sharing states; it is still one
  job — the call screen — and the share card stays split out. All other
  files are ≤270 lines.
- Next: Airen's phone test of v3, then the first live voice test (phone +
  PC in one room, two-way voice) against his LiveKit Cloud project, then
  M2 screen track.
