package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

object MediaBitmapLoader {

    private val maxCacheKb = (Runtime.getRuntime().maxMemory() / 1024L / 8L).toInt().coerceIn(8192, 65536)

    private val bitmapCache = object : LruCache<String, Bitmap>(maxCacheKb) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return value.byteCount / 1024
        }
    }

    suspend fun loadFrameOrImage(
        context: Context,
        uriString: String,
        isVideo: Boolean,
        timeMs: Long,
        maxDimension: Int = 720
    ): Bitmap? = withContext(Dispatchers.IO) {
        val bucketMs = if (isVideo) (timeMs / 250L) * 250L else 0L
        val cacheKey = "$uriString|$isVideo|$bucketMs|$maxDimension"
        bitmapCache.get(cacheKey)?.let { cached ->
            if (!cached.isRecycled) return@withContext cached
            bitmapCache.remove(cacheKey)
        }

        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return@withContext null
        val loaded = if (isVideo) {
            extractVideoFrame(context, uri, bucketMs, maxDimension)
        } else {
            decodeSampledImage(context, uri, maxDimension)
        }

        if (loaded != null && !loaded.isRecycled) {
            bitmapCache.put(cacheKey, loaded)
        }
        loaded
    }

    suspend fun probeMediaDurationMs(context: Context, uriString: String, isVideo: Boolean): Long =
        withContext(Dispatchers.IO) {
            if (!isVideo) return@withContext 6000L
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, Uri.parse(uriString))
                val durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                durStr?.toLongOrNull()?.coerceIn(1000L, 600_000L) ?: 8000L
            } catch (_: Throwable) {
                8000L
            } finally {
                runCatching { retriever.release() }
            }
        }

    fun invalidateUri(uriString: String) {
        val snapshotKeys = bitmapCache.snapshot().keys.toList()
        snapshotKeys.forEach { key ->
            if (key.startsWith("$uriString|")) {
                bitmapCache.remove(key)
            }
        }
    }

    private fun extractVideoFrame(
        context: Context,
        uri: Uri,
        timeMs: Long,
        maxDimension: Int
    ): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val raw = retriever.getFrameAtTime(
                timeMs * 1000L,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC
            ) ?: retriever.frameAtTime
            raw?.let { scaleDown(it, maxDimension) }
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    fun decodeSampledImage(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDimension * 2 ||
                bounds.outHeight / sampleSize > maxDimension * 2
            ) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            } ?: return null

            val oriented = applyExifOrientation(context, uri, decoded)
            scaleDown(oriented, maxDimension)
        } catch (_: Throwable) {
            null
        }
    }

    private fun applyExifOrientation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.setRotate(180f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return bitmap
        }

        return runCatching {
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated != bitmap) bitmap.recycle()
            rotated
        }.getOrDefault(bitmap)
    }

    private fun scaleDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDimension && h <= maxDimension) return bitmap
        val ratio = min(maxDimension.toFloat() / w, maxDimension.toFloat() / h)
        val nw = max(1, (w * ratio).toInt())
        val nh = max(1, (h * ratio).toInt())
        return Bitmap.createScaledBitmap(bitmap, nw, nh, true)
    }

    /**
     * Real CPU/GPU-ready Chroma Key pixel extraction with edge softness and spill suppression.
     */
    fun applyChromaKey(
        source: Bitmap,
        keyColorHex: Long,
        tolerance: Float,
        spillSuppression: Float
    ): Bitmap {
        val w = min(source.width, 360)
        val h = min(source.height, 360)
        val working = if (source.width != w || source.height != h) {
            Bitmap.createScaledBitmap(source, w, h, true)
        } else {
            source.copy(Bitmap.Config.ARGB_8888, true)
        }

        val pixels = IntArray(w * h)
        working.getPixels(pixels, 0, w, 0, 0, w, h)

        val keyR = ((keyColorHex shr 16) and 0xFF).toInt()
        val keyG = ((keyColorHex shr 8) and 0xFF).toInt()
        val keyB = (keyColorHex and 0xFF).toInt()
        val keyIsGreen = keyG >= keyR && keyG >= keyB
        val thresh = tolerance.coerceIn(0.05f, 0.95f) * 255f
        val featherSpan = max(18f, thresh * 0.45f)

        for (i in pixels.indices) {
            val px = pixels[i]
            val a = (px ushr 24) and 0xFF
            if (a == 0) continue
            val r = (px ushr 16) and 0xFF
            var g = (px ushr 8) and 0xFF
            var b = px and 0xFF

            val dr = r - keyR
            val dg = g - keyG
            val db = b - keyB
            val dist = kotlin.math.sqrt((dr * dr + dg * dg + db * db).toDouble()).toFloat()

            val newAlpha = when {
                dist < thresh * 0.65f -> 0
                dist < thresh + featherSpan -> {
                    val norm = ((dist - thresh * 0.65f) / (thresh * 0.35f + featherSpan)).coerceIn(0f, 1f)
                    (a * norm).toInt()
                }
                else -> a
            }

            if (spillSuppression > 0.01f && newAlpha > 0) {
                if (keyIsGreen) {
                    val maxRb = max(r, b)
                    if (g > maxRb) {
                        val excess = ((g - maxRb) * spillSuppression).toInt()
                        g = (g - excess).coerceIn(0, 255)
                    }
                } else {
                    val maxRg = max(r, g)
                    if (b > maxRg) {
                        val excess = ((b - maxRg) * spillSuppression).toInt()
                        b = (b - excess).coerceIn(0, 255)
                    }
                }
            }
            pixels[i] = Color.argb(newAlpha, r, g, b)
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    fun clearCache() {
        bitmapCache.evictAll()
    }
}
