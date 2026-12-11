package com.reachfly;

import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.phys.Vec3;

/** A detached local camera; never changes player position or flight abilities. */
public final class FreecamHandler {
    private static RemotePlayer camera;
    private static LocalPlayer owner;
    private static CameraType previousView;

    public static boolean isActive() { return camera != null; }

    public static void reset(Minecraft client) {
        if (camera != null) {
            client.setCameraEntity(client.player);
            if (previousView != null) client.options.setCameraType(previousView);
        }
        camera = null;
        owner = null;
        previousView = null;
    }

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null || !ModConfig.freecamEnabled
                || (owner != null && (owner != client.player || owner.level() != client.level))
                || client.player.isDeadOrDying() || client.player.isSpectator()) {
            if (camera != null) ModConfig.freecamEnabled = false;
            reset(client);
            return;
        }

        if (camera == null) {
            FlyToCoordsHandler.onDisable();
            ModConfig.flyToCoordsEnabled = false;
            ModConfig.walkToCoordsEnabled = false;
            WalkToCoordsHandler.onDisable();
            owner = client.player;
            owner.setDeltaMovement(Vec3.ZERO);
            camera = new RemotePlayer(client.level, owner.getGameProfile());
            camera.setPos(owner.position());
            camera.setYRot(owner.getYRot());
            camera.setXRot(owner.getXRot());
            camera.setOldPosAndRot();
            previousView = client.options.getCameraType();
            client.options.setCameraType(CameraType.FIRST_PERSON);
            client.setCameraEntity(camera);
        }
        camera.setOldPosAndRot();
        if (client.gui.screen() != null) return;
        var o = client.options;
        double forward = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
        double side = (o.keyRight.isDown() ? 1 : 0) - (o.keyLeft.isDown() ? 1 : 0);
        double vertical = (o.keyJump.isDown() ? 1 : 0) - (o.keyShift.isDown() ? 1 : 0);
        double yaw = Math.toRadians(camera.getYRot());
        Vec3 move = new Vec3(-Math.sin(yaw) * forward - Math.cos(yaw) * side,
                vertical, Math.cos(yaw) * forward - Math.sin(yaw) * side);
        if (move.lengthSqr() > 1) move = move.normalize();
        camera.setPos(camera.position().add(move.scale(o.keySprint.isDown() ? 1.5 : 0.5)));
    }

    public static boolean turn(double x, double y) {
        if (camera == null) return false;
        camera.turn(x, y);
        return true;
    }

    public static Vec3 getSavedPosition() {
        return owner == null ? Vec3.ZERO : owner.position();
    }
}