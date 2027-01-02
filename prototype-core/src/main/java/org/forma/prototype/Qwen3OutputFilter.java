package org.forma.prototype;

/** Removes Qwen-style internal reasoning blocks before generated text reaches the UI. */
public final class Qwen3OutputFilter {
    private static final String OPEN = "<think>";
    private static final String CLOSE = "</think>";

    private Qwen3OutputFilter() { }

    public static String filter(String generatedText) {
        if (generatedText == null) {
            throw new IllegalArgumentException("Generated text is required.");
        }
        StringBuilder visible = new StringBuilder(generatedText.length());
        int cursor = 0;
        while (cursor < generatedText.length()) {
            int open = generatedText.indexOf(OPEN, cursor);
            int closeBeforeOpen = generatedText.indexOf(CLOSE, cursor);
            if (closeBeforeOpen >= 0 && (open < 0 || closeBeforeOpen < open)) {
                throw new IllegalArgumentException("Generated reasoning markers are malformed.");
            }
            if (open < 0) {
                visible.append(generatedText, cursor, generatedText.length());
                break;
            }
            visible.append(generatedText, cursor, open);
            int close = generatedText.indexOf(CLOSE, open + OPEN.length());
            if (close < 0) {
                throw new IllegalArgumentException("Generated reasoning block is incomplete.");
            }
            cursor = close + CLOSE.length();
        }
        return visible.toString().trim();
    }
}
