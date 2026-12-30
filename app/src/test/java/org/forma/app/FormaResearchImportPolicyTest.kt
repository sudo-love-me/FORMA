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
        hasClipData: Boolean = false
    ) = FormaResearchImportPolicy.validate(
        action, mimeType, text, subject, hasStream, hasDataUri, hasClipData
    )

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
    fun rejectsStreamsUrisAndClipData() {
        assertEquals(
            FormaResearchImportPolicy.Rejection.UNSUPPORTED_PAYLOAD,
            (validate(hasStream = true) as FormaResearchImportPolicy.Result.Rejected).reason
        )
        assertEquals(
            FormaResearchImportPolicy.Rejection.UNSUPPORTED_PAYLOAD,
            (validate(hasDataUri = true) as FormaResearchImportPolicy.Result.Rejected).reason
        )
        assertEquals(
            FormaResearchImportPolicy.Rejection.UNSUPPORTED_PAYLOAD,
            (validate(hasClipData = true) as FormaResearchImportPolicy.Result.Rejected).reason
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
