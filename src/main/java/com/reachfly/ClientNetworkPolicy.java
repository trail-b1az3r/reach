package com.reachfly;

/**
 * Startup-only networking policy. Fail closed until configuration is loaded.
 * A restart is required because receiver registration advertises channels to servers.
 * This does not suppress ordinary gameplay packets or networking from other mods.
 */
public final class ClientNetworkPolicy {
    private static volatile boolean localOnly = true;

    private ClientNetworkPolicy() {}

    public static void initialize(boolean localOnlyMode) {
        localOnly = localOnlyMode;
    }

    public static boolean isLocalOnly() {
        return localOnly;
    }
}
