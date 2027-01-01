package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

class FormaAiPilotContextTest {
    @Test
    fun readerAcceptsValidUtf8AndPreservesLineBreaks() {
        val source = "Project status\nCompleted: 12 items\nNext step: review."
        assertEquals(source, FormaAiTextNoteReader.read(ByteArrayInputStream(source.toByteArray(Charsets.UTF_8))))
    }

    @Test
    fun readerAcceptsExactCharacterBoundary() {
        val source = "x".repeat(FormaAiTextNoteReader.MAX_TEXT_CHARS)
        assertEquals(source, FormaAiTextNoteReader.read(ByteArrayInputStream(source.toByteArray(Charsets.UTF_8))))
    }

    @Test(expected = IllegalArgumentException::class)
    fun readerRejectsTextAboveCharacterBoundary() {
        val source = "x".repeat(FormaAiTextNoteReader.MAX_TEXT_CHARS + 1)
        FormaAiTextNoteReader.read(ByteArrayInputStream(source.toByteArray(Charsets.UTF_8)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun readerRejectsTextAboveByteBoundary() {
        val source = ByteArray(FormaAiTextNoteReader.MAX_TEXT_BYTES + 1) { 'x'.code.toByte() }
        FormaAiTextNoteReader.read(ByteArrayInputStream(source))
    }

    @Test(expected = IllegalArgumentException::class)
    fun readerRejectsMalformedUtf8() {
        FormaAiTextNoteReader.read(ByteArrayInputStream(byteArrayOf(0xC3.toByte(), 0x28)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun readerRejectsBlankText() {
        FormaAiTextNoteReader.read(ByteArrayInputStream(" \n\t ".toByteArray(Charsets.UTF_8)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun readerRejectsUnsupportedControlCharacters() {
        FormaAiTextNoteReader.read(ByteArrayInputStream("valid\u0000invalid".toByteArray(Charsets.UTF_8)))
    }

    @Test
    fun localProviderAllowlistAcceptsOnlyKnownOnDeviceAuthorities() {
        assertTrue(isFormaAiSupportedLocalTextProvider("com.android.externalstorage.documents"))
        assertTrue(isFormaAiSupportedLocalTextProvider("com.android.providers.downloads.documents"))
        assertTrue(isFormaAiSupportedLocalTextProvider("com.android.providers.media.documents"))
        assertFalse(isFormaAiSupportedLocalTextProvider("com.google.android.apps.docs.storage"))
        assertFalse(isFormaAiSupportedLocalTextProvider(null))
    }
}
