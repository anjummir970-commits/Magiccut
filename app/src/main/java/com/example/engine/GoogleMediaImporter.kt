package com.example.engine

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

data class ImportedMediaItem(
    val localUri: Uri,
    val isVideo: Boolean,
    val mimeType: String
)

object GoogleMediaImporter {

    private const val MAX_IMAGE_BYTES = 25 * 1024 * 1024
    private const val MAX_VIDEO_BYTES = 512L * 1024L * 1024L
    private const val IMPORT_DIR_NAME = "imported_media"
    private const val CAMERA_DIR_NAME = "camera_captures"

    fun isSupportedImageMime(mimeType: String?): Boolean {
        if (mimeType.isNullOrBlank()) return true
        val norm = mimeType.trim().lowercase()
        return norm == "image/jpeg" ||
            norm == "image/jpg" ||
            norm == "image/png" ||
            norm == "image/webp" ||
            norm == "image/heic" ||
            norm == "image/heif" ||
            norm == "image/*"
    }

    fun isSupportedVideoMime(mimeType: String?): Boolean {
        if (mimeType.isNullOrBlank()) return false
        val norm = mimeType.trim().lowercase()
        return norm == "video/mp4" ||
            norm == "video/quicktime" ||
            norm == "video/x-matroska" ||
            norm == "video/webm" ||
            norm == "video/3gpp" ||
            norm.startsWith("video/")
    }

    fun isSupportedMediaMime(mimeType: String?): Boolean {
        return isSupportedImageMime(mimeType) || isSupportedVideoMime(mimeType)
    }

