package org.forma.prototype;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/** Streams a user-selected GGUF into app-private storage without buffering the model in memory. */
public final class BoundedModelStager {
    public static final long MAX_ALLOWED_MODEL_BYTES = 1_500_000_000L;
    private static final int HEADER_BYTES = 8;
    private static final int BUFFER_BYTES = 32 * 1024;
    private static final Object PUBLICATION_LOCK = new Object();
    private final long maximumBytes;

    public BoundedModelStager(long maximumBytes) {
        if (maximumBytes < HEADER_BYTES || maximumBytes > MAX_ALLOWED_MODEL_BYTES) {
            throw new IllegalArgumentException("Model size limit is outside the supported range.");
        }
        this.maximumBytes = maximumBytes;
    }

    /** Caller owns source. The destination directory must be private to the calling application. */
    public ModelArtifact stage(InputStream source, Path privateDirectory) throws IOException {
        Objects.requireNonNull(source, "Source stream is required.");
        Objects.requireNonNull(privateDirectory, "Private destination is required.");
        Path directory = privateDirectory.toAbsolutePath().normalize();
        try {
            Files.createDirectories(directory);
        } catch (java.nio.file.AccessDeniedException | SecurityException denied) {
            throw new IOException("Private model storage denied: directory creation.", denied);
        }
        if (Files.isSymbolicLink(directory)
                || !Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Private model destination is not a regular directory.");
        }

        final Path temporary;
        try {
            temporary = Files.createTempFile(directory, ".forma-model-", ".partial");
        } catch (java.nio.file.AccessDeniedException | SecurityException denied) {
            throw new IOException("Private model storage denied: temporary file creation.", denied);
        }
        try {
            MessageDigest digest = newSha256();
            byte[] header = new byte[HEADER_BYTES];
            int headerCount = 0;
            byte[] buffer = new byte[BUFFER_BYTES];
            long total = 0L;

            final OutputStream openedOutput;
            try {
                openedOutput = Files.newOutputStream(temporary);
            } catch (java.nio.file.AccessDeniedException | SecurityException denied) {
                throw new IOException("Private model storage denied: temporary file opening.", denied);
            }
            try (OutputStream output = openedOutput) {
                while (true) {
                    int count = source.read(buffer);
                    if (count < 0) break;
                    if (count == 0) {
                        int one = source.read();
                        if (one < 0) break;
                        if (total >= maximumBytes) {
                            throw new IOException("Model file exceeds the configured size limit.");
                        }
                        byte value = (byte) one;
                        if (headerCount < HEADER_BYTES) header[headerCount++] = value;
                        try {
                            output.write(one);
                        } catch (java.nio.file.AccessDeniedException | SecurityException denied) {
                            throw new IOException("Private model storage denied: model write.", denied);
                        }
                        digest.update(value);
                        total++;
                        continue;
                    }
                    if (count > maximumBytes - total) {
                        throw new IOException("Model file exceeds the configured size limit.");
                    }
                    int copy = Math.min(HEADER_BYTES - headerCount, count);
                    if (copy > 0) {
                        System.arraycopy(buffer, 0, header, headerCount, copy);
                        headerCount += copy;
                    }
                    try {
                        output.write(buffer, 0, count);
                    } catch (java.nio.file.AccessDeniedException | SecurityException denied) {
                        throw new IOException("Private model storage denied: model write.", denied);
                    }
                    digest.update(buffer, 0, count);
                    total += count;
                }
            }

            validateHeader(header, headerCount);
            String sha256 = toHex(digest.digest());
            Path destination = directory.resolve(sha256 + ".gguf");
            synchronized (PUBLICATION_LOCK) {
                try {
                    if (Files.exists(destination, LinkOption.NOFOLLOW_LINKS)) {
                        verifyExisting(destination, total, sha256);
                    } else {
                        // Both paths are in the same app-private directory. Require an
                        // atomic same-filesystem rename; if the provider cannot guarantee it,
                        // fail closed and let the outer cleanup remove the partial file.
                        // The process-wide lock serializes this app's publishers, and the
                        // app-private directory prevents external writers from racing publication.
                        Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE);
                    }
                } catch (FileAlreadyExistsException concurrentPublication) {
                    // Defensive handling for a destination created outside this process lock.
                    verifyExisting(destination, total, sha256);
                } catch (java.nio.file.AccessDeniedException | SecurityException denied) {
                    throw new IOException("Private model storage denied: atomic publication.", denied);
                }
            }
            Files.deleteIfExists(temporary);
            return new ModelArtifact(destination, total, sha256);
        } catch (IOException | RuntimeException | Error failure) {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    private static void validateHeader(byte[] header, int count) throws IOException {
        if (count != HEADER_BYTES || header[0] != 'G' || header[1] != 'G'
                || header[2] != 'U' || header[3] != 'F') {
            throw new IOException("Selected file is not a valid GGUF header.");
        }
        int version = (header[4] & 0xff) | ((header[5] & 0xff) << 8)
                | ((header[6] & 0xff) << 16) | ((header[7] & 0xff) << 24);
        if (version < 1 || version > 3) {
            throw new IOException("GGUF version is not supported by this prototype.");
        }
    }

    private static void verifyExisting(Path path, long expectedSize, String expectedSha) throws IOException {
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)
                || Files.size(path) != expectedSize || !sha256(path).equals(expectedSha)) {
            throw new IOException("Existing model artifact failed integrity verification.");
        }
    }

    private static String sha256(Path path) throws IOException {
        MessageDigest digest = newSha256();
        byte[] buffer = new byte[BUFFER_BYTES];
        try (InputStream input = Files.newInputStream(path)) {
            int count;
            while ((count = input.read(buffer)) >= 0) {
                if (count > 0) digest.update(buffer, 0, count);
            }
        }
        return toHex(digest.digest());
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

    private static MessageDigest newSha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("SHA-256 is unavailable.", unavailable);
        }
    }

    public static final class ModelArtifact {
        private final Path path;
        private final long sizeBytes;
        private final String sha256;

        private ModelArtifact(Path path, long sizeBytes, String sha256) {
            this.path = path;
            this.sizeBytes = sizeBytes;
            this.sha256 = sha256;
        }

        public Path path() { return path; }
        public long sizeBytes() { return sizeBytes; }
        public String sha256() { return sha256; }
    }
}
