package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class ResearchContractsTest {
    @Test
    fun acceptsBoundedUserQueryWithoutChangingItsText() {
        val query = ResearchQuery("Compare the latest Android on-device AI options")
        assertEquals("Compare the latest Android on-device AI options", query.text)
    }

    @Test
    fun rejectsBlankOversizedAndUntrimmedQueries() {
        assertThrows(IllegalArgumentException::class.java) { ResearchQuery(" ") }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchQuery("q".repeat(ResearchQuery.MAX_QUERY_CHARS + 1))
        }
        assertThrows(IllegalArgumentException::class.java) { ResearchQuery(" query") }
        assertThrows(IllegalArgumentException::class.java) { ResearchQuery("query ") }
    }

    @Test
    fun rejectsControlCharactersInQueries() {
        assertThrows(IllegalArgumentException::class.java) { ResearchQuery("first\nsecond") }
        assertThrows(IllegalArgumentException::class.java) { ResearchQuery("query\u0000") }
    }

    @Test
    fun acceptsValidSupplementaryUnicodeInQueriesAndSourceText() {
        val query = ResearchQuery("Explain this topic 📚")
        assertTrue(query.text.endsWith("📚"))
        val draft = ResearchShareDraft("A selected passage with an emoji 📚")
        assertTrue(draft.text.endsWith("📚"))
    }

    @Test
    fun rejectsMalformedUtf16InQueriesAndSharedText() {
        assertThrows(IllegalArgumentException::class.java) { ResearchQuery("bad\uD800") }
        assertThrows(IllegalArgumentException::class.java) { ResearchQuery("bad\uDC00") }
        assertThrows(IllegalArgumentException::class.java) { ResearchShareDraft("bad\uD800") }
        assertThrows(IllegalArgumentException::class.java) { ResearchShareDraft("text", "bad\uDC00") }
    }

    @Test
    fun rejectsMalformedUtf16InSourceFields() {
        assertThrows(IllegalArgumentException::class.java) {
            ResearchSource(
                UUID.randomUUID().toString(),
                ResearchSourceOrigin.USER_PASTE,
                title = "bad\uD800",
                excerpt = "text",
                receivedAtEpochMillis = 1L
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchSource(
                UUID.randomUUID().toString(),
                ResearchSourceOrigin.USER_PASTE,
                excerpt = "bad\uDC00",
                receivedAtEpochMillis = 1L
            )
        }
    }

    @Test
    fun acceptsHttpsSourceAndUserSharedText() {
        val source = ResearchSource(
            id = UUID.randomUUID().toString(),
            origin = ResearchSourceOrigin.ANDROID_SHARESHEET,
            url = "https://example.com/research/article",
            title = "Research article",
            publisher = "Example Publisher",
            excerpt = "A short user-selected excerpt.",
            receivedAtEpochMillis = 1_798_600_000_000L
        )
        assertEquals("https://example.com/research/article", source.url)
        assertEquals("A short user-selected excerpt.", source.excerpt)
    }

    @Test
    fun acceptsTextOnlySourceWithoutAssumingAUrl() {
        val source = ResearchSource(
            id = UUID.randomUUID().toString(),
            origin = ResearchSourceOrigin.USER_PASTE,
            excerpt = "User-pasted text is untrusted source material.",
            receivedAtEpochMillis = 1L
        )
        assertTrue(source.url == null)
    }

    @Test
    fun rejectsSourceWithoutUrlOrText() {
        assertThrows(IllegalArgumentException::class.java) {
            ResearchSource(
                id = UUID.randomUUID().toString(),
                origin = ResearchSourceOrigin.USER_PASTE,
                receivedAtEpochMillis = 1L
            )
        }
    }

    @Test
    fun rejectsMalformedIdentifiersAndNegativeTimestamps() {
        assertThrows(IllegalArgumentException::class.java) {
            ResearchSource("not-a-uuid", ResearchSourceOrigin.USER_PASTE, excerpt = "text", receivedAtEpochMillis = 1L)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchSource(UUID.randomUUID().toString(), ResearchSourceOrigin.USER_PASTE, excerpt = "text", receivedAtEpochMillis = -1L)
        }
    }

    @Test
    fun acceptsOnlyHttpsUrlsWithoutCredentialsOrNonStandardPorts() {
        assertTrue(ResearchSourceValidator.isValidHttpsSourceUrl("https://example.com/path"))
        assertTrue(ResearchSourceValidator.isValidHttpsSourceUrl("https://example.com:443/path"))
        assertFalse(ResearchSourceValidator.isValidHttpsSourceUrl("http://example.com/path"))
        assertFalse(ResearchSourceValidator.isValidHttpsSourceUrl("javascript:alert(1)"))
        assertFalse(ResearchSourceValidator.isValidHttpsSourceUrl("https://user:password@example.com/path"))
        assertFalse(ResearchSourceValidator.isValidHttpsSourceUrl("https://example.com:8443/path"))
        assertFalse(ResearchSourceValidator.isValidHttpsSourceUrl("https://example.com:80/path"))
        assertFalse(ResearchSourceValidator.isValidHttpsSourceUrl("https:///missing-host"))
        assertFalse(ResearchSourceValidator.isValidHttpsSourceUrl("https://example.com/path with spaces"))
        assertFalse(ResearchSourceValidator.isValidHttpsSourceUrl("https://example.com\n/path"))
    }

    @Test
    fun rejectsOversizedAndControlCharacterSourceFields() {
        assertThrows(IllegalArgumentException::class.java) {
            ResearchSource(
                UUID.randomUUID().toString(),
                ResearchSourceOrigin.USER_PASTE,
                excerpt = "x".repeat(ResearchSourceValidator.MAX_EXCERPT_CHARS + 1),
                receivedAtEpochMillis = 1L
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchSource(
                UUID.randomUUID().toString(),
                ResearchSourceOrigin.USER_PASTE,
                title = "bad\u0000title",
                excerpt = "text",
                receivedAtEpochMillis = 1L
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchSource(
                UUID.randomUUID().toString(),
                ResearchSourceOrigin.USER_PASTE,
                publisher = "x".repeat(ResearchSourceValidator.MAX_PUBLISHER_CHARS + 1),
                excerpt = "text",
                receivedAtEpochMillis = 1L
            )
        }
    }
    @Test
    fun acceptsExplicitHttpsLinkShareAsUrlMetadataOnly() {
        val source = ResearchSourceFactory.fromReviewedDraft(
            ResearchShareDraft("https://example.com/article", "Example article"),
            100L
        )
        assertEquals("https://example.com/article", source.url)
        assertEquals("", source.excerpt)
        assertEquals("Example article", source.title)
        assertEquals(ResearchSourceOrigin.ANDROID_SHARESHEET, source.origin)
    }

    @Test
    fun treatsNonHttpsSharedContentAsUntrustedTextRatherThanFetchingIt() {
        val source = ResearchSourceFactory.fromReviewedDraft(
            ResearchShareDraft("http://example.com/article"),
            100L
        )
        assertEquals(null, source.url)
        assertEquals("http://example.com/article", source.excerpt)
    }

    @Test
    fun userPasteIsMarkedSeparatelyAndRemainsTextOnly() {
        val source = ResearchSourceFactory.fromUserPaste("Selected paragraph", 100L)
        assertEquals(ResearchSourceOrigin.USER_PASTE, source.origin)
        assertEquals("Selected paragraph", source.excerpt)
        assertEquals(null, source.url)
    }

    @Test
    fun rejectsOversizedOrEmptyShareDrafts() {
        assertThrows(IllegalArgumentException::class.java) { ResearchShareDraft(" ") }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft("x".repeat(ResearchSourceValidator.MAX_EXCERPT_CHARS + 1))
        }
    }

    @Test
    fun rejectsNegativeShareTimestamp() {
        assertThrows(IllegalArgumentException::class.java) {
            ResearchSourceFactory.fromReviewedDraft(ResearchShareDraft("text"), -1L)
        }
    }

    @Test
    fun rejectsOversizedUntrustedShareBeforeStringConversion() {
        val oversizedText = object : CharSequence {
            override val length: Int = ResearchSourceValidator.MAX_EXCERPT_CHARS + 1
            override fun get(index: Int): Char = throw AssertionError("Oversized text must not be copied.")
            override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
                throw AssertionError("Oversized text must not be copied.")
            override fun toString(): String = throw AssertionError("Oversized text must not be copied.")
        }

        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedCharSequences(oversizedText)
        }
    }

    @Test
    fun rejectsOversizedUntrustedShareTitleBeforeStringConversion() {
        val oversizedTitle = object : CharSequence {
            override val length: Int = ResearchSourceValidator.MAX_TITLE_CHARS + 1
            override fun get(index: Int): Char = throw AssertionError("Oversized title must not be copied.")
            override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
                throw AssertionError("Oversized title must not be copied.")
            override fun toString(): String = throw AssertionError("Oversized title must not be copied.")
        }

        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedCharSequences("bounded text", oversizedTitle)
        }
    }

    @Test
    fun copiesUntrustedCharSequencesByBoundedCharactersWithoutCallingToString() {
        val oversizedTextConversion = object : CharSequence {
            override val length: Int = 4
            override fun get(index: Int): Char = "safe"[index]
            override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
                throw AssertionError("subSequence must not be called.")
            override fun toString(): String = "x".repeat(ResearchSourceValidator.MAX_EXCERPT_CHARS + 1)
        }
        val oversizedTitleConversion = object : CharSequence {
            override val length: Int = 4
            override fun get(index: Int): Char = "name"[index]
            override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
                throw AssertionError("subSequence must not be called.")
            override fun toString(): String = "x".repeat(ResearchSourceValidator.MAX_TITLE_CHARS + 1)
        }

        val draft = ResearchShareDraft.fromUntrustedCharSequences(
            text = oversizedTextConversion,
            title = oversizedTitleConversion
        )

        assertEquals("safe", draft.text)
        assertEquals("name", draft.title)
    }

    @Test
    fun rejectsUntrustedTextWhenLengthAccessorThrows() {
        val hostileText = object : CharSequence {
            override val length: Int
                get() = throw IllegalStateException("unavailable")
            override fun get(index: Int): Char = throw AssertionError("Text must not be copied.")
            override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
                throw AssertionError("subSequence must not be called.")
            override fun toString(): String = throw AssertionError("toString must not be called.")
        }

        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedCharSequences(hostileText)
        }
    }

    @Test
    fun rejectsUntrustedTitleWhenLengthAccessorThrows() {
        val hostileTitle = object : CharSequence {
            override val length: Int
                get() = throw IllegalStateException("unavailable")
            override fun get(index: Int): Char = throw AssertionError("Title must not be copied.")
            override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
                throw AssertionError("subSequence must not be called.")
            override fun toString(): String = throw AssertionError("toString must not be called.")
        }

        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedCharSequences("bounded text", hostileTitle)
        }
    }

    @Test
    fun acceptsBoundedUntrustedCharSequencesAndPreservesSupplementaryUnicode() {
        val draft = ResearchShareDraft.fromUntrustedCharSequences(
            text = StringBuilder("Selected passage 📚"),
            title = StringBuilder("Research title")
        )

        assertEquals("Selected passage 📚", draft.text)
        assertEquals("Research title", draft.title)
    }
}
