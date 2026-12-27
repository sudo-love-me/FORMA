package org.forma.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormaSvgIconTest {
    @Test
    fun allowsOnlyKnownBundledIconNames() {
        listOf(
            "add", "description", "document_scanner", "draw", "edit_document",
            "explore", "folder_open", "home", "person", "picture_as_pdf",
            "search", "send", "signature", "slideshow", "swap_horiz", "upload_file"
        ).forEach { assertTrue(isAllowedFormaIconAsset(it)) }
    }

    @Test
    fun rejectsUnknownAndPathLikeAssetNames() {
        listOf(
            "", "unknown", "home.svg", "../home", "icons/home",
            "..", "home/../person", "HOME", "home\\u0000"
        ).forEach { assertFalse(isAllowedFormaIconAsset(it)) }
    }
}
