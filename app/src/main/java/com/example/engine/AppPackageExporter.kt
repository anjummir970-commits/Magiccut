package com.example.engine

import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

data class InstalledPackageDetails(
    val applicationId: String,
    val versionName: String,
    val versionCode: Long,
    val apkSizeBytes: Long,
    val isSplitInstall: Boolean,
    val supportedAbis: String
)

data class ExportedApkResult(
    val fileName: String,
    val displayPath: String,
    val contentUri: Uri,
    val sizeBytes: Long
)

object AppPackageExporter {

    fun inspectInstalledPackage(context: Context): InstalledPackageDetails {
        val appInfo = context.applicationInfo
        val baseApkPath = appInfo.publicSourceDir ?: appInfo.sourceDir
        val apkFile = baseApkPath?.let { File(it) }
        val pkgInfo: PackageInfo? = runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }.getOrNull()
        val versionName = pkgInfo?.versionName ?: "1.0"
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkgInfo?.longVersionCode ?: 1L
        } else {
            @Suppress("DEPRECATION")
            (pkgInfo?.versionCode ?: 1).toLong()
        }
        val splitDirs = appInfo.splitPublicSourceDirs ?: appInfo.splitSourceDirs
        return InstalledPackageDetails(
            applicationId = context.packageName,
            versionName = versionName,
            versionCode = versionCode,
            apkSizeBytes = apkFile?.takeIf { it.exists() }?.length() ?: 0L,
            isSplitInstall = !splitDirs.isNullOrEmpty(),
            supportedAbis = Build.SUPPORTED_ABIS.joinToString(", ")
        )
    }

    fun suggestedApkFileName(context: Context): String {
        val info = inspectInstalledPackage(context)
        return "MagicCutPro-v${info.versionName}.apk"
    }

    suspend fun exportApkToDownloads(context: Context): Result<ExportedApkResult> = withContext(Dispatchers.IO) {
        runCatching {
            val sourcePath = context.applicationInfo.publicSourceDir ?: context.applicationInfo.sourceDir
                ?: error("Installed APK path is unavailable.")
            val sourceFile = File(sourcePath)
            require(sourceFile.exists() && sourceFile.canRead()) {
                "Cannot read installed APK package."
            }

            val fileName = suggestedApkFileName(context)
            val localDir = File(context.filesDir, "apk_packages").apply { mkdirs() }
            val localApk = File(localDir, fileName)
            FileInputStream(sourceFile).use { input ->
                FileOutputStream(localApk).use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            }

            val resultUri: Uri
            val displayPath: String
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/MagicCutPro")
                }
                val downloadUri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create entry in Android Downloads.")
                context.contentResolver.openOutputStream(downloadUri)?.use { out ->
                    FileInputStream(localApk).use { input ->
                        input.copyTo(out, bufferSize = 64 * 1024)
                    }
                } ?: error("Failed to write APK to Downloads.")
                resultUri = downloadUri
                displayPath = "Downloads/MagicCutPro/$fileName"
            } else {
                resultUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", localApk)
                displayPath = localApk.absolutePath
            }

            ExportedApkResult(
                fileName = fileName,
                displayPath = displayPath,
                contentUri = resultUri,
                sizeBytes = localApk.length()
            )
        }
    }

    suspend fun copyApkToUserSelectedUri(context: Context, destinationUri: Uri): Result<ExportedApkResult> = withContext(Dispatchers.IO) {
        runCatching {
            val sourcePath = context.applicationInfo.publicSourceDir ?: context.applicationInfo.sourceDir
                ?: error("Installed APK path is unavailable.")
            val sourceFile = File(sourcePath)
            require(sourceFile.exists() && sourceFile.canRead()) {
                "Cannot read installed APK package."
            }

            var copiedBytes = 0L
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                FileInputStream(sourceFile).use { input ->
                    copiedBytes = input.copyTo(out, bufferSize = 64 * 1024)
                }
            } ?: error("Unable to open destination file in Files app.")

            ExportedApkResult(
                fileName = suggestedApkFileName(context),
                displayPath = "Saved via Android Files picker",
                contentUri = destinationUri,
                sizeBytes = copiedBytes
            )
        }
    }

    fun promptInstallApk(context: Context, apkUri: Uri): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openDownloadsInFilesApp(context: Context): Boolean {
        val downloadsIntent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(downloadsIntent) }.isSuccess) {
            return true
        }
        val filesBrowseIntent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(filesBrowseIntent) }.isSuccess
    }

    fun shareApkPackage(context: Context, uri: Uri): Boolean {
        return runCatching {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share MagicCut Pro APK").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
