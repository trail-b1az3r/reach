# Validation and known limitations

Scope: custom build **2.3.6**, Minecraft **26.3**, JDK **25**, Fabric Loader **0.19.5**, Fabric API **0.164.0+26.3**.

## Completed checks

| Check | Observed result | What it establishes |
|---|---|---|
| Build from cleaned outputs, followed by a successful full build after correcting the test harness | Passed | Production and verification sources compile and artifacts are generated. |
| `navigationCheck` | 4,016 assertions passed | Numeric validation, dimension/world coordinate limits, finite speed fallback, speed caps, no overshoot, movement toward the target, convergence in an obstacle-free simulation and cancellation ownership cleanup. |
| `privacyCheck` | 18 assertions passed | Startup policy defaults/snapshot, legacy config default, skipped registrations, guarded outbound paths and explicit opt-in. |
| Development client startup | Initialized and loaded GUI atlases | No observed startup crash or Mixin application error in that run. |
| Whitespace diff check | Passed | No Git-detected whitespace errors in the checked changes. |

The navigation simulation uses the production flight-math helper with 1,000 deterministic randomized vectors. It is not a Minecraft physics simulation and does not execute real chunk/collision/server behavior. The standalone harness initially failed because a test initialized Fabric-dependent configuration outside the loader; that test setup was corrected before the passing run.

The development client uses an offline Fabric identity. Realms authentication failed in that environment, so it could not validate a Realms connection. Startup success does not demonstrate correct Freecam movement or a completed navigation journey in a world.

## User observations, separate from automated results

The user reported smooth Fly movement on their Realms session, distant blocks restoring after Reach attempts, and distant attacks causing no damage. These are observations from that session, not an automated multiplayer test or proof that later custom builds behave identically.

## Remaining gameplay checks

Not yet verified end to end in a real world/server:

- Menu clicking, editing and key reassignment with other installed mods.
- Detached camera interpolation, body rendering, input suppression and perspective restoration in actual gameplay.
- Coordinate flight arrival, menu pause, obstacle/unloaded-chunk stops, no-progress stop and dimension/respawn transitions under Minecraft physics.
- Interactions with other mods, server corrections, latency, damage and game-mode changes.
- Realms acceptance of navigation movement, remote packet behavior, and addon compatibility.

There is no guarantee of zero defects or server acceptance. Server-authoritative actions remain subject to permissions and validation. Freecam does not protect the body; flight cancellation cannot guarantee survival, especially if flight is explicitly disabled. Coordinate flight does not plan around obstacles or enter solid underground terrain.

## Reproducing local checks

Use JDK 25 and Gradle 9.8.2. From the repository root:

```sh
./gradlew clean build
./gradlew navigationCheck privacyCheck --rerun-tasks
./gradlew runClient
```

The checkout contains `gradlew` but no `gradlew.bat`. On Windows, use a compatible shell for the script or an installed Gradle 9.8.2 executable:

```powershell
gradle clean build
gradle navigationCheck privacyCheck --rerun-tasks
gradle runClient
```

`--offline` works only after all required dependencies/assets are cached. Verification classes are kept in `src/privacyTest` and are not intended to ship in the runtime JAR.

## Review boundaries

The separate server addon and datapack were not ported or validated for 26.3. The network review covers inspected client code and selected cached dependencies, not every launcher, library or installed mod. Automated checks must not be described as a live anti-cheat test or a guarantee of invisibility.
