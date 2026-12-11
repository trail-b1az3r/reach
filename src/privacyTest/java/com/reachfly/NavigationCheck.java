package com.reachfly;

import java.util.Random;
import net.minecraft.world.phys.Vec3;

public final class NavigationCheck {
    private static int checks;
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        check(!FlightMath.validTarget(new Vec3(Double.NaN, 80, 0), -64, 320), "NaN X rejected");
        check(!FlightMath.validTarget(new Vec3(0, Double.POSITIVE_INFINITY, 0), -64, 320), "Infinite Y rejected");
        check(!FlightMath.validTarget(new Vec3(0, 320, 0), -64, 320), "Upper limit exclusive");
        check(FlightMath.validTarget(new Vec3(-10, -64, 10), -64, 320), "Lower limit inclusive");
        check(!FlightMath.validTarget(new Vec3(30000000, 70, 0), -64, 320), "World limit rejected");
        check(!FlightMath.validTarget(new Vec3(0, -1, 0), 0, 256), "Dimension lower limit");
        check(FlightMath.speed(Float.NaN) == 0.1, "NaN speed fallback");
        check(FlightMath.speed(Float.POSITIVE_INFINITY) == 0.1, "Infinite speed fallback");
        check(FlightMath.speed(-10) == 0.025, "Negative speed clamped");
        check(FlightMath.speed(1000) == 1, "Excess speed clamped");
        check(FlightMath.step(Vec3.ZERO, 2).equals(Vec3.ZERO), "No movement at destination");
        check(FlightMath.step(new Vec3(Double.NaN, 0, 0), 2).equals(Vec3.ZERO), "Invalid delta safe");
        Random random = new Random(263);
        for (int i = 0; i < 1000; i++) {
            Vec3 delta = new Vec3(random.nextDouble() * 200 - 100,
                    random.nextDouble() * 200 - 100, random.nextDouble() * 200 - 100);
            float speed = (float) (random.nextDouble() * 30 - 5);
            Vec3 step = FlightMath.step(delta, speed);
            check(Double.isFinite(step.length()), "Finite movement");
            check(step.length() <= FlightMath.speed(speed) + 1e-10, "Speed cap");
            check(step.length() <= delta.length() + 1e-10, "No overshoot");
            check(delta.subtract(step).length() <= delta.length() + 1e-10, "Progress toward destination");
        }
        for (float speed : new float[] {0.5f, 2, 20}) {
            Vec3 delta = new Vec3(50, -30, -80);
            int ticks = 0;
            while (delta.length() >= 0.6 && ticks++ < 10000) {
                delta = delta.subtract(FlightMath.step(delta, speed));
            }
            check(delta.length() < 0.6, "Converges at speed " + speed);
        }
        // Cancellation clears runtime ownership, even with the config toggle still enabled.

        FlyToCoordsHandler.onDisable();
        check(!FlyToCoordsHandler.ownsInput(), "No stale input capture after cancellation");

        System.out.println("Navigation checks passed (" + checks + " assertions).");
    }
}