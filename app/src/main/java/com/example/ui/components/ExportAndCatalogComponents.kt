package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.catalog.EngineTier
import com.example.catalog.StudioCatalogRepository
import com.example.catalog.StudioFeature
import com.example.data.ExportRecordEntity
import com.example.data.ProjectEntity
import com.example.engine.HardwareCodecReport
import com.example.engine.VideoExportEngine
import com.example.model.AspectRatioPreset
import com.example.model.StudioProject
import com.example.model.WorkspaceTab
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun ExportWorkspacePanel(
    project: StudioProject,
    codecReport: HardwareCodecReport,
    isExporting: Boolean,
    exportProgress: Float,
    exportStatusMessage: String?,
    savedProjects: List<ProjectEntity>,
    exportedAssets: List<ExportRecordEntity>,
    onSelectAspectRatio: (AspectRatioPreset) -> Unit,
    onStartMp4Export: (width: Int, height: Int, fps: Int, bitrateMbps: Int) -> Unit,
    onExportStillPng: () -> Unit,
    onShareExport: (ExportRecordEntity) -> Unit,
    onDeleteExport: (String) -> Unit,
    onSaveProjectSnapshot: () -> Unit,
    onLoadProjectEntity: (ProjectEntity) -> Unit,
    onDeleteProjectEntity: (String) -> Unit,
    onOpenApkInstallGuide: () -> Unit
) {
    var selectedRes by remember { mutableStateOf("1080p") }
    var selectedFps by remember { mutableIntStateOf(project.fps) }
    var bitrateMbps by remember { mutableFloatStateOf(18f) }

    val baseDims = when (selectedRes) {
        "720p" -> 1280 to 720
        "4K UHD" -> 3840 to 2160
        else -> 1920 to 1080
    }
    val (w, h) = VideoExportEngine.resolveDimensionsForAspect(
        baseDims.first,
        baseDims.second,
        project.aspectRatio.ratioFloat
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioPanelCard(title = "Hardware Render & Cinema Export", accent = SuccessEmerald) {
            Text(
                "Encoder: ${codecReport.encoderName} • Output ${w}×${h} (${project.aspectRatio.label})",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AspectRatioPreset.entries.forEach { ratio ->
                    FilterChip(
                        selected = project.aspectRatio == ratio,
                        onClick = { onSelectAspectRatio(ratio) },
                        label = { Text(ratio.label) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("720p", "1080p", "4K UHD").forEach { res ->
                    val enabled = res != "4K UHD" || codecReport.supports4k
                    FilterChip(
                        selected = selectedRes == res,
                        onClick = { if (enabled) selectedRes = res },
                        enabled = enabled,
                        label = {
                            Text(if (res == "4K UHD" && !codecReport.supports4k) "4K (Unsupported)" else res)
                        }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(24, 30, 60).forEach { fps ->
                    FilterChip(
                        selected = selectedFps == fps,
                        onClick = { selectedFps = fps },
                        label = { Text("${fps} FPS") }
                    )
                }
            }
            StudioSliderRow("Target Video Bitrate", bitrateMbps, 4f..48f, "${bitrateMbps.toInt()} Mbps", SuccessEmerald) {
                bitrateMbps = it
            }

            if (isExporting) {
                LinearProgressIndicator(
                    progress = { exportProgress.coerceIn(0f, 1f) },
                    color = SuccessEmerald,
                    trackColor = StudioBlack,
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                )
                Spacer(Modifier.height(4.dp))
                Text("Encoding MP4… ${(exportProgress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = StudioGold)
            }

            exportStatusMessage?.let { msg ->
                Spacer(Modifier.height(4.dp))
                Text(msg, style = MaterialTheme.typography.bodySmall, color = ElectricCyan)
            }

            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onStartMp4Export(w, h, selectedFps, bitrateMbps.toInt()) },
                    enabled = !isExporting,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald, contentColor = StudioBlack),
                    modifier = Modifier.weight(1f).testTag("export_mp4_button")
                ) {
                    Icon(Icons.Default.MovieCreation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Render MP4")
                }
                OutlinedButton(
                    onClick = onExportStillPng,
                    enabled = !isExporting,
                    modifier = Modifier.weight(1f).testTag("export_png_button")
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(17.dp), tint = StudioGold)
                    Spacer(Modifier.width(4.dp))
                    Text("Save Still PNG", color = StudioGold)
                }
            }
        }

        // Exported Videos & Files History
        StudioPanelCard(title = "Exported Videos & Image Files (${exportedAssets.size})", accent = ElectricCyan) {
            if (exportedAssets.isEmpty()) {
                Text(
                    "Rendered MP4 videos and PNG frames appear here and save to Movies/MagicCutPro or Pictures/MagicCutPro.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else {
                exportedAssets.take(10).forEach { rec ->
                    Surface(
                        color = StudioBlack.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.fileName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${rec.displayPath} • ${rec.width}×${rec.height} • ${(rec.sizeBytes / 1024L).coerceAtLeast(1L)} KB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onShareExport(rec) }) {
                                Icon(Icons.Default.Share, contentDescription = "Save or Share File", tint = StudioGold)
                            }
                            IconButton(onClick = { onDeleteExport(rec.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove Export Entry", tint = ErrorCrimson)
                            }
                        }
                    }
                }
            }
        }

        // Genuine Android APK & AAB Package Guide
        StudioPanelCard(title = "Try on Android • Real APK & AAB Packaging", accent = StudioGold) {
            Text(
                "Build a real signed .apk or .aab directly from AI Studio Settings (Generate APK/AAB) or Gradle (:app:assembleRelease / :app:bundleRelease) without browser shortcuts.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = onOpenApkInstallGuide,
                border = BorderStroke(1.dp, StudioGold),
                modifier = Modifier.fillMaxWidth().testTag("open_apk_guide_btn")
            ) {
                Icon(Icons.Default.InstallMobile, contentDescription = null, tint = StudioGold, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Real .APK to Files & AAB Guide", color = StudioGold)
            }
        }

        StudioPanelCard(title = "Offline Project Vault & Recovery (Room DB)", accent = RoyalPurple) {
            Button(
                onClick = onSaveProjectSnapshot,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextPrimary),
                modifier = Modifier.fillMaxWidth().testTag("save_project_btn")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Project Checkpoint")
            }
            Spacer(Modifier.height(8.dp))
            if (savedProjects.isEmpty()) {
                Text("Autosave checkpoints and saved films appear here.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            } else {
                savedProjects.take(8).forEach { entity ->
                    Surface(
                        color = StudioBlack.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entity.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    if (entity.isAutosaveDraft) "Autosave Recovery Snapshot" else "Saved Production",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entity.isAutosaveDraft) StudioGold else SuccessEmerald
                                )
                            }
                            IconButton(onClick = { onLoadProjectEntity(entity) }) {
                                Icon(Icons.Default.Restore, contentDescription = "Restore", tint = ElectricCyan)
                            }
                            IconButton(onClick = { onDeleteProjectEntity(entity.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorCrimson)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudioCatalogBrowserDialog(
    initialQuery: String,
    initialWorkspace: WorkspaceTab?,
    favoriteToolIds: Set<String> = emptySet(),
    recentToolIds: List<String> = emptyList(),
    onToggleFavoriteTool: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onApplyFeature: (StudioFeature, Float, Float) -> Unit
) {
    var query by remember { mutableStateOf(initialQuery) }
    var workspaceFilter by remember { mutableStateOf(initialWorkspace) }
    var selectedDeptId by remember { mutableStateOf<Int?>(null) }
    var tierFilter by remember { mutableStateOf<EngineTier?>(null) }
    var filterTab by remember { mutableStateOf("ALL") } // ALL, FAVORITES, RECENT
    var activeFeature by remember { mutableStateOf<StudioFeature?>(null) }
    var param1 by remember { mutableFloatStateOf(0.5f) }
    var param2 by remember { mutableFloatStateOf(0.5f) }

    val aiQuickKeywords = listOf(
        "Background", "Object", "Face", "Character", "Lighting",
        "Green Screen", "Shadow", "Slow", "Stabilize", "Subtitle", "Voice", "Noise"
    )

    val tierCounts = remember { StudioCatalogRepository.countByTier() }
    val departments = remember(workspaceFilter) {
        if (workspaceFilter == null) StudioCatalogRepository.departments
        else StudioCatalogRepository.departmentsForWorkspace(workspaceFilter!!)
    }
    val matchedFeatures = remember(query, workspaceFilter, selectedDeptId, tierFilter, filterTab, favoriteToolIds, recentToolIds) {
        when (filterTab) {
            "FAVORITES" -> StudioCatalogRepository.allFeatures.filter { it.id in favoriteToolIds }.take(120)
            "RECENT" -> recentToolIds.mapNotNull { id -> StudioCatalogRepository.allFeatures.firstOrNull { it.id == id } }
            else -> StudioCatalogRepository.searchFeatures(
                query = query,
                workspaceFilter = workspaceFilter,
                departmentIdFilter = selectedDeptId,
                tierFilter = tierFilter,
                limit = 120
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 780.dp),
            color = StudioSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("AI MAGIC POWER • ${StudioCatalogRepository.totalFeatures} TOOLS", style = MaterialTheme.typography.titleMedium, color = StudioGold)
                        Text(
                            "Live: ${tierCounts[EngineTier.LIVE_COMPOSITOR]} • Asset: ${tierCounts[EngineTier.EXTERNAL_ASSET_PACK]} • Pro GPU/NDK: ${tierCounts[EngineTier.ADVANCED_HARDWARE_ENGINE]}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Catalog", tint = TextPrimary)
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = filterTab == "ALL",
                        onClick = { filterTab = "ALL" },
                        label = { Text("All (${StudioCatalogRepository.totalFeatures})") }
                    )
                    FilterChip(
                        selected = filterTab == "FAVORITES",
                        onClick = { filterTab = "FAVORITES" },
                        leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        label = { Text("Favorites (${favoriteToolIds.size})") }
                    )
                    FilterChip(
                        selected = filterTab == "RECENT",
                        onClick = { filterTab = "RECENT" },
                        leadingIcon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        label = { Text("Recent (${recentToolIds.size})") }
                    )
                }

                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it; filterTab = "ALL" },
                    placeholder = { Text("Search background, face, height, green screen, 10,000 tools…") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricCyan) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("catalog_search_input")
                )

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    aiQuickKeywords.forEach { kw ->
                        FilterChip(
                            selected = query.equals(kw, ignoreCase = true),
                            onClick = { query = if (query.equals(kw, ignoreCase = true)) "" else kw; filterTab = "ALL" },
                            label = { Text(kw) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = workspaceFilter == null && selectedDeptId == null,
                        onClick = { workspaceFilter = null; selectedDeptId = null },
                        label = { Text("All 100 Depts") }
                    )
                    WorkspaceTab.entries.forEach { ws ->
                        FilterChip(
                            selected = workspaceFilter == ws,
                            onClick = { workspaceFilter = ws; selectedDeptId = null; filterTab = "ALL" },
                            label = { Text(ws.shortLabel) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    departments.forEach { dept ->
                        FilterChip(
                            selected = selectedDeptId == dept.id,
                            onClick = { selectedDeptId = if (selectedDeptId == dept.id) null else dept.id; filterTab = "ALL" },
                            label = { Text("${dept.id}. ${dept.name}") }
                        )
                    }
                }

                activeFeature?.let { feat ->
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = StudioSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, Color(feat.accentColorHex)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${feat.id} • ${feat.name}", style = MaterialTheme.typography.titleSmall, color = StudioGold, modifier = Modifier.weight(1f))
                                TierBadge(feat.engineTier)
                            }
                            Text(feat.purpose, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(feat.engineTier.detail, style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                            StudioSliderRow(
                                label = feat.primaryParam.label,
                                value = param1,
                                valueRange = feat.primaryParam.min..feat.primaryParam.max,
                                formattedValue = "%.2f %s".format(param1, feat.primaryParam.unit)
                            ) { param1 = it }
                            StudioSliderRow(
                                label = feat.secondaryParam.label,
                                value = param2,
                                valueRange = feat.secondaryParam.min..feat.secondaryParam.max,
                                formattedValue = "%.2f %s".format(param2, feat.secondaryParam.unit),
                                accent = RoyalPurple
                            ) { param2 = it }
                            Button(
                                onClick = {
                                    onApplyFeature(feat, param1, param2)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = StudioBlack),
                                modifier = Modifier.fillMaxWidth().testTag("apply_catalog_tool_btn")
                            ) {
                                Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Apply Tool to Active Scene")
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(matchedFeatures, key = { it.id }) { feat ->
                        val isFav = feat.id in favoriteToolIds
                        Surface(
                            color = StudioBlack.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (activeFeature?.id == feat.id) ElectricCyan else StudioBorder),
                            modifier = Modifier.fillMaxWidth().clickable {
                                activeFeature = feat
                                param1 = feat.primaryParam.defaultValue
                                param2 = feat.secondaryParam.defaultValue
                            }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${feat.id} • ${feat.name}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    IconButton(
                                        onClick = { onToggleFavoriteTool(feat.id) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = "Favorite tool",
                                            tint = if (isFav) StudioGold else TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    TierBadge(feat.engineTier)
                                }
                                Text(feat.purpose, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TierBadge(tier: EngineTier) {
    val color = when (tier) {
        EngineTier.LIVE_COMPOSITOR -> SuccessEmerald
        EngineTier.EXTERNAL_ASSET_PACK -> StudioGold
        EngineTier.ADVANCED_HARDWARE_ENGINE -> WarningAmber
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = tier.badgeLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = color)
        )
    }
}
