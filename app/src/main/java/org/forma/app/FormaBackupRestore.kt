package org.forma.app

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.security.keystore.KeyProperties
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.CipherOutputStream
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class BackupDocument(
    val uri: String,
    val displayName: String,
    val mimeType: String,
    val starred: Boolean
)

data class BackupResult(val backedUp: Int, val bytes: Long)
data class RestoredDocument(val uri: String, val displayName: String)
data class BackupCollection(val name: String, val icon: String, val documentUris: Set<String>)
data class RestoredCollection(val name: String, val icon: String, val documents: Map<String, String>)
data class RestoreResult(
    val restored: Int,
    val failedNames: List<String>,
    val restoredDocuments: List<RestoredDocument>,
    val restoredCollections: List<RestoredCollection>
)

enum class BackupEncryptionMode { ENCRYPTED, UNENCRYPTED }

/**
 * Optional password-protected, authenticated archive of document CONTENTS. Unencrypted archives
 * use an explicit mode header and an unkeyed SHA-256 checksum for accidental-corruption detection.
 * Archive plaintext exists only in private app cache and is deleted in finally blocks.
 * Restores are staged and fully authenticated/validated before any destination write.
 */
object FormaBackupRestore {
    private val magic = byteArrayOf(0x46, 0x4f, 0x52, 0x4d, 0x41, 0x42, 0x4b, 0x31) // Stable FORMA archive identifier; the following version byte selects the format.
    private const val formatVersion = 1
    private const val kdfIterations = 310_000
    private const val saltBytes = 16
    private const val ivBytes = 12
    private const val tagBits = 128
    private const val maximumFiles = 500
    private const val maximumFileBytes = 100L * 1024L * 1024L
    private const val maximumTotalBytes = 500L * 1024L * 1024L
    private const val maximumArchiveBytes = 550L * 1024L * 1024L
    private const val manifestName = "forma-manifest.json"

    private data class ManifestEntry(
        val entryName: String,
        val displayName: String,
        val mimeType: String,
        val size: Long,
        val sha256: String,
        val starred: Boolean
    )

    private data class ManifestCollection(
        val name: String,
        val icon: String,
        val entries: Set<String>
    )

    private data class ValidatedArchive(
        val files: List<Pair<ManifestEntry, File>>,
        val collections: List<ManifestCollection>
    )