    fun createCameraOutputUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, CAMERA_DIR_NAME).apply { mkdirs() }
        val photoFile = File(dir, "camera_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
        return uri to photoFile
    }

    suspend fun importMultipleMediaUris(
        context: Context,
        uris: List<Uri>,
        prefix: String = "media"
    ): Result<List<ImportedMediaItem>> = withContext(Dispatchers.IO) {
        runCatching {
            require(uris.isNotEmpty()) { "No photos or videos selected." }
            val imported = mutableListOf<ImportedMediaItem>()
            for ((index, uri) in uris.withIndex()) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty().lowercase()
                if (mime.startsWith("video/")) {
                    require(isSupportedVideoMime(mime)) {
                        "Unsupported video format ($mime)."
                    }
                    val localVideoUri = cacheVideoUriLocally(context, uri, "${prefix}_$index")
                    imported.add(ImportedMediaItem(localUri = localVideoUri, isVideo = true, mimeType = mime))
                } else {
                    val imgRes = importAndValidateImageUri(context, uri, "${prefix}_$index").getOrThrow()
                    imported.add(
                        ImportedMediaItem(
                            localUri = imgRes,
                            isVideo = false,
                            mimeType = mime.ifBlank { "image/jpeg" }
                        )
                    )
                }
            }
            require(imported.isNotEmpty()) { "Selected media could not be loaded." }
            imported
        }
    }

    suspend fun importAndValidateImageUri(
        context: Context,
        sourceUri: Uri,
        prefix: String = "photo"
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val mime = runCatching { context.contentResolver.getType(sourceUri) }.getOrNull()
            require(isSupportedImageMime(mime)) {
                "Unsupported image format ($mime). Please choose JPG, JPEG, PNG, or WEBP."
            }

            val ext = when {
                mime?.contains("png", ignoreCase = true) == true -> ".png"
                mime?.contains("webp", ignoreCase = true) == true -> ".webp"
                else -> ".jpg"
            }
            val dir = File(context.filesDir, IMPORT_DIR_NAME).apply { mkdirs() }
            val dest = File(dir, "${prefix}_${System.currentTimeMillis()}$ext")

            var totalBytes = 0L
            val buffer = ByteArray(16 * 1024)
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                dest.outputStream().use { output ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        require(totalBytes <= MAX_IMAGE_BYTES) {
                            "Selected image exceeds 25 MB limit."
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: error("Could not open the selected image file.")

            require(dest.exists() && dest.length() > 0L) {
                "Selected image file is empty."
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(dest.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                dest.delete()
                error("Could not decode image. Ensure it is a valid JPG, JPEG, PNG, or WEBP file.")
            }
            Uri.fromFile(dest)
        }
    }

    suspend fun cacheVideoUriLocally(
        context: Context,
        sourceUri: Uri,
        prefix: String = "clip"
    ): Uri = withContext(Dispatchers.IO) {
        if (sourceUri.scheme == "file") return@withContext sourceUri
        runCatching {
            val mime = runCatching { context.contentResolver.getType(sourceUri) }.getOrNull().orEmpty().lowercase()
            val ext = when {
                mime.contains("quicktime") -> ".mov"
                mime.contains("matroska") -> ".mkv"
                mime.contains("webm") -> ".webm"
                else -> ".mp4"
            }
            val dir = File(context.filesDir, IMPORT_DIR_NAME).apply { mkdirs() }
            val dest = File(dir, "${prefix}_${System.currentTimeMillis()}$ext")
            var totalBytes = 0L
            val buffer = ByteArray(64 * 1024)
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                dest.outputStream().use { output ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > MAX_VIDEO_BYTES) {
                            dest.delete()
                            return@withContext sourceUri
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return@withContext sourceUri
            if (dest.exists() && dest.length() > 0L) Uri.fromFile(dest) else sourceUri
        }.getOrDefault(sourceUri)
    }

    fun unwrapGoogleImageUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ""
        return try {
            val uri = URI(trimmed)
            val host = uri.host?.lowercase() ?: ""
            val query = uri.rawQuery ?: return trimmed
            if (host.contains("google.")) {
                val params = query.split("&")
                for (pair in params) {
                    val idx = pair.indexOf('=')
                    if (idx > 0) {
                        val key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8.name())
                        val value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8.name())
                        if ((key == "imgurl" || key == "url" || key == "q") &&
                            (value.startsWith("https://") || value.startsWith("http://"))
                        ) {
                            return value
                        }
                    }
                }
            }
            trimmed
        } catch (_: Throwable) {
            trimmed
        }
    }

    suspend fun cacheImageUriLocally(
        context: Context,
        sourceUri: Uri,
        prefix: String = "photo"
    ): Uri = withContext(Dispatchers.IO) {
        if (sourceUri.scheme == "file") return@withContext sourceUri
        val mime = runCatching { context.contentResolver.getType(sourceUri) }.getOrNull().orEmpty()
        if (mime.startsWith("video/")) return@withContext sourceUri

        runCatching {
            val ext = when {
                mime.contains("png") -> ".png"
                mime.contains("webp") -> ".webp"
                else -> ".jpg"
            }
            val dir = File(context.filesDir, IMPORT_DIR_NAME).apply { mkdirs() }
            val dest = File(dir, "${prefix}_${System.currentTimeMillis()}$ext")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext sourceUri

            if (dest.exists() && dest.length() > 0L) {
                Uri.fromFile(dest)
            } else {
                sourceUri
            }
        }.getOrDefault(sourceUri)
    }

    suspend fun downloadRealImageFromUrl(
        context: Context,
        rawUrl: String
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val resolved = unwrapGoogleImageUrl(rawUrl)
            require(resolved.startsWith("https://") || resolved.startsWith("http://")) {
                "Enter a valid https:// image link copied from Google."
            }

            var currentUrl = resolved
            var connection: HttpURLConnection? = null
            try {
                var redirects = 0
                while (redirects < 4) {
                    val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 10_000
                        readTimeout = 15_000
                        instanceFollowRedirects = true
                        setRequestProperty(
                            "User-Agent",
                            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36"
                        )
                        setRequestProperty("Accept", "image/*,*/*;q=0.8")
                    }
                    val code = conn.responseCode
                    if (code in 300..399) {
                        val nextLoc = conn.getHeaderField("Location")
                        conn.disconnect()
                        require(!nextLoc.isNullOrBlank()) { "Redirect returned empty location." }
                        currentUrl = nextLoc
                        redirects++
                        continue
                    }
                    connection = conn
                    break
                }

                val activeConn = requireNotNull(connection) { "Too many redirects from image link." }
                val code = activeConn.responseCode
                require(code in 200..299) { "Server returned HTTP $code for this image link." }

                val buffer = ByteArrayOutputStream()
                val chunk = ByteArray(16 * 1024)
                var total = 0
                activeConn.inputStream.use { input ->
                    while (true) {
                        val read = input.read(chunk)
                        if (read <= 0) break
                        total += read
                        require(total <= MAX_IMAGE_BYTES) { "Image exceeds 25 MB limit." }
                        buffer.write(chunk, 0, read)
                    }
                }
                val bytes = buffer.toByteArray()
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                require(bounds.outWidth > 0 && bounds.outHeight > 0) {
                    "This link points to a webpage instead of a direct image. Long-press the photo in Google and tap Share or Copy image link."
                }

                val contentType = activeConn.contentType.orEmpty().lowercase()
                val ext = when {
                    contentType.contains("png") -> ".png"
                    contentType.contains("webp") -> ".webp"
                    else -> ".jpg"
                }
                val dir = File(context.filesDir, IMPORT_DIR_NAME).apply { mkdirs() }
                val outFile = File(dir, "google_${System.currentTimeMillis()}$ext")
                outFile.writeBytes(bytes)
                Uri.fromFile(outFile)
            } finally {
                connection?.disconnect()
            }
        }
    }
}
