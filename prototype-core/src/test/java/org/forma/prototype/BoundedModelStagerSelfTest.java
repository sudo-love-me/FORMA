package org.forma.prototype;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;

/** Dependency-free executable regression tests. */
public final class BoundedModelStagerSelfTest {
    private static int assertions;

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("forma-stager-test-");
        try {
            validModelIsStagedWithDigest(root);
            oversizedInputIsRejectedAndCleaned(root);
            malformedAndTruncatedHeadersAreRejected(root);
            sourceFailureIsPropagatedAndCleaned(root);
            identicalModelIsDeduplicated(root);
            concurrentIdenticalImportsAreSerialized(root);
            invalidLimitsAreRejected();
            closedEngineRejectsLateStatePublication();
            nativeOperationSubmissionIsOrderedBeforeClose();
            generationCancellationCannotBeClearedDuringWorkerStartup();
            loadCancellationCannotBeClearedBeforeWorkerStartup();
            System.out.println("BoundedModelStagerSelfTest passed; assertions=" + assertions);
        } finally {
            try (var paths = Files.walk(root)) {
                paths.sorted((a, b) -> b.compareTo(a)).forEach(path -> {
                    try { Files.deleteIfExists(path); }
                    catch (IOException failure) { throw new RuntimeException(failure); }
                });
            }
        }
    }

    private static void validModelIsStagedWithDigest(Path root) throws Exception {
        byte[] model = validModel(4096);
        var artifact = new BoundedModelStager(model.length)
                .stage(new ByteArrayInputStream(model), root);
        check(Files.isRegularFile(artifact.path()), "artifact exists");
        check(artifact.sizeBytes() == model.length, "size matches");
        check(artifact.sha256().equals(toHex(MessageDigest.getInstance("SHA-256").digest(model))), "digest matches");
        check(Files.mismatch(artifact.path(), writeExpected(root, model)) == -1, "contents match");
        check(partials(root) == 0, "no partial file after success");
    }

    private static void oversizedInputIsRejectedAndCleaned(Path root) throws Exception {
        expectIo(() -> new BoundedModelStager(32)
                .stage(new ByteArrayInputStream(validModel(64)), root));
        check(partials(root) == 0, "oversize partial file removed");
    }

    private static void malformedAndTruncatedHeadersAreRejected(Path root) throws Exception {
        byte[] malformed = validModel(32);
        malformed[0] = 'X';
        expectIo(() -> new BoundedModelStager(32)
                .stage(new ByteArrayInputStream(malformed), root));
        expectIo(() -> new BoundedModelStager(32)
                .stage(new ByteArrayInputStream(new byte[] {'G','G','U','F',3,0}), root));
        check(partials(root) == 0, "invalid header partial files removed");
    }

    private static void sourceFailureIsPropagatedAndCleaned(Path root) throws Exception {
        InputStream failing = new InputStream() {
            private int count;
            @Override public int read() throws IOException {
                if (count++ < 12) return 'A';
                throw new IOException("synthetic read failure");
            }
        };
        expectIo(() -> new BoundedModelStager(128).stage(failing, root));
        check(partials(root) == 0, "I/O failure partial file removed");
    }

    private static void identicalModelIsDeduplicated(Path root) throws Exception {
        byte[] model = validModel(128);
        BoundedModelStager stager = new BoundedModelStager(model.length);
        var first = stager.stage(new ByteArrayInputStream(model), root);
        var second = stager.stage(new ByteArrayInputStream(model), root);
        check(first.path().equals(second.path()), "identical models share content address");
        check(partials(root) == 0, "deduplication leaves no partial file");

        Files.write(first.path(), new byte[] {1, 2, 3});
        expectIo(() -> stager.stage(new ByteArrayInputStream(model), root));
        check(partials(root) == 0, "tampered existing artifact is not reused");
    }

    private static void concurrentIdenticalImportsAreSerialized(Path root) throws Exception {
        byte[] model = validModel(256);
        java.util.concurrent.CountDownLatch ready = new java.util.concurrent.CountDownLatch(2);
        java.util.concurrent.CountDownLatch start = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.atomic.AtomicReference<Path> firstPath = new java.util.concurrent.atomic.AtomicReference<>();
        java.util.concurrent.atomic.AtomicReference<Path> secondPath = new java.util.concurrent.atomic.AtomicReference<>();
        java.util.concurrent.atomic.AtomicReference<Throwable> failure = new java.util.concurrent.atomic.AtomicReference<>();

        Thread first = new Thread(() -> concurrentStage(model, root, ready, start, firstPath, failure));
        Thread second = new Thread(() -> concurrentStage(model, root, ready, start, secondPath, failure));
        first.start();
        second.start();
        ready.await();
        start.countDown();
        first.join(10_000);
        second.join(10_000);

        check(!first.isAlive() && !second.isAlive(), "concurrent imports complete within timeout");
        if (failure.get() != null) throw new AssertionError("Concurrent staging failed", failure.get());
        check(firstPath.get() != null && firstPath.get().equals(secondPath.get()),
                "concurrent identical imports resolve to one content-addressed artifact");
        check(partials(root) == 0, "concurrent imports leave no partial files");
    }

    private static void concurrentStage(
            byte[] model,
            Path root,
            java.util.concurrent.CountDownLatch ready,
            java.util.concurrent.CountDownLatch start,
            java.util.concurrent.atomic.AtomicReference<Path> result,
            java.util.concurrent.atomic.AtomicReference<Throwable> failure
    ) {
        ready.countDown();
        try {
            start.await();
            var artifact = new BoundedModelStager(model.length)
                    .stage(new ByteArrayInputStream(model), root);
            result.set(artifact.path());
        } catch (Throwable problem) {
            failure.compareAndSet(null, problem);
        }
    }

    private static void invalidLimitsAreRejected() {
        expectArgument(() -> new BoundedModelStager(7));
        expectArgument(() -> new BoundedModelStager(BoundedModelStager.MAX_ALLOWED_MODEL_BYTES + 1));
    }

    private static void closedEngineRejectsLateStatePublication() {
        check(!EngineStateTransitionPolicy.canPublish(true, true),
                "a closed engine must reject late lifecycle state publication");
        check(!EngineStateTransitionPolicy.canPublish(false, false),
                "a stale expected state must reject the transition");
        check(EngineStateTransitionPolicy.canPublish(false, true),
                "an open engine with a matching state may publish the transition");
    }

    private static void nativeOperationSubmissionIsOrderedBeforeClose() throws Exception {
        Object lifecycleLock = new Object();
        java.util.concurrent.atomic.AtomicBoolean closed = new java.util.concurrent.atomic.AtomicBoolean(false);
        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newSingleThreadExecutor();
        java.util.concurrent.CountDownLatch blockerStarted = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch releaseBlocker = new java.util.concurrent.CountDownLatch(1);
        java.util.List<String> order = java.util.Collections.synchronizedList(new java.util.ArrayList<>());
        try {
            executor.execute(() -> {
                blockerStarted.countDown();
                try {
                    releaseBlocker.await();
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            });
            check(blockerStarted.await(5, java.util.concurrent.TimeUnit.SECONDS),
                    "executor blocker started");

            java.util.concurrent.Future<?> operation = EngineOperationQueue.submitBeforeClose(
                    lifecycleLock,
                    closed::get,
                    executor,
                    () -> order.add("reset"),
                    () -> order.add("native-operation"));

            synchronized (lifecycleLock) {
                closed.set(true);
                executor.execute(() -> order.add("native-destroy"));
            }
            releaseBlocker.countDown();
            operation.get(5, java.util.concurrent.TimeUnit.SECONDS);
            executor.shutdown();
            check(executor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS),
                    "native executor terminates after queued destruction");
            check(order.equals(java.util.List.of("reset", "native-operation", "native-destroy")),
                    "native operation is enqueued before destruction");

            expectIllegalState(() -> EngineOperationQueue.submitBeforeClose(
                    lifecycleLock, closed::get, executor, () -> {}, () -> {}));
        } finally {
            releaseBlocker.countDown();
            executor.shutdownNow();
        }
    }

    private static void generationCancellationCannotBeClearedDuringWorkerStartup() {
        NativeCancellationGate cancelledBeforeStart = new NativeCancellationGate();
        cancelledBeforeStart.requestCancellation();
        check(cancelledBeforeStart.isCancellationRequested(),
                "load cancellation gate exposes a pending cancellation request");
        java.util.concurrent.atomic.AtomicBoolean reset = new java.util.concurrent.atomic.AtomicBoolean(false);
        check(!cancelledBeforeStart.resetBeforeStart(
                () -> reset.set(true), () -> {}),
                "a cancelled generation must not reset the native cancellation flag");
        check(!reset.get(), "native reset must not run after pre-start cancellation");

        NativeCancellationGate cancelledDuringReset = new NativeCancellationGate();
        java.util.concurrent.atomic.AtomicBoolean nativeCancelled = new java.util.concurrent.atomic.AtomicBoolean(false);
        check(!cancelledDuringReset.resetBeforeStart(
                cancelledDuringReset::requestCancellation,
                () -> nativeCancelled.set(true)),
                "cancellation during reset must prevent native generation");
        check(nativeCancelled.get(), "native cancellation must be reasserted after a racing reset");

        NativeCancellationGate active = new NativeCancellationGate();
        java.util.concurrent.atomic.AtomicBoolean normalReset = new java.util.concurrent.atomic.AtomicBoolean(false);
        check(active.resetBeforeStart(() -> normalReset.set(true), () -> {}),
                "an active generation may start after reset");
        check(normalReset.get(), "active generation reset must run exactly once");
    }

    private static byte[] validModel(int size) {
        byte[] value = new byte[size];
        value[0]='G'; value[1]='G'; value[2]='U'; value[3]='F'; value[4]=3;
        return value;
    }

    private static String toHex(byte[] bytes) {
        char[] digits = "0123456789abcdef".toCharArray();
        char[] encoded = new char[bytes.length * 2];
        for (int index = 0; index < bytes.length; index++) {
            int value = bytes[index] & 0xff;
            encoded[index * 2] = digits[value >>> 4];
            encoded[index * 2 + 1] = digits[value & 0x0f];
        }
        return new String(encoded);
    }

    private static Path writeExpected(Path root, byte[] bytes) throws IOException {
        Path expected = root.resolve("expected.tmp");
        Files.write(expected, bytes);
        return expected;
    }

    private static long partials(Path root) throws IOException {
        try (var files = Files.list(root)) {
            return files.filter(path -> path.getFileName().toString().endsWith(".partial")).count();
        }
    }

    private static void expectIo(IoAction action) {
        try { action.run(); throw new AssertionError("Expected IOException"); }
        catch (IOException expected) { assertions++; }
    }

    private static void expectIllegalState(Runnable action) {
        try { action.run(); throw new AssertionError("Expected IllegalStateException"); }
        catch (IllegalStateException expected) { assertions++; }
    }

    private static void expectArgument(Runnable action) {
        try { action.run(); throw new AssertionError("Expected IllegalArgumentException"); }
        catch (IllegalArgumentException expected) { assertions++; }
    }

    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }

    @FunctionalInterface private interface IoAction { void run() throws IOException; }
    private static void loadCancellationCannotBeClearedBeforeWorkerStartup() throws Exception {
        Object lifecycleLock = new Object();
        java.util.concurrent.atomic.AtomicBoolean closed = new java.util.concurrent.atomic.AtomicBoolean(false);
        NativeCancellationGate cancelledBeforeStart = new NativeCancellationGate();
        cancelledBeforeStart.requestCancellation();
        java.util.concurrent.atomic.AtomicBoolean reset = new java.util.concurrent.atomic.AtomicBoolean(false);
        java.util.concurrent.atomic.AtomicBoolean nativeLoadStarted = new java.util.concurrent.atomic.AtomicBoolean(false);
        java.util.concurrent.atomic.AtomicBoolean shouldRun = new java.util.concurrent.atomic.AtomicBoolean(true);
        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newSingleThreadExecutor();
        try {
            java.util.concurrent.Future<?> operation = EngineOperationQueue.submitBeforeClose(
                    lifecycleLock,
                    closed::get,
                    executor,
                    () -> shouldRun.set(cancelledBeforeStart.resetBeforeStart(
                            () -> reset.set(true), () -> {})),
                    () -> {
                        if (shouldRun.get()) nativeLoadStarted.set(true);
                    });
            operation.get(5, java.util.concurrent.TimeUnit.SECONDS);
            check(!reset.get(), "cancelled model load must not clear the native cancellation flag");
            check(!nativeLoadStarted.get(), "cancelled model load must not enter native loading");
        } finally {
            executor.shutdownNow();
        }

        NativeCancellationGate cancelledAfterReset = new NativeCancellationGate();
        java.util.concurrent.atomic.AtomicBoolean nativeCancelled = new java.util.concurrent.atomic.AtomicBoolean(false);
        java.util.concurrent.atomic.AtomicBoolean nativeLoadObservedCancellation = new java.util.concurrent.atomic.AtomicBoolean(false);
        java.util.concurrent.ExecutorService blockedExecutor = java.util.concurrent.Executors.newSingleThreadExecutor();
        java.util.concurrent.CountDownLatch blockerStarted = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch releaseBlocker = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.atomic.AtomicBoolean allowedToRun = new java.util.concurrent.atomic.AtomicBoolean(true);
        try {
            blockedExecutor.execute(() -> {
                blockerStarted.countDown();
                try { releaseBlocker.await(); }
                catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
            });
            check(blockerStarted.await(5, java.util.concurrent.TimeUnit.SECONDS),
                    "load cancellation test blocker started");
            java.util.concurrent.Future<?> operation = EngineOperationQueue.submitBeforeClose(
                    lifecycleLock,
                    closed::get,
                    blockedExecutor,
                    () -> allowedToRun.set(cancelledAfterReset.resetBeforeStart(
                            () -> nativeCancelled.set(false), () -> nativeCancelled.set(true))),
                    () -> {
                        if (allowedToRun.get() && nativeCancelled.get()) {
                            nativeLoadObservedCancellation.set(true);
                        }
                    });
            cancelledAfterReset.requestCancellation();
            nativeCancelled.set(true);
            releaseBlocker.countDown();
            operation.get(5, java.util.concurrent.TimeUnit.SECONDS);
            check(nativeLoadObservedCancellation.get(),
                    "cancellation after reset must remain visible to the native load callback");
        } finally {
            releaseBlocker.countDown();
            blockedExecutor.shutdownNow();
        }
    }

}
