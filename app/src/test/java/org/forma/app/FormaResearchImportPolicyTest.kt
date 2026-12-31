package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormaResearchImportPolicyTest {
    private fun validate(
        action: String? = "android.intent.action.SEND",
        mimeType: String? = "text/plain",
        text: CharSequence? = "Selected article excerpt",
        subject: CharSequence? = "Article title",
        hasStream: Boolean = false,
        hasDataUri: Boolean = false,
        clipDataText: List<CharSequence?>? = null,
        clipDataHasUri: Boolean = false,
        clipDataHasIntent: Boolean = false,
        clipDataInvalid: Boolean = false
    ) = FormaResearchImportPolicy.validate(
        action, mimeType, text, subject, hasStream, hasDataUri,
        clipDataText, clipDataHasUri, clipDataHasIntent, clipDataInvalid
    )

    private fun oversizedCharSequence(length: Int): CharSequence = object : CharSequence {
        override val length: Int = length
        override fun get(index: Int): Char = throw AssertionError("Oversized text must not be copied.")
        override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
            throw AssertionError("Oversized text must not be copied.")
        override fun toString(): String = throw AssertionError("Oversized text must not be copied.")
    }

    @Test
    fun rejectsOversizedExtraTextBeforeStringConversion() {
        val result = validate(
            text = oversizedCharSequence(FormaResearchImportPolicy.MAX_TEXT_CHARS + 1),
            clipDataText = null
        )
        assertEquals(
            FormaResearchImportPolicy.Rejection.OVERSIZED_TEXT,
            (result as FormaResearchImportPolicy.Result.Rejected).reason
        )
    }

    @Test
    fun rejectsOversizedDuplicateExtraTextBeforeStringConversion() {
        val result = validate(
            text = oversizedCharSequence(FormaResearchImportPolicy.MAX_TEXT_CHARS + 1),
            clipDataText = listOf("bounded clip text")
        )
        assertEquals(
            FormaResearchImportPolicy.Rejection.OVERSIZED_TEXT,
            (result as FormaResearchImportPolicy.Result.Rejected).reason
        )
    }

    @Test
    fun copiesOnlyDeclaredCharactersWithoutCallingUntrustedToString() {
        val hostile = object : CharSequence {
            override val length: Int = 1
            override fun get(index: Int): Char {
                if (index != 0) throw IndexOutOfBoundsException()
                return 'x'
            }
            override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
                throw AssertionError("subSequence must not be called")
            override fun toString(): String =
                throw AssertionError("Untrusted toString must not be called")
        }

        val direct = validate(text = hostile, subject = null, clipDataText = null)
        assertTrue(direct is FormaResearchImportPolicy.Result.Accepted)
        assertEquals("x", (direct as FormaResearchImportPolicy.Result.Accepted).source.text)

        val clip = validate(text = null, subject = null, clipDataText = listOf(hostile))
        assertTrue(clip is FormaResearchImportPolicy.Result.Accepted)
        assertEquals("x", (clip as FormaResearchImportPolicy.Result.Accepted).source.text)
    }

    @Test
    fun rejectsCharSequenceThatThrowsWhileCopyingWithoutPropagatingFailure() {
        val hostile = object : CharSequence {
            override val length: Int = 1
            override fun get(index: Int): Char =
                throw IllegalStateException("untrusted CharSequence failure")
            override fun subSequence(startIndex: Int, endIndex: Int): CharSequence = ""
            override fun toString(): String = "x"
        }

        val result = validate(text = hostile, subject = null, clipDataText = null)
        assertEquals(
            FormaResearchImportPolicy.Rejection.UNSUPPORTED_PAYLOAD,
            (result as FormaResearchImportPolicy.Result.Rejected).reason
        )
    }

    @Test
    fun acceptsBoundedPlainTextAndCleansSubject() {
        val result = validate(subject = " Article\nTitle ")
        assertTrue(result is FormaResearchImportPolicy.Result.Accepted)
        val source = (result as FormaResearchImportPolicy.Result.Accepted).source
        assertEquals("ArticleTitle", source.title)
        assertEquals("Selected article excerpt", source.text)
        assertFalse(source.isUrlOnly)
    }

    @Test
    fun extractsStandaloneHttpsUrlWithoutFetchingIt() {
        val result = validate(text = "Selected excerpt\nhttps://example.org/article")
        val source = (result as FormaResearchImportPolicy.Result.Accepted).source
        assertEquals("https://example.org/article", source.httpsUrl)
        assertEquals("Selected excerpt", source.text)
    }

    @Test
    fun urlOnlyShareIsAcceptedAsLinkOnlyAndNotAsPageContent() {
        val result = validate(text = "https://example.org/article", subject = null)
        val source = (result as FormaResearchImportPolicy.Result.Accepted).source
        assertTrue(source.isUrlOnly)
        assertEquals("", source.text)
    }

    @Test
    fun rejectsWrongActionAndMimeType() {
        assertEquals(
            FormaResearchImportPolicy.Rejection.UNSUPPORTED_ACTION,
            (validate(action = "android.intent.action.VIEW") as FormaResearchImportPolicy.Result.Rejected).reason
        )
        assertEquals(
            FormaResearchImportPolicy.Rejection.UNSUPPORTED_MIME_TYPE,
            (validate(mimeType = "text/html") as FormaResearchImportPolicy.Result.Rejected).reason
        )
    }

    @Test
    fun rejectsStreamsAndDataUris() {
        assertEquals(
            FormaResearchImportPolicy.Rejection.UNSUPPORTED_PAYLOAD,
            (validate(hasStream = true) as FormaResearchImportPolicy.Result.Rejected).reason
        )
        assertEquals(
            FormaResearchImportPolicy.Rejection.UNSUPPORTED_PAYLOAD,
            (validate(hasDataUri = true) as FormaResearchImportPolicy.Result.Rejected).reason
        )
    }

    @Test
    fun acceptsPlainTextClipDataWithoutUriOrIntent() {
        val result = validate(text = null, clipDataText = listOf("Selected paragraph"))
        assertTrue(result is FormaResearchImportPolicy.Result.Accepted)
        assertEquals(
            "Selected paragraph",
            (result as FormaResearchImportPolicy.Result.Accepted).source.text
        )
    }

    @Test
    fun acceptsMatchingExtraTextAndClipDataWithoutDuplicatingContent() {
        val result = validate(
            text = "Selected paragraph",
            clipDataText = listOf("Selected paragraph")
        )
        assertTrue(result is FormaResearchImportPolicy.Result.Accepted)
        assertEquals(
            "Selected paragraph",
            (result as FormaResearchImportPolicy.Result.Accepted).source.text
        )
    }

    @Test
    fun rejectsConflictingOrMixedClipDataPayloads() {
        val cases = listOf(
            validate(text = "different", clipDataText = listOf("selected")),
            validate(text = null, clipDataText = listOf("selected"), clipDataHasUri = true),
            validate(text = null, clipDataText = listOf("selected"), clipDataHasIntent = true),
            validate(text = null, clipDataText = listOf(null)),
            validate(text = null, clipDataText = emptyList()),
            validate(text = null, clipDataText = listOf("one", "two", "three", "four", "five")),
            validate(text = null, clipDataInvalid = true)
        )
        cases.forEach { result ->
            assertEquals(
                FormaResearchImportPolicy.Rejection.UNSUPPORTED_PAYLOAD,
                (result as FormaResearchImportPolicy.Result.Rejected).reason
            )
        }
    }

    @Test
    fun rejectsClipDataTextAboveCharacterBoundary() {
        val result = validate(
            text = null,
            clipDataText = listOf("x".repeat(FormaResearchImportPolicy.MAX_TEXT_CHARS + 1))
        )
        assertEquals(
            FormaResearchImportPolicy.Rejection.OVERSIZED_TEXT,
            (result as FormaResearchImportPolicy.Result.Rejected).reason
        )
    }

    @Test
    fun rejectsBlankAndControlCharacterContent() {
        assertEquals(
            FormaResearchImportPolicy.Rejection.MISSING_TEXT,
            (validate(text = " \n ") as FormaResearchImportPolicy.Result.Rejected).reason
        )
        assertEquals(
            FormaResearchImportPolicy.Rejection.INVALID_TEXT,
            (validate(text = "safe\u0000unsafe") as FormaResearchImportPolicy.Result.Rejected).reason
        )
    }

    @Test
    fun rejectsOversizedTextAtCharacterBoundary() {
        val text = "x".repeat(FormaResearchImportPolicy.MAX_TEXT_CHARS + 1)
        assertEquals(
            FormaResearchImportPolicy.Rejection.OVERSIZED_TEXT,
            (validate(text = text) as FormaResearchImportPolicy.Result.Rejected).reason
        )
    }

    @Test
    fun acceptsMultibyteUnicodeBelowByteBoundary() {
        val text = "漢".repeat(FormaResearchImportPolicy.MAX_TEXT_BYTES / 3)
        val result = validate(text = text)
        assertTrue(result is FormaResearchImportPolicy.Result.Accepted)
    }

    @Test
    fun rejectsMultibyteUnicodeAboveByteBoundary() {
        val text = "漢".repeat(FormaResearchImportPolicy.MAX_TEXT_BYTES / 3 + 1)
        assertEquals(
            FormaResearchImportPolicy.Rejection.OVERSIZED_TEXT,
            (validate(text = text) as FormaResearchImportPolicy.Result.Rejected).reason
        )
    }

    @Test
    fun rejectsUnpairedSurrogates() {
        val text = String(charArrayOf('x', '\uD800', 'y'))
        assertEquals(
            FormaResearchImportPolicy.Rejection.INVALID_UNICODE,
            (validate(text = text) as FormaResearchImportPolicy.Result.Rejected).reason
        )
    }

    @Test
    fun onlyAcceptsHttpsUrlsWithoutCredentialsOrNonstandardPorts() {
        assertTrue(validate(text = "https://example.org/a").let {
            (it as FormaResearchImportPolicy.Result.Accepted).source.httpsUrl != null
        })
        assertTrue(validate(text = "http://example.org/a").let {
            (it as FormaResearchImportPolicy.Result.Accepted).source.httpsUrl == null
        })
        assertTrue(validate(text = "https://user:pass@example.org/a").let {
            (it as FormaResearchImportPolicy.Result.Accepted).source.httpsUrl == null
        })
        assertTrue(validate(text = "https://example.org:8443/a").let {
            (it as FormaResearchImportPolicy.Result.Accepted).source.httpsUrl == null
        })
    }
}


