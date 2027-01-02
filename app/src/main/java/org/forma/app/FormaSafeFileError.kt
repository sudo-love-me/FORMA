package org.forma.app

import android.util.Log
import java.io.IOException

/**
 * Converts file/provider failures into safe user-facing text.
 * Exception messages may contain provider paths, URIs, filenames or other sensitive metadata.
 */
internal fun safeFormaFileError(failure: Exception, fallback: String): String = when (failure) {
    is SecurityException ->
        "FORMA cannot access this item. Select it again or check the folder permission."
    is IOException ->
        "FORMA could not read or write this item. Check the file or destination and try again."
    else -> fallback
}

/** Logs only a fixed operation label and exception class; never log provider messages or URIs. */
internal fun logFormaFileFailure(tag: String, operation: String, failure: Exception) {
    Log.w(tag, "$operation failed: ${failure.javaClass.simpleName}")
}

/** Coroutine cancellation is control flow and must never be converted into a user-facing file error. */
internal fun rethrowIfFormaCancellation(failure: Exception) {
    if (failure is java.util.concurrent.CancellationException) throw failure
}
