package com.example

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.AiWorkflowKind
import com.example.catalog.StudioCatalogRepository
import com.example.data.ExportRecordEntity
import com.example.data.ProjectEntity
import com.example.engine.GoogleMediaImporter
import com.example.model.KeyframeProperty
import com.example.model.WorkspaceTab
import com.example.ui.components.ActorsWorkspacePanel
import com.example.ui.components.AnimationWorkspacePanel
import com.example.ui.components.ApkInstallGuideDialog
import com.example.ui.components.AudioWorkspacePanel
import com.example.ui.components.BackgroundsWorkspacePanel
import com.example.ui.components.ColourWorkspacePanel
import com.example.ui.components.EditWorkspacePanel
import com.example.ui.components.ExportWorkspacePanel
import com.example.ui.components.HeightChangerWorkspacePanel
import com.example.ui.components.MagicCutHomeScreen
import com.example.ui.components.MagicWorkspacePanel
import com.example.ui.components.MultiTrackTimeline
import com.example.ui.components.ProfileAndSettingsDialog
import com.example.ui.components.SelectImageBottomSheet
import com.example.ui.components.StudioCatalogBrowserDialog
import com.example.ui.components.StudioViewport
import com.example.ui.components.ThreeDWorkspacePanel
import com.example.ui.components.VfxWorkspacePanel
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MagicCutProTheme
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioGold
import com.example.viewmodel.GoogleImportTarget
import com.example.viewmodel.StudioViewModel

data class SharedMediaPayload(
    val uri: Uri,
    val isVideo: Boolean
)

class MainActivity : ComponentActivity() {
    private val pendingSharedMedia = mutableStateOf<SharedMediaPayload?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        captureSharedIntent(intent)
        setContent {
            MagicCutAppRoot(
                sharedMedia = pendingSharedMedia.value,
                onConsumeSharedMedia = { pendingSharedMedia.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureSharedIntent(intent)
    }

    private fun captureSharedIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND) {
            val streamUri = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            if (streamUri != null) {
                val mime = intent.type ?: contentResolver.getType(streamUri) ?: ""
                pendingSharedMedia.value = SharedMediaPayload(
                    uri = streamUri,
                    isVideo = mime.startsWith("video/")
                )
            }
        }
    }
}

