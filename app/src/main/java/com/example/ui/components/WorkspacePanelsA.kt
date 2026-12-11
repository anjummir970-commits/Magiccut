package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Merge
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiEraserMode
import com.example.ai.AiEraserUiState
import com.example.ai.AiWorkflowKind
import com.example.ai.AiWorkflowSampleResponse
import com.example.catalog.CharacterPreset
import com.example.engine.BackgroundLibrary
import com.example.model.ActorLayerConfig
import com.example.model.AspectRatioPreset
import com.example.model.BlendModeOption
import com.example.model.ClipFilterPreset
import com.example.model.ClipTransitionType
import com.example.model.MagicEffectInstance
import com.example.model.MagicEffectKind
import com.example.model.MaskShapeType
import com.example.model.StoryboardCard
import com.example.model.StudioProject
import com.example.model.TextAnimStyle
import com.example.model.TimelineClip
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StudioSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    formattedValue: String,
    accent: Color = ElectricCyan,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text(
                formattedValue,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = accent
                )
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = StudioSurfaceHigh
            ),
            modifier = Modifier.height(28.dp)
        )
    }
}

@Composable
fun EditWorkspacePanel(
    project: StudioProject,
    selectedClip: TimelineClip?,
    aiWorkflowSample: AiWorkflowSampleResponse? = null,
    onSelectFromGallery: () -> Unit,
    onSelectFromGooglePhotos: () -> Unit,
    onCaptureCamera: () -> Unit,
    onSelectAspectRatio: (AspectRatioPreset) -> Unit,
    onMergeWithNextClip: () -> Unit,
    onUpdateClip: (TimelineClip) -> Unit,
    onAddTextOverlay: (String, Boolean, String, Long, TextAnimStyle, Float) -> Unit,
    onDeleteTextOverlay: (String) -> Unit,
    onRunAiWorkflowSample: (AiWorkflowKind, String) -> Unit,
    onAddStoryboardCard: () -> Unit,
    onJumpToTimeMs: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Two Explicit Media Import Buttons + Camera
        StudioPanelCard(title = "Import Photos & Videos (Original Quality)", accent = ElectricCyan) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSelectFromGallery,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = StudioBlack),
                    modifier = Modifier.weight(1f).testTag("edit_select_gallery_btn")
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Select from Gallery", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onSelectFromGooglePhotos,
                    border = BorderStroke(1.dp, StudioGold),
                    modifier = Modifier.weight(1f).testTag("edit_select_google_photos_btn")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = StudioGold, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Google Photos", color = StudioGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = onCaptureCamera,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth().testTag("edit_camera_btn")
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Capture New Photo with Camera", color = TextPrimary)
            }
        }

        // Aspect Ratio & Shorts / Reels Presets
        StudioPanelCard(title = "Aspect Ratio & Shorts / Reels Presets", accent = StudioGold) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AspectRatioPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = project.aspectRatio == preset,
                        onClick = { onSelectAspectRatio(preset) },
                        label = { Text(preset.label) }
                    )
                }
            }
        }

        if (selectedClip != null) {
            StudioPanelCard(title = "Trim, Merge, Transform & Speed: ${selectedClip.title}", accent = ElectricCyan) {
                StudioSliderRow("Trim Start", selectedClip.sourceTrimStartMs / 1000f, 0f..10f, "%.1fs".format(selectedClip.sourceTrimStartMs / 1000f)) {
                    onUpdateClip(selectedClip.copy(sourceTrimStartMs = (it * 1000L).toLong()))
                }
                StudioSliderRow("Clip Duration", selectedClip.durationMs / 1000f, 1f..20f, "%.1fs".format(selectedClip.durationMs / 1000f)) {
                    onUpdateClip(selectedClip.copy(durationMs = (it * 1000L).toLong()))
                }
                StudioSliderRow("Speed / Slow-Mo", selectedClip.speed, 0.1f..4.0f, "%.2fx".format(selectedClip.speed)) {
                    onUpdateClip(selectedClip.copy(speed = it))
                }
                StudioSliderRow("Scale", selectedClip.scaleX, 0.25f..2.5f, "%.2fx".format(selectedClip.scaleX)) {
                    onUpdateClip(selectedClip.copy(scaleX = it, scaleY = it))
                }
                StudioSliderRow("Rotation", selectedClip.rotationDeg, -180f..180f, "${selectedClip.rotationDeg.toInt()}°") {
                    onUpdateClip(selectedClip.copy(rotationDeg = it))
                }
                StudioSliderRow("Opacity", selectedClip.opacity, 0f..1f, "${(selectedClip.opacity * 100).toInt()}%") {
                    onUpdateClip(selectedClip.copy(opacity = it))
                }
                OutlinedButton(
                    onClick = onMergeWithNextClip,
                    enabled = project.clips.size > 1,
                    border = BorderStroke(1.dp, ElectricCyan),
                    modifier = Modifier.fillMaxWidth().testTag("merge_clips_btn")
                ) {
                    Icon(Icons.Default.Merge, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Merge Selected + Next Clip", color = ElectricCyan)
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Video Stabilization", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Switch(
                        checked = selectedClip.stabilized,
                        onCheckedChange = { onUpdateClip(selectedClip.copy(stabilized = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = StudioBlack, checkedTrackColor = ElectricCyan)
                    )
                }
            }

            StudioPanelCard(title = "Crop, Filters & Transitions", accent = SuccessEmerald) {
                StudioSliderRow("Crop Left", selectedClip.cropLeft, 0f..0.45f, "${(selectedClip.cropLeft * 100).toInt()}%", SuccessEmerald) {
                    onUpdateClip(selectedClip.copy(cropLeft = it.coerceAtMost(selectedClip.cropRight - 0.1f)))
                }
                StudioSliderRow("Crop Right", 1f - selectedClip.cropRight, 0f..0.45f, "${((1f - selectedClip.cropRight) * 100).toInt()}%", SuccessEmerald) {
                    onUpdateClip(selectedClip.copy(cropRight = (1f - it).coerceAtLeast(selectedClip.cropLeft + 0.1f)))
                }
                Text("Color Filter Preset", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClipFilterPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = selectedClip.filterPreset == preset,
                            onClick = { onUpdateClip(selectedClip.copy(filterPreset = preset)) },
                            label = { Text(preset.label) }
                        )
                    }
                }
                Text("Clip Transition", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClipTransitionType.entries.forEach { tr ->
                        FilterChip(
                            selected = selectedClip.transitionType == tr,
                            onClick = { onUpdateClip(selectedClip.copy(transitionType = tr)) },
                            label = { Text(tr.label) }
                        )
                    }
                }
            }
        }

        TextAndStickersCard(
            overlays = project.textOverlays,
            onAddOverlay = onAddTextOverlay,
            onDeleteOverlay = onDeleteTextOverlay
        )

        StudioPanelCard(title = "AI Subtitles, Voice & Scene Preview", accent = RoyalPurple) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AiWorkflowKind.entries.filter { it != AiWorkflowKind.DETECT_PEOPLE }.forEach { wf ->
                    OutlinedButton(
                        onClick = { onRunAiWorkflowSample(wf, project.name) },
                        border = BorderStroke(1.dp, RoyalPurple)
                    ) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(wf.label.removePrefix("AI "), color = TextPrimary)
                    }
                }
            }
            aiWorkflowSample?.takeIf { it.kind != AiWorkflowKind.DETECT_PEOPLE }?.let { resp ->
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = StudioGold.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StudioGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = StudioGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(resp.firebaseNotice, style = MaterialTheme.typography.labelSmall, color = StudioGold)
                        }
                        Text(resp.sampleOutput, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
            }
        }

        StudioPanelCard(title = "Storyboard & Scene Breakdown", accent = StudioGold) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${project.storyboards.size} Scene Beats", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                OutlinedButton(onClick = onAddStoryboardCard) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp), tint = StudioGold)
                    Spacer(Modifier.width(4.dp))
                    Text("Add Scene Card", color = StudioGold)
                }
            }
            Spacer(Modifier.height(6.dp))
            project.storyboards.forEach { card ->
                StoryboardRow(card = card, onClick = { onJumpToTimeMs(card.markerTimeMs) })
            }
        }
    }
}

