package org.forma.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.result.contract.ActivityResultContract
import java.util.LinkedHashSet

/**
 * Requests the persistable read grant required by RecentDocumentStore.
 *
 * AndroidX OpenMultipleDocuments builds ACTION_OPEN_DOCUMENT but does not add
 * FLAG_GRANT_PERSISTABLE_URI_PERMISSION. Without that request, taking a persistent
 * grant can fail after the picker returns, leaving the selected file out of Recents.
 */
internal class FormaOpenMultipleDocumentsContract :
    ActivityResultContract<Array<String>, List<Uri>>() {

    override fun createIntent(context: Context, input: Array<String>): Intent {
        require(input.isNotEmpty() && input.size <= MAX_MIME_TYPES) {
            "A bounded list of document MIME types is required."
        }
        require(input.all { value ->
            value.isNotBlank() &&
                value.length <= MAX_MIME_TYPE_LENGTH &&
                value.count { it == '/' } == 1 &&
                value.none { Character.isISOControl(it) }
        }) {
            "A document MIME type is invalid."
        }

        return Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            putExtra(Intent.EXTRA_MIME_TYPES, input)
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            type = "*/*"
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            )
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): List<Uri> {
        if (resultCode != Activity.RESULT_OK || intent == null) return emptyList()

        val selected = LinkedHashSet<Uri>()
        intent.data?.let { uri ->
            if (RecentDocumentStore.isValidDocumentUri(uri.toString()) && !DocumentsContract.isTreeUri(uri)) selected.add(uri)
        }

        val clipData = intent.clipData
        if (clipData != null) {
            val count = minOf(clipData.itemCount, MAX_SELECTED_DOCUMENTS)
            for (index in 0 until count) {
                val uri = clipData.getItemAt(index).uri ?: continue
                if (RecentDocumentStore.isValidDocumentUri(uri.toString()) && !DocumentsContract.isTreeUri(uri)) {
                    selected.add(uri)
                }
            }
        }

        return selected.take(MAX_SELECTED_DOCUMENTS)
    }

    private companion object {
        const val MAX_MIME_TYPES = 32
        const val MAX_MIME_TYPE_LENGTH = 128
        const val MAX_SELECTED_DOCUMENTS = 500
    }
}
