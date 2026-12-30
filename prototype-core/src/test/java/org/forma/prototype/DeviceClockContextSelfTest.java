package org.forma.prototype;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/** Dependency-free deterministic checks for trusted device-clock context. */
public final class DeviceClockContextSelfTest {
    private DeviceClockContextSelfTest() { }

    public static void main(String[] args) {
        testIncludesExactLocalDateTimeAndZone();
        testPreservesUserPrompt();
        testRejectsBlankPrompt();
        testRejectsMissingClock();
        System.out.println("Device clock context self-tests passed.");
    }

    private static void testIncludesExactLocalDateTimeAndZone() {
        ZonedDateTime deviceTime = ZonedDateTime.of(
                2026, 12, 30, 14, 5, 9, 0, ZoneId.of("Asia/Manila"));
        String result = DeviceClockContext.addCurrentDeviceTime(
                "What time is it today?", deviceTime);
        check(result.contains("2026-12-30T14:05:09+08:00[Asia/Manila]"),
                "Exact local date, time and timezone must be included.");
        check(result.contains("use this exact device-clock value"),
                "The model instruction must identify the clock context as authoritative.");
    }

    private static void testPreservesUserPrompt() {
        String prompt = "Summarize this short note.";
        String result = DeviceClockContext.addCurrentDeviceTime(
                prompt, ZonedDateTime.of(2026, 12, 30, 8, 0, 0, 0, ZoneId.of("UTC")));
        check(result.startsWith("User request:\n" + prompt),
                "The original user prompt must be preserved.");
    }

    private static void testRejectsBlankPrompt() {
        expectIllegalArgument(() -> DeviceClockContext.addCurrentDeviceTime(
                "  ", ZonedDateTime.now(ZoneId.of("UTC"))));
    }

    private static void testRejectsMissingClock() {
        boolean rejected = false;
        try {
            DeviceClockContext.addCurrentDeviceTime("What time is it?", null);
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