    fun createBackup(
        context: Context,
        documents: List<BackupDocument>,
        destination: Uri,
        password: CharArray?,
        collections: List<BackupCollection> = emptyList()
    ): BackupResult {
        val zipFile = File(context.cacheDir, "forma-backup-${UUID.randomUUID()}.zip")
        val encryptedFile = File(context.cacheDir, "forma-backup-${UUID.randomUUID()}.forma")
        try {
            password?.let(::validatePassword)
            require(documents.isNotEmpty() || collections.isNotEmpty()) { "There are no accessible documents or collections to back up." }
            require(documents.size <= maximumFiles) { "The backup contains too many files." }
            require(collections.size <= 100) { "The backup contains too many collections." }
            val manifestEntries = mutableListOf<ManifestEntry>()
            val entryNameByUri = linkedMapOf<String, String>()
            var totalBytes = 0L
            ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zip ->
                documents.forEachIndexed { index, document ->
                    val source = Uri.parse(document.uri)
                    val entryName = "payload/%06d".format(index)
                    val digest = MessageDigest.getInstance("SHA-256")
                    var fileBytes = 0L
                    val input = context.contentResolver.openInputStream(source)
                        ?: throw IOException("Could not read ${safeName(document.displayName)}.")
                    input.use { stream ->
                        zip.putNextEntry(ZipEntry(entryName))
                        val buffer = ByteArray(32 * 1024)
                        while (true) {
                            val count = stream.read(buffer)
                            if (count < 0) break
                            fileBytes += count
                            totalBytes += count
                            require(fileBytes <= maximumFileBytes) {
                                "${safeName(document.displayName)} exceeds the 100 MB per-file backup limit."
                            }
                            require(totalBytes <= maximumTotalBytes) {
                                "The backup exceeds the 500 MB total size limit."
                            }
                            digest.update(buffer, 0, count)
                            zip.write(buffer, 0, count)
                        }
                        zip.closeEntry()
                    }
                    entryNameByUri[document.uri] = entryName
                    manifestEntries += ManifestEntry(
                        entryName = entryName,
                        displayName = safeName(document.displayName),
                        mimeType = safeMime(document.mimeType),
                        size = fileBytes,
                        sha256 = digest.digest().toHex(),
                        starred = document.starred
                    )
                }
                require(collections.all { it.documentUris.size <= 500 }) {
                    "A backup collection contains too many files."
                }
                val totalCollectionReferences = collections.sumOf { it.documentUris.size.toLong() }
                require(totalCollectionReferences <= 20_000L) {
                    "The backup contains too many collection file references."
                }
                require(collections.all { collection -> collection.documentUris.all { it in entryNameByUri } }) {
                    "Some collection items are no longer in your accessible library. Re-select or remove those files before backing up."
                }
                val manifest = JSONObject()
                    .put("format", "FORMA_BACKUP")
                    .put("version", formatVersion)
                    .put("files", JSONArray().apply {
                        manifestEntries.forEach { item ->
                            put(
                                JSONObject()
                                    .put("entry", item.entryName)
                                    .put("name", item.displayName)
                                    .put("mime", item.mimeType)
                                    .put("size", item.size)
                                    .put("sha256", item.sha256)
                                    .put("starred", item.starred)
                            )
                        }
                    })
                    .put("collections", JSONArray().apply {
                        collections.forEach { collection ->
                            val entries = JSONArray()
                            collection.documentUris.mapNotNull { entryNameByUri[it] }
                                .forEach(entries::put)
                            put(
                                JSONObject()
                                    .put("name", safeCollectionName(collection.name))
                                    .put("icon", safeCollectionIcon(collection.icon))
                                    .put("entries", entries)
                            )
                        }
                    })
                    .toString()
                    .toByteArray(Charsets.UTF_8)
                zip.putNextEntry(ZipEntry(manifestName))
                zip.write(manifest)
                zip.closeEntry()
            }

            encryptArchive(zipFile, encryptedFile, password)
            try {
                val output = context.contentResolver.openOutputStream(destination, "wt")
                    ?: throw IOException("The selected backup destination cannot be written.")
                output.use { sink ->
                    FileInputStream(encryptedFile).use { source ->
                        val copiedBytes = source.copyTo(sink, 32 * 1024)
                        require(copiedBytes == encryptedFile.length()) {
                            "The storage provider did not write the complete backup archive."
                        }
                    }
                }
            } catch (failure: Exception) {
                // Do not delete the selected destination on failure. A document provider may
                // have returned an existing user-selected document; deleting it here could
                // destroy the user's previous backup. Leave any incomplete output visible so
                // the user can inspect and remove it safely.
                throw IOException(
                    "The backup could not be written completely. Check the selected destination before retrying.",
                    failure
                )
            }
            return BackupResult(manifestEntries.size, totalBytes)
        } finally {
            password?.fill('\u0000')
            zipFile.delete()
            encryptedFile.delete()
        }
    }

    fun restoreBackup(
        context: Context,
        source: Uri,
        destinationTree: Uri,
        password: CharArray?
    ): RestoreResult {
        val decryptedZip = File(context.cacheDir, "forma-restore-${UUID.randomUUID()}.zip")
        val stagingDirectory = File(context.cacheDir, "forma-restore-${UUID.randomUUID()}")
        try {
            password?.let(::validatePassword)
            require(DocumentsContract.isTreeUri(destinationTree)) {
                "Choose a folder using Android's folder picker."
            }
            decryptArchive(context, source, decryptedZip, password)
            require(stagingDirectory.mkdirs()) { "Could not create a private restore staging directory." }
            val validatedArchive = extractAndValidate(decryptedZip, stagingDirectory)
            val stagedFiles = validatedArchive.files
            val restoredUriByEntry = linkedMapOf<String, String>()
            val restoredNameByEntry = linkedMapOf<String, String>()
            val rootDocument = DocumentsContract.buildDocumentUriUsingTree(
                destinationTree,
                DocumentsContract.getTreeDocumentId(destinationTree)
            )
            val failures = mutableListOf<String>()
            var restored = 0
            val restoredDocuments = mutableListOf<RestoredDocument>()
            stagedFiles.forEach { (entry, stagedFile) ->
                var createdUri: Uri? = null
                try {
                    val created = DocumentsContract.createDocument(
                        context.contentResolver,
                        rootDocument,
                        entry.mimeType,
                        entry.displayName
                    ) ?: throw IOException("The storage provider refused to create the file.")
                    createdUri = created
                    context.contentResolver.openOutputStream(created, "w")?.use { output ->
                        FileInputStream(stagedFile).use { input -> input.copyTo(output, 32 * 1024) }
                    } ?: throw IOException("The restored file could not be written.")
                    val documentId = DocumentsContract.getDocumentId(created)
                    val treeScopedUri = DocumentsContract.buildDocumentUriUsingTree(destinationTree, documentId)
                    restoredDocuments += RestoredDocument(treeScopedUri.toString(), entry.displayName)
                    restoredUriByEntry[entry.entryName] = treeScopedUri.toString()
                    restoredNameByEntry[entry.entryName] = entry.displayName
                    restored++
                } catch (_: Exception) {
                    createdUri?.let { partialUri ->
                        runCatching { DocumentsContract.deleteDocument(context.contentResolver, partialUri) }
                    }
                    failures += entry.displayName
                }
            }
            val restoredCollections = validatedArchive.collections.map { collection ->
                RestoredCollection(
                    name = collection.name,
                    icon = collection.icon,
                    documents = collection.entries.mapNotNull { entryName ->
                        val uri = restoredUriByEntry[entryName] ?: return@mapNotNull null
                        val displayName = restoredNameByEntry[entryName] ?: return@mapNotNull null
                        uri to displayName
                    }.toMap()
                )
            }
            return RestoreResult(restored, failures, restoredDocuments, restoredCollections)
        } finally {
            password?.fill('\u0000')
            decryptedZip.delete()
            stagingDirectory.deleteRecursively()
        }
    }

    private fun encryptArchive(plainFile: File, encryptedFile: File, password: CharArray?) {
        if (password != null) {
            FileInputStream(plainFile).use { input ->
                FileOutputStream(encryptedFile).use { output ->
                    encryptArchiveStreams(input, output, password)
                }
            }
            return
        }

        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(plainFile).use { input ->
            val buffer = ByteArray(32 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        FileInputStream(plainFile).use { input ->
            FileOutputStream(encryptedFile).use { output ->
                writeUnencryptedArchiveStreams(input, output, plainFile.length(), digest.digest())
            }
        }
    }

    internal fun writeUnencryptedArchiveStreams(
        input: java.io.InputStream,
        output: java.io.OutputStream,
        payloadLength: Long,
        payloadSha256: ByteArray
    ) {
        require(payloadLength in 1..maximumArchiveBytes) { "The unencrypted backup has an invalid size." }
        require(payloadSha256.size == 32) { "The unencrypted backup checksum is invalid." }
        val raw = DataOutputStream(BufferedOutputStream(output))
        raw.write(magic)
        raw.writeByte(2)
        raw.writeByte(0)
        raw.writeLong(payloadLength)
        raw.write(payloadSha256)
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(32 * 1024)
        var remaining = payloadLength
        while (remaining > 0) {
            val count = input.read(buffer, 0, minOf(buffer.size.toLong(), remaining).toInt())
            if (count < 0) throw IOException("The unencrypted backup source ended unexpectedly.")
            digest.update(buffer, 0, count)
            raw.write(buffer, 0, count)
            remaining -= count
        }
        require(input.read() == -1) { "The unencrypted backup source changed while it was being written." }
        require(MessageDigest.isEqual(payloadSha256, digest.digest())) {
            "The unencrypted backup source changed while it was being written."
        }
        raw.flush()
    }

    internal fun encryptArchiveStreams(
        input: java.io.InputStream,
        output: java.io.OutputStream,
        password: CharArray
    ) {
        validatePassword(password)
        val random = SecureRandom()
        val salt = ByteArray(saltBytes).also(random::nextBytes)
        val iv = ByteArray(ivBytes).also(random::nextBytes)
        val version = 2
        val mode = 1
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt), GCMParameterSpec(tagBits, iv))
        cipher.updateAAD(magic + byteArrayOf(version.toByte(), mode.toByte()))
        val raw = DataOutputStream(BufferedOutputStream(output))
        raw.write(magic)
        raw.writeByte(version)
        raw.writeByte(mode)
        raw.writeInt(kdfIterations)
        raw.write(salt)
        raw.write(iv)
        raw.flush()
        val encrypted = CipherOutputStream(raw, cipher)
        encrypted.use { sink -> input.copyTo(sink, 32 * 1024) }
    }

    private fun decryptArchive(context: Context, source: Uri, destination: File, password: CharArray?) {
        val input = context.contentResolver.openInputStream(source)
            ?: throw IOException("The selected backup cannot be opened.")
        input.use { sourceStream ->
            FileOutputStream(destination).use { output ->
                decryptArchiveStreams(sourceStream, output, password)
            }
        }
    }

    internal fun inspectBackupEncryption(context: Context, source: Uri): BackupEncryptionMode {
        val input = context.contentResolver.openInputStream(source)
            ?: throw IOException("The selected backup cannot be opened.")
        input.use { stream ->
            val header = DataInputStream(BufferedInputStream(stream))
            val foundMagic = ByteArray(magic.size)
            header.readFully(foundMagic)
            require(foundMagic.contentEquals(magic)) { "This is not a FORMA backup archive." }
            return when (val version = header.readUnsignedByte()) {
                1 -> BackupEncryptionMode.ENCRYPTED
                2 -> when (header.readUnsignedByte()) {
                    0 -> BackupEncryptionMode.UNENCRYPTED
                    1 -> BackupEncryptionMode.ENCRYPTED
                    else -> throw IOException("This backup uses an unsupported security mode.")
                }
                else -> throw IOException("FORMA backup version $version is not supported.")
            }
        }
    }

    internal fun decryptArchiveStreams(
        input: java.io.InputStream,
        output: java.io.OutputStream,
        password: CharArray?
    ) {
        val encrypted = DataInputStream(BufferedInputStream(input))
        val foundMagic = ByteArray(magic.size)
        encrypted.readFully(foundMagic)
        require(foundMagic.contentEquals(magic)) { "This is not a FORMA backup archive." }
        val version = encrypted.readUnsignedByte()

        when (version) {
            1 -> {
                val secret = password ?: throw IllegalArgumentException("This older backup is encrypted and requires its password.")
                validatePassword(secret)
                val iterations = encrypted.readInt()
                require(iterations == kdfIterations) { "The backup uses unsupported encryption settings." }
                val salt = ByteArray(saltBytes).also(encrypted::readFully)
                val iv = ByteArray(ivBytes).also(encrypted::readFully)
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, deriveKey(secret, salt), GCMParameterSpec(tagBits, iv))
                cipher.updateAAD(magic + byteArrayOf(1))
                decryptAuthenticatedPayload(encrypted, output, cipher)
            }
            2 -> {
                when (val mode = encrypted.readUnsignedByte()) {
                    0 -> {
                        require(password == null) { "This backup is not password-protected." }
                        val payloadLength = encrypted.readLong()
                        require(payloadLength in 1..maximumArchiveBytes) {
                            "The unencrypted backup has an invalid size."
                        }
                        val expectedDigest = ByteArray(32).also(encrypted::readFully)
                        val digest = MessageDigest.getInstance("SHA-256")
                        val buffer = ByteArray(32 * 1024)
                        var remaining = payloadLength
                        while (remaining > 0) {
                            val count = encrypted.read(buffer, 0, minOf(buffer.size.toLong(), remaining).toInt())
                            if (count < 0) throw IOException("The unencrypted backup is incomplete.")
                            digest.update(buffer, 0, count)
                            output.write(buffer, 0, count)
                            remaining -= count
                        }
                        require(encrypted.read() == -1) { "The backup contains unexpected trailing data." }
                        require(MessageDigest.isEqual(expectedDigest, digest.digest())) {
                            "The unencrypted backup failed its integrity check."
                        }
                    }
                    1 -> {
                        val secret = password ?: throw IllegalArgumentException("This backup is encrypted and requires its password.")
                        validatePassword(secret)
                        val iterations = encrypted.readInt()
                        require(iterations == kdfIterations) { "The backup uses unsupported encryption settings." }
                        val salt = ByteArray(saltBytes).also(encrypted::readFully)
                        val iv = ByteArray(ivBytes).also(encrypted::readFully)
                        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                        cipher.init(Cipher.DECRYPT_MODE, deriveKey(secret, salt), GCMParameterSpec(tagBits, iv))
                        cipher.updateAAD(magic + byteArrayOf(2, 1))
                        decryptAuthenticatedPayload(encrypted, output, cipher)
                    }
                    else -> throw IOException("This backup uses an unsupported security mode.")
                }
            }
            else -> throw IOException("This FORMA backup version is not supported.")
        }
    }

    private fun decryptAuthenticatedPayload(
        input: DataInputStream,
        output: java.io.OutputStream,
        cipher: Cipher
    ) {
        var encryptedBytes = 0L
        val buffer = ByteArray(32 * 1024)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            encryptedBytes += count
            require(encryptedBytes <= maximumArchiveBytes) {
                "The encrypted backup is larger than the allowed limit."
            }
            val plainChunk = cipher.update(buffer, 0, count)
            if (plainChunk != null && plainChunk.isNotEmpty()) output.write(plainChunk)
        }
        // GCM authentication is checked before the caller can use the staged plaintext.
        val finalChunk = cipher.doFinal()
        if (finalChunk.isNotEmpty()) output.write(finalChunk)
    }

    private fun extractAndValidate(zipFile: File, stagingDirectory: File): ValidatedArchive {
        val stagedByEntry = linkedMapOf<String, Triple<File, Long, String>>()
        var totalBytes = 0L
        var manifestBytes: ByteArray? = null
        ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zip ->
            while (true) {
                val item = zip.nextEntry ?: break
                val name = item.name
                require(!item.isDirectory && !name.startsWith("/") && !name.contains("..") && !name.contains('\\')) {
                    "The backup contains an unsafe archive path."
                }
                if (name == manifestName) {
                    require(manifestBytes == null) { "The backup contains duplicate manifests." }
                    val output = java.io.ByteArrayOutputStream()
                    val manifestBuffer = ByteArray(8 * 1024)
                    var manifestSize = 0L
                    while (true) {
                        val count = zip.read(manifestBuffer)
                        if (count < 0) break
                        manifestSize += count.toLong()
                        require(manifestSize <= 1_048_576L) {
                            "The backup manifest is too large."
                        }
                        output.write(manifestBuffer, 0, count)
                    }
                    manifestBytes = output.toByteArray()
                } else {
                    require(name.matches(Regex("payload/[0-9]{6}"))) { "The backup contains an unexpected file entry." }
                    require(stagedByEntry.size < maximumFiles) { "The backup contains too many files." }
                    val file = File(stagingDirectory, "restore-${stagedByEntry.size}.bin")
                    val digest = MessageDigest.getInstance("SHA-256")
                    var size = 0L
                    FileOutputStream(file).use { output ->
                        val buffer = ByteArray(32 * 1024)
                        while (true) {
                            val count = zip.read(buffer)
                            if (count < 0) break
                            size += count
                            totalBytes += count
                            require(size <= maximumFileBytes && totalBytes <= maximumTotalBytes) {
                                "The backup expands beyond the allowed size limits."
                            }
                            digest.update(buffer, 0, count)
                            output.write(buffer, 0, count)
                        }
                    }
                    val fileDigest = digest.digest().toHex()
                    require(stagedByEntry.put(name, Triple(file, size, fileDigest)) == null) {
                        "The backup contains duplicate file entries."
                    }
                }
                zip.closeEntry()
            }
        }
        val manifest = manifestBytes ?: throw IOException("The backup manifest is missing.")
        val root = JSONObject(manifest.toString(Charsets.UTF_8))
        require(root.optString("format") == "FORMA_BACKUP" && root.optInt("version") == formatVersion) {
            "The backup manifest is invalid or unsupported."
        }
        val array = root.optJSONArray("files") ?: throw IOException("The backup file list is missing.")
        require(array.length() == stagedByEntry.size && array.length() <= maximumFiles) {
            "The backup file list does not match its contents."
        }
        val validated = mutableListOf<Pair<ManifestEntry, File>>()
        val seen = mutableSetOf<String>()
        for (index in 0 until array.length()) {
            val item = array.getJSONObject(index)
            val entry = ManifestEntry(
                entryName = item.getString("entry"),
                displayName = safeName(item.getString("name")),
                mimeType = safeMime(item.optString("mime")),
                size = item.getLong("size"),
                sha256 = item.getString("sha256"),
                starred = item.optBoolean("starred")
            )
            require(seen.add(entry.entryName)) { "The backup manifest contains duplicate file references." }
            val staged = stagedByEntry[entry.entryName] ?: throw IOException("A backup file is missing.")
            require(staged.second == entry.size && staged.third == entry.sha256) {
                "A backup file failed its integrity check: ${entry.displayName}."
            }
            validated += entry to staged.first
        }
        require(seen.size == stagedByEntry.size) { "The backup contains unlisted files." }

        val collectionArray = root.optJSONArray("collections") ?: JSONArray()
        require(collectionArray.length() <= 100) { "The backup contains too many collections." }
        val allowedCollectionIcons = setOf("folder", "briefcase", "graduation-cap", "receipt", "heart", "bookmark")
        val validatedCollections = mutableListOf<ManifestCollection>()
        val collectionNames = mutableSetOf<String>()
        for (index in 0 until collectionArray.length()) {
            val item = collectionArray.getJSONObject(index)
            val name = safeCollectionName(item.getString("name"))
            require(collectionNames.add(name.lowercase(java.util.Locale.ROOT))) {
                "The backup contains duplicate collection names."
            }
            val icon = item.optString("icon").takeIf { it in allowedCollectionIcons } ?: "folder"
            val entriesArray = item.optJSONArray("entries") ?: JSONArray()
            require(entriesArray.length() <= 500) { "A backup collection contains too many files." }
            val entries = linkedSetOf<String>()
            for (entryIndex in 0 until entriesArray.length()) {
                val entryName = entriesArray.getString(entryIndex)
                require(entryName in seen && entries.add(entryName)) {
                    "A backup collection references an invalid or duplicate file."
                }
            }
            validatedCollections += ManifestCollection(name, icon, entries)
        }
        return ValidatedArchive(validated, validatedCollections)
    }

    private fun deriveKey(password: CharArray, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password, salt, kdfIterations, 256)
        return try {
            val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            try {
                SecretKeySpec(bytes, KeyProperties.KEY_ALGORITHM_AES)
            } finally {
                bytes.fill(0)
            }
        } finally {
            spec.clearPassword()
        }
    }

    internal fun validatePassword(password: CharArray) {
        require(password.size >= 12 && password.size <= 128) {
            "Use a backup password between 12 and 128 characters."
        }
    }

    internal fun safeName(value: String): String {
        val leafName = value.substringAfterLast('/').substringAfterLast('\\')
        val cleaned = leafName.filterNot { it.isISOControl() }
            .trim().take(180)
        require(cleaned.isNotBlank() && cleaned != "." && cleaned != "..") {
            "A backup contains an invalid filename."
        }
        return cleaned
    }

    private fun safeCollectionName(value: String): String {
        val cleaned = value.filterNot { it.isISOControl() || it == '/' || it == '\\' }
            .trim()
            .take(48)
        require(cleaned.isNotBlank()) { "The backup contains an invalid collection name." }
        return cleaned
    }

    private fun safeCollectionIcon(value: String): String =
        value.takeIf { it in setOf("folder", "briefcase", "graduation-cap", "receipt", "heart", "bookmark") }
            ?: "folder"

    private fun safeMime(value: String): String =
        value.takeIf { it.matches(Regex("[A-Za-z0-9!#$&^_.+-]{1,80}/[A-Za-z0-9!#$&^_.+-]{1,80}")) }
            ?: "application/octet-stream"

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
