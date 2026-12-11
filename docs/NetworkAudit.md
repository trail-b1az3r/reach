# Client network review - custom build 2.3.6 / Minecraft 26.3

This is a modified ReachFly cheat client branded as **OptiFine (Custom)**. The OptiFine name is a display label applied to a client that retains cheat features; it does not turn the code into an optimization mod. It is not official OptiFine, provides no OptiFine optimizations, and is not guaranteed to be undetectable. The internal mod ID remains `reachfly`.

This report describes the networking policy introduced in local build 2.3.2 and retained in 2.3.6. See [changes](Changes.md) and [current validation](Validation.md) for subsequent Freecam and navigation work.

## Result and scope

This custom build defaults to local-only networking. It reduces this mod's self-identifying traffic; it is not protocol-identical to OptiFine and does not make gameplay invisible. The display name is `OptiFine (Custom)`, with original attribution and internal mod ID `reachfly` retained. It is not official OptiFine and does not add its optimization features.

## Startup policy

`ClientNetworkPolicy` defaults to local-only before configuration loads, then snapshots `ModConfig.localOnlyMode` at initialization. Legacy configs without the new field default to true. Changing the GUI setting changes the saved preference only; restart Minecraft to apply it. This avoids claiming that changing a toggle can undo channel advertisement on an existing connection.

In local-only mode:

- `ReachFlyClient` skips all custom payload/receiver registration. Defensive guards also protect both registration methods.
- `ServerSyncHandler` does not sync feature state or receive remote ESP data.
- Server teleport requests, item requests, automatic build-material requests and OP requests do not send payloads or `/trigger f1sch.*` commands.
- Chat Spam and Announcer do not send public chat, even when their saved settings are enabled.
- Fabric's `ALLOW_CHAT` event consumes the reserved `#` command prefix, including typos. The old inactive Mixin targeted a stale method and was removed. The existing pathfinding handler is now ticked; prefixed command redirection was corrected.
- `ClientBrandMixin` returns `vanilla` at the HEAD of `ClientBrandRetriever.getClientModName`. The offline runtime log confirms that this bypasses the loader's usual `fabric` brand transformation on Loader 0.19.5.
- Connection changes clear remote ESP, sync state, pending teleport, OP/social state and local pathfinding tasks.

With local-only disabled at startup, original server integration is available again. Feature sync now checks server capability with `ClientPlayNetworking.canSend` before sending.

## Why registration matters

Downloaded Fabric networking API 6.3.10+5c1fee4d5d bytecode shows `ClientPlayNetworkAddon.onServerReady()` calling `sendInitialChannelRegistrationPacket()`. Its advertised set comes from registered receiver handler keys. Thus merely blocking explicit `send()` calls would still expose `reachfly:esp_entities`; skipping receiver registration is necessary. Codec registration alone is a local registry operation.

Known custom channels are `reachfly:feature_sync`, `reachfly:teleport`, `reachfly:item_give`, and `reachfly:esp_entities`.

## What remains visible

Normal movement, attack, inventory, ability and interaction packets are retained. Fly, reach attempts, NoFall, automation and Beta teleport remain observable and may be rejected by server validation. The later Freecam and coordinate-flight changes are documented separately; this review does not establish acceptance by server movement checks.

Fabric API is still bundled. Cached module bytecode confirms configuration receivers `c:version`, `c:register`, `fabric:registry/sync`, `fabric:accepted_attachments_v1`, and play receivers `fabric-menu-api-v1:open_screen`, `fabric:attachment_sync_v1`. Initial channel registration uses `minecraft:register`; negotiation replies depend on server requests. Other installed mods can also register channels or perform handshakes. Suppressing these protocols globally can break registry-sync completion, attachment negotiation or extended menus on modded servers; this change leaves them intact. Changing the brand string does not remove those protocols. No live remote-server packet capture or anti-cheat test was performed, so this review does not establish that a server cannot recognize Fabric or the client's behavior. OptiFine's actual protocol behavior was not independently verified.

Local files, loader logs and crash reports still identify the mod. This change does not hide it from launcher-side or machine-side inspection. No explicit external HTTP/socket telemetry client was found in the reviewed client Java sources; dependencies, Minecraft services, other mods and launcher software are outside that finding.

Addon-dependent Item Give, server teleport, remote ESP and server-applied attributes cannot keep their server-authoritative functionality while their request protocol is disabled. They require deliberate opt-in to server integration. Existing Beta teleport remains a separate, server-visible movement mode; blocked addon teleport does not fall back to it automatically.

## Separate server addon

The separate addon has a feature-sync OP branch which executes `op <player>` using the server command source without a caller permission check found in that branch/receiver. It is not installed by this client build. Its older Yarn-based Java sources and datapack were not migrated or validated for 26.3.

The original build embedded the addon datapack in root `data/`, causing obsolete gamerule commands to be parsed during offline startup. The client build now stores it under `reachfly-datapack/data/` solely for item-code lookup. It no longer auto-installs addon tick/load functions in singleplayer.

## Validation

- JDK 25 `clean build` passed, including the `privacyCheck` task wired into `check`.
- 18 assertions passed: fail-closed defaults, legacy config migration, startup snapshot independence, absence of the four payload codecs and any ReachFly global receiver, guarded outgoing paths with no client/network objects, and explicit integration opt-in.
- Minecraft 26.3 was started offline with Fabric Loader 0.19.5 and Fabric API 0.164.0+26.3. The initial run confirmed `Network mode: local-only; client brand: vanilla`; its bundled-datapack errors prompted the resource relocation above.
- A second offline startup after relocation passed: the brand override was confirmed again, GUI texture atlases loaded, no ERROR log entries appeared, and the smoke client closed normally. The generated JAR was inspected to confirm it contains the brand Mixin, bundled Fabric API, private item-code resources, no auto-loaded addon `data/`, and no verification harness classes.
- The client was not connected to a remote server and gameplay features were not exhaustively exercised.

## Historical artifact (2.3.2)

`build/libs/OptiFine-Custom-2.3.2.jar`

SHA-256: `8B6364CF171A399A3D6AE0A4E185FE54DB55FA27A2AF51EF1DF4ED0D13A431BE`

The hash above belongs only to the historical 2.3.2 JAR. The current artifact is `build/libs/OptiFine-Custom-2.3.6.jar`; do not use that historical hash to verify it.
