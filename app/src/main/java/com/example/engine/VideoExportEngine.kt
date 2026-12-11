package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.ClipFilterPreset
import com.example.model.ClipTransitionType
import com.example.model.StudioProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class HardwareCodecReport(
    val encoderName: String,
    val supports1080p: Boolean,
    val supports4k: Boolean,
    val maxWidth: Int,
    val maxHeight: Int
)

data class ExportFileMetadata(
    val fileName: String,
    val displayPath: String,
    val shareUriString: String,
    val mimeType: String,
    val width: Int,
    val height: Int,
    val sizeBytes: Long
)

object VideoExportEngine {

    fun probeHardwareEncoder(): HardwareCodecReport {
        val list = MediaCodecList(MediaCodecList.REGULAR_CODECS)
        var bestName = "Software AVC Fallback"
        var maxW = 1920
        var maxH = 1080
        var supports1080 = true
        var supports4k = false

        for (info in list.codecInfos) {
            if (!info.isEncoder) continue
            if (!info.supportedTypes.any { it.equals(MediaFormat.MIMETYPE_VIDEO_AVC, ignoreCase = true) }) continue
            val caps = runCatching { info.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC) }.getOrNull() ?: continue
            val videoCaps = caps.videoCapabilities ?: continue
            val isHw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) info.isHardwareAccelerated else !info.name.contains("google", true)
            val wUpper = videoCaps.supportedWidths.upper
            val hUpper = videoCaps.supportedHeights.upper
            if (isHw || bestName.startsWith("Software")) {
                bestName = info.name
                maxW = wUpper
                maxH = hUpper
                supports1080 = videoCaps.isSizeSupported(1920, 1080)
                supports4k = videoCaps.isSizeSupported(3840, 2160)
                if (isHw && supports4k) break
            }
        }
        return HardwareCodecReport(
            encoderName = bestName,
            supports1080p = supports1080,
            supports4k = supports4k,
            maxWidth = maxW,
            maxHeight = maxH
        )
    }

    fun resolveDimensionsForAspect(baseWidth: Int, baseHeight: Int, aspectRatio: Float): Pair<Int, Int> {
        val safeW = baseWidth.coerceAtLeast(320)
        val safeH = baseHeight.coerceAtLeast(320)
        val (rawW, rawH) = if (aspectRatio >= 1f) {
            safeW to (safeW / aspectRatio).toInt()
        } else {
            (safeH * aspectRatio).toInt() to safeH
        }
        val alignedW = max(256, (rawW / 16) * 16)
        val alignedH = max(256, (rawH / 16) * 16)
        return alignedW to alignedH
    }

    suspend fun exportStillPng(
        context: Context,
        project: StudioProject
    ): Result<ExportFileMetadata> = withContext(Dispatchers.IO) {
        runCatching {
            val (w, h) = resolveDimensionsForAspect(1280, 1280, project.aspectRatio.ratioFloat)
            val bmp = renderCompositeFrameBitmap(context, project, project.playheadMs, w, h)
            val fileName = "MagicCut_${System.currentTimeMillis()}.png"

            // Always persist a local app-export file for instant sharing/Files access
            val localDir = File(context.filesDir, "exports").apply { mkdirs() }
            val localFile = File(localDir, fileName)
            FileOutputStream(localFile).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }

            val shareUri: Uri
            val displayPath: String
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MagicCutPro")
                }
                val mediaUri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Failed to allocate MediaStore image entry")
                context.contentResolver.openOutputStream(mediaUri)?.use { out ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                shareUri = mediaUri
                displayPath = "Pictures/MagicCutPro/$fileName"
            } else {
                shareUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", localFile)
                displayPath = localFile.absolutePath
            }
            bmp.recycle()

            ExportFileMetadata(
                fileName = fileName,
                displayPath = displayPath,
                shareUriString = shareUri.toString(),
                mimeType = "image/png",
                width = w,
                height = h,
                sizeBytes = localFile.length()
            )
        }
    }

    suspend fun exportMp4(
        context: Context,
        project: StudioProject,
        targetWidth: Int,
        targetHeight: Int,
        fps: Int,
        bitrateMbps: Int,
        onProgress: (Float) -> Unit
    ): Result<ExportFileMetadata> = withContext(Dispatchers.IO) {
        runCatching {
            val (width, height) = resolveDimensionsForAspect(
                targetWidth,
                targetHeight,
                project.aspectRatio.ratioFloat
            )
            val durationMs = project.totalDurationMs.coerceIn(2000L, 30000L)
            val totalFrames = ((durationMs / 1000f) * fps).toInt().coerceIn(24, 450)

            val tempFile = File(context.cacheDir, "render_${System.currentTimeMillis()}.mp4")
            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, bitrateMbps * 1_000_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = codec.createInputSurface()
            codec.start()

            val muxer = MediaMuxer(tempFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIndex = -1
            var muxerStarted = false
            val bufferInfo = MediaCodec.BufferInfo()

            try {
                for (frameIdx in 0 until totalFrames) {
                    val timeMs = ((frameIdx.toFloat() / fps) * 1000L).toLong()
                    val frameBmp = renderCompositeFrameBitmap(context, project, timeMs, width, height)
                    val canvas = inputSurface.lockCanvas(null)
                    try {
                        canvas.drawBitmap(frameBmp, 0f, 0f, null)
                    } finally {
                        inputSurface.unlockCanvasAndPost(canvas)
                        frameBmp.recycle()
                    }
                    trackIndex = drainEncoder(
                        codec = codec,
                        muxer = muxer,
                        bufferInfo = bufferInfo,
                        currentTrackIndex = trackIndex,
                        muxerStarted = muxerStarted,
                        endOfStream = false
                    ) { newTrackIdx ->
                        muxer.start()
                        muxerStarted = true
                        trackIndex = newTrackIdx
                    }
                    onProgress((frameIdx + 1).toFloat() / totalFrames)
                }

                codec.signalEndOfInputStream()
                trackIndex = drainEncoder(
                    codec = codec,
                    muxer = muxer,
                    bufferInfo = bufferInfo,
                    currentTrackIndex = trackIndex,
                    muxerStarted = muxerStarted,
                    endOfStream = true
                ) { newTrackIdx ->
                    muxer.start()
                    muxerStarted = true
                    trackIndex = newTrackIdx
                }
            } finally {
                runCatching { codec.stop() }
                runCatching { codec.release() }
                runCatching { inputSurface.release() }
                if (muxerStarted && trackIndex >= 0) {
                    runCatching { muxer.stop() }
                }
                runCatching { muxer.release() }
            }

            val outFileName = "MagicCutPro_${width}x${height}_${System.currentTimeMillis()}.mp4"
            val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
            val localFile = File(exportDir, outFileName)
            tempFile.copyTo(localFile, overwrite = true)

            val shareUri: Uri
            val displayPath: String
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, outFileName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/MagicCutPro")
                }
                val mediaUri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Failed to create MediaStore video entry")
                context.contentResolver.openOutputStream(mediaUri)?.use { out ->
                    localFile.inputStream().use { inp -> inp.copyTo(out) }
                }
                shareUri = mediaUri
                displayPath = "Movies/MagicCutPro/$outFileName"
            } else {
                shareUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", localFile)
                displayPath = localFile.absolutePath
            }
            tempFile.delete()

            ExportFileMetadata(
                fileName = outFileName,
                displayPath = displayPath,
                shareUriString = shareUri.toString(),
                mimeType = "video/mp4",
                width = width,
                height = height,
                sizeBytes = localFile.length()
            )
        }
    }

    fun launchShareOrOpenExport(context: Context, uriString: String, mimeType: String): Boolean {
        return runCatching {
            val uri = Uri.parse(uriString)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "Save / Share Exported File").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    private fun drainEncoder(
        codec: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        currentTrackIndex: Int,
        muxerStarted: Boolean,
        endOfStream: Boolean,
        onFormatReady: (Int) -> Unit
    ): Int {
        var resolvedTrackIndex = currentTrackIndex
        var started = muxerStarted
        val timeoutUs = if (endOfStream) 10_000L else 0L
        while (true) {
            val status = codec.dequeueOutputBuffer(bufferInfo, timeoutUs)
            if (status == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!endOfStream) break
            } else if (status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                resolvedTrackIndex = muxer.addTrack(codec.outputFormat)
                onFormatReady(resolvedTrackIndex)
                started = true
            } else if (status >= 0) {
                val encodedData = codec.getOutputBuffer(status)
                if (encodedData != null &&
                    started &&
                    resolvedTrackIndex >= 0 &&
                    (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 &&
                    bufferInfo.size > 0
                ) {
                    encodedData.position(bufferInfo.offset)
                    encodedData.limit(bufferInfo.offset + bufferInfo.size)
                    muxer.writeSampleData(resolvedTrackIndex, encodedData, bufferInfo)
                }
                codec.releaseOutputBuffer(status, false)
                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
            }
        }
        return resolvedTrackIndex
    }

    private fun renderCompositeFrameBitmap(
        context: Context,
        project: StudioProject,
        timeMs: Long,
        width: Int,
        height: Int
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val preset = BackgroundLibrary.findById(project.activeBackgroundId)

        // 1. Background (Custom Photo or Preset Drawable or Gradient)
        val customBgBmp = project.customBackgroundUri?.let { rawUri ->
            MediaBitmapLoader.decodeSampledImage(context, Uri.parse(rawUri), max(width, height))
        }
        val bgRes = preset.drawableResId
        if (customBgBmp != null) {
            canvas.drawBitmap(customBgBmp, null, Rect(0, 0, width, height), null)
        } else if (bgRes != null) {
            val bgBmp = BitmapFactory.decodeResource(context.resources, bgRes)
            if (bgBmp != null) {
                canvas.drawBitmap(bgBmp, null, Rect(0, 0, width, height), null)
                bgBmp.recycle()
            }
        } else {
            val grad = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(preset.secondaryHex.toInt(), preset.primaryHex.toInt(), preset.accentHex.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), Paint().apply { shader = grad })
        }

        // 2. Active Clips with Crop, Filter & Transition
        project.clips.filter { !it.muted && timeMs in it.startMs..(it.startMs + it.durationMs) }.forEach { clip ->
            val uri = clip.mediaUri
            if (uri != null) {
                val raw = MediaBitmapLoader.decodeSampledImage(context, Uri.parse(uri), max(width, height) / 2)
                if (raw != null) {
                    val clipAge = (timeMs - clip.startMs).coerceAtLeast(0L)
                    val transDur = clip.transitionDurationMs.coerceAtLeast(150L)
                    val transProgress = (clipAge.toFloat() / transDur.toFloat()).coerceIn(0f, 1f)
                    val transAlpha = if (clip.transitionType == ClipTransitionType.CROSSFADE) transProgress else 1f
                    val transScale = if (clip.transitionType == ClipTransitionType.ZOOM_IN) (0.78f + 0.22f * transProgress) else 1f

                    val cm = ColorMatrix().apply {
                        setSaturation(project.colorGrading.saturation * clip.filterPreset.saturation)
                    }
                    val gradePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        alpha = (clip.opacity * transAlpha * 255).toInt().coerceIn(0, 255)
                        colorFilter = ColorMatrixColorFilter(cm)
                    }

                    val srcRect = Rect(
                        (clip.cropLeft * raw.width).toInt().coerceIn(0, raw.width - 2),
                        (clip.cropTop * raw.height).toInt().coerceIn(0, raw.height - 2),
                        (clip.cropRight * raw.width).toInt().coerceIn(1, raw.width),
                        (clip.cropBottom * raw.height).toInt().coerceIn(1, raw.height)
                    )
                    val cw = (width * 0.62f * clip.scaleX * transScale).toInt()
                    val ch = (height * 0.72f * clip.scaleY * transScale).toInt()
                    val cx = (clip.posX * width).toInt()
                    val cy = (clip.posY * height).toInt()

                    canvas.save()
                    if (clip.transitionType == ClipTransitionType.WIPE_LEFT && transProgress < 1f) {
                        canvas.clipRect(0, 0, (width * transProgress).toInt(), height)
                    }
                    canvas.rotate(clip.rotationDeg, cx.toFloat(), cy.toFloat())
                    canvas.drawBitmap(raw, srcRect, Rect(cx - cw / 2, cy - ch / 2, cx + cw / 2, cy + ch / 2), gradePaint)
                    if (clip.filterPreset != ClipFilterPreset.ORIGINAL && clip.filterPreset.tintHex != 0L) {
                        canvas.drawRect(
                            (cx - cw / 2).toFloat(),
                            (cy - ch / 2).toFloat(),
                            (cx + cw / 2).toFloat(),
                            (cy + ch / 2).toFloat(),
                            Paint().apply { color = clip.filterPreset.tintHex.toInt() }
                        )
                    }
                    canvas.restore()
                }
            }
        }

        // 3. Actors / Height Changer / Clones Pass
        project.actors.filter { timeMs in it.startMs..(it.startMs + it.durationMs) }.forEach { actor ->
            val basePosX = KeyframeEvaluator.evaluate(actor.keyframes, com.example.model.KeyframeProperty.POS_X, timeMs, actor.posX)
            val basePosY = KeyframeEvaluator.evaluate(actor.keyframes, com.example.model.KeyframeProperty.POS_Y, timeMs, actor.posY)
            val baseScale = KeyframeEvaluator.evaluate(actor.keyframes, com.example.model.KeyframeProperty.SCALE, timeMs, actor.scale)
            val actorBmp = actor.mediaUri?.let { MediaBitmapLoader.decodeSampledImage(context, Uri.parse(it), 420) }
            val clones = actor.cloneCount.coerceIn(1, 12)

            for (cIdx in (clones - 1) downTo 0) {
                val ringSide = if (cIdx == 0) 0 else if (cIdx % 2 == 1) (cIdx + 1) / 2 else -cIdx / 2
                val rowDepth = abs(ringSide)
                val cx = (basePosX + ringSide * actor.cloneSpreadX) * width
                val cy = (basePosY - rowDepth * actor.cloneSpreadY) * height
                val depthScale = (1f - rowDepth * actor.cloneDepthScaleStep).coerceAtLeast(0.45f) * baseScale
                val bodyW = min(width, height) * 0.24f * actor.widthMultiplier * depthScale
                val bodyH = height * 0.56f * actor.heightMultiplier * depthScale

                if (project.threeDScene.castGroundShadows && actor.shadowOpacity > 0.02f) {
                    val sDx = cos(Math.toRadians(actor.shadowAngleDeg.toDouble())).toFloat() * bodyH * 0.22f
                    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(
                            cx + sDx,
                            cy + bodyH * 0.44f,
                            bodyW * 0.85f,
                            Color.argb((actor.shadowOpacity * 200).toInt().coerceIn(0, 255), 0, 0, 0),
                            Color.TRANSPARENT,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawOval(
                        RectF(cx + sDx - bodyW * 0.7f, cy + bodyH * 0.36f, cx + sDx + bodyW * 0.7f, cy + bodyH * 0.52f),
                        shadowPaint
                    )
                }

                if (actorBmp != null) {
                    canvas.drawBitmap(
                        actorBmp,
                        null,
                        RectF(cx - bodyW / 2f, cy - bodyH / 2f, cx + bodyW / 2f, cy + bodyH / 2f),
                        null
                    )
                } else {
                    val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = actor.clothingColorHex.toInt() }
                    val rimP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = actor.rimLightHex.toInt()
                        style = Paint.Style.STROKE
                        strokeWidth = 3f
                    }
                    val headR = bodyW * 0.26f
                    val headY = cy - bodyH * 0.34f
                    canvas.drawCircle(cx, headY, headR, fillP)
                    canvas.drawCircle(cx, headY, headR, rimP)
                    val torsoTop = headY + headR * 1.1f
                    val torsoH = bodyH * 0.40f
                    canvas.drawRoundRect(RectF(cx - bodyW * 0.4f, torsoTop, cx + bodyW * 0.4f, torsoTop + torsoH), 16f, 16f, fillP)
                    canvas.drawRoundRect(RectF(cx - bodyW * 0.4f, torsoTop, cx + bodyW * 0.4f, torsoTop + torsoH), 16f, 16f, rimP)
                    val legTop = torsoTop + torsoH * 0.92f
                    val legH = bodyH * 0.36f
                    canvas.drawRoundRect(RectF(cx - bodyW * 0.32f, legTop, cx - bodyW * 0.06f, legTop + legH), 8f, 8f, fillP)
                    canvas.drawRoundRect(RectF(cx + bodyW * 0.06f, legTop, cx + bodyW * 0.32f, legTop + legH), 8f, 8f, fillP)
                }
            }
        }

        // 4. Magic Glows & Clones Summary Pass
        val fxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 5f }
        project.magicEffects.filter { it.enabled && timeMs in it.startMs..(it.startMs + it.durationMs) }.forEach { fx ->
            val t = timeMs / 1000f
            val cx = fx.originX * width
            val cy = fx.originY * height
            val r = fx.radius * minOf(width, height) * (0.92f + 0.08f * sin(t * 5f))
            fxPaint.color = fx.primaryColorHex.toInt()
            canvas.drawCircle(cx, cy, r, fxPaint)
            fxPaint.color = fx.secondaryColorHex.toInt()
            canvas.drawCircle(cx + cos(t * 3f) * 8f, cy + sin(t * 3f) * 8f, r * 0.72f, fxPaint)
        }

        // 5. Text & Sticker Overlays Pass
        project.textOverlays.filter { timeMs in it.startMs..(it.startMs + it.durationMs) }.forEach { ov ->
            val label = if (ov.isSticker && ov.stickerEmoji.isNotBlank()) "${ov.stickerEmoji} ${ov.text}".trim() else ov.text
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ov.colorHex.toInt()
                textSize = min(width, height) * 0.055f * ov.scale
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
                setShadowLayer(6f, 3f, 3f, Color.BLACK)
            }
            canvas.drawText(label, ov.posX * width, ov.posY * height, tp)
        }

        // 6. 3D Title Overlay
        if (project.threeDScene.titleEnabled && project.threeDScene.motionTitleText.isNotBlank()) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = project.threeDScene.titleColorHex.toInt()
                textSize = min(width, height) * 0.065f
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
                setShadowLayer(8f, 4f, 4f, Color.BLACK)
            }
            canvas.drawText(project.threeDScene.motionTitleText, width / 2f, height * 0.16f, tp)
        }
        return bmp
    }
}
