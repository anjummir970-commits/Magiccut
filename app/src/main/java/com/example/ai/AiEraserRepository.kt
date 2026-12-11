package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import com.example.engine.MediaBitmapLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

enum class AiEraserMode(val label: String, val hint: String) {
    ERASE_OBJECT(
        label = "Object Eraser",
        hint = "Describe the object to erase (e.g., mic stand, car, wire, bottle)"
    ),
    ERASE_MAN_BACKGROUND(
        label = "Background Eraser",
        hint = "Keep the subject/person in focus and erase the background"
    ),
    ERASE_PERSON(
        label = "Person Remover",
        hint = "Remove an unwanted person from the frame cleanly"
    ),
    ERASE_TEXT(
        label = "Text Remover",
        hint = "Erase unwanted signs, captions, or date stamps"
    ),
    ERASE_OWNED_WATERMARK(
        label = "Owned Watermark",
        hint = "Only for media you own or have explicit permission to edit"
    )
}

enum class AiWorkflowKind(val label: String) {
    DETECT_PEOPLE("AI Person & Height Detection"),
    AUTO_SUBTITLES("AI Automatic Subtitles"),
    VOICE_GENERATION("AI Voice Generation"),
    SCENE_TRANSFORM("AI Scene Transformation")
}

sealed interface AiEraserUiState {
    data object Idle : AiEraserUiState
    data class Loading(val mode: AiEraserMode) : AiEraserUiState
    data class PlaceholderSample(
        val mode: AiEraserMode,
        val targetDescription: String,
        val sampleSummary: String,
        val firebaseNotice: String,
        val previewBitmap: Bitmap?
    ) : AiEraserUiState

    data class Success(
        val mode: AiEraserMode,
        val outputUri: Uri,
        val summary: String
    ) : AiEraserUiState

    data class Error(val message: String) : AiEraserUiState
}

sealed interface AiEraserResult {
    data class PlaceholderSample(
        val targetDescription: String,
        val sampleSummary: String,
        val firebaseNotice: String,
        val previewBitmap: Bitmap?
    ) : AiEraserResult

    data class Success(val outputUri: Uri, val summary: String) : AiEraserResult
    data class Error(val message: String) : AiEraserResult
}

data class AiWorkflowSampleResponse(
    val kind: AiWorkflowKind,
    val title: String,
    val sampleOutput: String,
    val firebaseNotice: String
)

interface AiEraserRepository {
    suspend fun eraseWithAi(
        context: Context,
        sourceUri: String?,
        mode: AiEraserMode,
        targetObject: String
    ): AiEraserResult

    suspend fun runAiWorkflowSample(
        kind: AiWorkflowKind,
        promptInput: String
    ): AiWorkflowSampleResponse
}

/**
 * Placeholder implementation used while Firebase AI Logic is disabled.
 * Clearly labels every output as a sample preview and surfaces a notice
 * that live Gemini cloud AI requires Firebase AI Logic.
 */
class PlaceholderAiEraserRepository : AiEraserRepository {

