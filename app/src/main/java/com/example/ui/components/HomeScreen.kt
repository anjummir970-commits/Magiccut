package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.catalog.CharacterCatalogRepository
import com.example.catalog.StudioCatalogRepository
import com.example.data.ExportRecordEntity
import com.example.data.ProjectEntity
import com.example.data.StudioUserPreferences
import com.example.model.StudioProject
import com.example.model.WorkspaceTab
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioGold
import com.example.ui.theme.SuccessEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class HomeWorkspaceAction(
    val title: String,
    val subtitle: String,
    val tab: WorkspaceTab,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val previewResId: Int
)

private data class StudioTemplateCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val accent: Color
)

@Composable
fun MagicCutHomeScreen(
    project: StudioProject,
    recoveryDraft: StudioProject?,
    savedProjects: List<ProjectEntity>,
    exportedAssets: List<ExportRecordEntity> = emptyList(),
    userPreferences: StudioUserPreferences = StudioUserPreferences(),
    selectedImageUri: String? = null,
    isProcessingImage: Boolean = false,
    imageSelectionError: String? = null,
    onSelectFromGallery: () -> Unit = {},
    onSelectFromGooglePhotos: () -> Unit = {},
    onSelectFromCamera: () -> Unit = {},
    onRemoveSelectedImage: () -> Unit = {},
    onDismissImageError: () -> Unit = {},
    onOpenWorkspace: (WorkspaceTab) -> Unit,
    onContinueEditing: () -> Unit,
    onCreateNewProject: () -> Unit,
    onApplyTemplate: (String) -> Unit = {},
    onOpenAiEraser: () -> Unit = {},
    onRestoreRecovery: () -> Unit,
    onDismissRecovery: () -> Unit,
    onLoadSavedProject: (ProjectEntity) -> Unit,
    onDeleteSavedProject: (String) -> Unit,
    onShareExport: (ExportRecordEntity) -> Unit = {},
    onDeleteExport: (String) -> Unit = {},
    onOpenAllTools: () -> Unit,
    onOpenProfileSettings: () -> Unit = {},
    onOpenApkInstallGuide: () -> Unit = {}
) {
    val primaryActions = listOf(
        HomeWorkspaceAction(
            title = "Video & Photo Editor",
            subtitle = "Multi-layer timeline, trim, merge, transitions & filters",
            tab = WorkspaceTab.EDIT,
            icon = Icons.Default.ContentCut,
            accent = ElectricCyan,
            testTag = "home_action_edit",
            previewResId = R.drawable.img_bg_superhero_hq
        ),
        HomeWorkspaceAction(
            title = "AI Magic Power",
            subtitle = "${StudioCatalogRepository.totalFeatures} VFX presets, physics & lighting",
            tab = WorkspaceTab.MAGIC,
            icon = Icons.Default.AutoFixHigh,
            accent = RoyalPurple,
            testTag = "home_action_magic_powers",
            previewResId = R.drawable.img_bg_magic_forest
        ),
        HomeWorkspaceAction(
            title = "AI Character Studio",
            subtitle = "${CharacterCatalogRepository.totalCharacters}+ actors, outfits & clones",
            tab = WorkspaceTab.ACTORS,
            icon = Icons.Default.Groups,
            accent = StudioGold,
            testTag = "home_action_actors",
            previewResId = R.drawable.img_bg_ancient_temple
        ),
        HomeWorkspaceAction(
            title = "Background Editor",
            subtitle = "Palaces, cyber cities, custom photo & green screen",
            tab = WorkspaceTab.BACKGROUNDS,
            icon = Icons.Default.Landscape,
            accent = SuccessEmerald,
            testTag = "home_action_background",
            previewResId = R.drawable.img_bg_royal_palace
        ),
        HomeWorkspaceAction(
            title = "AI Eraser & Brush",
            subtitle = "Offline pixel brush, undo/redo, chroma & roto masks",
            tab = WorkspaceTab.VFX,
            icon = Icons.Default.CleaningServices,
            accent = ElectricCyan,
            testTag = "home_action_ai_eraser",
            previewResId = R.drawable.img_bg_superhero_hq
        ),
        HomeWorkspaceAction(
            title = "AI Height Changer",
            subtitle = "Scale one person independently in group scenes",
            tab = WorkspaceTab.HEIGHT,
            icon = Icons.Default.AccessibilityNew,
            accent = StudioGold,
            testTag = "home_action_height_changer",
            previewResId = R.drawable.img_bg_ancient_temple
        )
    )

    val quickTabs = listOf(
        WorkspaceTab.THREE_D,
        WorkspaceTab.ANIMATION,
        WorkspaceTab.AUDIO,
        WorkspaceTab.COLOUR,
        WorkspaceTab.EXPORT
    )

    val templates = listOf(
        StudioTemplateCard("shorts_9_16", "YouTube Shorts 9:16", "60 FPS vertical cut + animated title", ElectricCyan),
        StudioTemplateCard("reels_vfx", "Magic Reels VFX", "Vertical fantasy grade & spark portal", RoyalPurple),
        StudioTemplateCard("clone_battle", "Clone Squad Scene", "6-clone formation + height scaling", StudioGold),
        StudioTemplateCard("cinema_21_9", "Anamorphic 21:9", "Widescreen film timeline preset", SuccessEmerald)
    )

    val userProjects = savedProjects.filterNot { it.isAutosaveDraft }
    val colors = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.background,
                            colors.surfaceVariant.copy(alpha = 0.25f),
                            colors.background
                        )
                    )
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 980.dp)
            ) {
                val isWide = maxWidth >= 740.dp

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Top Header with Profile & Settings + Tools Catalog
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(RoyalPurple, ElectricCyan))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MovieFilter,
                                    contentDescription = stringResource(R.string.app_name),
                                    tint = StudioBlack,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${userPreferences.creatorDisplayName} • ${stringResource(R.string.studio_subtitle)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.tertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onOpenProfileSettings,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_settings_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Profile and Settings",
                                    tint = colors.secondary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Surface(
                                onClick = onOpenAllTools,
                                color = colors.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_all_tools_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search 10,000 tools",
                                        tint = colors.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "${StudioCatalogRepository.totalFeatures} Tools",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Recovery Draft Banner
                    AnimatedVisibility(visible = recoveryDraft != null) {
                        Surface(
                            color = colors.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, StudioGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Restore,
                                        contentDescription = null,
                                        tint = StudioGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = stringResource(R.string.recovery_banner_title),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = stringResource(R.string.recovery_banner_subtitle),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                TextButton(onClick = onRestoreRecovery) {
                                    Text("Restore", color = colors.secondary)
                                }
                                IconButton(
                                    onClick = onDismissRecovery,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = colors.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    // Hero Studio Card + Try on Android (APK/AAB) action
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, colors.outline),
                        color = StudioBlack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isWide) 236.dp else 258.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_bg_royal_palace),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                StudioBlack.copy(alpha = 0.94f),
                                                StudioBlack.copy(alpha = 0.82f),
                                                RoyalPurple.copy(alpha = 0.35f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        color = RoyalPurple.copy(alpha = 0.32f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f))
                                    ) {
                                        Text(
                                            text = "ACTIVE • ${project.clips.size} CLIPS • ${project.actors.size} ACTORS • ${project.magicEffects.size} VFX",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ElectricCyan,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = project.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${project.aspectRatio.label} • ${project.totalDurationMs / 1000}s timeline • ${project.fps} FPS",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = onContinueEditing,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = StudioGold,
                                                contentColor = StudioBlack
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("home_continue_editing_btn")
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.home_hero_continue))
                                        }

                                        OutlinedButton(
                                            onClick = onCreateNewProject,
                                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.8f)),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("home_new_project_btn")
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.home_hero_new_project), color = ElectricCyan)
                                        }
                                    }

                                    Surface(
                                        onClick = onOpenApkInstallGuide,
                                        color = Color.White.copy(alpha = 0.10f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, StudioGold.copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("home_try_android_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.InstallMobile,
                                                contentDescription = null,
                                                tint = StudioGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Install on Android (Save .APK to Files & AAB)",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = StudioGold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Multi-Select Photos & Videos Import Card (Two Separate Explicit Buttons + Camera)
                    Surface(
                        color = colors.surfaceVariant,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            if (selectedImageUri != null) colors.secondary.copy(alpha = 0.75f) else colors.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_profile_image_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    onClick = onSelectFromGallery,
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surface,
                                    border = BorderStroke(1.5.dp, colors.secondary.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .size(68.dp)
                                        .testTag("home_profile_avatar_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (isProcessingImage) {
                                            CircularProgressIndicator(
                                                color = colors.secondary,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        } else if (!selectedImageUri.isNullOrBlank()) {
                                            AsyncImage(
                                                model = selectedImageUri,
                                                contentDescription = "Selected photo",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.AddPhotoAlternate,
                                                contentDescription = "Import media",
                                                tint = colors.secondary,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = if (selectedImageUri != null) "Original Media Loaded" else "Import Photos & Videos",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )
                                    Text(
                                        text = if (isProcessingImage) {
                                            "Importing original-quality media…"
                                        } else {
                                            "Multi-select photos & videos • JPG, PNG, WEBP, HEIC & MP4"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }

                                if (selectedImageUri != null) {
                                    IconButton(
                                        onClick = onRemoveSelectedImage,
                                        enabled = !isProcessingImage,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("home_remove_photo_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = stringResource(R.string.remove_photo_btn),
                                            tint = colors.error
                                        )
                                    }
                                }
                            }

                            if (!imageSelectionError.isNullOrBlank()) {
                                Surface(
                                    color = colors.error.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, colors.error.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = imageSelectionError,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.error,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = onDismissImageError,
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Dismiss error", tint = colors.error)
                                        }
                                    }
                                }
                            }

                            // TWO SEPARATE PHOTO/VIDEO SELECTION BUTTONS
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onSelectFromGallery,
                                    enabled = !isProcessingImage,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.secondary,
                                        contentColor = colors.onSecondary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_select_gallery_btn")
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Select from Gallery", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }

                                OutlinedButton(
                                    onClick = onSelectFromGooglePhotos,
                                    enabled = !isProcessingImage,
                                    border = BorderStroke(1.dp, StudioGold),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_select_google_photos_btn")
                                ) {
                                    GooglePhotosPinwheelBadge(size = 18.dp, contentDescriptionText = "Google Photos")
                                    Spacer(Modifier.width(6.dp))
                                    Text("Google Photos", color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            OutlinedButton(
                                onClick = onSelectFromCamera,
                                enabled = !isProcessingImage,
                                border = BorderStroke(1.dp, colors.outline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("home_camera_btn")
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Capture Photo with Camera", color = colors.onSurface)
                            }
                        }
                    }

                    // Primary 6 Studio Workspaces Grid
                    Text(
                        text = stringResource(R.string.home_section_workspaces),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onBackground
                    )

                    val columns = if (isWide) 3 else 2
                    primaryActions.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { action ->
                                HomeActionCard(
                                    action = action,
                                    onClick = {
                                        if (action.tab == WorkspaceTab.VFX) onOpenAiEraser()
                                        else onOpenWorkspace(action.tab)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // Additional Studio Departments Quick Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickTabs.forEach { tab ->
                            Surface(
                                onClick = { onOpenWorkspace(tab) },
                                color = colors.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.outline),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_quick_${tab.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.onSurface
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = colors.secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = onOpenAllTools,
                            color = StudioGold.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StudioGold),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Apps, contentDescription = null, tint = StudioGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("100 Departments", style = MaterialTheme.typography.labelLarge, color = StudioGold)
                            }
                        }
                    }

                    // Templates Strip
                    Text(
                        text = "Quick Start Templates",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onBackground
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        templates.forEach { tpl ->
                            Surface(
                                onClick = { onApplyTemplate(tpl.id) },
                                color = colors.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, tpl.accent.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .width(184.dp)
                                    .testTag("home_template_${tpl.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = tpl.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tpl.accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tpl.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // My & Recent Projects
                    Text(
                        text = stringResource(R.string.home_section_projects),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onBackground
                    )

                    if (userProjects.isEmpty()) {
                        Surface(
                            color = colors.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MovieCreation,
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.home_empty_projects),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            userProjects.forEach { entity ->
                                SavedProjectRow(
                                    entity = entity,
                                    onOpen = { onLoadSavedProject(entity) },
                                    onDelete = { onDeleteSavedProject(entity.id) }
                                )
                            }
                        }
                    }

                    // Exported Videos & Files
                    Text(
                        text = "Exported Videos & Image Files (${exportedAssets.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onBackground
                    )

                    if (exportedAssets.isEmpty()) {
                        Surface(
                            color = colors.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VideoFile,
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "Rendered MP4 videos and PNG frames appear here for quick sharing to Files & social apps.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            exportedAssets.take(10).forEach { rec ->
                                Surface(
                                    color = colors.surfaceVariant,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, colors.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = rec.fileName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${rec.displayPath} • ${rec.width}×${rec.height}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.secondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = { onShareExport(rec) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = "Share or Open File", tint = StudioGold)
                                        }
                                        IconButton(
                                            onClick = { onDeleteExport(rec.id) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Remove Export Entry", tint = colors.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeActionCard(
    action: HomeWorkspaceAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = StudioBlack,
        border = BorderStroke(1.dp, action.accent.copy(alpha = 0.6f)),
        modifier = modifier
            .height(144.dp)
            .testTag(action.testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = action.previewResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.34f
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                StudioBlack.copy(alpha = 0.42f),
                                StudioBlack.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(action.accent.copy(alpha = 0.24f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.title,
                        tint = action.accent,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = action.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = action.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.76f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedProjectRow(
    entity: ProjectEntity,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val formatter = remember {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    }
    Surface(
        onClick = onOpen,
        color = colors.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, colors.outline),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.secondary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MovieCreation, contentDescription = null, tint = colors.secondary, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = entity.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Updated ${formatter.format(Date(entity.updatedAtMs))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete project", tint = colors.onSurfaceVariant)
            }
        }
    }
}
