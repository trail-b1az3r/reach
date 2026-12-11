package com.reachfly;

import com.google.gson.Gson;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.impl.networking.PayloadTypeRegistryImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Runs without launching a game or joining a server. Checks that local-only mode
 * fails closed before game/network access, including when loading legacy config.
 */
public final class LocalOnlyPrivacyCheck {
    private static int checks;

    private LocalOnlyPrivacyCheck() {}

    public static void main(String[] args) throws Exception {
        check(ClientNetworkPolicy.isLocalOnly(), "Policy must fail closed before startup initialization");
        try {
            checkLegacyConfiguration();
            checkRegistrationIsSkipped();
            checkOutboundGuards();
            checkExplicitOptIn();
        } finally {
            ClientNetworkPolicy.initialize(true);
        }
        System.out.println("Local-only privacy checks passed (" + checks + " assertions).");
    }

    private static void checkLegacyConfiguration() throws Exception {
        // This static nested class can be instantiated without initializing the
        // outer ModConfig's FabricLoader-backed config path.
        Class<?> configType = Class.forName("com.reachfly.ModConfig$ConfigData");
        String legacyJson = "{\"chatSpamEnabled\":true,\"announcerEnabled\":true,\"opSelfEnabled\":true}";
        Object legacy = new Gson().fromJson(legacyJson, configType);
        Field localOnly = field(configType, "localOnlyMode");
        check(localOnly.getBoolean(legacy), "Legacy config must default to local-only mode");
        check(field(configType, "chatSpamEnabled").getBoolean(legacy), "Legacy enabled chat flag must be preserved");
        check(field(configType, "announcerEnabled").getBoolean(legacy), "Legacy enabled announcer flag must be preserved");
        // opSelfEnabled is intentionally included as an unknown legacy key:
        // older ConfigData did not persist it. It must not change the default.

        ClientNetworkPolicy.initialize(localOnly.getBoolean(legacy));
        localOnly.setBoolean(legacy, false);
        check(ClientNetworkPolicy.isLocalOnly(), "Changing config data must not change the active startup policy");
    }

    private static void checkRegistrationIsSkipped() {
        ClientNetworkPolicy.initialize(true);
        ServerSyncHandler.registerPayloads();
        TeleportHandler.registerPayload();

        check(ClientPlayNetworking.getGlobalReceivers().stream()
                        .noneMatch(id -> "reachfly".equals(id.getNamespace())),
                "Local-only startup must not register any reachfly receiver");
        checkCodecAbsent(PayloadTypeRegistry.serverboundPlay(), "feature_sync");
        checkCodecAbsent(PayloadTypeRegistry.serverboundPlay(), "teleport");
        checkCodecAbsent(PayloadTypeRegistry.serverboundPlay(), "item_give");
        checkCodecAbsent(PayloadTypeRegistry.clientboundPlay(), "esp_entities");
    }

    private static void checkCodecAbsent(PayloadTypeRegistry<?> registry, String path) {
        var implementation = (PayloadTypeRegistryImpl<?>) registry;
        check(implementation.get(Identifier.fromNamespaceAndPath("reachfly", path)) == null,
                "Local-only startup must not register codec reachfly:" + path);
    }

    private static void checkOutboundGuards() throws Exception {
        ClientNetworkPolicy.initialize(true);
        // Null game objects deliberately make any path past the policy guard
        // fail. No connected client, world, server or account is required.
        ServerSyncHandler.tick(null);
        checks++;
        invokePrivate(ServerSyncHandler.class, "sendSync",
                new Class<?>[] {String.class, boolean.class, float.class}, "reach", true, 50.0f);
        invokePrivate(BaritoneHandler.class, "requestItem",
                new Class<?>[] {Minecraft.class, Block.class}, null, null);
        for (String method : new String[] {"tickOpSelf", "tickChatSpam", "tickAnnouncer"}) {
            invokePrivate(ProHandlers.class, method, new Class<?>[] {Minecraft.class}, (Object) null);
        }
        invokePrivate(TeleportHandler.class, "datapackTeleport",
                new Class<?>[] {Minecraft.class, LocalPlayer.class, double.class, double.class, double.class},
                null, null, 0.0, 64.0, 0.0);
    }

    private static void checkExplicitOptIn() {
        ClientNetworkPolicy.initialize(false);
        check(!ClientNetworkPolicy.isLocalOnly(), "Explicit startup opt-in must permit integration mode");
        // Do not register channels or send anything in integration mode here.
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field result = type.getDeclaredField(name);
        result.setAccessible(true);
        return result;
    }

    private static void invokePrivate(Class<?> type, String name, Class<?>[] parameterTypes,
                                      Object... arguments) throws Exception {
        Method method = type.getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        try {
            method.invoke(null, arguments);
        } catch (InvocationTargetException failure) {
            throw new AssertionError(type.getSimpleName() + "." + name
                    + " accessed game/network state in local-only mode", failure.getCause());
        }
        checks++;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
}
