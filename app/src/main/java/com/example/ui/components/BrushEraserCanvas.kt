package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.engine.BitmapEraserEngine
import com.example.engine.EraserBrushStroke
import com.example.engine.MediaBitmapLoader
import com.example.engine.NormBrushPoint
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun ManualBrushEraserCard(
    sourceUri: String?,
    onApplyErasedUri: (Uri) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var workingBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val strokes = remember { mutableStateListOf<EraserBrushStroke>() }
    val redoStrokes = remember { mutableStateListOf<EraserBrushStroke>() }
    val activeStrokePoints = remember { mutableStateListOf<NormBrushPoint>() }

    var brushRadiusNorm by remember { mutableFloatStateOf(0.06f) }
    var isRestoreMode by remember { mutableStateOf(false) }
    var showBeforeOriginal by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(sourceUri) {
        val loaded = if (!sourceUri.isNullOrBlank()) {
            MediaBitmapLoader.loadFrameOrImage(context, sourceUri, isVideo = false, timeMs = 0L, maxDimension = 720)
        } else {
            null
        } ?: BitmapEraserEngine.createCheckerboardPlaceholder()
        sourceBitmap = loaded
        strokes.clear()
        redoStrokes.clear()
        workingBitmap = loaded
    }

    LaunchedEffect(sourceBitmap, strokes.size) {
        val base = sourceBitmap ?: return@LaunchedEffect
        workingBitmap = BitmapEraserEngine.renderErasedBitmap(base, strokes.toList())
    }

    StudioPanelCard(title = "Manual Brush & Restore Eraser (Offline)", accent = ElectricCyan) {
        Text(
            text = "Paint directly over objects or backgrounds to erase pixels cleanly, or switch to Restore to paint areas back.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = !isRestoreMode,
                onClick = { isRestoreMode = false },
                leadingIcon = { Icon(Icons.Default.Brush, contentDescription = null, modifier = Modifier.size(15.dp)) },
                label = { Text("Erase Brush") },
                modifier = Modifier.testTag("eraser_brush_mode_btn")
            )
            FilterChip(
                selected = isRestoreMode,
                onClick = { isRestoreMode = true },
                leadingIcon = { Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(15.dp)) },
                label = { Text("Restore") },
                modifier = Modifier.testTag("eraser_restore_mode_btn")
            )
            IconButton(
                onClick = {
                    if (strokes.isNotEmpty()) {
                        val last = strokes.removeAt(strokes.lastIndex)
                        redoStrokes.add(last)
                    }
                },
                enabled = strokes.isNotEmpty(),
                modifier = Modifier.testTag("eraser_undo_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo stroke", tint = TextPrimary)
            }
            IconButton(
                onClick = {
                    if (redoStrokes.isNotEmpty()) {
                        val next = redoStrokes.removeAt(redoStrokes.lastIndex)
                        strokes.add(next)
                    }
                },
                enabled = redoStrokes.isNotEmpty(),
                modifier = Modifier.testTag("eraser_redo_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo stroke", tint = TextPrimary)
            }
        }

        StudioSliderRow(
            label = "Brush Size",
            value = brushRadiusNorm,
            valueRange = 0.02f..0.18f,
            formattedValue = "${(brushRadiusNorm * 100).toInt()}%",
            accent = ElectricCyan
        ) { brushRadiusNorm = it }

        val displayBmp = if (showBeforeOriginal) sourceBitmap else workingBitmap
        val aspect = displayBmp?.let { it.width.toFloat() / it.height.coerceAtLeast(1) }?.coerceIn(0.6f, 2.1f) ?: (16f / 9f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspect)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                .background(StudioBlack)
                .pointerInput(isRestoreMode, brushRadiusNorm, showBeforeOriginal) {
                    if (showBeforeOriginal) return@pointerInput
                    detectDragGestures(
                        onDragStart = { pos ->
                            activeStrokePoints.clear()
                            activeStrokePoints.add(
                                NormBrushPoint(
                                    (pos.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                                    (pos.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                )
                            )
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val p = change.position
                            activeStrokePoints.add(
                                NormBrushPoint(
                                    (p.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                                    (p.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                )
                            )
                        },
                        onDragEnd = {
                            if (activeStrokePoints.isNotEmpty()) {
                                redoStrokes.clear()
                                strokes.add(
                                    EraserBrushStroke(
                                        points = activeStrokePoints.toList(),
                                        radiusFraction = brushRadiusNorm,
                                        isRestore = isRestoreMode
                                    )
                                )
                                activeStrokePoints.clear()
                            }
                        },
                        onDragCancel = { activeStrokePoints.clear() }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Draw transparency checkerboard
                val cell = 22f
                val cols = (size.width / cell).toInt() + 1
                val rows = (size.height / cell).toInt() + 1
                for (r in 0..rows) {
                    for (c in 0..cols) {
                        val dark = (r + c) % 2 == 0
                        drawRect(
                            color = if (dark) Color(0xFF1A1D28) else Color(0xFF262B3D),
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell, cell)
                        )
                    }
                }
                displayBmp?.let { bmp ->
                    drawImage(
                        image = bmp.asImageBitmap(),
                        dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
                    )
                }
                // Live stroke guide while dragging
                if (activeStrokePoints.isNotEmpty()) {
                    val radiusPx = brushRadiusNorm * minOf(size.width, size.height)
                    val guideColor = if (isRestoreMode) SuccessEmerald.copy(alpha = 0.55f) else ElectricCyan.copy(alpha = 0.55f)
                    activeStrokePoints.forEach { pt ->
                        drawCircle(
                            color = guideColor,
                            radius = radiusPx,
                            center = Offset(pt.x * size.width, pt.y * size.height)
                        )
                    }
                }
            }

            if (showBeforeOriginal) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(StudioGold)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("BEFORE (ORIGINAL)", style = MaterialTheme.typography.labelSmall, color = StudioBlack)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { showBeforeOriginal = !showBeforeOriginal },
                border = BorderStroke(1.dp, StudioGold),
                modifier = Modifier.weight(1f).testTag("eraser_before_after_btn")
            ) {
                Icon(Icons.Default.Compare, contentDescription = null, tint = StudioGold, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (showBeforeOriginal) "After" else "Before", color = StudioGold)
            }
            Button(
                onClick = {
                    val bmp = workingBitmap ?: return@Button
                    isSaving = true
                    scope.launch {
                        BitmapEraserEngine.saveErasedPng(context, bmp).onSuccess { uri ->
                            onApplyErasedUri(uri)
                        }
                        isSaving = false
                    }
                },
                enabled = !isSaving && workingBitmap != null,
                colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald, contentColor = StudioBlack),
                modifier = Modifier.weight(1f).testTag("eraser_apply_btn")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isSaving) "Saving…" else "Apply Erased")
            }
        }
    }
}
