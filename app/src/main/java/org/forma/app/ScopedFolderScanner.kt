package org.forma.app

import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/**
 * Performs a bounded metadata-only scan beneath one folder explicitly selected by the user.
 * It never opens file contents and never follows symbolic links outside the selected tree.
 */
internal data class ScopedFolderScanResult(
    val files: List<File>,
    val directoriesVisited: Int,
    val filesDiscovered: Int,
    val limitReached: Boolean,
    val message: String? = null
)

internal object ScopedFolderScanner {
    private const val MAX_DEPTH = 6
    private const val MAX_DIRECTORIES = 300
    private const val MAX_FILES = 3_000
    private const val MAX_DURATION_MILLIS = 8_000L

    private data class PendingDirectory(val directory: File, val depth: Int)

    suspend fun scan(storageRoot: File, selectedDirectory: File): ScopedFolderScanResult = withContext(Dispatchers.IO) {
        val root = storageRoot.canonicalFile
        val selected = selectedDirectory.canonicalFile
        val rootPrefix = root.path.trimEnd(File.separatorChar) + File.separator
        val selectedPrefix = selected.path.trimEnd(File.separatorChar) + File.separator

        require(selected != root) { "Select a specific folder rather than the storage root." }
        require(selected.path.startsWith(rootPrefix)) { "The selected folder is outside shared storage." }
        require(selected.isDirectory && selected.canRead()) { "The selected folder is not readable." }
        require(!isProtectedPath(root, selected)) { "This Android-protected folder cannot be scanned." }

        val startedAt = System.nanoTime()
        val pending = ArrayDeque<PendingDirectory>()
        val visitedPaths = HashSet<String>()
        val discovered = ArrayList<File>()
        pending.addLast(PendingDirectory(selected, 0))
        var directoriesVisited = 0
        var limitReached = false
        var limitMessage: String? = null

        while (pending.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            if (elapsedMillis(startedAt) >= MAX_DURATION_MILLIS) {
                limitReached = true
                limitMessage = "The 8-second time limit was reached. Results may be incomplete."
                break
            }
            if (directoriesVisited >= MAX_DIRECTORIES || discovered.size >= MAX_FILES) {
                limitReached = true
                limitMessage = "A scan limit was reached. Results may be incomplete."
                break
            }

            val next = pending.removeFirst()
            val directory = try {
                next.directory.canonicalFile
            } catch (_: IOException) {
                continue
            } catch (_: SecurityException) {
                continue
            }

            if ((directory != selected && !directory.path.startsWith(selectedPrefix)) ||
                !directory.isDirectory ||
                !directory.canRead() ||
                !visitedPaths.add(directory.path) ||
                isProtectedPath(root, directory)
            ) {
                continue
            }

            directoriesVisited++
            try {
                Files.newDirectoryStream(directory.toPath()).use { entries ->
                    for (entryPath in entries) {
                        currentCoroutineContext().ensureActive()
                        if (elapsedMillis(startedAt) >= MAX_DURATION_MILLIS ||
                            discovered.size >= MAX_FILES
                        ) {
                            limitReached = true
                            limitMessage = "A scan limit was reached. Results may be incomplete."
                            break
                        }

                        if (Files.isSymbolicLink(entryPath)) continue
                        val child = entryPath.toFile()
                        if (child.name.startsWith(".")) continue

                        val canonical = try {
                            child.canonicalFile
                        } catch (_: IOException) {
                            continue
                        } catch (_: SecurityException) {
                            continue
                        }

                        // Requiring the canonical parent to equal this directory skips symlinks.
                        if (canonical.parentFile != directory || !canonical.path.startsWith(selectedPrefix)) {
                            continue
                        }
                        if (isProtectedPath(root, canonical)) continue

                        try {
                            when {
                                canonical.isDirectory -> {
                                    if (next.depth >= MAX_DEPTH) {
                                        limitReached = true
                                        limitMessage = "The 6-level depth limit was reached. Results may be incomplete."
                                    } else if (pending.size + directoriesVisited < MAX_DIRECTORIES) {
                                        pending.addLast(PendingDirectory(canonical, next.depth + 1))
                                    } else {
                                        limitReached = true
                                        limitMessage = "The 300-directory limit was reached. Results may be incomplete."
                                    }
                                }
                                canonical.isFile && canonical.canRead() -> discovered.add(canonical)
                            }
                        } catch (_: SecurityException) {
                            // Skip entries whose metadata is not accessible.
                        }
                    }
                }
            } catch (_: IOException) {
                // An unreadable child folder does not abort the rest of the selected tree.
            } catch (_: SecurityException) {
                // Permission can be revoked while scanning; skip this folder safely.
            }

            if (limitReached && (elapsedMillis(startedAt) >= MAX_DURATION_MILLIS || discovered.size >= MAX_FILES)) {
                break
            }
        }

        return ScopedFolderScanResult(
            files = discovered.sortedBy { it.name.lowercase(java.util.Locale.ROOT) },
            directoriesVisited = directoriesVisited,
            filesDiscovered = discovered.size,
            limitReached = limitReached,
            message = limitMessage
        )
    }

    private fun elapsedMillis(startedAtNanos: Long): Long =
        (System.nanoTime() - startedAtNanos).coerceAtLeast(0L) / 1_000_000L

    private fun isProtectedPath(root: File, candidate: File): Boolean {
        val relative = try {
            candidate.canonicalFile.relativeTo(root.canonicalFile).invariantSeparatorsPath
        } catch (_: IllegalArgumentException) {
            return true
        } catch (_: IOException) {
            return true
        } catch (_: SecurityException) {
            return true
        }
        val segments = relative.split('/').filter { it.isNotBlank() }
        return segments.zipWithNext().any { (parent, child) ->
            parent.equals("Android", ignoreCase = true) &&
                child.lowercase(java.util.Locale.ROOT) in setOf("data", "obb")
        }
    }
}
