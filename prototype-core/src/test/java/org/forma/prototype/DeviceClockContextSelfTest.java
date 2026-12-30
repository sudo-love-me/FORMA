package org.forma.prototype;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Locale;

/** Dependency-free deterministic checks for device-local date/time answers. */
public final class DeviceClockContextSelfTest {
    private DeviceClockContextSelfTest() { }

    public static void main(String[] args) {
        testCurrentTimeQuestionUsesExactDeviceClock();
        testCurrentDateQuestionUsesExactDeviceClock();
        testNonTimePromptIsNotIntercepted();
        testLocationSpecificTimeIsNotMisrepresentedAsLocal();
        testRejectsBlankPrompt();
        testRejectsMissingClock();
        System.out.println("Device clock context self-tests passed.");
    }

    private static void testCurrentTimeQuestionUsesExactDeviceClock() {
        ZonedDateTime deviceTime = ZonedDateTime.of(
                2026, 12, 30, 14, 5, 9, 0, ZoneId.of("Asia/Manila"));
        String result = DeviceClockContext.answerCurrentDateTimeIfRequested(
                "What is the time today?", deviceTime, Locale.ENGLISH);
        check(result != null, "Current-time question must be answered.");
        check(result.contains("Wednesday, 30 December 2026 at 14:05:09 +08:00 [Asia/Manila]"),
                "Answer must contain exact local date, time and timezone.");
    }

    private static void testCurrentDateQuestionUsesExactDeviceClock() {
        ZonedDateTime deviceTime = ZonedDateTime.of(
                2026, 12, 30, 14, 5, 9, 0, ZoneId.of("Asia/Manila"));
        String result = DeviceClockContext.answerCurrentDateTimeIfRequested(
                "What's today's date?", deviceTime, Locale.ENGLISH);
        check(result != null && result.contains("30 December 2026"),
                "Current-date question must use the device date.");
    }

    private static void testNonTimePromptIsNotIntercepted() {
        String result = DeviceClockContext.answerCurrentDateTimeIfRequested(
                "What do you specialize in?",
                ZonedDateTime.now(ZoneId.of("UTC")), Locale.ENGLISH);
        check(result == null, "General model questions must continue to use inference.");
    }

    private static void testLocationSpecificTimeIsNotMisrepresentedAsLocal() {
        String result = DeviceClockContext.answerCurrentDateTimeIfRequested(
                "What time is it in Tokyo?",
                ZonedDateTime.now(ZoneId.of("Asia/Manila")), Locale.ENGLISH);
        check(result == null, "A different-location time question must not receive local time.");
    }

    private static void testRejectsBlankPrompt() {
        expectIllegalArgument(() -> DeviceClockContext.answerCurrentDateTimeIfRequested(
                "  ", ZonedDateTime.now(ZoneId.of("UTC")), Locale.ENGLISH));
    }

    private static void testRejectsMissingClock() {
        boolean rejected = false;
        try {
            DeviceClockContext.answerCurrentDateTimeIfRequested(
                    "What time is it?", null, Locale.ENGLISH);
        } catch (NullPointerException expected) {
            rejected = true;
        }
        check(rejected, "A missing clock value must be rejected.");
    }

    private static void expectIllegalArgument(Runnable action) {
        boolean rejected = false;
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        check(rejected, "Invalid prompt must be rejected.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
