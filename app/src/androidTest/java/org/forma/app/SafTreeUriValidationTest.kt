package org.forma.app

import android.net.Uri
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafTreeUriValidationTest {
    @Test
    fun childDocumentMustBelongToTheExactSelectedTree() {
        val selectedTree = Uri.parse(
            "content://com.android.externalstorage.documents/tree/primary%3ADocuments"
        )
        val childDocument = Uri.parse(
            "content://com.android.externalstorage.documents/tree/primary%3ADocuments/document/primary%3ADocuments%2FReports%2Freport.pdf"
        )
        val otherTreeDocument = Uri.parse(
            "content://com.android.externalstorage.documents/tree/primary%3APictures/document/primary%3APictures%2Fphoto.jpg"
        )
        val unscopedDocument = Uri.parse(
            "content://com.android.externalstorage.documents/document/primary%3ADocuments%2Freport.pdf"
        )

        assertTrue(
            RecentDocumentStore.documentBelongsToTree(childDocument.toString(), selectedTree)
        )
        assertFalse(
            RecentDocumentStore.documentBelongsToTree(otherTreeDocument.toString(), selectedTree)
        )
        assertFalse(
            RecentDocumentStore.documentBelongsToTree(unscopedDocument.toString(), selectedTree)
        )
    }
}