@Composable
private fun StoryboardRow(card: StoryboardCard, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = StudioBlack.copy(alpha = 0.55f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("SCENE ${card.sceneNumber} • ${card.title}", style = MaterialTheme.typography.titleSmall, color = StudioGold)
                Text("${card.shotType} • ${card.durationSec}s", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
            }
            Spacer(Modifier.height(3.dp))
            Text(card.scriptNotes, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("VFX: ${card.vfxNote}", style = MaterialTheme.typography.labelSmall, color = RoyalPurple)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VfxWorkspacePanel(
    selectedClip: TimelineClip?,
    activeSourceUri: String?,
    aiEraserState: AiEraserUiState = AiEraserUiState.Idle,
    onRunAiEraser: (AiEraserMode, String) -> Unit = { _, _ -> },
    onApplyErasedUri: (Uri) -> Unit = {},
    onUpdateClip: (TimelineClip) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ManualBrushEraserCard(
            sourceUri = activeSourceUri,
            onApplyErasedUri = onApplyErasedUri
        )
        AiEraserCard(
            aiEraserState = aiEraserState,
            onRunAiEraser = onRunAiEraser
        )
        if (selectedClip == null) {
            Text("Select a video or photo clip on the timeline to configure Chroma Key, Roto Masks, and Matte Refinement.", color = TextSecondary)
            return
        }
        StudioPanelCard(title = "Green Screen & Chroma Key Studio", accent = SuccessEmerald) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Enable Real-Time Chroma Key", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Switch(
                    checked = selectedClip.chromaKeyEnabled,
                    onCheckedChange = { onUpdateClip(selectedClip.copy(chromaKeyEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = StudioBlack, checkedTrackColor = SuccessEmerald)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedClip.chromaKeyColorHex == 0xFF00C853,
                    onClick = { onUpdateClip(selectedClip.copy(chromaKeyEnabled = true, chromaKeyColorHex = 0xFF00C853)) },
                    label = { Text("Green Screen") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SuccessEmerald.copy(alpha = 0.25f), selectedLabelColor = SuccessEmerald)
                )
                FilterChip(
                    selected = selectedClip.chromaKeyColorHex == 0xFF0055FF,
                    onClick = { onUpdateClip(selectedClip.copy(chromaKeyEnabled = true, chromaKeyColorHex = 0xFF0055FF)) },
                    label = { Text("Blue Screen") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricCyan.copy(alpha = 0.25f), selectedLabelColor = ElectricCyan)
                )
            }
            StudioSliderRow("Chroma Tolerance", selectedClip.chromaTolerance, 0.05f..0.9f, "${(selectedClip.chromaTolerance * 100).toInt()}%", SuccessEmerald) {
                onUpdateClip(selectedClip.copy(chromaTolerance = it))
            }
            StudioSliderRow("Spill Suppression", selectedClip.chromaSpillSuppression, 0f..1f, "${(selectedClip.chromaSpillSuppression * 100).toInt()}%", SuccessEmerald) {
                onUpdateClip(selectedClip.copy(chromaSpillSuppression = it))
            }
        }

        StudioPanelCard(title = "Manual Rotoscoping & Masking", accent = ElectricCyan) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MaskShapeType.entries.forEach { shape ->
                    FilterChip(
                        selected = selectedClip.maskType == shape,
                        onClick = { onUpdateClip(selectedClip.copy(maskType = shape)) },
                        label = { Text(shape.label) }
                    )
                }
            }
            if (selectedClip.maskType != MaskShapeType.NONE) {
                StudioSliderRow("Mask Center X", selectedClip.maskCenterX, 0.05f..0.95f, "%.2f".format(selectedClip.maskCenterX)) {
                    onUpdateClip(selectedClip.copy(maskCenterX = it))
                }
                StudioSliderRow("Mask Center Y", selectedClip.maskCenterY, 0.05f..0.95f, "%.2f".format(selectedClip.maskCenterY)) {
                    onUpdateClip(selectedClip.copy(maskCenterY = it))
                }
                StudioSliderRow("Mask Width", selectedClip.maskRadiusX, 0.08f..0.8f, "%.2f".format(selectedClip.maskRadiusX)) {
                    onUpdateClip(selectedClip.copy(maskRadiusX = it))
                }
                StudioSliderRow("Mask Height", selectedClip.maskRadiusY, 0.08f..0.8f, "%.2f".format(selectedClip.maskRadiusY)) {
                    onUpdateClip(selectedClip.copy(maskRadiusY = it))
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("Compositing Blend Mode", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BlendModeOption.entries.forEach { bm ->
                    FilterChip(
                        selected = selectedClip.blendMode == bm,
                        onClick = { onUpdateClip(selectedClip.copy(blendMode = bm)) },
                        label = { Text(bm.label) }
                    )
                }
            }
        }
    }
}

@Composable
fun MagicWorkspacePanel(
    effects: List<MagicEffectInstance>,
    selectedEffect: MagicEffectInstance?,
    onSpawnMagicEffect: (MagicEffectKind) -> Unit,
    onSelectEffect: (String) -> Unit,
    onUpdateEffect: (MagicEffectInstance) -> Unit
) {
    val swatches = listOf(0xFF00D4FFL, 0xFF9D4EDDL, 0xFFF5B82EL, 0xFFFF5722L, 0xFF22D39AL, 0xFFFF2A5FL)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioPanelCard(title = "Spawn Real-Time Magical Power Emitter", accent = RoyalPurple) {
            Text(
                "Tap any power to spawn it into the live compositor, then drag its glowing reticle directly on the screen.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MagicEffectKind.entries.forEach { kind ->
                    FilterChip(
                        selected = selectedEffect?.kind == kind,
                        onClick = { onSpawnMagicEffect(kind) },
                        leadingIcon = { Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        label = { Text(kind.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalPurple.copy(alpha = 0.3f),
                            selectedLabelColor = TextPrimary
                        )
                    )
                }
            }
        }

        if (effects.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                effects.forEach { fx ->
                    FilterChip(
                        selected = fx.id == selectedEffect?.id,
                        onClick = { onSelectEffect(fx.id) },
                        label = { Text(fx.name) }
                    )
                }
            }
        }

        if (selectedEffect != null) {
            StudioPanelCard(title = "Physics & Energy Rig: ${selectedEffect.name}", accent = Color(selectedEffect.primaryColorHex)) {
                StudioSliderRow("Power Intensity", selectedEffect.intensity, 0.1f..1.4f, "${(selectedEffect.intensity * 100).toInt()}%", StudioGold) {
                    onUpdateEffect(selectedEffect.copy(intensity = it))
                }
                StudioSliderRow("Field Radius", selectedEffect.radius, 0.08f..0.75f, "%.2f".format(selectedEffect.radius)) {
                    onUpdateEffect(selectedEffect.copy(radius = it))
                }
                StudioSliderRow("Simulation Speed", selectedEffect.speed, 0.2f..3.0f, "%.2fx".format(selectedEffect.speed)) {
                    onUpdateEffect(selectedEffect.copy(speed = it))
                }
                StudioSliderRow("Turbulence / Arcs", selectedEffect.turbulence, 0.1f..1.2f, "${(selectedEffect.turbulence * 100).toInt()}%") {
                    onUpdateEffect(selectedEffect.copy(turbulence = it))
                }
                StudioSliderRow("Particle Density", selectedEffect.particleCount.toFloat(), 12f..140f, "${selectedEffect.particleCount} pts") {
                    onUpdateEffect(selectedEffect.copy(particleCount = it.toInt()))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Energy Color", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    swatches.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selectedEffect.primaryColorHex == hex) 2.5.dp else 1.dp,
                                    color = if (selectedEffect.primaryColorHex == hex) Color.White else StudioBorder,
                                    shape = CircleShape
                                )
                                .clickable { onUpdateEffect(selectedEffect.copy(primaryColorHex = hex)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActorsWorkspacePanel(
    actors: List<ActorLayerConfig>,
    selectedActor: ActorLayerConfig?,
    onAddActorLayer: () -> Unit,
    onSpawnCharacterPreset: (CharacterPreset) -> Unit,
    onApplyPresetToSelected: (CharacterPreset) -> Unit,
    onOpenHeightChanger: () -> Unit,
    onSelectActorPhoto: (String) -> Unit,
    onSelectFacePhoto: (String) -> Unit,
    onSelectActor: (String) -> Unit,
    onUpdateActor: (ActorLayerConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = onAddActorLayer, modifier = Modifier.testTag("add_actor_layer_btn")) {
                Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp), tint = StudioGold)
                Spacer(Modifier.width(4.dp))
                Text("Add Actor", color = StudioGold)
            }
            OutlinedButton(onClick = onOpenHeightChanger, border = BorderStroke(1.dp, ElectricCyan)) {
                Icon(Icons.Default.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp), tint = ElectricCyan)
                Spacer(Modifier.width(4.dp))
                Text("Height Changer", color = ElectricCyan)
            }
            actors.forEach { act ->
                FilterChip(
                    selected = act.id == selectedActor?.id,
                    onClick = { onSelectActor(act.id) },
                    label = { Text(act.name) }
                )
            }
        }

        CharacterCatalogLibraryCard(
            selectedActor = selectedActor,
            onSpawnCharacterPreset = onSpawnCharacterPreset,
            onApplyPresetToSelected = onApplyPresetToSelected,
            onUpdateSelectedActor = onUpdateActor
        )

        if (selectedActor == null) return

        StudioPanelCard(title = "Actor Rig, Stature & Green-Screen Placement", accent = StudioGold) {
            OutlinedTextField(
                value = selectedActor.name,
                onValueChange = { onUpdateActor(selectedActor.copy(name = it)) },
                label = { Text("Character / Actor Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("actor_name_input")
            )
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onSelectActorPhoto(selectedActor.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = StudioBlack),
                    modifier = Modifier.weight(1f).testTag("actor_pick_photo_btn")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Attach Photo", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { onUpdateActor(selectedActor.copy(chromaKeyEnabled = !selectedActor.chromaKeyEnabled)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (selectedActor.chromaKeyEnabled) "Green Screen: ON" else "Green Screen: OFF", color = SuccessEmerald, maxLines = 1)
                }
            }

            StudioSliderRow("Height & Stature", selectedActor.heightMultiplier, 0.6f..1.75f, "%.2fx".format(selectedActor.heightMultiplier), StudioGold) {
                onUpdateActor(selectedActor.copy(heightMultiplier = it))
            }
            StudioSliderRow("Body Width / Build", selectedActor.widthMultiplier, 0.7f..1.45f, "%.2fx".format(selectedActor.widthMultiplier), StudioGold) {
                onUpdateActor(selectedActor.copy(widthMultiplier = it))
            }
            StudioSliderRow("Overall Scene Scale", selectedActor.scale, 0.4f..2.0f, "%.2fx".format(selectedActor.scale)) {
                onUpdateActor(selectedActor.copy(scale = it))
            }
            StudioSliderRow("Ground Shadow Angle", selectedActor.shadowAngleDeg, -180f..180f, "${selectedActor.shadowAngleDeg.toInt()}°") {
                onUpdateActor(selectedActor.copy(shadowAngleDeg = it))
            }
            StudioSliderRow("Shadow Opacity", selectedActor.shadowOpacity, 0f..0.95f, "${(selectedActor.shadowOpacity * 100).toInt()}%") {
                onUpdateActor(selectedActor.copy(shadowOpacity = it))
            }
            StudioSliderRow("Rim Light Match", selectedActor.rimIntensity, 0f..1f, "${(selectedActor.rimIntensity * 100).toInt()}%", RoyalPurple) {
                onUpdateActor(selectedActor.copy(rimIntensity = it))
            }
        }

        StudioPanelCard(title = "Clone Army & Non-Overlapping Duplication", accent = RoyalPurple) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1, 3, 6, 9, 12).forEach { qty ->
                    FilterChip(
                        selected = selectedActor.cloneCount == qty,
                        onClick = { onUpdateActor(selectedActor.copy(cloneCount = qty)) },
                        leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        label = { Text("${qty}x") }
                    )
                }
            }
            if (selectedActor.cloneCount > 1) {
                StudioSliderRow("Clone Horizontal Spread", selectedActor.cloneSpreadX, 0.05f..0.32f, "%.2f".format(selectedActor.cloneSpreadX), RoyalPurple) {
                    onUpdateActor(selectedActor.copy(cloneSpreadX = it))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Prevent Overlap (Occlusion Mask)", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Switch(
                        checked = selectedActor.cloneOcclusionMaskEnabled,
                        onCheckedChange = { onUpdateActor(selectedActor.copy(cloneOcclusionMaskEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = StudioBlack, checkedTrackColor = RoyalPurple)
                    )
                }
            }
        }

        StudioPanelCard(title = "Manual Face Swap & Alignment Studio", accent = ElectricCyan) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Consent confirmed for likeness compositing", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
                Switch(
                    checked = selectedActor.likenessConsentConfirmed,
                    onCheckedChange = { confirmed ->
                        onUpdateActor(
                            selectedActor.copy(
                                likenessConsentConfirmed = confirmed,
                                faceSwapEnabled = if (!confirmed) false else selectedActor.faceSwapEnabled
                            )
                        )
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = StudioBlack, checkedTrackColor = SuccessEmerald)
                )
            }
            if (selectedActor.likenessConsentConfirmed) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onSelectFacePhoto(selectedActor.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextPrimary),
                        modifier = Modifier.weight(1f).testTag("actor_face_photo_btn")
                    ) {
                        Icon(Icons.Default.FaceRetouchingNatural, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Select Face Photo", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { onUpdateActor(selectedActor.copy(faceSwapEnabled = !selectedActor.faceSwapEnabled)) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (selectedActor.faceSwapEnabled) "ON" else "Enable", color = ElectricCyan, maxLines = 1)
                    }
                }
                if (selectedActor.faceSwapEnabled) {
                    StudioSliderRow("Face Scale", selectedActor.faceScale, 0.14f..0.65f, "%.2f".format(selectedActor.faceScale)) {
                        onUpdateActor(selectedActor.copy(faceScale = it))
                    }
                    StudioSliderRow("Face Offset X", selectedActor.faceOffsetX, -0.35f..0.35f, "%.2f".format(selectedActor.faceOffsetX)) {
                        onUpdateActor(selectedActor.copy(faceOffsetX = it))
                    }
                    StudioSliderRow("Face Offset Y", selectedActor.faceOffsetY, -0.45f..0.15f, "%.2f".format(selectedActor.faceOffsetY)) {
                        onUpdateActor(selectedActor.copy(faceOffsetY = it))
                    }
                }
            }
        }
    }
}