class FormaResearchQueryPolicyTest {
    @Test
    fun trimsValidQuery() {
        assertEquals("climate adaptation", FormaResearchQueryPolicy.validate("  climate adaptation  "))
    }

    @Test
    fun rejectsBlankAndOversizedQueries() {
        assertNull(FormaResearchQueryPolicy.validate("   "))
        assertNull(
            FormaResearchQueryPolicy.validate("x".repeat(FormaResearchQueryPolicy.MAX_QUERY_CHARS + 1))
        )
    }

    @Test
    fun rejectsControlCharactersAndMalformedSurrogates() {
        assertNull(FormaResearchQueryPolicy.validate("safe\u0000unsafe"))
        assertNull(FormaResearchQueryPolicy.validate(String(charArrayOf('x', '\uD800'))))
        assertNull(FormaResearchQueryPolicy.validate(String(charArrayOf('x', '\uDC00'))))
    }

    @Test
    fun acceptsUnicodeQueryAtLimit() {
        val query = "漢".repeat(FormaResearchQueryPolicy.MAX_QUERY_CHARS)
        assertEquals(query, FormaResearchQueryPolicy.validate(query))
    }

    @Test
    fun inputLimitDoesNotLeaveAnUnpairedHighSurrogate() {
        val input = "x".repeat(FormaResearchQueryPolicy.MAX_QUERY_CHARS - 1) + "😀"
        val limited = FormaResearchQueryPolicy.limitInput(input)
        assertEquals(FormaResearchQueryPolicy.MAX_QUERY_CHARS - 1, limited.length)
        assertEquals(limited, FormaResearchQueryPolicy.validate(limited))
    }
}
