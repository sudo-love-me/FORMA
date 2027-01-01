package org.forma.prototype;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

/**
 * Answers simple current date/time questions from the Android device clock.
 * Current-time facts are deterministic application data, not model-generated claims.
 */
public final class DeviceClockContext {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("EEEE, d MMMM uuuu 'at' HH:mm:ss XXX '['VV']'", Locale.ROOT);

    private DeviceClockContext() {
        throw new AssertionError("No instances.");
    }

    /**
     * Returns a deterministic device-local answer for supported current date/time questions,
     * or null when the prompt is not clearly asking for the device's local date/time.
     */
    public static String answerCurrentDateTimeIfRequested(
            String userPrompt, ZonedDateTime deviceTime, Locale locale) {
        Objects.requireNonNull(userPrompt, "userPrompt");
        Objects.requireNonNull(deviceTime, "deviceTime");
        Objects.requireNonNull(locale, "locale");
        if (userPrompt.isBlank()) {
            throw new IllegalArgumentException("The user prompt must not be blank.");
        }

        String normalized = userPrompt.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim();
        if (normalized.isEmpty() || containsLocationQualifier(normalized)) {
            return null;
        }

        boolean asksTime = containsWord(normalized, "time") || containsWord(normalized, "clock");
        boolean asksDate = containsWord(normalized, "date") || containsWord(normalized, "day");
        boolean currentReference = containsWord(normalized, "today")
                || containsWord(normalized, "now")
                || containsWord(normalized, "current")
                || normalized.contains("right now")
                || normalized.contains("local time");

        boolean directTimeQuestion = normalized.startsWith("what time")
                || normalized.startsWith("what is the time")
                || normalized.startsWith("whats the time")
                || normalized.startsWith("tell me the time");
        boolean directDateQuestion = normalized.startsWith("what date")
                || normalized.startsWith("what is the date")
                || normalized.startsWith("whats the date")
                || normalized.startsWith("what day")
                || normalized.startsWith("what is the day")
                || normalized.startsWith("whats the day");

        if (!((asksTime && (currentReference || directTimeQuestion))
                || (asksDate && (currentReference || directDateQuestion)))) {
            return null;
        }

        String timestamp = DateTimeFormatter.ofPattern(
                "EEEE, d MMMM uuuu 'at' HH:mm:ss XXX '['VV']'", locale).format(deviceTime);
        return "The current date and time on this device are " + timestamp + ".";
    }

    private static boolean containsWord(String value, String word) {
        return (" " + value + " ").contains(" " + word + " ");
    }

    private static boolean containsLocationQualifier(String normalized) {
        String[] words = normalized.split(" ");
        for (int i = 0; i + 1 < words.length; i++) {
            if ("in".equals(words[i])) {
                return true;
            }
        }
        return false;
    }
}
