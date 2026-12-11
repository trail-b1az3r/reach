# Changes from the original checkout

This is a modified ReachFly cheat client branded as **OptiFine (Custom)**. The OptiFine name is a display label applied to a client that retains cheat features; it does not turn the code into an optimization mod. It is not official OptiFine, provides no OptiFine optimizations, and is not guaranteed to be undetectable. The internal mod ID remains `reachfly`.

## Comparison baseline

This comparison uses local Git HEAD **`4d5c3d8808f88af6a8885bd7ecb1a2f7fd7bec7e`** as the original checkout. It does not claim comparison against the latest online upstream branch. The original checkout remote is retained as `upstream` at `https://github.com/trail-b1az3r/reach`; `origin` is the personal fork at `https://github.com/bavuong2005/reach`. Retained source metadata points to `https://github.com/minerofthesoal/reach`.

Changes described here belong to the custom branch `feat/26.3-client-rework`. They are proposed for review, not merged upstream work or official upstream releases.

## Compatibility and packaging

| Setting | Baseline checkout | Current custom build |
|---|---|---|
| Mod version | 2.3.1 | 2.3.6 |
| Default Minecraft target | 26.2 | 26.3 |
| Declared Minecraft range | `>=26.2 <26.4` | `>=26.3 <26.4` |
| Fabric API | 0.161.0+26.2 | 0.164.0+26.3 |
| Loader property | 0.19.5 | 0.19.5 |
| Loader minimum in metadata | 0.19.3 | 0.19.5 |
| Java build target | 25 | 25 |
| Java minimum in metadata | 21 | 25 |
| Archive prefix | f1sch-client | OptiFine-Custom |
| Display name | f1sch client | OptiFine (Custom) |
| Internal ID | reachfly | reachfly |

The baseline already contained a 26.2/26.3 compatibility helper and build-selection logic. This work changes the default target, aligns metadata and fixes specific 26.3 input behavior; it is not a complete port written from scratch. Display branding adds no OptiFine rendering optimizations. Attribution and license remain intact.

## Functional changes

### Input and menu

- Replace hard-coded legacy mouse-left and Enter/Esc codes with Minecraft input constants in ConfigScreen and ItemGiveScreen.
- Add Player > Unbind hotkeys, preserving the menu binding and saving unassigned feature keys.
- Reject non-finite numeric input, accept a decimal comma and use locale-independent numeric formatting.

### Freecam replacement

- Replace the old approach that moved the actual player and restored its position with a separate local camera entity.
- Route mouse look to that camera; suppress player movement input and mouse attack/break/use while active.
- Restore the previous perspective on exit; reset on connection/player/world changes, death and spectator state.
- Move Freecam to Render outside the PRO gate; prevent automatic activation from disk.
- Cancel coordinate navigation when entering Freecam and pause other feature handlers.
- Correct sideways camera movement direction.

### Coordinate flight replacement

- Replace the old steering/automatic block-breaking routine with bounded straight-line movement and arrival slowdown.
- Use exact configured coordinates, validate dimension height/world border and reject non-finite values.
- Check the swept player bounds for collisions and neighboring unloaded chunks; stop rather than dig or force passage.
- Add progress/ETA reporting and a sustained no-progress stop.
- Suppress manual movement input and pause competing feature handlers while navigating.
- Cancel on player/dimension change, death, mounting, disconnect or disabling Fly. Do not resume from disk.
- Keep Fly enabled after arrival/ordinary cancellation for manual landing.

### Startup networking and local automation

- Add a startup snapshot policy defaulting to local-only, including legacy config migration.
- Skip custom payload/receiver registration and guard addon teleport, item/material requests, feature sync, OP requests and automated chat paths in local-only mode.
- Check server capability before feature sync in integration mode.
- Set the self-reported client brand to vanilla; retain Fabric API networking protocols.
- Consume reserved local `#` commands through Fabric's chat event, correct prefix parsing, remove the inactive stale chat Mixin and tick the existing pathfinding handler.
- Reset connection-specific synchronization, pending actions and automation state.
- Relocate bundled addon data from root `data/` to `reachfly-datapack/data/` for item lookup, preventing automatic addon function loading in singleplayer.

The separate server addon was not migrated to 26.3. See [network scope](NetworkAudit.md), especially its permission-review finding.

### Verification and documentation

- Add standalone `privacyCheck` and `navigationCheck` Gradle tasks to `check`, with verification sources outside the production source set.
- Add documentation for actual custom-build behavior and distinguish simulation, startup checks, user reports and unverified multiplayer behavior.
- Ignore local Gradle cache, run directory and logs.

## Local build history

These labels describe local iteration history, not a published upstream release series.

| Version | Main changes |
|---|---|
| 2.3.2 | 26.3 target/metadata, custom display branding, local-only startup/network guards, resource relocation and initial network checks. |
| 2.3.3 | Fix 26.3 menu mouse/keyboard codes; add Unbind hotkeys. |
| 2.3.4 | Replace Freecam with a detached camera and add input/look/interaction Mixins. |
| 2.3.5 | Replace Fly to Coords with bounded steering, explicit stopping and progress reporting. |
| 2.3.6 | Add navigation number validation/tests, lifecycle and input ownership fixes, Freecam reset/strafe fixes and numeric-dialog hardening. |

## What this does not establish

This work does not establish reliable Reach damage, unrestricted teleportation, server OP, anti-cheat bypass, invisible mod installation, or compatibility of every inherited feature with 26.3. Existing feature descriptions are not verification evidence. Read [Validation.md](Validation.md) before presenting these changes in a pull request.
