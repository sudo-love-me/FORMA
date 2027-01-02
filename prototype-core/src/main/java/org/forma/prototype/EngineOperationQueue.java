package org.forma.prototype;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.function.BooleanSupplier;

/**
 * Enqueues a native operation while holding the same lifecycle lock used by close().
 * This guarantees that close() queues native destruction either before the operation
 * (which is then rejected) or after it (which is then safely serialized by the executor).
 */
public final class EngineOperationQueue {
    private EngineOperationQueue() { }

    public static Future<?> submitBeforeClose(
            Object lifecycleLock,
            BooleanSupplier isClosed,
            ExecutorService executor,
            Runnable beforeSubmit,
            Runnable operation
    ) {
        Objects.requireNonNull(lifecycleLock, "Lifecycle lock is required.");
        Objects.requireNonNull(isClosed, "Closed-state supplier is required.");
        Objects.requireNonNull(executor, "Native executor is required.");
        Objects.requireNonNull(beforeSubmit, "Pre-submit action is required.");
        Objects.requireNonNull(operation, "Native operation is required.");

        synchronized (lifecycleLock) {
            if (isClosed.getAsBoolean()) {
                throw new IllegalStateException("Native engine is closed.");
            }
            beforeSubmit.run();
            return executor.submit(operation);
        }
    }
}
