# User guide

This is a modified ReachFly cheat client branded as **OptiFine (Custom)**. The OptiFine name is a display label applied to a client that retains cheat features; it does not turn the code into an optimization mod. It is not official OptiFine, provides no OptiFine optimizations, and is not guaranteed to be undetectable. The internal mod ID remains `reachfly`.

Applies to custom build **2.3.6 / Minecraft 26.3**. See [requirements](README.md) and [validation limits](Validation.md).

## Installation

1. Install Fabric Loader 0.19.5 or later for Minecraft 26.3, using Java 25 or later.
2. Close Minecraft. Remove older copies of this mod from the selected instance's `mods` directory.
3. Copy `build/libs/OptiFine-Custom-2.3.6.jar` into that directory.
4. Launch the Fabric profile. Fabric API is bundled; Fabric Loader must be installed separately.

Do not install the `-sources.jar`: it contains source code. Custom 2.3.x numbers are this fork's build versions, not upstream release announcements.

## Menu

Join a world and press **Right Shift**. Choose a category on the left. Click a module's name/body to toggle it; click the arrow at its right edge to expand settings. Click a numeric setting, enter a value, then choose **Confirm** or press **Enter**. **Esc** cancels a numeric edit or closes the menu. Toggles and settings are saved automatically to `config/reachfly.json`.

Both decimal points and decimal commas are accepted by the numeric dialog. Values are clamped to the setting's limits; invalid or non-finite input is not applied. Some inherited categories remain PRO-gated. Freecam is available in Render without PRO.

## Key bindings

Change assignments in **Options > Controls > Key Binds > OptiFine (Custom)**. Existing saved assignments can differ from defaults.

| Default key | Action |
|---|---|
| Right Shift | Open configuration |
| R / G / X | Reach / Fly / ESP |
| V / B / K | Auto Hit / Low Health Kill / Auto Kill When Low |
| N / U / Y | Eating Assist / Jesus / Auto Elytra Swap |
| P / semicolon | Fly to Coords / Walk to Coords |
| I / L / O | NoFall / Fullbright / Speed |
| Z / J | X-Ray / Knockback |
| M / comma / period | Auto Totem / Auto Armor / Scaffold |
| H / T | HUD / inherited teleport action |

To remove conflicts, click **Player > Unbind hotkeys** once. It unassigns this mod's feature keys, preserves the menu key and saves the result. It always displays OFF because it is a one-shot action. Reassign individual keys in Controls; while selecting an assignment, Esc unbinds it. Freecam has no additional default shortcut.

## Freecam

Enable **Render > Freecam**, then close the menu.

- WASD moves the detached camera horizontally relative to its heading.
- Space moves up; Shift moves down. These follow Minecraft's configured movement bindings.
- Hold Sprint for faster camera movement; use the mouse to look around.
- Reopen the menu and turn Freecam off to restore the player camera and previous perspective.

The camera is a separate client entity. It does not grant flight abilities or teleport the player. Movement input is withheld from the player, mouse attack/break/use actions are blocked, and other feature tick handlers pause. Starting Freecam cancels coordinate flight and walking. A menu pauses camera travel. Disconnect, player/world changes, death or spectator state reset the detached view. It does not resume from saved configuration.

The player remains vulnerable to gravity, damage and external movement. Only terrain already supplied by the server is available. This is not remote terrain discovery or protection for the player's body.

## Fly to Coords

1. Open **Movement > Fly to Coords** using its expansion arrow.
2. Set X, Y, Z and Speed. Coordinates are exact: no automatic 0.5 offset; Y is the player's feet position.
3. Start with Speed **2**, a nearby target and a clear route.
4. Click the module name to enable navigation, then close the menu.
5. Click the name again to cancel. Disabling Fly also cancels an active journey.

This steers ordinary flight over time; it is not instant teleportation. Speed is a multiplier of 0.05 blocks per tick, capped to 0.5-20. At 20 ticks/second, Speed 2 requests roughly 2 blocks/second before slowdown; actual movement depends on game physics and the server. Near the target it slows down and stops within 0.6 blocks. The action bar reports distance and estimated time.

The feature enables Fly and disables coordinate walking. Other feature tick handlers pause to avoid conflicting velocity changes, and manual movement input is suppressed. Opening a menu pauses steering. Arrival or ordinary cancellation leaves Fly enabled so you can land manually; reach the ground before turning Fly off.

It stops on a blocking collision, unloaded terrain immediately ahead, invalid destination, sustained lack of progress, death, mounting a vehicle, or a player/dimension change. It does not break blocks or find a route around obstacles. Use clear intermediate waypoints for mountains or cave entrances. An underground target cannot be reached through solid terrain. Disconnect/restart does not resume a journey.

## Local-only mode and server authority

**Player > Local-only (restart)** defaults to ON, including for older configs missing the field. Restart the entire game after changing it; rejoining a world is insufficient.

When ON, this mod skips its custom networking registration and addon requests, suppresses its automated public chat paths, and keeps reserved `#` commands local, including typos. The self-reported brand is `vanilla`. Fabric API and other mods retain their own protocols; this does not guarantee invisibility.

Item Give, addon teleport, remote ESP data and server-applied attributes require server support and are unavailable through those paths in local-only mode. Turning the mode OFF does not create server permissions or install an addon. Inherited Beta teleport is a separate movement-packet mode, not a guaranteed fallback. None of these features grants `/tp` or OP on an ordinary server.

Reach can highlight or locally break distant blocks while the server rejects the interaction: restored blocks and missing damage indicate rejection. Fly being accepted does not imply Reach or teleport will be accepted. See the [network review](NetworkAudit.md).

## Troubleshooting

| Symptom | Explanation / action |
|---|---|
| Menu does not open | Join a world, close other screens and check the saved Open Config binding. |
| Menu appears but clicking fails | Use this build rather than 2.3.2; the 26.3 mouse-code fix is included. Other-mod compatibility is not exhaustively tested. |
| Feature key triggers another mod | Use Unbind hotkeys or assign a unique key in Controls. |
| A broken block reappears / distant attacks do no damage | Server rejected Reach. Increasing the client setting does not change server authority. |
| Player is pulled back | Server may reject movement. Client branding does not change validation. |
| Coordinate flight stops at a wall | Expected; choose a clear waypoint. No tunneling or pathfinding is implemented. |
| Numeric dialog stays open after Confirm | Correct invalid/non-finite input, or cancel with Esc. |
| Addon action does nothing | Check the startup network mode and required server integration; this is not an automatic permission grant. |
