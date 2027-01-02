package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import java.io.File
import java.nio.file.Files
import org.junit.Test

class FormaUpdateRepositoryTest {
    @Test fun stableVersionComparisonUsesNumericComponents() {
        assertTrue(FormaUpdateRepository.compareStableVersions("1.10.0", "1.9.9") > 0)
        assertTrue(FormaUpdateRepository.compareStableVersions("2.0.0", "1.99.99") > 0)
        assertEquals(0, FormaUpdateRepository.compareStableVersions("1.2.3", "1.2.3"))
        assertTrue(FormaUpdateRepository.compareStableVersions("1.2.4", "1.2.3") > 0)
    }

    @Test fun stableReleaseIsNewerThanInstalledPrereleaseOfSameVersion() {
        assertTrue(FormaUpdateRepository.compareStableVersions("1.0.0", "1.0.0-rc.1") > 0)
    }

    @Test fun rejectsMalformedOrPrereleaseReleaseTags() {
        assertFalse(FormaUpdateRepository.isValidStableVersion("1.0"))
        assertFalse(FormaUpdateRepository.isValidStableVersion("1.0.0-rc.1"))
        assertFalse(FormaUpdateRepository.isValidStableVersion("v1.0.0"))
        assertFalse(FormaUpdateRepository.isValidStableVersion("01.0.0"))
        assertFalse(FormaUpdateRepository.isValidStableVersion("9999999999.0.0"))
    }

    @Test fun releaseNotesAreSeparatedIntoPublisherSections() {
        val sections = parseFormaReleaseNotes(
            "## What's New\nNew editor tools.\n\n**What's Fixed**\nCorrected a save issue."
        )
        assertEquals(listOf("What's New", "What's Fixed"), sections.map { it.title })
        assertEquals("New editor tools.", sections[0].body)
        assertEquals("Corrected a save issue.", sections[1].body)
    }

    @Test fun unstructuredReleaseNotesAreNotInventedOrRewritten() {
        assertTrue(parseFormaReleaseNotes("General maintenance and stability improvements.").isEmpty())
    }

    @Test
    fun staleUpdaterArtifactsAreRemovedWithoutTouchingUnrelatedCacheFiles() {
        val directory = Files.createTempDirectory("forma-updater-cache-test").toFile()
        try {
            val partial = File(directory, "forma-update-old.part").apply { writeText("partial") }
            val cachedApk = File(directory, "forma-update-1.0.0.apk").apply { writeText("verified") }
            val unrelatedDocument = File(directory, "user-document.pdf").apply { writeText("keep") }
            val unrelatedUpdaterNote = File(directory, "forma-update-notes.txt").apply { writeText("keep") }
            val nestedDirectory = File(directory, "forma-update-folder").apply { mkdir() }

            FormaUpdateRepository.cleanupStaleUpdateArtifacts(directory)

            assertFalse(partial.exists())
            assertFalse(cachedApk.exists())
            assertTrue(unrelatedDocument.isFile)
            assertTrue(unrelatedUpdaterNote.isFile)
            assertTrue(nestedDirectory.isDirectory)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun sha256ComparisonRequiresValidHexAndExactValue() {
        val digest = "a".repeat(64)
        assertTrue(FormaUpdateRepository.sha256Matches(digest, digest.uppercase()))
        assertFalse(FormaUpdateRepository.sha256Matches(digest, "b".repeat(64)))
        assertFalse(FormaUpdateRepository.sha256Matches("bad", digest))
    }
}
