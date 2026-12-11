package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FileCopy
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.StudioProject
import com.example.model.TrackType
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MultiTrackTimeline(
    project: StudioProject,
    isPlaying: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    selectedClipId: String?,
    selectedEffectId: String?,
    onTogglePlay: () -> Unit,
    onSeekMs: (Long) -> Unit,
    onStepFrames: (Int) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSplitAtPlayhead: () -> Unit,
    onAddKeyframeAtPlayhead: () -> Unit,
    onDuplicateSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onSelectClip: (String) -> Unit,
    onSelectEffect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pxPerSec = 44.dp
    val totalSec = (project.totalDurationMs / 1000f).coerceAtLeast(10f)
    val trackWidth: Dp = pxPerSec * totalSec
    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = StudioSurface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            // Transport & Quick Edit Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onUndo,
                        enabled = canUndo,
                        modifier = Modifier.size(40.dp).testTag("timeline_undo_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo",
                            tint = if (canUndo) TextPrimary else TextMuted
                        )
                    }
                    IconButton(
                        onClick = onRedo,
                        enabled = canRedo,
                        modifier = Modifier.size(40.dp).testTag("timeline_redo_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Redo,
                            contentDescription = "Redo",
                            tint = if (canRedo) TextPrimary else TextMuted
                        )
                    }
                    IconButton(
                        onClick = { onStepFrames(-1) },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(Icons.Default.FastRewind, contentDescription = "Previous Frame", tint = TextSecondary)
                    }
                    Surface(
                        onClick = onTogglePlay,
                        shape = RoundedCornerShape(10.dp),
                        color = if (isPlaying) StudioGold else ElectricCyan,
                        modifier = Modifier.testTag("play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play or Pause",
                            tint = StudioBlack,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    IconButton(
                        onClick = { onStepFrames(1) },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(Icons.Default.FastForward, contentDescription = "Next Frame", tint = TextSecondary)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(
                        onClick = onSplitAtPlayhead,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(34.dp).testTag("split_clip_button")
                    ) {
                        Icon(Icons.Default.ContentCut, contentDescription = "Split", modifier = Modifier.size(15.dp), tint = ElectricCyan)
                        Spacer(Modifier.width(4.dp))
                        Text("Split", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                    }
                    OutlinedButton(
                        onClick = onAddKeyframeAtPlayhead,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(34.dp).testTag("add_keyframe_button")
                    ) {
                        Icon(Icons.Default.Diamond, contentDescription = "Keyframe", modifier = Modifier.size(14.dp), tint = StudioGold)
                        Spacer(Modifier.width(4.dp))
                        Text("Key", style = MaterialTheme.typography.labelSmall, color = StudioGold)
                    }
                    IconButton(onClick = onDuplicateSelected, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.FileCopy, contentDescription = "Duplicate", tint = RoyalPurple, modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onDeleteSelected, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = ErrorCrimson, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Smooth Scrubber Slider
            Slider(
                value = project.playheadMs.toFloat(),
                onValueChange = { onSeekMs(it.toLong()) },
                valueRange = 0f..project.totalDurationMs.coerceAtLeast(1000L).toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = StudioGold,
                    activeTrackColor = ElectricCyan,
                    inactiveTrackColor = StudioSurfaceHigh
                ),
                modifier = Modifier.fillMaxWidth().height(24.dp).testTag("timeline_scrubber")
            )

            // Multi-Track Scrollable Lanes
            Row(modifier = Modifier.fillMaxWidth()) {
                // Fixed Track Headers
                Column(
                    modifier = Modifier.width(66.dp).padding(top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TrackHeaderPill("FX MAGIC", RoyalPurple)
                    TrackHeaderPill("ACTORS", StudioGold)
                    TrackHeaderPill("V1 VIDEO", ElectricCyan)
                    TrackHeaderPill("AUDIO", SuccessEmerald)
                }

                // Scrollable Time Ruler + Tracks + Playhead Line
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(scrollState)
                ) {
                    Column(modifier = Modifier.width(trackWidth)) {
                        // Time Ruler
                        val widthPx = with(density) { trackWidth.toPx() }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .pointerInput(project.totalDurationMs) {
                                    detectTapGestures { offset ->
                                        val ratio = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        onSeekMs((ratio * project.totalDurationMs).toLong())
                                    }
                                }
                        ) {
                            val secStep = size.width / totalSec
                            for (s in 0..totalSec.toInt()) {
                                val x = s * secStep
                                drawLine(TextMuted, Offset(x, 8f), Offset(x, size.height), strokeWidth = 1.5f)
                            }
                        }

                        // Lane 1: Magic & VFX Effects
                        TimelineLaneBox {
                            project.magicEffects.forEach { fx ->
                                val leftDp = pxPerSec * (fx.startMs / 1000f)
                                val wDp = (pxPerSec * (fx.durationMs / 1000f)).coerceAtLeast(36.dp)
                                val isSel = fx.id == selectedEffectId
                                TimelineBlockChip(
                                    label = fx.name,
                                    accent = Color(fx.primaryColorHex),
                                    isSelected = isSel,
                                    hasKeyframes = fx.keyframes.isNotEmpty(),
                                    modifier = Modifier.offset(x = leftDp).width(wDp),
                                    onClick = { onSelectEffect(fx.id) }
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        // Lane 2: Actor Replacement & Clone Layers
                        TimelineLaneBox {
                            project.actors.forEach { act ->
                                val leftDp = pxPerSec * (act.startMs / 1000f)
                                val wDp = (pxPerSec * (act.durationMs / 1000f)).coerceAtLeast(48.dp)
                                val suffix = if (act.cloneCount > 1) " (${act.cloneCount}x)" else ""
                                TimelineBlockChip(
                                    label = "${act.name}$suffix",
                                    accent = StudioGold,
                                    isSelected = false,
                                    hasKeyframes = act.keyframes.isNotEmpty(),
                                    modifier = Modifier.offset(x = leftDp).width(wDp),
                                    onClick = {}
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        // Lane 3: Video & Image Clips
                        TimelineLaneBox {
                            project.clips.filter { it.trackType != TrackType.AUDIO }.forEach { clip ->
                                val leftDp = pxPerSec * (clip.startMs / 1000f)
                                val wDp = (pxPerSec * (clip.durationMs / 1000f)).coerceAtLeast(40.dp)
                                TimelineBlockChip(
                                    label = "${clip.title} (${clip.speed}x)",
                                    accent = ElectricCyan,
                                    isSelected = clip.id == selectedClipId,
                                    hasKeyframes = clip.keyframes.isNotEmpty(),
                                    modifier = Modifier.offset(x = leftDp).width(wDp),
                                    onClick = { onSelectClip(clip.id) }
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        // Lane 4: Audio Tracks
                        TimelineLaneBox {
                            val laneSpan = (pxPerSec * totalSec * 0.85f).coerceAtLeast(120.dp)
                            val activeAudio = project.audioTracks.filter { !it.muted }
                            val label = if (activeAudio.isEmpty()) "Audio Muted" else activeAudio.joinToString(" • ") { it.name }
                            TimelineBlockChip(
                                label = label,
                                accent = SuccessEmerald,
                                isSelected = false,
                                hasKeyframes = false,
                                modifier = Modifier.width(laneSpan),
                                onClick = {}
                            )
                        }
                    }

                    // Vertical Playhead Needle
                    val playheadOffsetDp = pxPerSec * (project.playheadMs / 1000f)
                    Box(
                        modifier = Modifier
                            .offset(x = playheadOffsetDp)
                            .width(2.dp)
                            .height(142.dp)
                            .background(StudioGold)
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackHeaderPill(label: String, accent: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(StudioSurfaceElevated)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                color = accent
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun TimelineLaneBox(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(StudioBlack.copy(alpha = 0.65f))
            .border(1.dp, StudioBorder.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
    ) {
        content()
    }
}

@Composable
private fun TimelineBlockChip(
    label: String,
    accent: Color,
    isSelected: Boolean,
    hasKeyframes: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(6.dp))
            .background(accent.copy(alpha = if (isSelected) 0.34f else 0.18f))
            .border(if (isSelected) 1.5.dp else 1.dp, accent, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (hasKeyframes) {
                Icon(Icons.Default.Diamond, contentDescription = null, tint = StudioGold, modifier = Modifier.size(10.dp))
                Spacer(Modifier.width(3.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