    override suspend fun eraseWithAi(
        context: Context,
        sourceUri: String?,
        mode: AiEraserMode,
        targetObject: String
    ): AiEraserResult = withContext(Dispatchers.IO) {
        delay(380L)

        val cleanedTarget = targetObject.trim().ifBlank {
            when (mode) {
                AiEraserMode.ERASE_OBJECT -> "selected object"
                AiEraserMode.ERASE_MAN_BACKGROUND -> "background behind subject"
                AiEraserMode.ERASE_PERSON -> "background person"
                AiEraserMode.ERASE_TEXT -> "unwanted text overlay"
                AiEraserMode.ERASE_OWNED_WATERMARK -> "authorized logo mark"
            }
        }

        val baseBitmap = if (!sourceUri.isNullOrBlank()) {
            MediaBitmapLoader.loadFrameOrImage(
                context = context,
                uriString = sourceUri,
                isVideo = false,
                timeMs = 0L,
                maxDimension = 640
            )
        } else {
            null
        }

        val preview = buildLabeledSamplePreview(baseBitmap, mode, cleanedTarget)

        val summary = when (mode) {
            AiEraserMode.ERASE_OBJECT ->
                "Sample Preview: Targeted \"$cleanedTarget\" for AI object removal. Use Manual Brush Eraser below for real offline erasing."
            AiEraserMode.ERASE_MAN_BACKGROUND ->
                "Sample Preview: Subject mask outline generated. Use Manual Brush Eraser or Chroma Key below for real offline cutouts."
            AiEraserMode.ERASE_PERSON ->
                "Sample Preview: Targeted \"$cleanedTarget\" for AI person removal."
            AiEraserMode.ERASE_TEXT ->
                "Sample Preview: Targeted \"$cleanedTarget\" text region for clean fill."
            AiEraserMode.ERASE_OWNED_WATERMARK ->
                "Sample Preview: Authorized watermark check for \"$cleanedTarget\" (user-owned media only)."
        }

        AiEraserResult.PlaceholderSample(
            targetDescription = cleanedTarget,
            sampleSummary = summary,
            firebaseNotice = "Sample Preview Only: Live cloud AI eraser requires enabling Firebase AI Logic. Offline Manual Brush Eraser is ready below.",
            previewBitmap = preview
        )
    }

    override suspend fun runAiWorkflowSample(
        kind: AiWorkflowKind,
        promptInput: String
    ): AiWorkflowSampleResponse = withContext(Dispatchers.IO) {
        delay(300L)
        val cleanInput = promptInput.trim().ifBlank { "Active scene" }
        val sample = when (kind) {
            AiWorkflowKind.DETECT_PEOPLE ->
                "Sample Person Map: Person 1 (Lead, 1.12x), Person 2 (Co-Star, 1.00x), Person 3 (Background, 0.94x). Adjust any person independently below."
            AiWorkflowKind.AUTO_SUBTITLES ->
                "Sample Captions: [00:00] \"Enter the portal now\" • [00:03] \"Hold the shield line!\""
            AiWorkflowKind.VOICE_GENERATION ->
                "Sample Voice Script Preview for \"$cleanInput\" — use Audio → Record Voice for real offline narration."
            AiWorkflowKind.SCENE_TRANSFORM ->
                "Sample Scene Plan for \"$cleanInput\" — apply real offline LUTs & Backgrounds in the workspace."
        }
        AiWorkflowSampleResponse(
            kind = kind,
            title = kind.label,
            sampleOutput = sample,
            firebaseNotice = "Sample Output: Real cloud AI generation requires Firebase AI Logic."
        )
    }

    private fun buildLabeledSamplePreview(
        source: Bitmap?,
        mode: AiEraserMode,
        target: String
    ): Bitmap {
        val w = source?.width?.coerceAtLeast(320) ?: 480
        val h = source?.height?.coerceAtLeast(200) ?: 270
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        if (source != null) {
            canvas.drawBitmap(source, 0f, 0f, null)
        } else {
            canvas.drawColor(Color.rgb(18, 22, 34))
        }

        val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(115, 11, 13, 20)
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), overlayPaint)

        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (mode == AiEraserMode.ERASE_MAN_BACKGROUND) {
                Color.argb(165, 0, 212, 255)
            } else {
                Color.argb(165, 255, 87, 34)
            }
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        val box = RectF(w * 0.25f, h * 0.22f, w * 0.75f, h * 0.78f)
        canvas.drawRoundRect(box, 18f, 18f, maskPaint)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(225, 245, 184, 46)
        }
        canvas.drawRect(0f, 0f, w.toFloat(), 44f, badgePaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 19f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("SAMPLE PREVIEW (REQUIRES FIREBASE AI)", w / 2f, 29f, textPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 21f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
            setShadowLayer(6f, 2f, 2f, Color.BLACK)
        }
        canvas.drawText("${mode.label}: $target", w / 2f, h * 0.52f, subPaint)

        return bmp
    }
}
