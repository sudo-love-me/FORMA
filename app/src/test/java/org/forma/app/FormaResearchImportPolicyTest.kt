package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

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
