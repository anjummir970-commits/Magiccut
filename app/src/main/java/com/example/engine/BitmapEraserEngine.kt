package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class NormBrushPoint(
    val x: Float,
    val y: Float
)

data class EraserBrushStroke(
    val points: List<NormBrushPoint>,
    val radiusFraction: Float,
    val isRestore: Boolean
)

object BitmapEraserEngine {

    /**
     * Renders a non-destructive erased bitmap by replaying erase & restore brush strokes
     * onto a copy of [source] with true transparent pixels (ARGB_8888).
     */
    fun renderErasedBitmap(
        source: Bitmap,
        strokes: List<EraserBrushStroke>
    ): Bitmap {
        val w = source.width.coerceAtLeast(1)
        val h = source.height.coerceAtLeast(1)
        val output = source.copy(Bitmap.Config.ARGB_8888, true)
        if (strokes.isEmpty()) return output

        val canvas = Canvas(output)
        val erasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        }
        val restoreShader = BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val restorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            shader = restoreShader
        }
        val minDim = minOf(w, h).toFloat()

        strokes.forEach { stroke ->
            if (stroke.points.isEmpty()) return@forEach
            val paint = if (stroke.isRestore) restorePaint else erasePaint
            val radiusPx = (stroke.radiusFraction * minDim).coerceAtLeast(6f)
            paint.strokeWidth = radiusPx * 2f

            if (stroke.points.size == 1) {
                val p = stroke.points.first()
                paint.style = Paint.Style.FILL
                canvas.drawCircle(p.x * w, p.y * h, radiusPx, paint)
                paint.style = Paint.Style.STROKE
            } else {
                val path = Path()
                stroke.points.forEachIndexed { idx, pt ->
                    val px = pt.x * w
                    val py = pt.y * h
                    if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                canvas.drawPath(path, paint)
            }
        }
        return output
    }

    fun createCheckerboardPlaceholder(width: Int = 640, height: Int = 400): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(28, 32, 48))
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(65, 82, 130) }
        canvas.drawCircle(width * 0.5f, height * 0.48f, minOf(width, height) * 0.28f, p)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("SELECT PHOTO TO ERASE", width * 0.5f, height * 0.5f, tp)
        return bmp
    }

    suspend fun saveErasedPng(
        context: Context,
        erasedBitmap: Bitmap,
        prefix: String = "erased"
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "imported_media").apply { mkdirs() }
            val file = File(dir, "${prefix}_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                erasedBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = Uri.fromFile(file)
            MediaBitmapLoader.invalidateUri(uri.toString())
            uri
        }
    }
}
