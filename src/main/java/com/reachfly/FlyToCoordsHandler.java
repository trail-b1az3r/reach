package com.reachfly;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/** Ordinary flight steering, without teleport packets or automatic block breaking. */
public final class FlyToCoordsHandler {
    private static LocalPlayer owner;
    private static net.minecraft.client.multiplayer.ClientLevel world;
    private static int ticks;
    private static int stalled;
    private static Vec3 sample;

    public static void onDisable() {
        if (owner != null) owner.setDeltaMovement(Vec3.ZERO);
        owner = null;
        world = null;
        sample = null;
        ticks = stalled = 0;
    }

    public static boolean ownsInput() { return owner != null && ModConfig.flyToCoordsEnabled; }

    private static void stop(LocalPlayer p, String message) {
        ModConfig.flyToCoordsEnabled = false;
        onDisable();
        p.setDeltaMovement(Vec3.ZERO);
        p.sendOverlayMessage(Component.literal("[FlyTo] " + message));
        ModConfig.save();
    }

    public static void tick(Minecraft client) {
        if (!ModConfig.flyToCoordsEnabled) { onDisable(); return; }
        LocalPlayer p = client.player;
        if (p == null || client.level == null) {
            ModConfig.flyToCoordsEnabled = false;
            onDisable(); return;
        }
        if (owner != null && (owner != p || world != client.level)) {
            stop(p, "Stopped: player or dimension changed."); return;
        }
        if (owner != null && !ModConfig.flyEnabled) {
            stop(p, "Stopped: Fly was disabled."); return;
        }
        if (p.isDeadOrDying() || p.isPassenger()) {
            stop(p, "Stopped: dead or riding a vehicle.");
            return;
        }
        Vec3 target = new Vec3(ModConfig.flyToX, ModConfig.flyToY, ModConfig.flyToZ);
        if (!FlightMath.validTarget(target, client.level.getMinY(), client.level.getMaxY())
                || !client.level.getWorldBorder().isWithinBounds(target.x, target.z)) {
            stop(p, "Invalid destination for this dimension.");
            return;
        }
        if (owner != p) {
            onDisable();
            owner = p;
            world = client.level;
            sample = p.position();
            // Keep Fly enabled on arrival/cancellation so the player can land manually.
            ModConfig.flyEnabled = true;
            ModConfig.walkToCoordsEnabled = false;
            WalkToCoordsHandler.onDisable();
            ModConfig.save();
        }
        ModConfig.flyEnabled = true;
        p.getAbilities().mayfly = true;
        p.getAbilities().flying = true;
        p.fallDistance = 0;
        if (client.gui.screen() != null || FreecamHandler.isActive()) {
            p.setDeltaMovement(Vec3.ZERO);
            sample = p.position();
            stalled = 0;
            return;
        }
        Vec3 delta = target.subtract(p.position());
        double distance = delta.length();
        if (distance < 0.6) { stop(p, "Arrived. Fly remains ON; land manually."); return; }
        double speed = FlightMath.speed(ModConfig.flyToCoordsSpeed);
        Vec3 step = FlightMath.step(delta, ModConfig.flyToCoordsSpeed);
        var swept = p.getBoundingBox().expandTowards(step);
        if (!client.level.hasChunkAt(BlockPos.containing(swept.minX, p.getY(), swept.minZ))
                || !client.level.hasChunkAt(BlockPos.containing(swept.maxX, p.getY(), swept.maxZ))
                || !client.level.hasChunkAt(BlockPos.containing(swept.minX, p.getY(), swept.maxZ))
                || !client.level.hasChunkAt(BlockPos.containing(swept.maxX, p.getY(), swept.minZ))) {
            stop(p, "Stopped: destination ahead is not loaded."); return;
        }
        if (!client.level.noCollision(p, p.getBoundingBox().expandTowards(step))) {
            stop(p, "Obstacle ahead. Choose a clear route or higher destination."); return;
        }
        p.setDeltaMovement(step);
        if (++ticks % 20 == 0) {
            stalled = p.position().distanceTo(sample) < 0.1 ? stalled + 20 : 0;
            sample = p.position();
            if (stalled >= 100) { stop(p, "Stopped: no progress. Server may reject movement."); return; }
            p.sendOverlayMessage(Component.literal(String.format(java.util.Locale.ROOT,
                    "[FlyTo] %.1f blocks | ~%.0fs | %.1f blocks/s", distance,
                    distance / Math.max(speed * 20, 0.01), speed * 20)));
        }
    }
}