package com.reachfly;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-side mod initializer for f1sch client.
 * Registers keybinds, config, and event handlers.
 */
public class ReachFlyClient implements ClientModInitializer {

    public static final String MOD_ID = "reachfly";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("[f1sch] Initializing f1sch client...");

        // Load saved config from disk
        ModConfig.load();
        ClientNetworkPolicy.initialize(ModConfig.localOnlyMode);

        // Register all keybinds
        KeybindHandler.register();

        // Skipping sends alone is insufficient: receivers advertise their channel IDs.
        if (!ClientNetworkPolicy.isLocalOnly()) {
            TeleportHandler.registerPayload();
            ServerSyncHandler.registerPayloads();
        }

        // Register tick and render event handlers
        EventHandler.register();

        LOGGER.info("[f1sch] Network mode: {}; client brand: {}",
                ClientNetworkPolicy.isLocalOnly() ? "local-only" : "server-integration",
                net.minecraft.client.ClientBrandRetriever.getClientModName());
        LOGGER.info("[f1sch] Initialization complete.");
    }
}
