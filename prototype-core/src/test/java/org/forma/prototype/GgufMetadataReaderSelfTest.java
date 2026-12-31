package org.forma.prototype;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Synthetic metadata fixtures; no third-party model files are required. */
public final class GgufMetadataReaderSelfTest {
    private static int assertions;

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("forma-gguf-metadata-test-");
        try {
            validMetadataAndArraysAreRead();
            qwen3OutputFilterSuppressesInternalReasoning();
            qwenSizedTokenizerArrayIsAccepted();
            truncatedMetadataFailsClosed(root);
            duplicateKeysAreRejected(root);
            oversizedStringIsRejected(root);
            oversizedArrayIsRejected(root);
            malformedUtf8IsRejected(root);
            invalidContextLengthIsRejected(root);
            floatingPointContextLengthIsRejected(root);
            splitCountIsRejected(root);
            splitIndexIsRejected(root);
            System.out.println("GgufMetadataReaderSelfTest passed; assertions=" + assertions);
        } finally {
            try (var paths = Files.walk(root)) {
                paths.sorted((a, b) -> b.compareTo(a)).forEach(path -> {
                    try { Files.deleteIfExists(path); }
                    catch (IOException failure) { throw new RuntimeException(failure); }
                });
            }
        }
    }

    private static void qwen3OutputFilterSuppressesInternalReasoning() {
        check("A concise answer.".equals(Qwen3OutputFilter.filter("<think>private reasoning</think>A concise answer.")),
                "internal reasoning is removed");
        check("First answer. Second answer.".equals(Qwen3OutputFilter.filter(
                "<think>first thought</think>First answer. <think>second thought</think>Second answer.")),
                "multiple reasoning blocks are removed");
        check("Plain response.".equals(Qwen3OutputFilter.filter("  Plain response.  ")),
                "ordinary output is preserved");
        check(Qwen3OutputFilter.filter("<think>reasoning only</think>").isEmpty(),
                "reasoning-only output becomes empty");
        expectIllegalArgument(() -> Qwen3OutputFilter.filter("<think>unfinished reasoning"));
        expectIllegalArgument(() -> Qwen3OutputFilter.filter("orphan</think> text"));
    }

    private static void validMetadataAndArraysAreRead() throws Exception {
        Path file = Files.createTempFile("forma-valid-", ".gguf");
        try {
            Files.write(file, fixture(false, false, false, 2, 2048));
            GgufMetadataReader.Metadata metadata = new GgufMetadataReader().read(file);
            check(metadata.version() == 3, "version");
            check(metadata.tensorCount() == 12, "tensor count");
            check(metadata.metadataCount() == 4, "metadata count");
            check("llama".equals(metadata.architecture()), "architecture");
            check("Synthetic fixture".equals(metadata.name()), "model name");
            check(metadata.contextLength() == 2048, "context length");
        } finally { Files.deleteIfExists(file); }
    }

    private static void qwenSizedTokenizerArrayIsAccepted() throws Exception {
        Path file = Files.createTempFile("forma-qwen-vocab-", ".gguf");
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            writeInt(out, 0x46554747); writeInt(out, 3); writeLong(out, 12); writeLong(out, 3);
            writeString(out, "general.architecture"); writeInt(out, 8); writeString(out, "qwen3");
            writeString(out, "tokenizer.ggml.tokens"); writeInt(out, 9);
            writeInt(out, 8); writeLong(out, 151_936);
            for (int index = 0; index < 151_936; index++) writeString(out, "x");
            writeString(out, "qwen3.context_length"); writeInt(out, 4); writeInt(out, 40960);
            out.flush();
            Files.write(file, bytes.toByteArray());
            GgufMetadataReader.Metadata metadata = new GgufMetadataReader().read(file);
            check("qwen3".equals(metadata.architecture()), "Qwen architecture");
            check(metadata.contextLength() == 40960, "Qwen context length");
        } finally { Files.deleteIfExists(file); }
    }

    private static void truncatedMetadataFailsClosed(Path root) throws Exception {
        Path file = root.resolve("truncated.gguf");
        byte[] bytes = fixture(false, false, false, 2, 2048);
        Files.write(file, java.util.Arrays.copyOf(bytes, bytes.length - 2));
        expectIoMessage(() -> new GgufMetadataReader().read(file), "GGUF metadata is truncated.");
    }

    private static void duplicateKeysAreRejected(Path root) throws Exception {
        Path file = root.resolve("duplicate.gguf");
        Files.write(file, fixture(true, false, false, 2, 2048));
        expectIo(() -> new GgufMetadataReader().read(file));
    }

    private static void oversizedStringIsRejected(Path root) throws Exception {
        Path file = root.resolve("oversized.gguf");
        Files.write(file, fixture(false, true, false, 2, 2048));
        expectIo(() -> new GgufMetadataReader().read(file));
    }

    private static void oversizedArrayIsRejected(Path root) throws Exception {
        Path file = root.resolve("array-count.gguf");
        Files.write(file, fixture(false, false, false, 200_001, 2048));
        expectIoMessage(() -> new GgufMetadataReader().read(file), "GGUF metadata array exceeds supported bounds.");
    }

    private static void malformedUtf8IsRejected(Path root) throws Exception {
        Path file = root.resolve("utf8.gguf");
        Files.write(file, fixture(false, false, true, 2, 2048));
        expectIoMessage(() -> new GgufMetadataReader().read(file), "GGUF metadata contains invalid UTF-8.");
    }

    private static void invalidContextLengthIsRejected(Path root) throws Exception {
        Path file = root.resolve("context.gguf");
        Files.write(file, fixture(false, false, false, 2, 0));
        expectIo(() -> new GgufMetadataReader().read(file));
    }

    private static void floatingPointContextLengthIsRejected(Path root) throws Exception {
        Path floatFile = root.resolve("float-context.gguf");
        Path doubleFile = root.resolve("double-context.gguf");
        Files.write(floatFile, contextFixture(6, Float.floatToRawIntBits(1.5f) & 0xffffffffL));
        Files.write(doubleFile, contextFixture(12, Double.doubleToRawLongBits(2048.0)));
        expectIoMessage(() -> new GgufMetadataReader().read(floatFile),
                "GGUF context length must use an integer metadata type.");
        expectIoMessage(() -> new GgufMetadataReader().read(doubleFile),
                "GGUF context length must use an integer metadata type.");
    }

    private static byte[] contextFixture(int type, long rawValue) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        writeInt(out, 0x46554747); writeInt(out, 3); writeLong(out, 12); writeLong(out, 2);
        writeString(out, "general.architecture"); writeInt(out, 8); writeString(out, "llama");
        writeString(out, "llama.context_length"); writeInt(out, type);
        if (type == 6) writeInt(out, (int) rawValue); else writeLong(out, rawValue);
        out.flush();
        return bytes.toByteArray();
    }

    private static void splitCountIsRejected(Path root) throws Exception {
        Path file = root.resolve("split-count.gguf");
        Files.write(file, splitFixture("split.count"));
        expectIo(() -> new GgufMetadataReader().read(file));
    }

    private static void splitIndexIsRejected(Path root) throws Exception {
        Path file = root.resolve("split-index.gguf");
        Files.write(file, splitFixture("split.no"));
        expectIo(() -> new GgufMetadataReader().read(file));
    }

    private static byte[] splitFixture(String splitKey) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        writeInt(out, 0x46554747); writeInt(out, 3); writeLong(out, 12); writeLong(out, 3);
        writeString(out, "general.architecture"); writeInt(out, 8); writeString(out, "llama");
        writeString(out, splitKey); writeInt(out, 4); writeInt(out, 2);
        writeString(out, "llama.context_length"); writeInt(out, 4); writeInt(out, 2048);
        out.flush();
        return bytes.toByteArray();
    }

    private static byte[] fixture(boolean duplicate, boolean oversized, boolean malformedUtf8,
                                  long arrayCount, int contextLength) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        writeInt(out, 0x46554747); writeInt(out, 3); writeLong(out, 12); writeLong(out, 4);

        writeString(out, "general.architecture"); writeInt(out, 8);
        if (malformedUtf8) {
            writeLong(out, 2); out.write(new byte[] {(byte) 0xc3, (byte) 0x28});
        } else {
            writeString(out, "llama");
        }

        writeString(out, duplicate ? "general.architecture" : "general.name"); writeInt(out, 8);
        if (oversized) {
            writeLong(out, 16 * 1024 + 1); out.write(new byte[16 * 1024 + 1]);
        } else {
            writeString(out, "Synthetic fixture");
        }

        writeString(out, "test.array"); writeInt(out, 9);
        writeInt(out, 8); writeLong(out, arrayCount);
        if (arrayCount <= 2) {
            writeString(out, "alpha"); writeString(out, "beta");
        }

        writeString(out, "llama.context_length"); writeInt(out, 4);
        writeInt(out, contextLength);
        out.flush();
        return bytes.toByteArray();
    }

    private static void writeString(DataOutputStream out, String value) throws IOException {
        byte[] encoded = value.getBytes(StandardCharsets.UTF_8);
        writeLong(out, encoded.length); out.write(encoded);
    }

    private static void writeInt(DataOutputStream out, int value) throws IOException {
        out.writeByte(value); out.writeByte(value >>> 8);
        out.writeByte(value >>> 16); out.writeByte(value >>> 24);
    }

    private static void writeLong(DataOutputStream out, long value) throws IOException {
        writeInt(out, (int) value); writeInt(out, (int) (value >>> 32));
    }

    private static void expectIoMessage(IoAction action, String expectedMessage) {
        try {
            action.run();
            throw new AssertionError("Expected IOException with message: " + expectedMessage);
        } catch (IOException expected) {
            assertions++;
            if (!expectedMessage.equals(expected.getMessage())) {
                throw new AssertionError("Unexpected diagnostic message: " + expected.getMessage());
            }
        }
    }

    private static void expectIo(IoAction action) {
        try { action.run(); throw new AssertionError("Expected IOException"); }
        catch (IOException expected) { assertions++; }
    }

    private static void expectIllegalArgument(Runnable action) {
        try { action.run(); throw new AssertionError("Expected IllegalArgumentException"); }
        catch (IllegalArgumentException expected) { assertions++; }
    }

    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }

    @FunctionalInterface private interface IoAction { void run() throws IOException; }
}
