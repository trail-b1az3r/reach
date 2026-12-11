# Proposed PR: Update the 26.3 client, fix menu input, and rework Freecam/navigation

This custom build fixes menu clicks and Enter/Esc handling on Minecraft 26.3, replaces player-moving Freecam with a detached camera, and reworks Fly to Coords with bounded steering and explicit stop conditions.

**Branding disclosure:** This is a modified ReachFly cheat client branded as **OptiFine (Custom)**. The OptiFine name is a display label over retained cheat functionality. It is not official OptiFine, adds no OptiFine graphics optimizations, and does not guarantee an undetectable client. The internal mod ID and original author attribution remain ReachFly. This branding is part of the proposed changes and is disclosed for maintainer review.

## Changes

- Default to Minecraft 26.3 and Fabric API 0.164.0+26.3; align metadata with Java 25 and Loader 0.19.5.
- Fix mouse/keyboard input constants and add an action to unbind feature shortcuts.
- Replace Freecam with a detached camera, movement/interaction controls and lifecycle cleanup.
- Rework coordinate flight with validated targets, capped speed, slowdown and collision/unloaded-terrain stops.
- Add local-only startup networking policy, guarded integration paths and local command handling. Brand reporting changes to vanilla; Fabric protocols and gameplay remain observable.
- Relocate addon data resources and add English documentation and regression checks.

## Validation and limits

The full build passed; navigation checks passed 4,016 assertions and network-policy checks passed 18 assertions. A development client initialized and loaded GUI atlases without an observed Mixin application error. These checks do not establish correct end-to-end gameplay, Realms compatibility, anti-cheat bypass or invisibility. Realms authentication was unavailable in the offline development session. The separate server addon was not migrated or validated for 26.3.

See [changes](Changes.md), [network review](NetworkAudit.md), and [validation](Validation.md) for details. This file is a local PR-description draft; no PR has been published by creating it. Adjust relative documentation links to repository paths when copying this body into a PR.
