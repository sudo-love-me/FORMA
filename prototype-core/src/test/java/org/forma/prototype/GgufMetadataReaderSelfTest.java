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
            validMetadataIsRead();
            truncatedMetadataFailsClosed(root);
            duplicateKeysAreRejected(root);
            oversizedStringIsRejected(root);
            malformedUtf8IsRejected(root);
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

    private static void validMetadataIsRead() throws Exception {
        Path file = Files.createTempFile("forma-valid-", ".gguf");
        try {
            Files.write(file, fixture(false, false, false));
            GgufMetadataReader.Metadata metadata = new GgufMetadataReader().read(file);
            check(metadata.version() == 3, "version");
            check(metadata.tensorCount() == 12, "tensor count");
            check(metadata.metadataCount() == 2, "metadata count");
            check("llama".equals(metadata.architecture()), "architecture");
            check("Synthetic fixture".equals(metadata.name()), "model name");
            check(metadata.contextLength() == -1, "missing context is represented explicitly");
        } finally { Files.deleteIfExists(file); }
    }

    private static void truncatedMetadataFailsClosed(Path root) throws Exception {
        Path file = root.resolve("truncated.gguf");
        byte[] bytes = fixture(false, false, false);
        Files.write(file, java.util.Arrays.copyOf(bytes, bytes.length - 2));
        expectIo(() -> new GgufMetadataReader().read(file));
    }

    private static void duplicateKeysAreRejected(Path root) throws Exception {
        Path file = root.resolve("duplicate.gguf");
        Files.write(file, fixture(true, false, false));
        expectIo(() -> new GgufMetadataReader().read(file));
    }

    private static void oversizedStringIsRejected(Path root) throws Exception {
        Path file = root.resolve("oversized.gguf");
        Files.write(file, fixture(false, true, false));
        expectIo(() -> new GgufMetadataReader().read(file));
    }

    private static void malformedUtf8IsRejected(Path root) throws Exception {
        Path file = root.resolve("utf8.gguf");
        Files.write(file, fixture(false, false, true));
        expectIo(() -> new GgufMetadataReader().read(file));
    }

    private static byte[] fixture(boolean duplicate, boolean oversized, boolean malformedUtf8)
            throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        writeInt(out, 0x46554747); writeInt(out, 3); writeLong(out, 12); writeLong(out, 2);
        writeString(out, "general.architecture"); writeInt(out, 8);
        if (malformedUtf8) {
            writeLong(out, 2); out.write(new byte[] {(byte) 0xc3, (byte) 0x28});
        } else {
            writeString(out, "llama");
        }
        if (oversized) {
            writeString(out, "general.name"); writeInt(out, 8);
            writeLong(out, 16 * 1024 + 1); out.write(new byte[16 * 1024 + 1]);
        } else if (duplicate) {
            writeString(out, "general.architecture"); writeInt(out, 8); writeString(out, "other");
        } else {
            writeString(out, "general.name"); writeInt(out, 8); writeString(out, "Synthetic fixture");
        }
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

    private static void expectIo(IoAction action) {
        try { action.run(); throw new AssertionError("Expected IOException"); }
        catch (IOException expected) { assertions++; }
    }

    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }

    @FunctionalInterface private interface IoAction { void run() throws IOException; }
}
