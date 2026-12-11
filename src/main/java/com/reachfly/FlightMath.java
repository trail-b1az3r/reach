package com.reachfly;

import net.minecraft.world.phys.Vec3;

/** Validates user-supplied navigation numbers before they reach entity movement. */
public final class FlightMath {
    private FlightMath() {}
    public static boolean validTarget(Vec3 target, int minY, int maxY) {
        return Double.isFinite(target.x) && Double.isFinite(target.y) && Double.isFinite(target.z)
                && Math.abs(target.x) < 30000000 && Math.abs(target.z) < 30000000
                && target.y >= minY && target.y < maxY;
    }
    public static double speed(float value) {
        if (!Float.isFinite(value)) value = 2;
        return 0.05 * Math.max(0.5, Math.min(20, value));
    }
    public static Vec3 step(Vec3 delta, float speed) {
        double distance = delta.length();
        if (!Double.isFinite(distance) || distance < 0.6) return Vec3.ZERO;
        return delta.normalize().scale(Math.min(speed(speed), distance * 0.25));
    }
}