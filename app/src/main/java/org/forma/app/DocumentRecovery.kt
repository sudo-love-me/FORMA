package org.forma.app

import java.io.FileNotFoundException

/**
 * Identifies failures that usually mean a document URI is no longer usable.
 * Size limits, unsupported formats and parsing errors must not trigger removal
 * of a recent document.
 */
internal fun isRecoverableDocumentAccessFailure(failure: Throwable): Boolean =
    generateSequence(failure) { it.cause }.any {
        it is SecurityException || it is FileNotFoundException
    }
