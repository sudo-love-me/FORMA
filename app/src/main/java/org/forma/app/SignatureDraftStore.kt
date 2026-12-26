package org.forma.app

import android.content.Context
import android.net.Uri
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject

internal data class SignatureDraft(
    val documentUri: String,
    val documentName: String,
    val stage: String,
    val mode: String,
    val activeColor: Int,
    val strokeWidth: Float,
    val typedText: String,
    val fontFamily: String,
    val pageIndex: Int,
    val signatureX: Float,
    val signatureY: Float,
    val signatureWidth: Float,
    val strokes: List<SignatureStroke>,
    val importedPng: ByteArray?
)

/**
 * Persists an in-progress PDF signature session as authenticated ciphertext.
 * The PDF itself stays at its original content URI; the URI and signature material
 * are encrypted with the app's hardware-backed Android Keystore key.
 */
internal object SignatureDraftStore {
    private const val PREFERENCES = "forma_signature_draft"
    private const val DRAFT_KEY = "active_encrypted_v1"
    private const val PURPOSE = "pdf_signature_draft_v1"
    private const val MAX_ENCODED_DRAFT_CHARS = 12 * 1024 * 1024

    fun save(context: Context, draft: SignatureDraft): Boolean {
        return try {
            require(Uri.parse(draft.documentUri).scheme.equals("content", ignoreCase = true))
            val json = JSONObject().apply {
                put("version", 1)
                put("documentUri", draft.documentUri)
                put("documentName", draft.documentName.take(255))
                put("stage", draft.stage)
                put("mode", draft.mode)
                put("activeColor", draft.activeColor)
                put("strokeWidth", draft.strokeWidth.toDouble())
                put("typedText", draft.typedText.take(80))
                put("fontFamily", draft.fontFamily)
                put("pageIndex", draft.pageIndex.coerceAtLeast(0))
                put("signatureX", draft.signatureX.toDouble())
                put("signatureY", draft.signatureY.toDouble())
                put("signatureWidth", draft.signatureWidth.toDouble())
                put("strokes", JSONArray().apply {
                    draft.strokes.take(100).forEach { stroke ->
                        put(JSONObject().apply {
                            put("color", stroke.color)
                            put("width", stroke.width.toDouble())
                            put("points", JSONArray().apply {
                                stroke.points.take(5_000).forEach { point ->
                                    put(JSONArray().put(point.x.toDouble()).put(point.y.toDouble()))
                                }
                            })
                        })
                    }
                })
                put("importedPng", draft.importedPng?.let {
                    Base64.encodeToString(it, Base64.NO_WRAP)
                } ?: JSONObject.NULL)
            }.toString()
            require(json.length <= MAX_ENCODED_DRAFT_CHARS) {
                "The signature recovery draft is too large to store securely."
            }
            val encrypted = RecentDocumentCrypto.encrypt(json, PURPOSE)
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                .edit().putString(DRAFT_KEY, encrypted).commit()
        } catch (_: Exception) {
            false
        }
    }

    fun load(context: Context): SignatureDraft? {
        val encrypted = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getString(DRAFT_KEY, null) ?: return null
        return try {
            val jsonText = RecentDocumentCrypto.decrypt(encrypted, PURPOSE)
            require(jsonText.length <= MAX_ENCODED_DRAFT_CHARS)
            val json = JSONObject(jsonText)
            require(json.optInt("version") == 1)
            val uri = json.getString("documentUri")
            require(Uri.parse(uri).scheme.equals("content", ignoreCase = true))
            val strokesJson = json.optJSONArray("strokes") ?: JSONArray()
            require(strokesJson.length() <= 100)
            var totalPoints = 0
            val strokes = buildList {
                for (strokeIndex in 0 until strokesJson.length()) {
                    val strokeJson = strokesJson.getJSONObject(strokeIndex)
                    val pointsJson = strokeJson.getJSONArray("points")
                    require(pointsJson.length() <= 5_000)
                    totalPoints = Math.addExact(totalPoints, pointsJson.length())
                    require(totalPoints <= 25_000)
                    val points = buildList {
                        for (pointIndex in 0 until pointsJson.length()) {
                            val point = pointsJson.getJSONArray(pointIndex)
                            require(point.length() == 2)
                            val x = point.getDouble(0).toFloat()
                            val y = point.getDouble(1).toFloat()
                            require(x.isFinite() && y.isFinite() && x in 0f..1f && y in 0f..1f)
                            add(androidx.compose.ui.geometry.Offset(x, y))
                        }
                    }
                    add(SignatureStroke(
                        points = points,
                        color = strokeJson.getInt("color"),
                        width = strokeJson.getDouble("width").toFloat().coerceIn(1f, 8f)
                    ))
                }
            }
            val imported = if (json.isNull("importedPng")) null else
                Base64.decode(json.getString("importedPng"), Base64.NO_WRAP).also {
                    require(it.size in 8..(8 * 1024 * 1024))
                }
            SignatureDraft(
                documentUri = uri,
                documentName = json.optString("documentName", "PDF document").take(255),
                stage = json.optString("stage", "DOCUMENT").take(16),
                mode = json.optString("mode", "DRAW").take(16),
                activeColor = json.optInt("activeColor", android.graphics.Color.BLACK),
                strokeWidth = json.optDouble("strokeWidth", 3.2).toFloat().coerceIn(1.5f, 6.5f),
                typedText = json.optString("typedText", "").take(80),
                fontFamily = json.optString("fontFamily", "cursive").take(24),
                pageIndex = json.optInt("pageIndex", 0).coerceAtLeast(0),
                signatureX = json.optDouble("signatureX", 0.33).toFloat().coerceIn(0f, 1f),
                signatureY = json.optDouble("signatureY", 0.70).toFloat().coerceIn(0f, 1f),
                signatureWidth = json.optDouble("signatureWidth", 0.34).toFloat().coerceIn(0.12f, 0.62f),
                strokes = strokes,
                importedPng = imported
            )
        } catch (_: Exception) {
            // Keep ciphertext in place: a temporary Keystore issue must not destroy recovery data.
            null
        }
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit().remove(DRAFT_KEY).commit()
    }

    fun hasDraft(context: Context): Boolean =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).contains(DRAFT_KEY)
}
