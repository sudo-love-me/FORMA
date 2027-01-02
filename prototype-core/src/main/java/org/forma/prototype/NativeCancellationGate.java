package org.forma.prototype;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Prevents a queued generation worker from clearing a cancellation request immediately
 * before entering native inference. Cancellation may race with the reset action.
 */
public final class NativeCancellationGate {
    private final AtomicBoolean cancellationRequested = new AtomicBoolean(false);

    public void requestCancellation() {
        cancellationRequested.set(true);
    }

    public boolean isCancellationRequested() {
        return cancellationRequested.get();
    }

    /**
     * Resets the native flag only when not already cancelled, then reasserts native
     * cancellation if a request arrived while the reset action was running.
     *
     * A request after the final check is delivered by the caller's normal native-cancel
     * callback, so the native operation observes either ordering safely.
     */
    public boolean resetBeforeStart(Runnable resetCancellation, Runnable cancelNative) {
        Objects.requireNonNull(resetCancellation, "Native cancellation reset is required.");
        Objects.requireNonNull(cancelNative, "Native cancellation action is required.");
        if (cancellationRequested.get()) {
            return false;
        }
        resetCancellation.run();
        if (cancellationRequested.get()) {
            cancelNative.run();
            return false;
        }
        return true;
    }
}
