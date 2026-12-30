package org.forma.prototype;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Adds a trusted, device-local clock snapshot to an inference request.
 * The caller supplies the clock value so tests can verify date, time and timezone deterministically.
 */
public final class DeviceClockContext {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_ZONED_DATE_TIME;

    private DeviceClockContext() {
        throw new AssertionError("No instances.");
    }

    public static String addCurrentDeviceTime(String userPrompt, ZonedDateTime deviceTime) {
        Objects.requireNonNull(userPrompt, "userPrompt");
        Objects.requireNonNull(deviceTime, "deviceTime");
        if (userPrompt.isBlank()) {
            throw new IllegalArgumentException("The user prompt must not be blank.");
        }

        String timestamp = FORMATTER.format(deviceTime);
        return "User request:\n" + userPrompt + "\n\n"
                + "Trusted runtime context — current device-local date and time: " + timestamp + ". "
                + "When asked for the current date or time, use this exact device-clock value. "
                + "Do not substitute a remembered or training-data date.";
    }
}
