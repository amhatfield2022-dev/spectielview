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
- Next after M1: LiveKit Cloud free-tier signup (needs Airen present — key
  acceptance), then the M1 live voice test, then M2 screen track.
