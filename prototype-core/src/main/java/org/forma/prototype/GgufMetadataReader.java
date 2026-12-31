package org.forma.prototype;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/** Bounded GGUF header/metadata reader. It never allocates based on untrusted counts. */
public final class GgufMetadataReader {
    private static final long MAX_FILE_BYTES = BoundedModelStager.MAX_ALLOWED_MODEL_BYTES;
    private static final int MAX_METADATA_ENTRIES = 4096;
    private static final int MAX_KEY_BYTES = 1024;
    private static final int MAX_STRING_BYTES = 16 * 1024;
    private static final long MAX_ARRAY_ELEMENTS = 200_000L;
    private static final long MAX_METADATA_BYTES = 8L * 1024L * 1024L;

    public Metadata read(Path modelPath) throws IOException {
        if (modelPath == null || !Files.isRegularFile(modelPath)) {
            throw new IOException("Model file is unavailable.");
        }
        long fileSize = Files.size(modelPath);
        if (fileSize < 24 || fileSize > MAX_FILE_BYTES) {
            throw new IOException("Model file size is outside supported bounds.");
        }

        try (DataInputStream input = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(modelPath)))) {
            Reader reader = new Reader(input, fileSize);
            if (reader.readInt32() != 0x46554747) {
                throw new IOException("GGUF magic is invalid.");
            }
            long version = reader.readUInt32();
            if (version < 1 || version > 3) {
                throw new IOException("GGUF version is unsupported.");
            }
            long tensorCount = reader.readUInt64();
            long metadataCount = reader.readUInt64();
            if (tensorCount < 0 || tensorCount > 10_000_000L
                    || metadataCount < 0 || metadataCount > MAX_METADATA_ENTRIES) {
                throw new IOException("GGUF header counts exceed supported bounds.");
            }

            Set<String> keys = new HashSet<>();
            String architecture = null;
            String name = null;
            long contextLength = -1L;
            boolean contextLengthDeclared = false;
            for (long index = 0; index < metadataCount; index++) {
                String key = reader.readString(MAX_KEY_BYTES);
                if (key.isEmpty() || !keys.add(key)) {
                    throw new IOException("GGUF metadata contains an empty or duplicate key.");
                }
                // This prototype stages one physical GGUF file only. Reject shard metadata
                // before native loading; silently accepting one shard would produce an
                // incomplete model and may trigger unsafe native assumptions.
                if ("split.count".equals(key) || "split.no".equals(key)) {
                    throw new IOException("Split GGUF models are not supported by this prototype.");
                }
                int type = reader.readInt32();
                Object value = reader.readValue(type, 0);
                if ("general.architecture".equals(key) && value instanceof String) {
                    architecture = (String) value;
                } else if ("general.name".equals(key) && value instanceof String) {
                    name = (String) value;
                } else if (key.endsWith(".context_length")) {
                    if (!(value instanceof Byte || value instanceof Short
                            || value instanceof Integer || value instanceof Long)) {
                        throw new IOException("GGUF context length must use an integer metadata type.");
                    }
                    contextLength = ((Number) value).longValue();
                    if (contextLength <= 0) {
                        throw new IOException("GGUF context length is invalid.");
                    }
                    contextLengthDeclared = true;
                }
            }
            if (architecture == null || architecture.isBlank()) {
                throw new IOException("GGUF architecture metadata is missing.");
            }
            if (contextLengthDeclared && contextLength <= 0) {
                throw new IOException("GGUF context length is invalid.");
            }
            return new Metadata((int) version, tensorCount, metadataCount,
                    architecture, name, contextLength, reader.position());
        } catch (EOFException truncated) {
            throw new IOException("GGUF metadata is truncated.", truncated);
        }
    }

    public static final class Metadata {
        private final int version;
        private final long tensorCount;
        private final long metadataCount;
        private final String architecture;
        private final String name;
        private final long contextLength;
        private final long metadataEndOffset;

        private Metadata(int version, long tensorCount, long metadataCount,
                         String architecture, String name, long contextLength,
                         long metadataEndOffset) {
            this.version = version;
            this.tensorCount = tensorCount;
            this.metadataCount = metadataCount;
            this.architecture = architecture;
            this.name = name;
            this.contextLength = contextLength;
            this.metadataEndOffset = metadataEndOffset;
        }

        public int version() { return version; }
        public long tensorCount() { return tensorCount; }
        public long metadataCount() { return metadataCount; }
        public String architecture() { return architecture; }
        public String name() { return name; }
        public long contextLength() { return contextLength; }
        public long metadataEndOffset() { return metadataEndOffset; }
    }

    private static final class Reader {
        private final DataInputStream input;
        private final long fileSize;
        private long position;

        private Reader(DataInputStream input, long fileSize) {
            this.input = input;
            this.fileSize = fileSize;
        }

        long position() { return position; }

        int readByte() throws IOException {
            ensureAvailable(1);
            int value = input.readUnsignedByte();
            position++;
            return value;
        }

        int readInt32() throws IOException { return (int) readUInt32(); }

        long readUInt32() throws IOException {
            long a = readByte();
            long b = readByte();
            long c = readByte();
            long d = readByte();
            return a | (b << 8) | (c << 16) | (d << 24);
        }

        long readUInt64() throws IOException {
            long low = readUInt32();
            long high = readUInt32();
            if ((high & 0x80000000L) != 0) {
                throw new IOException("GGUF unsigned integer exceeds supported range.");
            }
            return low | (high << 32);
        }

        String readString(int maximumBytes) throws IOException {
            long length = readUInt64();
            if (length < 0 || length > maximumBytes) {
                throw new IOException("GGUF string exceeds supported bounds.");
            }
            ensureAvailable(length);
            byte[] bytes = new byte[(int) length];
            input.readFully(bytes);
            position += length;
            try {
                return StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(bytes)).toString();
            } catch (CharacterCodingException malformed) {
                throw new IOException("GGUF metadata contains invalid UTF-8.", malformed);
            }
        }

        Object readValue(int type, int depth) throws IOException {
            if (depth > 1 || type < 0 || type > 12 || (depth > 0 && type == 9)) {
                throw new IOException("GGUF metadata value type is unsupported.");
            }
            switch (type) {
                case 0: return readByte();
                case 1: return (byte) readByte();
                case 2: return readUInt16();
                case 3: return (short) readUInt16();
                case 4: return readUInt32();
                case 5: return readInt32();
                case 6: return Float.intBitsToFloat(readInt32());
                case 7:
                    int bool = readByte();
                    if (bool > 1) throw new IOException("GGUF boolean value is invalid.");
                    return bool == 1;
                case 8: return readString(MAX_STRING_BYTES);
                case 9:
                    int elementType = readInt32();
                    long count = readUInt64();
                    if (elementType < 0 || elementType > 12 || elementType == 9
                            || count < 0 || count > MAX_ARRAY_ELEMENTS) {
                        throw new IOException("GGUF metadata array exceeds supported bounds.");
                    }
                    for (long i = 0; i < count; i++) readValue(elementType, 1);
                    return null;
                case 10: return readUInt64();
                case 11: return readInt64();
                case 12: return Double.longBitsToDouble(readInt64());
                default: throw new IOException("GGUF metadata value type is unsupported.");
            }
        }

        private int readUInt16() throws IOException {
            return readByte() | (readByte() << 8);
        }

        private long readInt64() throws IOException {
            long low = readUInt32();
            long high = readUInt32();
            return low | (high << 32);
        }

        private void ensureAvailable(long count) throws IOException {
            if (count < 0 || position > fileSize - count
                    || position > MAX_METADATA_BYTES - count) {
                throw new EOFException("GGUF metadata exceeds the inspection or file bounds.");
            }
        }
    }
}