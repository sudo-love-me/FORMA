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

    @Test
    fun acceptsBoundedTextOnlyClipDataAndMatchingExtraText() {
        val draft = ResearchShareDraft.fromUntrustedPayload(
            text = "Selected paragraph\nSecond paragraph",
            title = " Article title ",
            hasStream = false,
            hasDataUri = false,
            clipDataText = listOf("Selected paragraph", "Second paragraph")
        )
        assertEquals("Selected paragraph\nSecond paragraph", draft.text)
        assertEquals("Article title", draft.title)
    }

    @Test
    fun rejectsConflictingAndMixedSharesheetPayloads() {
        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedPayload(
                text = "different",
                title = null,
                hasStream = false,
                hasDataUri = false,
                clipDataText = listOf("selected")
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedPayload(
                text = "selected",
                title = null,
                hasStream = true,
                hasDataUri = false
            )
        }
        val browserShareWithUriMetadata = ResearchShareDraft.fromUntrustedPayload(
            text = "selected",
            title = null,
            hasStream = false,
            hasDataUri = false,
            clipDataHasUri = true
        )
        assertEquals("selected", browserShareWithUriMetadata.text)

        val browserShareWithUriOnlyClipItem = ResearchShareDraft.fromUntrustedPayload(
            text = "selected",
            title = null,
            hasStream = false,
            hasDataUri = false,
            clipDataText = listOf(null),
            clipDataHasUri = true
        )
        assertEquals("selected", browserShareWithUriOnlyClipItem.text)

        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedPayload(
                text = null,
                title = null,
                hasStream = false,
                hasDataUri = false,
                clipDataText = listOf(null),
                clipDataHasUri = true
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedPayload(
                text = null,
                title = null,
                hasStream = false,
                hasDataUri = false,
                clipDataText = listOf("selected"),
                clipDataHasIntent = true
            )
        }
    }

    @Test
    fun rejectsOversizedClipDataBeforeCopyAndRejectsOversizedUtf8() {
        val hostile = object : CharSequence {
            override val length: Int = ResearchShareDraft.MAX_SHARE_TEXT_CHARS + 1
            override fun get(index: Int): Char = throw AssertionError("Oversized text must not be copied.")
            override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
                throw AssertionError("subSequence must not be called.")
            override fun toString(): String = throw AssertionError("toString must not be called.")
        }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedPayload(
                text = null,
                title = null,
                hasStream = false,
                hasDataUri = false,
                clipDataText = listOf(hostile)
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedPayload(
                text = "漢".repeat(ResearchShareDraft.MAX_SHARE_TEXT_BYTES / 3 + 1),
                title = null,
                hasStream = false,
                hasDataUri = false
            )
        }
    }

    @Test
    fun extractsHttpsUrlMetadataWithoutFetchingAndKeepsSelectedExcerpt() {
        val draft = ResearchShareDraft.fromUntrustedPayload(
            text = "Selected article excerpt\nhttps://example.org/article",
            title = "Article",
            hasStream = false,
            hasDataUri = false
        )
        assertEquals("Selected article excerpt", draft.text)
        assertEquals("https://example.org/article", draft.url)
        val source = ResearchSourceFactory.fromReviewedDraft(draft, 100L)
        assertEquals("https://example.org/article", source.url)
        assertEquals("Selected article excerpt", source.excerpt)
    }

    @Test
    fun acceptsUrlOnlyShareAsMetadataWithoutFetching() {
        val draft = ResearchShareDraft.fromUntrustedPayload(
            text = "https://example.org/article",
            title = null,
            hasStream = false,
            hasDataUri = false
        )
        val source = ResearchSourceFactory.fromReviewedDraft(draft, 100L)
        assertEquals("https://example.org/article", source.url)
        assertEquals("", source.excerpt)
    }

    @Test
    fun rejectsUntrustedClipDataWhenLengthAccessorThrows() {
        val hostile = object : CharSequence {
            override val length: Int
                get() = throw IllegalStateException("unavailable")
            override fun get(index: Int): Char = throw AssertionError("Must not copy.")
            override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
                throw AssertionError("Must not call subSequence.")
            override fun toString(): String = throw AssertionError("Must not call toString.")
        }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedPayload(
                text = null,
                title = null,
                hasStream = false,
                hasDataUri = false,
                clipDataText = listOf(hostile)
            )
        }
    }


    @Test
    fun rejectsClipDataWithInvalidItemCountOrMissingText() {
        val invalidPayloads: List<List<CharSequence?>> = listOf(
            emptyList(),
            listOf("one", "two", "three", "four", "five"),
            listOf(null)
        )
        invalidPayloads.forEach { clipItems ->
            assertThrows(IllegalArgumentException::class.java) {
                ResearchShareDraft.fromUntrustedPayload(
                    text = null,
                    title = null,
                    hasStream = false,
                    hasDataUri = false,
                    clipDataText = clipItems
                )
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            ResearchShareDraft.fromUntrustedPayload(
                text = null,
                title = null,
                hasStream = false,
                hasDataUri = false,
                clipDataInvalid = true
            )
        }
    }

}
