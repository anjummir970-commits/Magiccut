package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.StudioUserPreferences
import com.example.engine.AppPackageExporter
import com.example.engine.ExportedApkResult
import com.example.model.AspectRatioPreset
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioGold
import com.example.ui.theme.SuccessEmerald
import kotlinx.coroutines.launch

@Composable
fun ProfileAndSettingsDialog(
    preferences: StudioUserPreferences,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSaveCreatorProfile: (String, String, Int) -> Unit,
    onOpenApkGuide: () -> Unit,
    onDismiss: () -> Unit
) {
    var displayName by remember(preferences.creatorDisplayName) { mutableStateOf(preferences.creatorDisplayName) }
    var aspectName by remember(preferences.defaultAspectRatioName) { mutableStateOf(preferences.defaultAspectRatioName) }
    var fps by remember(preferences.defaultFps) { mutableIntStateOf(preferences.defaultFps) }
    var authNotice by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 760.dp),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Profile, Theme & Account Settings", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Settings", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }

                // Local Creator Profile & Theme
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Studio Profile & Appearance", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Creator Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("settings_creator_name_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (preferences.isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = null,
                                    tint = StudioGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (preferences.isDarkTheme) "Dark Cinema Theme" else "Light Studio Theme",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Switch(
                                checked = preferences.isDarkTheme,
                                onCheckedChange = onToggleDarkTheme,
                                modifier = Modifier.testTag("settings_theme_switch")
                            )
                        }

                        Text("Default Export Aspect Ratio & FPS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AspectRatioPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = aspectName == preset.name,
                                    onClick = { aspectName = preset.name },
                                    label = { Text(preset.label) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(24, 30, 60).forEach { f ->
                                FilterChip(
                                    selected = fps == f,
                                    onClick = { fps = f },
                                    label = { Text("$f FPS") }
                                )
                            }
                        }
                        Button(
                            onClick = { onSaveCreatorProfile(displayName, aspectName, fps) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.fillMaxWidth().testTag("settings_save_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Preferences")
                        }
                    }
                }

                // Cloud Account & Login Providers (Honest Firebase Auth Required Status)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioGold.copy(alpha = 0.7f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = StudioGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Account & Cloud Sign-In", style = MaterialTheme.typography.titleSmall, color = StudioGold)
                        }
                        Text(
                            "Cloud sign-in (Email & Password, Google, Microsoft, Apple, verification & password reset) is not active because Firebase Authentication was declined. Offline projects, media import, editing & exports remain 100% functional locally.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        listOf(
                            "Email & Password + Verification",
                            "Continue with Google",
                            "Continue with Microsoft",
                            "Continue with Apple"
                        ).forEach { provider ->
                            OutlinedButton(
                                onClick = {
                                    authNotice = "$provider requires enabling Firebase Authentication so credentials are verified securely on a real backend."
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("$provider (Requires Firebase Auth)")
                            }
                        }
                        authNotice?.let { note ->
                            Surface(
                                color = StudioGold.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, StudioGold)
                            ) {
                                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = StudioGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenApkGuide()
                    },
                    border = BorderStroke(1.dp, RoyalPurple),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.InstallMobile, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Direct Android APK Installer")
                }
            }
        }
    }
}

@Composable
fun ApkInstallGuideDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pkgInfo = remember { AppPackageExporter.inspectInstalledPackage(context) }

    var isInstalling by remember { mutableStateOf(false) }
    var exportedApk by remember { mutableStateOf<ExportedApkResult?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val saveApkDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { destUri ->
        if (destUri != null) {
            isInstalling = true
            scope.launch {
                val res = AppPackageExporter.copyApkToUserSelectedUri(context, destUri)
                isInstalling = false
                res.fold(
                    onSuccess = { saved ->
                        exportedApk = saved
                        statusMessage = "Saved real APK (${"%.1f".format(saved.sizeBytes / (1024f * 1024f))} MB). Tap 'Install Now' below."
                        AppPackageExporter.promptInstallApk(context, saved.contentUri)
                    },
                    onFailure = { err ->
                        statusMessage = err.message ?: "Failed to save APK."
                    }
                )
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 760.dp),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, StudioGold.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.InstallMobile, contentDescription = null, tint = StudioGold, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Direct Android APK Installation", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Guide", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }

                // Direct Install Action Surface
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.7f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("MagicCutPro v${pkgInfo.versionName} (${"%.1f".format(pkgInfo.apkSizeBytes / (1024f * 1024f))} MB)", style = MaterialTheme.typography.titleSmall, color = SuccessEmerald)
                        Text(
                            "Package: ${pkgInfo.applicationId}\nArchitecture: ${pkgInfo.supportedAbis}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )

                        Button(
                            onClick = {
                                if (!isInstalling) {
                                    isInstalling = true
                                    statusMessage = "Preparing APK package for installation…"
                                    scope.launch {
                                        val res = AppPackageExporter.exportApkToDownloads(context)
                                        isInstalling = false
                                        res.fold(
                                            onSuccess = { saved ->
                                                exportedApk = saved
                                                statusMessage = "APK ready at ${saved.displayPath}. Launching Android Package Installer…"
                                                val launched = AppPackageExporter.promptInstallApk(context, saved.contentUri)
                                                if (!launched) {
                                                    statusMessage = "Please allow 'Install from unknown sources' in Android Settings to run the installer."
                                                }
                                            },
                                            onFailure = { err ->
                                                isInstalling = false
                                                statusMessage = err.message ?: "Unable to prepare APK installer."
                                            }
                                        )
                                    }
                                }
                            },
                            enabled = !isInstalling,
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald, contentColor = StudioBlack),
                            modifier = Modifier.fillMaxWidth().testTag("apk_direct_install_btn")
                        ) {
                            if (isInstalling) {
                                CircularProgressIndicator(color = StudioBlack, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.Default.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text("Install Now on Android")
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    saveApkDocumentLauncher.launch(AppPackageExporter.suggestedApkFileName(context))
                                },
                                enabled = !isInstalling,
                                border = BorderStroke(1.dp, ElectricCyan),
                                modifier = Modifier.weight(1f).testTag("apk_save_files_picker_btn")
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Save in Files…", color = ElectricCyan)
                            }

                            OutlinedButton(
                                onClick = {
                                    val opened = AppPackageExporter.openDownloadsInFilesApp(context)
                                    if (!opened) {
                                        statusMessage = "Open your phone's Files app → Downloads to install."
                                    }
                                },
                                border = BorderStroke(1.dp, StudioGold),
                                modifier = Modifier.weight(1f).testTag("apk_open_files_btn")
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, tint = StudioGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Open Files", color = StudioGold)
                            }
                        }

                        exportedApk?.let { saved ->
                            OutlinedButton(
                                onClick = {
                                    val ok = AppPackageExporter.shareApkPackage(context, saved.contentUri)
                                    if (!ok) statusMessage = "Saved at ${saved.displayPath}"
                                },
                                border = BorderStroke(1.dp, RoyalPurple),
                                modifier = Modifier.fillMaxWidth().testTag("apk_share_btn")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share ${saved.fileName}", color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        statusMessage?.let { msg ->
                            Surface(
                                color = ElectricCyan.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = StudioGold, contentColor = StudioBlack),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close")
                }
            }
        }
    }
}
