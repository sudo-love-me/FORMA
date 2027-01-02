package org.forma.prototype;

/** Pure guard for publishing prototype lifecycle state without reopening a closed engine. */
public final class EngineStateTransitionPolicy {
    private EngineStateTransitionPolicy() {}

    public static boolean canPublish(boolean closed, boolean expectedStateMatches) {
        return !closed && expectedStateMatches;
    }
}
