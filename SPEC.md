# SpectielView by Spectrix — product spec v0.1

Named 2026-12-27 by Airen: app **SpectielView**, brand **Spectrix** — both his
own coined words ("Spectiel" created by him on the spot that evening).
Clean-room product: no Facebook/Messenger/Meta branding,
code, assets, protocols, or contact graph. Not named "Muse" (would imply an
official Meta app).

## What it is

A Messenger-style calling app where contacts can be humans, AI agents, devices,
or rooms. Its defining flow: call an AI agent contact, tap Share Screen, and the
agent sees your screen (with permission, visibly, stop-anytime) while you talk —
so it can guide you by what is actually on your screen.

First agent contact: Muse. First user: Airen.

## Why it can actually be built

The hard transport problem is already solved by open source:

| Piece | Source | License | Reuse or build |
|---|---|---|---|
| Call rooms, participants, mic/camera/screen tracks | LiveKit server + SDKs (WebRTC SFU) | Apache-2.0 | Reuse |
| AI agent as a room participant (ears/brain/voice loop) | LiveKit Agents or Pipecat | Apache-2.0 / BSD-2-Clause | Reuse |
| Screen capture on Android | MediaProjection + foreground service | Android platform | Build (thin) |
| Speech in/out for the prototype | On-device STT/TTS first | Platform | Reuse |
| The Muse bridge — sampled screen frames to Muse, guidance back as voice/text | Ours | Ours | **Build — this is the product** |
| Contacts/presence model (Human / AI / Device / Room + capability chips) | On LiveKit participant identity + metadata | Ours | Build |
| All UI (contacts, AI permission card, call screen, sharing state) | Original, per DESIGN_NAME_BRIEF.md | Ours | Build |

Design lesson taken from public Gemini Live API docs: the AI does not need
30 fps video. Audio plus ~1 frame/second screen sampling (and a full-quality
freeze frame on demand) is enough for guided help, and far cheaper on battery
and bandwidth.

Honest constraint: in the MVP, "Muse in the room" is Muse through Airen's own
Muse environment bridge — there is no public Muse API making Muse a LiveKit
participant off the shelf. The bridge worker is the part we create.

## MVP ladder (each step is a working program, not a slide)

- **M0 — Paper product (started).** This spec + design/name brief. Next in M0:
  repo skeleton with ownership pack (README credit, AUTHORS, NOTICE,
  CITATION.cff, license decision) — free, no spend.
- **M1 — Two in a room.** Android app joins a LiveKit room and publishes mic;
  a second participant (PC browser) joins; two-way audio works end to end.
  Proves transport on Airen's actual phone.
- **M2 — Screen on.** App publishes a MediaProjection screen track; the PC side
  watches Airen's screen live; Freeze Frame captures a full-quality still.
- **M3 — Agent in the room.** An agent worker joins as a contact, samples the
  screen at ~1 fps, sends frames to the Muse bridge, and Muse's guidance
  returns as voice in the room (and text in chat). First real "Muse sees my
  screen while we talk" moment.
- **M4 — Contacts & permissions.** Contact list with Human / AI / Device / Room
  types, AI agent permission card (what it can see, memory on/off, session
  expiry), presence, and the one-tap flow: Call -> Share Screen -> guided help.
- **M5 — Product polish.** Name picked + trademark/store clearance check, icon,
  onboarding, privacy policy, public repo release with Zenodo DOI, license
  finalised. Store questions (if ever) come after this, not before.

## Permission & privacy rules (from the brief, non-negotiable)

- Sharing is session-based and explicit; a visible "your screen is being
  shared with <contact>" state with Pause and Stop at all times.
- No recording by default.
- Android secure screens (banking, password fields) stay black by system design.
- If a cloud AI sees the screen, the stream is readable where it is processed —
  the UI says so in plain words before sharing starts.

## Cost posture

M1–M3 run at $0: LiveKit Cloud free tier for the prototype, or the self-hosted
open-source server later. Nothing is spent without Airen's specific approval.

## Open decisions for Airen

1. Name/design direction: DECIDED 2026-12-27 — brand Spectrix, app SpectielView.
2. MVP contacts: just Airen + Muse agent + PC (recommended), or family humans
   from the start?
3. License direction for the code when it goes public (provenance discussion
   2026-12-27): permissive vs copyleft vs source-available. Decide before M5;
   the ownership pack works under any of them.
