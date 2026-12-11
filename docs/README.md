# Custom build documentation

This is a modified ReachFly cheat client branded as **OptiFine (Custom)**. The OptiFine name is a display label applied to a client that retains cheat features; it does not turn the code into an optimization mod. It is not official OptiFine, provides no OptiFine optimizations, and is not guaranteed to be undetectable. The internal mod ID remains `reachfly`.

This documentation describes the local ReachFly-derived custom build **2.3.6**, targeting **Minecraft 26.3**. Its display name is **OptiFine (Custom)**. It is not official OptiFine and does not provide OptiFine's graphics optimizations. The internal mod ID remains `reachfly`; original author attribution and Apache-2.0 licensing are retained.

A [local PR-description draft](PullRequestDraft.md) includes the same branding disclosure.

## Read next

- [User guide](UserGuide.md): installation, menu controls, key bindings, Freecam, coordinate flight and troubleshooting.
- [Changes from the original checkout](Changes.md): baseline comparison, version history and implementation changes.
- [Network review](NetworkAudit.md): local-only policy, server integration and observable traffic.
- [Validation and limitations](Validation.md): completed checks, evidence boundaries and remaining gameplay checks.

`modrinth-description.md` is inherited upstream promotional copy. It is not a validation report or an authoritative compatibility statement for this custom build. Use the documents above for current behavior.

## Current compatibility

| Item | Current code/build |
|---|---|
| Custom mod version | 2.3.6 |
| Default Minecraft target | 26.3 |
| Declared Minecraft range | `>=26.3 <26.4` |
| Java | 25 or later; compiled with Java 25 |
| Fabric Loader | 0.19.5 or later |
| Bundled Fabric API | 0.164.0+26.3 |
| Fabric Loom | 1.19.2 |
| Gradle wrapper distribution | 9.8.2 |
| Runtime JAR | `build/libs/OptiFine-Custom-2.3.6.jar` |
| Source archive | `build/libs/OptiFine-Custom-2.3.6-sources.jar` |
| Server addon | Separate; not migrated or validated for 26.3 |

These are configured requirements, not proof of compatibility with every later Loader/Java version or every other mod. Older build comments and compatibility helpers still mention 26.2. This custom build does not declare 26.2 support.