@Composable
fun BackgroundsWorkspacePanel(
    activeBackgroundId: String,
    customBackgroundUri: String? = null,
    onSelectBackground: (String) -> Unit,
    onSelectBackgroundPhoto: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioPanelCard(title = "Studio Background Sets (16 Environments)", accent = StudioGold) {
            Text(
                if (customBackgroundUri != null) "Custom photo backdrop active — or choose any studio set below."
                else "Choose a backdrop or tap Select Photo to use your own real photo.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onSelectBackgroundPhoto,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = StudioBlack),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().testTag("bg_pick_photo_btn")
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Select Background Photo", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(10.dp))
            BackgroundLibrary.presets.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { preset ->
                        val selected = preset.id == activeBackgroundId && customBackgroundUri == null
                        Surface(
                            onClick = { onSelectBackground(preset.id) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) StudioGold else StudioBorder),
                            color = StudioSurfaceElevated,
                            modifier = Modifier.weight(1f).height(94.dp)
                        ) {
                            Box {
                                if (preset.drawableResId != null) {
                                    Image(
                                        painter = painterResource(id = preset.drawableResId),
                                        contentDescription = preset.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.matchParentSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.matchParentSize().background(
                                            Brush.linearGradient(
                                                listOf(Color(preset.secondaryHex), Color(preset.primaryHex), Color(preset.accentHex).copy(alpha = 0.45f))
                                            )
                                        )
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(Brush.verticalGradient(listOf(Color.Transparent, StudioBlack.copy(alpha = 0.86f))))
                                )
                                if (selected) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = StudioGold,
                                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)) {
                                    Text(preset.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                    Text(preset.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun StudioPanelCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = StudioSurfaceElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            }
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}