@Composable
fun MagicCutAppRoot(
    viewModel: StudioViewModel = viewModel(),
    sharedMedia: SharedMediaPayload? = null,
    onConsumeSharedMedia: () -> Unit = {}
) {
    val project by viewModel.project.collectAsStateWithLifecycle()
    val recoveryDraft by viewModel.recoveryDraft.collectAsStateWithLifecycle()
    val savedProjects by viewModel.savedProjects.collectAsStateWithLifecycle()
    val exportedAssets by viewModel.exportedAssets.collectAsStateWithLifecycle()
    val userPreferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val selectImageTarget by viewModel.selectImageTarget.collectAsStateWithLifecycle()
    val selectedImageUri by viewModel.selectedImageUri.collectAsStateWithLifecycle()
    val isProcessingImage by viewModel.isProcessingImage.collectAsStateWithLifecycle()
    val imageSelectionError by viewModel.imageSelectionError.collectAsStateWithLifecycle()

    var showHomeScreen by remember { mutableStateOf(true) }
    var showCatalogDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showApkGuideDialog by remember { mutableStateOf(false) }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingPickerTarget by remember { mutableStateOf(GoogleImportTarget.TIMELINE_CLIP) }

    val rootContext = LocalContext.current

    LaunchedEffect(sharedMedia) {
        if (sharedMedia != null) {
            persistReadPermission(rootContext, sharedMedia.uri)
            viewModel.importMediaClip(sharedMedia.uri, isVideo = sharedMedia.isVideo)
            viewModel.selectWorkspace(WorkspaceTab.EDIT)
            showHomeScreen = false
            onConsumeSharedMedia()
        }
    }

    val multiGalleryPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.handleSelectedMediaBatch(uris, pendingPickerTarget, "Gallery")
        } else {
            viewModel.dismissSelectImageMenu()
        }
    }

    val googlePhotosMultiAppPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val uris = extractUrisFromResult(res.data)
            if (uris.isNotEmpty()) {
                uris.forEach { persistReadPermission(rootContext, it) }
                viewModel.handleSelectedMediaBatch(uris, pendingPickerTarget, "Google Photos")
            } else {
                viewModel.dismissSelectImageMenu()
                viewModel.reportImageSelectionError("No photo or video returned from Google Photos.")
            }
        } else {
            viewModel.dismissSelectImageMenu()
        }
    }

    val googleSystemMultiPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.handleSelectedMediaBatch(uris, pendingPickerTarget, "Google Photos")
        } else {
            viewModel.dismissSelectImageMenu()
        }
    }

    val sheetCameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val capturedUri = pendingCameraUri
        val target = pendingPickerTarget
        pendingCameraUri = null
        if (success && capturedUri != null) {
            viewModel.handleSelectedImageUri(capturedUri, target, "Camera")
        } else if (!success) {
            viewModel.dismissSelectImageMenu()
        }
    }

    val launchCameraNow: (GoogleImportTarget) -> Unit = { target ->
        pendingPickerTarget = target
        runCatching {
            val (uri, _) = GoogleMediaImporter.createCameraOutputUri(rootContext)
            pendingCameraUri = uri
            sheetCameraLauncher.launch(uri)
        }.onFailure { err ->
            pendingCameraUri = null
            viewModel.dismissSelectImageMenu()
            viewModel.reportImageSelectionError(err.message ?: "Unable to launch device camera.")
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraNow(pendingPickerTarget)
        } else {
            viewModel.dismissSelectImageMenu()
            viewModel.reportImageSelectionError("Camera permission is required to capture a new photo.")
        }
    }

    val launchGallery: (GoogleImportTarget, Boolean) -> Unit = { target, allowVideo ->
        pendingPickerTarget = target
        runCatching {
            multiGalleryPicker.launch(
                PickVisualMediaRequest(
                    if (allowVideo) ActivityResultContracts.PickVisualMedia.ImageAndVideo
                    else ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }.onFailure { err ->
            viewModel.dismissSelectImageMenu()
            viewModel.reportImageSelectionError(err.message ?: "Could not open Gallery picker.")
        }
    }

    val launchGooglePhotos: (GoogleImportTarget, Boolean) -> Unit = { target, allowVideo ->
        pendingPickerTarget = target
        val photosIntent = buildGooglePhotosAppIntent(rootContext, allowVideo)
        if (photosIntent != null) {
            runCatching {
                googlePhotosMultiAppPicker.launch(photosIntent)
            }.onFailure {
                runCatching {
                    googleSystemMultiPicker.launch(
                        PickVisualMediaRequest(
                            if (allowVideo) ActivityResultContracts.PickVisualMedia.ImageAndVideo
                            else ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                }.onFailure { err ->
                    viewModel.dismissSelectImageMenu()
                    viewModel.reportImageSelectionError(err.message ?: "Could not open Google Photos.")
                }
            }
        } else {
            runCatching {
                googleSystemMultiPicker.launch(
                    PickVisualMediaRequest(
                        if (allowVideo) ActivityResultContracts.PickVisualMedia.ImageAndVideo
                        else ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }.onFailure { err ->
                viewModel.dismissSelectImageMenu()
                viewModel.reportImageSelectionError(err.message ?: "Could not open Google Photos picker.")
            }
        }
    }

    val launchCamera: (GoogleImportTarget) -> Unit = { target ->
        pendingPickerTarget = target
        val granted = ContextCompat.checkSelfPermission(
            rootContext,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            launchCameraNow(target)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    MagicCutProTheme(darkTheme = userPreferences.isDarkTheme) {
        if (showHomeScreen) {
            MagicCutHomeScreen(
                project = project,
                recoveryDraft = recoveryDraft,
                savedProjects = savedProjects,
                exportedAssets = exportedAssets,
                userPreferences = userPreferences,
                selectedImageUri = selectedImageUri,
                isProcessingImage = isProcessingImage,
                imageSelectionError = imageSelectionError,
                onSelectFromGallery = { launchGallery(GoogleImportTarget.TIMELINE_CLIP, true) },
                onSelectFromGooglePhotos = { launchGooglePhotos(GoogleImportTarget.TIMELINE_CLIP, true) },
                onSelectFromCamera = { launchCamera(GoogleImportTarget.TIMELINE_CLIP) },
                onRemoveSelectedImage = viewModel::removeSelectedImage,
                onDismissImageError = viewModel::clearImageSelectionError,
                onOpenWorkspace = { tab ->
                    viewModel.selectWorkspace(tab)
                    showHomeScreen = false
                },
                onContinueEditing = { showHomeScreen = false },
                onCreateNewProject = {
                    viewModel.createNewProject()
                    showHomeScreen = false
                },
                onApplyTemplate = { templateId ->
                    viewModel.applyProjectTemplate(templateId)
                    showHomeScreen = false
                },
                onOpenAiEraser = {
                    viewModel.selectWorkspace(WorkspaceTab.VFX)
                    showHomeScreen = false
                },
                onRestoreRecovery = {
                    viewModel.restoreRecoveryDraft()
                    showHomeScreen = false
                },
                onDismissRecovery = viewModel::dismissRecoveryDraft,
                onLoadSavedProject = { entity ->
                    viewModel.loadProjectEntity(entity)
                    showHomeScreen = false
                },
                onDeleteSavedProject = viewModel::deleteProjectEntity,
                onShareExport = viewModel::shareExportedAsset,
                onDeleteExport = viewModel::deleteExportedAsset,
                onOpenAllTools = { showCatalogDialog = true },
                onOpenProfileSettings = { showProfileDialog = true },
                onOpenApkInstallGuide = { showApkGuideDialog = true }
            )
        } else {
            BackHandler { showHomeScreen = true }
            MagicCutStudioScreen(
                viewModel = viewModel,
                onNavigateHome = { showHomeScreen = true },
                onOpenCatalogDialog = { showCatalogDialog = true },
                onOpenProfileDialog = { showProfileDialog = true },
                onOpenApkGuideDialog = { showApkGuideDialog = true },
                onSelectGallery = { launchGallery(GoogleImportTarget.TIMELINE_CLIP, true) },
                onSelectGooglePhotos = { launchGooglePhotos(GoogleImportTarget.TIMELINE_CLIP, true) },
                onCaptureCamera = { launchCamera(GoogleImportTarget.TIMELINE_CLIP) }
            )
        }

        if (selectImageTarget != null) {
            val activeTarget = selectImageTarget ?: GoogleImportTarget.TIMELINE_CLIP
            val allowVideo = activeTarget == GoogleImportTarget.TIMELINE_CLIP
            SelectImageBottomSheet(
                hasSelectedImage = !selectedImageUri.isNullOrBlank(),
                onDismiss = viewModel::dismissSelectImageMenu,
                onSelectGallery = { launchGallery(activeTarget, allowVideo) },
                onSelectGooglePhotos = { launchGooglePhotos(activeTarget, allowVideo) },
                onSelectCamera = { launchCamera(activeTarget) },
                onRemoveSelectedImage = viewModel::removeSelectedImage
            )
        }

        if (showCatalogDialog) {
            StudioCatalogBrowserDialog(
                initialQuery = "",
                initialWorkspace = null,
                favoriteToolIds = userPreferences.favoriteToolIds,
                recentToolIds = userPreferences.recentToolIds,
                onToggleFavoriteTool = viewModel::toggleFavoriteTool,
                onDismiss = { showCatalogDialog = false },
                onApplyFeature = { feature, p1, p2 ->
                    viewModel.applyCatalogFeature(feature, p1, p2)
                    showCatalogDialog = false
                    showHomeScreen = false
                }
            )
        }

        if (showProfileDialog) {
            ProfileAndSettingsDialog(
                preferences = userPreferences,
                onToggleDarkTheme = viewModel::setDarkTheme,
                onSaveCreatorProfile = { name, aspectName, fps ->
                    viewModel.saveCreatorProfileSettings(name, aspectName, fps)
                    showProfileDialog = false
                },
                onOpenApkGuide = { showApkGuideDialog = true },
                onDismiss = { showProfileDialog = false }
            )
        }

        if (showApkGuideDialog) {
            ApkInstallGuideDialog(
                onDismiss = { showApkGuideDialog = false }
            )
        }
    }
}

@Composable
fun MagicCutStudioScreen(
    viewModel: StudioViewModel = viewModel(),
    onNavigateHome: () -> Unit = {},
    onOpenCatalogDialog: () -> Unit = {},
    onOpenProfileDialog: () -> Unit = {},
    onOpenApkGuideDialog: () -> Unit = {},
    onSelectGallery: () -> Unit = {},
    onSelectGooglePhotos: () -> Unit = {},
    onCaptureCamera: () -> Unit = {}
) {
    val context = LocalContext.current
    val project by viewModel.project.collectAsStateWithLifecycle()
    val activeWorkspace by viewModel.activeWorkspace.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val selectedClipId by viewModel.selectedClipId.collectAsStateWithLifecycle()
    val selectedActorId by viewModel.selectedActorId.collectAsStateWithLifecycle()
    val selectedEffectId by viewModel.selectedEffectId.collectAsStateWithLifecycle()
    val selectedAnimProp by viewModel.selectedAnimProperty.collectAsStateWithLifecycle()
    val selectedAnimCurve by viewModel.selectedAnimCurve.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val recoveryDraft by viewModel.recoveryDraft.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isExporting by viewModel.isExporting.collectAsStateWithLifecycle()
    val exportProgress by viewModel.exportProgress.collectAsStateWithLifecycle()
    val exportMessage by viewModel.exportMessage.collectAsStateWithLifecycle()
    val savedProjects by viewModel.savedProjects.collectAsStateWithLifecycle()
    val exportedAssets by viewModel.exportedAssets.collectAsStateWithLifecycle()
    val isRecording by viewModel.voiceRecorder.isRecording.collectAsStateWithLifecycle()
    val liveLevels by viewModel.voiceRecorder.liveLevels.collectAsStateWithLifecycle()

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.importAudioFile(it) }
    }
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.toggleVoiceRecording()
    }

    val selectedClip = project.clips.firstOrNull { it.id == selectedClipId } ?: project.clips.firstOrNull()
    val selectedActor = project.actors.firstOrNull { it.id == selectedActorId } ?: project.actors.firstOrNull()
    val selectedEffect = project.magicEffects.firstOrNull { it.id == selectedEffectId } ?: project.magicEffects.firstOrNull()
    val colors = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 10.dp)
        ) {
            // Top Studio Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNavigateHome,
                        modifier = Modifier.testTag("home_nav_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = stringResource(R.string.home_nav_desc),
                            tint = colors.secondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(RoyalPurple, ElectricCyan))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MovieFilter, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
                        Text(
                            "${StudioCatalogRepository.totalDepartments} DEPTS • ${StudioCatalogRepository.totalFeatures} TOOLS",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.tertiary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenProfileDialog) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Settings", tint = colors.secondary)
                    }

                    Surface(
                        onClick = onOpenCatalogDialog,
                        color = colors.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.65f)),
                        modifier = Modifier.testTag("open_10000_tools_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search 10,000 tools", tint = colors.secondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Tools", style = MaterialTheme.typography.labelLarge, color = colors.onSurface)
                        }
                    }

                    Button(
                        onClick = { viewModel.selectWorkspace(WorkspaceTab.EXPORT) },
                        colors = ButtonDefaults.buttonColors(containerColor = StudioGold, contentColor = StudioBlack),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(34.dp).testTag("header_export_btn")
                    ) {
                        Text("Export", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Crash Recovery Banner
            AnimatedVisibility(visible = recoveryDraft != null) {
                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StudioGold),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Restore, contentDescription = null, tint = StudioGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                stringResource(R.string.recovery_banner_title),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = { viewModel.restoreRecoveryDraft() }) {
                            Text("Restore", color = colors.secondary)
                        }
                        IconButton(onClick = { viewModel.dismissRecoveryDraft() }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = colors.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Live Feedback Toast Banner
            AnimatedVisibility(visible = statusBanner != null) {
                Surface(
                    color = colors.secondary.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(statusBanner ?: "", style = MaterialTheme.typography.bodySmall, color = colors.secondary, modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.clearStatusBanner() }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = colors.secondary, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            // Adaptive Phone vs Tablet Studio Layout
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val isWideLayout = maxWidth >= 820.dp

                if (isWideLayout) {
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1.15f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            StudioViewport(
                                project = project,
                                activeWorkspace = activeWorkspace,
                                selectedActorId = selectedActor?.id,
                                selectedEffectId = selectedEffect?.id,
                                selectedClipId = selectedClip?.id,
                                isPlaying = isPlaying,
                                onDragMagicOrigin = viewModel::updateMagicOrigin,
                                onDragActorPosition = viewModel::updateActorPosition,
                                onDragClipPosition = viewModel::updateClipPosition
                            )
                            MultiTrackTimeline(
                                project = project,
                                isPlaying = isPlaying,
                                canUndo = canUndo,
                                canRedo = canRedo,
                                selectedClipId = selectedClip?.id,
                                selectedEffectId = selectedEffect?.id,
                                onTogglePlay = viewModel::togglePlayback,
                                onSeekMs = viewModel::seekToMs,
                                onStepFrames = viewModel::stepFrames,
                                onUndo = viewModel::undo,
                                onRedo = viewModel::redo,
                                onSplitAtPlayhead = viewModel::splitSelectedClipAtPlayhead,
                                onAddKeyframeAtPlayhead = {
                                    viewModel.stampKeyframe(selectedAnimProp, selectedAnimProp.defaultVal, selectedAnimCurve)
                                },
                                onDuplicateSelected = viewModel::duplicateSelected,
                                onDeleteSelected = viewModel::deleteSelected,
                                onSelectClip = viewModel::selectClip,
                                onSelectEffect = viewModel::selectEffect
                            )
                        }
                        Column(modifier = Modifier.weight(0.85f).fillMaxHeight()) {
                            WorkspaceTabStrip(
                                activeWorkspace = activeWorkspace,
                                onSelectWorkspace = viewModel::selectWorkspace,
                                onOpenAllTools = onOpenCatalogDialog
                            )
                            Spacer(Modifier.height(8.dp))
                            Column(
                                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                            ) {
                                WorkspaceInspectorBody(
                                    activeWorkspace = activeWorkspace,
                                    viewModel = viewModel,
                                    onSelectGallery = onSelectGallery,
                                    onSelectGooglePhotos = onSelectGooglePhotos,
                                    onCaptureCamera = onCaptureCamera,
                                    onLaunchAudioPicker = { audioPicker.launch(arrayOf("audio/*")) },
                                    onToggleVoiceRecord = {
                                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                        if (granted) viewModel.toggleVoiceRecording()
                                        else recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                    isRecording = isRecording,
                                    liveLevels = liveLevels,
                                    isExporting = isExporting,
                                    exportProgress = exportProgress,
                                    exportMessage = exportMessage,
                                    savedProjects = savedProjects,
                                    exportedAssets = exportedAssets,
                                    onOpenApkGuideDialog = onOpenApkGuideDialog
                                )
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudioViewport(
                            project = project,
                            activeWorkspace = activeWorkspace,
                            selectedActorId = selectedActor?.id,
                            selectedEffectId = selectedEffect?.id,
                            selectedClipId = selectedClip?.id,
                            isPlaying = isPlaying,
                            onDragMagicOrigin = viewModel::updateMagicOrigin,
                            onDragActorPosition = viewModel::updateActorPosition,
                            onDragClipPosition = viewModel::updateClipPosition
                        )

                        WorkspaceTabStrip(
                            activeWorkspace = activeWorkspace,
                            onSelectWorkspace = viewModel::selectWorkspace,
                            onOpenAllTools = onOpenCatalogDialog
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            WorkspaceInspectorBody(
                                activeWorkspace = activeWorkspace,
                                viewModel = viewModel,
                                onSelectGallery = onSelectGallery,
                                onSelectGooglePhotos = onSelectGooglePhotos,
                                onCaptureCamera = onCaptureCamera,
                                onLaunchAudioPicker = { audioPicker.launch(arrayOf("audio/*")) },
                                onToggleVoiceRecord = {
                                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (granted) viewModel.toggleVoiceRecording()
                                    else recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                isRecording = isRecording,
                                liveLevels = liveLevels,
                                isExporting = isExporting,
                                exportProgress = exportProgress,
                                exportMessage = exportMessage,
                                savedProjects = savedProjects,
                                exportedAssets = exportedAssets,
                                onOpenApkGuideDialog = onOpenApkGuideDialog
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        MultiTrackTimeline(
                            project = project,
                            isPlaying = isPlaying,
                            canUndo = canUndo,
                            canRedo = canRedo,
                            selectedClipId = selectedClip?.id,
                            selectedEffectId = selectedEffect?.id,
                            onTogglePlay = viewModel::togglePlayback,
                            onSeekMs = viewModel::seekToMs,
                            onStepFrames = viewModel::stepFrames,
                            onUndo = viewModel::undo,
                            onRedo = viewModel::redo,
                            onSplitAtPlayhead = viewModel::splitSelectedClipAtPlayhead,
                            onAddKeyframeAtPlayhead = {
                                viewModel.stampKeyframe(selectedAnimProp, selectedAnimProp.defaultVal, selectedAnimCurve)
                            },
                            onDuplicateSelected = viewModel::duplicateSelected,
                            onDeleteSelected = viewModel::deleteSelected,
                            onSelectClip = viewModel::selectClip,
                            onSelectEffect = viewModel::selectEffect,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceTabStrip(
    activeWorkspace: WorkspaceTab,
    onSelectWorkspace: (WorkspaceTab) -> Unit,
    onOpenAllTools: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WorkspaceTab.entries.forEach { tab ->
            val selected = tab == activeWorkspace
            Surface(
                onClick = { onSelectWorkspace(tab) },
                color = if (selected) colors.primary.copy(alpha = 0.25f) else colors.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (selected) colors.secondary else colors.outline),
                modifier = Modifier.height(36.dp).testTag("workspace_tab_${tab.name.lowercase()}")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) colors.secondary else colors.onSurfaceVariant
                    )
                }
            }
        }
        Surface(
            onClick = onOpenAllTools,
            color = StudioGold.copy(alpha = 0.14f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, StudioGold),
            modifier = Modifier.height(36.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Apps, contentDescription = "100 Departments", tint = StudioGold, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("100 DEPTS", style = MaterialTheme.typography.labelLarge, color = StudioGold)
            }
        }
    }
}

@Composable
private fun WorkspaceInspectorBody(
    activeWorkspace: WorkspaceTab,
    viewModel: StudioViewModel,
    onSelectGallery: () -> Unit,
    onSelectGooglePhotos: () -> Unit,
    onCaptureCamera: () -> Unit,
    onLaunchAudioPicker: () -> Unit,
    onToggleVoiceRecord: () -> Unit,
    isRecording: Boolean,
    liveLevels: List<Float>,
    isExporting: Boolean,
    exportProgress: Float,
    exportMessage: String?,
    savedProjects: List<ProjectEntity>,
    exportedAssets: List<ExportRecordEntity>,
    onOpenApkGuideDialog: () -> Unit
) {
    val project by viewModel.project.collectAsStateWithLifecycle()
    val selectedClipId by viewModel.selectedClipId.collectAsStateWithLifecycle()
    val selectedActorId by viewModel.selectedActorId.collectAsStateWithLifecycle()
    val selectedEffectId by viewModel.selectedEffectId.collectAsStateWithLifecycle()
    val selectedAnimProp by viewModel.selectedAnimProperty.collectAsStateWithLifecycle()
    val selectedAnimCurve by viewModel.selectedAnimCurve.collectAsStateWithLifecycle()
    val aiEraserState by viewModel.aiEraserState.collectAsStateWithLifecycle()
    val aiWorkflowSample by viewModel.aiWorkflowSample.collectAsStateWithLifecycle()

    val selectedClip = project.clips.firstOrNull { it.id == selectedClipId } ?: project.clips.firstOrNull()
    val selectedActor = project.actors.firstOrNull { it.id == selectedActorId } ?: project.actors.firstOrNull()
    val selectedEffect = project.magicEffects.firstOrNull { it.id == selectedEffectId } ?: project.magicEffects.firstOrNull()

    val activeSourceUri = selectedClip?.mediaUri
        ?: project.clips.firstOrNull { it.mediaUri != null }?.mediaUri
        ?: selectedActor?.mediaUri
        ?: project.customBackgroundUri

    when (activeWorkspace) {
        WorkspaceTab.EDIT -> EditWorkspacePanel(
            project = project,
            selectedClip = selectedClip,
            aiWorkflowSample = aiWorkflowSample,
            onSelectFromGallery = onSelectGallery,
            onSelectFromGooglePhotos = onSelectGooglePhotos,
            onCaptureCamera = onCaptureCamera,
            onSelectAspectRatio = viewModel::setAspectRatio,
            onMergeWithNextClip = viewModel::mergeSelectedWithNextClip,
            onUpdateClip = viewModel::updateClip,
            onAddTextOverlay = viewModel::addTextOrStickerOverlay,
            onDeleteTextOverlay = viewModel::deleteTextOverlay,
            onRunAiWorkflowSample = viewModel::runAiWorkflowSample,
            onAddStoryboardCard = viewModel::addStoryboardCard,
            onJumpToTimeMs = viewModel::seekToMs
        )
        WorkspaceTab.VFX -> VfxWorkspacePanel(
            selectedClip = selectedClip,
            activeSourceUri = activeSourceUri,
            aiEraserState = aiEraserState,
            onRunAiEraser = viewModel::runAiEraser,
            onApplyErasedUri = viewModel::applyErasedBitmapUri,
            onUpdateClip = viewModel::updateClip
        )
        WorkspaceTab.MAGIC -> MagicWorkspacePanel(
            effects = project.magicEffects,
            selectedEffect = selectedEffect,
            onSpawnMagicEffect = viewModel::spawnMagicEffect,
            onSelectEffect = viewModel::selectEffect,
            onUpdateEffect = viewModel::updateMagicEffect
        )
        WorkspaceTab.ACTORS -> ActorsWorkspacePanel(
            actors = project.actors,
            selectedActor = selectedActor,
            onAddActorLayer = viewModel::addActorLayer,
            onSpawnCharacterPreset = viewModel::spawnCharacterPreset,
            onApplyPresetToSelected = viewModel::applyCharacterPresetToSelected,
            onOpenHeightChanger = { viewModel.selectWorkspace(WorkspaceTab.HEIGHT) },
            onSelectActorPhoto = { actId ->
                viewModel.selectActor(actId)
                viewModel.openSelectImageMenu(GoogleImportTarget.ACTOR_MEDIA)
            },
            onSelectFacePhoto = { actId ->
                viewModel.selectActor(actId)
                viewModel.openSelectImageMenu(GoogleImportTarget.ACTOR_FACE)
            },
            onSelectActor = viewModel::selectActor,
            onUpdateActor = viewModel::updateActor
        )
        WorkspaceTab.HEIGHT -> HeightChangerWorkspacePanel(
            actors = project.actors,
            selectedActor = selectedActor,
            aiPersonSample = aiWorkflowSample?.takeIf { it.kind == AiWorkflowKind.DETECT_PEOPLE },
            onDetectPeopleAiSample = { viewModel.runAiWorkflowSample(AiWorkflowKind.DETECT_PEOPLE, project.name) },
            onSetupThreePersonScene = viewModel::setupThreePersonHeightScene,
            onSelectActor = viewModel::selectActor,
            onUpdateActor = viewModel::updateActor,
            onKeyframeHeightForSelected = {
                val h = selectedActor?.heightMultiplier ?: 1f
                viewModel.stampKeyframe(KeyframeProperty.POS_Y, h, selectedAnimCurve)
            }
        )
        WorkspaceTab.BACKGROUNDS -> BackgroundsWorkspacePanel(
            activeBackgroundId = project.activeBackgroundId,
            customBackgroundUri = project.customBackgroundUri,
            onSelectBackground = viewModel::selectBackground,
            onSelectBackgroundPhoto = { viewModel.openSelectImageMenu(GoogleImportTarget.BACKGROUND_PHOTO) }
        )
        WorkspaceTab.THREE_D -> ThreeDWorkspacePanel(
            scene = project.threeDScene,
            onUpdateScene = viewModel::updateThreeDScene
        )
        WorkspaceTab.ANIMATION -> AnimationWorkspacePanel(
            playheadMs = project.playheadMs,
            keyframes = selectedClip?.keyframes ?: emptyList(),
            selectedProperty = selectedAnimProp,
            selectedCurve = selectedAnimCurve,
            onSelectProperty = viewModel::selectAnimProperty,
            onSelectCurve = viewModel::selectAnimCurve,
            onAddKeyframe = viewModel::stampKeyframe,
            onClearPropertyKeyframes = viewModel::clearKeyframesForProperty
        )
        WorkspaceTab.AUDIO -> AudioWorkspacePanel(
            audioTracks = project.audioTracks,
            isRecording = isRecording,
            liveLevels = liveLevels,
            onToggleVoiceRecord = onToggleVoiceRecord,
            onImportAudioFile = onLaunchAudioPicker,
            onPlayTrackPreview = { track ->
                track.filePath?.let { path ->
                    viewModel.voiceRecorder.playAudioPreview(path, track.volume) { }
                }
            },
            onUpdateTrack = viewModel::updateAudioTrack
        )
        WorkspaceTab.COLOUR -> ColourWorkspacePanel(
            grade = project.colorGrading,
            onUpdateGrade = viewModel::updateColorGrading
        )
        WorkspaceTab.EXPORT -> ExportWorkspacePanel(
            project = project,
            codecReport = viewModel.codecReport,
            isExporting = isExporting,
            exportProgress = exportProgress,
            exportStatusMessage = exportMessage,
            savedProjects = savedProjects,
            exportedAssets = exportedAssets,
            onSelectAspectRatio = viewModel::setAspectRatio,
            onStartMp4Export = viewModel::startMp4Export,
            onExportStillPng = viewModel::exportStillPng,
            onShareExport = viewModel::shareExportedAsset,
            onDeleteExport = viewModel::deleteExportedAsset,
            onSaveProjectSnapshot = viewModel::saveProjectCheckpoint,
            onLoadProjectEntity = viewModel::loadProjectEntity,
            onDeleteProjectEntity = viewModel::deleteProjectEntity,
            onOpenApkInstallGuide = onOpenApkGuideDialog
        )
    }
}

private fun extractUrisFromResult(data: Intent?): List<Uri> {
    if (data == null) return emptyList()
    val list = mutableListOf<Uri>()
    data.clipData?.let { clip ->
        for (i in 0 until clip.itemCount) {
            clip.getItemAt(i)?.uri?.let { list.add(it) }
        }
    }
    if (list.isEmpty()) {
        data.data?.let { list.add(it) }
    }
    return list
}

private fun buildGooglePhotosAppIntent(context: Context, allowVideo: Boolean): Intent? {
    val googlePhotosPackage = "com.google.android.apps.photos"
    val baseMime = if (allowVideo) "*/*" else "image/*"
    val pickIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).apply {
        setPackage(googlePhotosPackage)
        type = baseMime
        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        if (allowVideo) {
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*"))
        }
    }
    if (pickIntent.resolveActivity(context.packageManager) != null) {
        return pickIntent
    }
    val getContentIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
        setPackage(googlePhotosPackage)
        addCategory(Intent.CATEGORY_OPENABLE)
        type = baseMime
        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        if (allowVideo) {
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*"))
        }
    }
    return if (getContentIntent.resolveActivity(context.packageManager) != null) {
        getContentIntent
    } else {
        null
    }
}

private fun persistReadPermission(context: Context, uri: Uri) {
    runCatching {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }
}
