package org.forma.app

import android.content.Intent
import android.content.ClipData
import android.net.Uri
import android.provider.DocumentsContract
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DefaultOutputDirectoryContractTest {
    @Test
    fun fileImportRequestsPersistableReadOnlyDocumentAccess() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = FormaOpenMultipleDocumentsContract()
            .createIntent(context, arrayOf("*/*"))

        assertEquals(Intent.ACTION_OPEN_DOCUMENT, intent.action)
        assertTrue(intent.categories?.contains(Intent.CATEGORY_OPENABLE) == true)
        assertTrue(intent.getBooleanExtra(Intent.EXTRA_ALLOW_MULTIPLE, false))
        assertEquals("*/*", intent.type)
        assertTrue((intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
        assertTrue((intent.flags and Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION) != 0)
        assertFalse((intent.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION) != 0)
    }

    @Test
    fun fileImportContractRejectsTreeUris() {
        val treeUri = android.net.Uri.parse(
            "content://com.android.externalstorage.documents/tree/primary%3ADocuments"
        )
        val result = FormaOpenMultipleDocumentsContract().parseResult(
            android.app.Activity.RESULT_OK,
            Intent().setData(treeUri)
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun fileImportContractReturnsUniqueBoundedUrisFromDataAndClipData() {
        val first = Uri.parse("content://example.documents/document/first")
        val second = Uri.parse("content://example.documents/document/second")
        val clip = ClipData.newRawUri("selected", first).apply {
            addItem(ClipData.Item(second))
            addItem(ClipData.Item(first))
        }
        val result = FormaOpenMultipleDocumentsContract().parseResult(
            android.app.Activity.RESULT_OK,
            Intent().apply {
                data = first
                clipData = clip
            }
        )

        assertEquals(listOf(first, second), result)
    }

    @Test
    fun cancelledFileImportReturnsNoUris() {
        assertTrue(
            FormaOpenMultipleDocumentsContract().parseResult(
                android.app.Activity.RESULT_CANCELED,
                null
            ).isEmpty()
        )
    }

    @Test
    fun createDocumentIntentUsesSystemPickerAndSafeTitleWithoutDefaultFolder() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val contract = FormaCreateDocumentContract()

        val intent = contract.createIntent(
            context,
            FormaCreateDocumentRequest("text/plain", "../Quarterly\nReport.txt", null)
        )

        assertEquals(Intent.ACTION_CREATE_DOCUMENT, intent.action)
        assertTrue(intent.categories?.contains(Intent.CATEGORY_OPENABLE) == true)
        assertEquals("text/plain", intent.type)
        assertTrue(
            (intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0
        )
        assertTrue(
            (intent.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION) != 0
        )
        assertTrue(
            (intent.flags and Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION) != 0
        )
        assertEquals(".._QuarterlyReport.txt", intent.getStringExtra(Intent.EXTRA_TITLE))
        assertNull(intent.getParcelableExtra(DocumentsContract.EXTRA_INITIAL_URI))
    }

    @Test
    fun createDocumentContractIgnoresUnpersistedDefaultFolder() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val unpersistedTree = android.net.Uri.parse(
            "content://com.android.externalstorage.documents/tree/primary%3ADocuments"
        )
        val intent = FormaCreateDocumentContract().createIntent(
            context,
            FormaCreateDocumentRequest("application/pdf", "export.pdf", unpersistedTree)
        )

        assertNull(intent.getParcelableExtra(DocumentsContract.EXTRA_INITIAL_URI))
    }

    @Test
    fun directoryPickerUsesScopedSystemTreePickerWithoutDefaultFolder() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = FormaOpenDocumentTreeContract().createIntent(context, null)

        assertEquals(Intent.ACTION_OPEN_DOCUMENT_TREE, intent.action)
        assertTrue(
            (intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0
        )
        assertTrue(
            (intent.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION) != 0
        )
        assertTrue(
            (intent.flags and Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION) != 0
        )
        assertTrue(
            (intent.flags and Intent.FLAG_GRANT_PREFIX_URI_PERMISSION) != 0
        )
        assertNull(intent.getParcelableExtra(DocumentsContract.EXTRA_INITIAL_URI))
    }

    @Test
    fun cancelledPickerDoesNotReturnDestination() {
        assertNull(FormaCreateDocumentContract().parseResult(android.app.Activity.RESULT_CANCELED, null))
    }

    @Test
    fun successfulPickerReturnsOnlyTheProviderUri() {
        val expected = android.net.Uri.parse("content://example.documents/document/created")
        val result = FormaCreateDocumentContract().parseResult(
            android.app.Activity.RESULT_OK,
            Intent().setData(expected)
        )
        assertEquals(expected, result)
    }

    @Test
    fun createDocumentContractRejectsTreeResultUris() {
        val treeUri = android.net.Uri.parse(
            "content://com.android.externalstorage.documents/tree/primary%3ADocuments"
        )
        assertFalse(isValidCreateDocumentResultUri(treeUri))
        assertNull(
            FormaCreateDocumentContract().parseResult(
                android.app.Activity.RESULT_OK,
                Intent().setData(treeUri)
            )
        )
    }

    @Test
    fun createDocumentContractRejectsNonContentResultUris() {
        val invalidResult = FormaCreateDocumentContract().parseResult(
            android.app.Activity.RESULT_OK,
            Intent().setData(android.net.Uri.parse("file:///tmp/export.pdf"))
        )
        assertNull(invalidResult)
    }

    @Test
    fun createDocumentContractRejectsContentUrisWithoutAPath() {
        val uriWithoutPath = android.net.Uri.parse("content://example.documents")
        assertFalse(isValidCreateDocumentResultUri(uriWithoutPath))
        assertNull(
            FormaCreateDocumentContract().parseResult(
                android.app.Activity.RESULT_OK,
                Intent().setData(uriWithoutPath)
            )
        )
    }

    @Test
    fun createDocumentContractRejectsOversizedAndControlCharacterResultUris() {
        val contract = FormaCreateDocumentContract()
        val oversized = android.net.Uri.parse(
            "content://example.documents/document/" + "a".repeat(8_192)
        )
        val controlCharacter = android.net.Uri.parse(
            "content://example.documents/document/note\u0000.txt"
        )

        assertFalse(isValidCreateDocumentResultUri(oversized))
        assertFalse(isValidCreateDocumentResultUri(controlCharacter))
        assertNull(
            contract.parseResult(android.app.Activity.RESULT_OK, Intent().setData(oversized))
        )
        assertNull(
            contract.parseResult(android.app.Activity.RESULT_OK, Intent().setData(controlCharacter))
        )
    }

    @Test
    fun directoryPickerRejectsNonTreeResultUris() {
        val invalidResult = FormaOpenDocumentTreeContract().parseResult(
            android.app.Activity.RESULT_OK,
            Intent().setData(
                android.net.Uri.parse(
                    "content://com.android.externalstorage.documents/document/primary%3ADocuments%2Fnote.txt"
                )
            )
        )
        assertNull(invalidResult)
    }

    @Test
    fun onlyContentTreeUrisAreAcceptedAsDefaultFolders() {
        val validTree = android.net.Uri.parse(
            "content://com.android.externalstorage.documents/tree/primary%3ADocuments"
        )
        val singleDocument = android.net.Uri.parse(
            "content://com.android.externalstorage.documents/document/primary%3ADocuments%2Fnote.txt"
        )
        val fileUri = android.net.Uri.parse("file:///storage/emulated/0/Documents")

        assertTrue(DefaultOutputDirectoryStore.isValidTreeUri(validTree))
        assertFalse(DefaultOutputDirectoryStore.isValidTreeUri(singleDocument))
        assertFalse(DefaultOutputDirectoryStore.isValidTreeUri(fileUri))
    }

    @Test
    fun mimeTypeMustHaveAValidTypeAndSubtype() {
        assertTrue(isValidCreateDocumentMimeType("application/vnd.forma.backup"))
        assertFalse(isValidCreateDocumentMimeType("application/pdf; charset=utf-8"))
        assertFalse(isValidCreateDocumentMimeType("application"))
        assertFalse(isValidCreateDocumentMimeType("text /plain"))
    }

    @Test
    fun mimeTypeWithWhitespaceIsRejected() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val contract = FormaCreateDocumentContract()

        val failure = runCatching {
            contract.createIntent(
                context,
                FormaCreateDocumentRequest("text /plain", "note.txt", null)
            )
        }.exceptionOrNull()

        assertTrue(failure is IllegalArgumentException)
    }
}
