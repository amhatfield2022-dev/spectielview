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
- M1 (in flight): app skeleton with the four approved screens; LiveKit wired
  but no server yet — the app opens to Contacts and every screen works
  server-free. First live test (Airen's pick, Muse's recommendation):
  phone + PC in one room, two-way voice.
- Next after M1: LiveKit Cloud free-tier signup (needs Airen present — key
  acceptance), then the M1 live voice test, then M2 screen track.
