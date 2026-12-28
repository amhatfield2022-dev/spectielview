# AGENTS.md — SpectielView working rules (read FIRST, every build)

SpectielView by Spectrix. Mission Clean Up method adopted from day one
(Airen's direction, 2026-12-27): this app stays organized as it grows —
no retrofit later. These rules bind every builder on this project.

## The six rules (SpectielView terms)

1. **Screens in screens.** One file per screen under `android/app/src/main/java/com/spectrix/spectielview/screens/` — Contacts, Call, Permissions, Settings each get their own file. A screen's file holds only that screen.
2. **Shared pieces in shared.** Anything used on more than one screen (glass card, chip, toggle row, call buttons, eye mark) lives ONCE in `shared/` and is used everywhere. Never copy-paste a piece into a second screen.
3. **Saving/loading in data.** All persistence (server URL/token, permission choices, contacts) lives in `data/` only. Screens never touch storage directly.
4. **One job per file.** A file does one thing. If it starts doing two, split it.
5. **~300 lines is the target** for new files. Over is recorded in STRUCTURE.md with the reason, never silently grown.
6. **Before writing anything new, check if it already exists** — search the tree and the registries below first. Duplication is this project's named enemy.

## Registries (single source of truth — check before adding, allocate before building)

- **Routes:** `contacts` (start), `permissions`, `call`, `settings`. New route = new line here first.
- **Storage keys (data/):** `server_url`, `server_token`, `perm_see_screen`, `perm_speak`, `perm_remember`, `perm_tools`, `sharing_mode`. New key = new line here first.
- **Design tokens:** bg `#FFFFFF` / glass white surfaces; text dark `#0B2239`; accent cyan `#19BFFF`-family (match approved previews); success green; danger red (End button only). New token = new line here first.
- **Brand assets (canonical copies, never redraw):** `assets/spectrix-logo-final.webp` (locked logo), `assets/spectrix-brand-emblem.webp` (brand mark), `assets/spectielview-app-icon.webp` (app icon), design previews in `assets/design-previews/` (approved screens are the contract).
- **Names:** app SpectielView; brand Spectrix; contacts typed Human / AI / Device / Room. No other spellings.

## Working discipline

- **Save points:** git commit before and after each stage; a stage ends green (build + checks pass) before the next starts. Scope is frozen per stage — unrelated items queue in SPEC.md notes, not into the running stage.
- **Parallel lanes, not parallel chaos:** when work splits, each lane owns exclusive files, registry values are pre-allocated per lane in the lane brief, a handoff counts only when pre-verified (green build + checks in the lane's own copy), and integration is mechanical assembly in Muse's set order.
- **Visual contract:** the approved design previews govern look AND interaction. No visual change without Airen's approval; motion previews for animations.
- **Hard gates:** nothing spent without Airen's specific approval; signups and API keys are brought to Airen for acceptance; keys never in chat, never committed.
- **APK delivery:** bare filename only (e.g. `SpectielView1.apk`); version inside the package matches the filename and handover.
- Keep STRUCTURE.md current after every stage — it is the plain-words map every builder reads second.
