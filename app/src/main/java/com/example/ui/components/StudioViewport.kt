package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.BackgroundLibrary
import com.example.engine.KeyframeEvaluator
import com.example.engine.MagicVfxRenderer.renderEffect
import com.example.engine.MediaBitmapLoader
import com.example.model.ActorLayerConfig
import com.example.model.BackgroundPreset
import com.example.model.ClipFilterPreset
import com.example.model.ClipTransitionType
import com.example.model.ColorGradingState
import com.example.model.KeyframeProperty
import com.example.model.MaskShapeType
import com.example.model.StudioProject
import com.example.model.TextAnimStyle
import com.example.model.TextStickerOverlay
import com.example.model.TimelineClip
import com.example.model.WorkspaceTab
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioGold
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun StudioViewport(
    project: StudioProject,
    activeWorkspace: WorkspaceTab,
    selectedActorId: String?,
    selectedEffectId: String?,
    selectedClipId: String?,
    isPlaying: Boolean,
    onDragMagicOrigin: (String, Float, Float) -> Unit,
    onDragActorPosition: (String, Float, Float) -> Unit,
    onDragClipPosition: (String, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bgPreset = remember(project.activeBackgroundId) {
        BackgroundLibrary.findById(project.activeBackgroundId)
    }
    var customBgBitmap by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(project.customBackgroundUri) {
        val uri = project.customBackgroundUri
        customBgBitmap = if (uri != null) {
            MediaBitmapLoader.loadFrameOrImage(context, uri, isVideo = false, timeMs = 0L, maxDimension = 960)
        } else null
    }
    val textMeasurer = rememberTextMeasurer()

    val activeClips = remember(project.clips, project.playheadMs) {
        project.clips.filter {
            !it.muted && project.playheadMs in it.startMs..(it.startMs + it.durationMs)
        }
    }

    var clipBitmaps by remember { mutableStateOf<Map<String, Bitmap>>(emptyMap()) }
    LaunchedEffect(activeClips, project.playheadMs / 250L) {
        val updated = mutableMapOf<String, Bitmap>()
        for (clip in activeClips) {
            val uri = clip.mediaUri ?: continue
            val localMs = ((project.playheadMs - clip.startMs) * clip.speed).toLong() + clip.sourceTrimStartMs
            val bmp = MediaBitmapLoader.loadFrameOrImage(context, uri, clip.isVideo, localMs, maxDimension = 540)
            if (bmp != null) {
                updated[clip.id] = if (clip.chromaKeyEnabled) {
                    MediaBitmapLoader.applyChromaKey(
                        bmp,
                        clip.chromaKeyColorHex,
                        clip.chromaTolerance,
                        clip.chromaSpillSuppression
                    )
                } else bmp
            }
        }
        clipBitmaps = updated
    }

    var actorBitmaps by remember { mutableStateOf<Map<String, Bitmap>>(emptyMap()) }
    var faceBitmaps by remember { mutableStateOf<Map<String, Bitmap>>(emptyMap()) }
    LaunchedEffect(project.actors, project.playheadMs / 350L) {
        val aMap = mutableMapOf<String, Bitmap>()
        val fMap = mutableMapOf<String, Bitmap>()
        for (actor in project.actors) {
            actor.mediaUri?.let { uri ->
                val raw = MediaBitmapLoader.loadFrameOrImage(context, uri, false, project.playheadMs, 420)
                if (raw != null) {
                    aMap[actor.id] = if (actor.chromaKeyEnabled) {
                        MediaBitmapLoader.applyChromaKey(raw, 0xFF00C853, actor.chromaTolerance, 0.45f)
                    } else raw
                }
            }
            actor.faceSourceUri?.let { fUri ->
                val rawF = MediaBitmapLoader.loadFrameOrImage(context, fUri, false, 0L, 240)
                if (rawF != null) fMap[actor.id] = rawF
            }
        }
        actorBitmaps = aMap
        faceBitmaps = fMap
    }

    val colorMatrix = remember(project.colorGrading) { buildColorMatrix(project.colorGrading) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 260.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(project.aspectRatio.ratioFloat.coerceIn(0.45f, 2.35f), matchHeightConstraintsFirst = project.aspectRatio.ratioFloat < 1f)
                .clip(RoundedCornerShape(14.dp))
                .background(StudioBlack)
                .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                .pointerInput(activeWorkspace, selectedEffectId, selectedActorId, selectedClipId) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val dx = dragAmount.x / size.width.coerceAtLeast(1)
                        val dy = dragAmount.y / size.height.coerceAtLeast(1)
                        when {
                            (activeWorkspace == WorkspaceTab.MAGIC || activeWorkspace == WorkspaceTab.VFX) && selectedEffectId != null -> {
                                val fx = project.magicEffects.firstOrNull { it.id == selectedEffectId }
                                if (fx != null) {
                                    onDragMagicOrigin(
                                        fx.id,
                                        (fx.originX + dx).coerceIn(0.05f, 0.95f),
                                        (fx.originY + dy).coerceIn(0.05f, 0.95f)
                                    )
                                }
                            }
                            (activeWorkspace == WorkspaceTab.ACTORS || activeWorkspace == WorkspaceTab.HEIGHT) && selectedActorId != null -> {
                                val act = project.actors.firstOrNull { it.id == selectedActorId }
                                if (act != null) {
                                    onDragActorPosition(
                                        act.id,
                                        (act.posX + dx).coerceIn(0.08f, 0.92f),
                                        (act.posY + dy).coerceIn(0.15f, 0.92f)
                                    )
                                }
                            }
                            selectedClipId != null -> {
                                val clip = project.clips.firstOrNull { it.id == selectedClipId }
                                if (clip != null) {
                                    onDragClipPosition(
                                        clip.id,
                                        (clip.posX + dx).coerceIn(0.05f, 0.95f),
                                        (clip.posY + dy).coerceIn(0.05f, 0.95f)
                                    )
                                }
                            }
                        }
                    }
                }
        ) {
            val loadedBg = customBgBitmap
            if (loadedBg != null) {
                Image(
                    bitmap = loadedBg.asImageBitmap(),
                    contentDescription = "Custom photo background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (bgPreset.drawableResId != null) {
                Image(
                    painter = painterResource(id = bgPreset.drawableResId),
                    contentDescription = bgPreset.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val td = project.threeDScene
                val shakeX = if (isPlaying && td.handheldShake > 0.01f) {
                    sin(project.playheadMs / 95f) * td.handheldShake * 14f
                } else 0f
                val shakeY = if (isPlaying && td.handheldShake > 0.01f) {
                    cos(project.playheadMs / 120f) * td.handheldShake * 10f
                } else 0f

                withTransform({
                    translate(shakeX, shakeY)
                    rotate(td.cameraRollDeg, pivot = center)
                    scale(td.dollyZoom.coerceIn(0.6f, 2.2f), td.dollyZoom.coerceIn(0.6f, 2.2f), pivot = center)
                }) {
                    if (loadedBg == null && bgPreset.drawableResId == null) {
                        drawProceduralEnvironment(bgPreset, project.playheadMs)
                    }

                    if (td.volumetricGodRays > 0.05f) {
                        drawGodRays(td.keyLightAzimuthDeg, Color(td.keyLightColorHex), td.volumetricGodRays)
                    }

                    for (clip in activeClips) {
                        drawTimelineClipLayer(
                            clip = clip,
                            bitmap = clipBitmaps[clip.id],
                            playheadMs = project.playheadMs,
                            paintMatrix = colorMatrix,
                            isSelected = clip.id == selectedClipId
                        )
                    }

                    for (actor in project.actors) {
                        if (project.playheadMs in actor.startMs..(actor.startMs + actor.durationMs)) {
                            drawActorAndClones(
                                actor = actor,
                                actorBitmap = actorBitmaps[actor.id],
                                faceBitmap = faceBitmaps[actor.id],
                                playheadMs = project.playheadMs,
                                castShadow = td.castGroundShadows,
                                isSelected = actor.id == selectedActorId
                            )
                        }
                    }

                    for (fx in project.magicEffects) {
                        renderEffect(fx, project.playheadMs)
                    }

                    if (td.show3DGridAndGizmos && (activeWorkspace == WorkspaceTab.THREE_D || activeWorkspace == WorkspaceTab.ACTORS || activeWorkspace == WorkspaceTab.HEIGHT)) {
                        draw3DPerspectiveFloorGrid(bgPreset.horizonY)
                    }
                }

                drawPostProcessGrading(project.colorGrading, project.playheadMs)

                // Text & Sticker Overlays with entrance animation
                project.textOverlays.forEach { ov ->
                    if (project.playheadMs in ov.startMs..(ov.startMs + ov.durationMs)) {
                        drawTextOrStickerOverlay(ov, project.playheadMs, textMeasurer)
                    }
                }

                if (project.threeDScene.titleEnabled && project.threeDScene.motionTitleText.isNotBlank()) {
                    val titleText = project.threeDScene.motionTitleText
                    val style = TextStyle(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color(project.threeDScene.titleColorHex),
                        letterSpacing = 3.sp
                    )
                    val measured = textMeasurer.measure(titleText, style)
                    val tx = (size.width - measured.size.width) / 2f
                    val ty = size.height * 0.16f
                    val depthPx = project.threeDScene.title3DDepth * 8f
                    drawText(
                        textMeasurer = textMeasurer,
                        text = titleText,
                        topLeft = Offset(tx + depthPx, ty + depthPx),
                        style = style.copy(color = Color.Black.copy(alpha = 0.72f))
                    )
                    drawText(
                        textMeasurer = textMeasurer,
                        text = titleText,
                        topLeft = Offset(tx, ty),
                        style = style
                    )
                }

                if ((activeWorkspace == WorkspaceTab.MAGIC || activeWorkspace == WorkspaceTab.VFX) && selectedEffectId != null) {
                    val fx = project.magicEffects.firstOrNull { it.id == selectedEffectId }
                    if (fx != null) {
                        val hx = fx.originX * size.width
                        val hy = fx.originY * size.height
                        drawCircle(ElectricCyan, radius = 12f, center = Offset(hx, hy), style = Stroke(width = 2.5f))
                        drawCircle(StudioGold, radius = 4f, center = Offset(hx, hy))
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = StudioBlack.copy(alpha = 0.76f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder)
                ) {
                    Text(
                        text = formatTimecode(project.playheadMs, project.fps),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = ElectricCyan
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = StudioBlack.copy(alpha = 0.76f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder)
                ) {
                    Text(
                        text = "${project.aspectRatio.shortLabel} • ${project.fps}FPS",
                        style = MaterialTheme.typography.labelSmall.copy(color = StudioGold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawTextOrStickerOverlay(
    ov: TextStickerOverlay,
    playheadMs: Long,
    textMeasurer: TextMeasurer
) {
    val age = (playheadMs - ov.startMs).coerceAtLeast(0L)
    val animProgress = (age / 450f).coerceIn(0f, 1f)
    val displayText = if (ov.isSticker && ov.stickerEmoji.isNotBlank()) {
        "${ov.stickerEmoji} ${ov.text}".trim()
    } else if (ov.animStyle == TextAnimStyle.TYPEWRITER) {
        val len = ((ov.text.length * animProgress).roundToInt()).coerceIn(1, ov.text.length.coerceAtLeast(1))
        ov.text.take(len)
    } else ov.text

    val alpha = when (ov.animStyle) {
        TextAnimStyle.FADE_UP -> animProgress
        else -> 1f
    }
    val yOffset = if (ov.animStyle == TextAnimStyle.FADE_UP) (1f - animProgress) * 26f else 0f
    val xOffset = if (ov.animStyle == TextAnimStyle.SLIDE_LEFT) (1f - animProgress) * 60f else 0f
    val popScale = if (ov.animStyle == TextAnimStyle.POP_BOUNCE) (0.75f + 0.25f * sin(animProgress * Math.PI.toFloat() * 0.5f)) else 1f

    val style = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (20f * ov.scale * popScale).sp,
        color = Color(ov.colorHex).copy(alpha = alpha)
    )
    val measured = textMeasurer.measure(displayText, style)
    val tx = (ov.posX * size.width - measured.size.width / 2f + xOffset).coerceIn(4f, (size.width - measured.size.width).coerceAtLeast(4f))
    val ty = (ov.posY * size.height - measured.size.height / 2f + yOffset).coerceIn(4f, (size.height - measured.size.height).coerceAtLeast(4f))
    drawText(
        textMeasurer = textMeasurer,
        text = displayText,
        topLeft = Offset(tx + 2f, ty + 2f),
        style = style.copy(color = Color.Black.copy(alpha = 0.72f * alpha))
    )
    drawText(textMeasurer = textMeasurer, text = displayText, topLeft = Offset(tx, ty), style = style)
}

private fun DrawScope.drawProceduralEnvironment(preset: BackgroundPreset, playheadMs: Long) {
    val primary = Color(preset.primaryHex)
    val secondary = Color(preset.secondaryHex)
    val accent = Color(preset.accentHex)
    val horizonPx = size.height * preset.horizonY

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(secondary, primary, accent.copy(alpha = 0.35f), secondary),
            startY = 0f,
            endY = size.height
        )
    )

    val ridgePath = Path().apply {
        moveTo(0f, horizonPx)
        lineTo(size.width * 0.14f, horizonPx - size.height * 0.18f)
        lineTo(size.width * 0.30f, horizonPx - size.height * 0.06f)
        lineTo(size.width * 0.48f, horizonPx - size.height * 0.24f)
        lineTo(size.width * 0.68f, horizonPx - size.height * 0.09f)
        lineTo(size.width * 0.85f, horizonPx - size.height * 0.20f)
        lineTo(size.width, horizonPx - size.height * 0.05f)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(ridgePath, color = secondary.copy(alpha = 0.88f))

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, accent.copy(alpha = preset.fogDensity * 0.55f), Color.Transparent),
            startY = horizonPx - 40f,
            endY = horizonPx + 65f
        ),
        topLeft = Offset(0f, horizonPx - 40f),
        size = Size(size.width, 105f)
    )

    val t = playheadMs / 1000f
    for (i in 0..18) {
        val sx = ((i * 73f + t * 14f) % size.width)
        val sy = ((i * 41f + sin(t + i) * 12f) % horizonPx).coerceAtLeast(8f)
        drawCircle(accent.copy(alpha = 0.45f), radius = 2.2f, center = Offset(sx, sy))
    }
}

private fun DrawScope.drawGodRays(azimuthDeg: Float, lightColor: Color, intensity: Float) {
    val originX = size.width * ((azimuthDeg + 180f) / 360f).coerceIn(0.1f, 0.9f)
    for (i in -1..1) {
        val rayPath = Path().apply {
            moveTo(originX, 0f)
            lineTo(originX + i * size.width * 0.16f - 50f, size.height)
            lineTo(originX + i * size.width * 0.16f + 70f, size.height)
            close()
        }
        drawPath(
            rayPath,
            brush = Brush.verticalGradient(
                listOf(lightColor.copy(alpha = 0.24f * intensity), Color.Transparent)
            )
        )
    }
}

private fun DrawScope.drawTimelineClipLayer(
    clip: TimelineClip,
    bitmap: Bitmap?,
    playheadMs: Long,
    paintMatrix: ColorMatrix,
    isSelected: Boolean
) {
    val clipAge = (playheadMs - clip.startMs).coerceAtLeast(0L)
    val transProg = (clipAge.toFloat() / clip.transitionDurationMs.coerceAtLeast(150L)).coerceIn(0f, 1f)
    val transAlpha = if (clip.transitionType == ClipTransitionType.CROSSFADE) transProg else 1f
    val transScale = if (clip.transitionType == ClipTransitionType.ZOOM_IN) (0.78f + 0.22f * transProg) else 1f

    val px = KeyframeEvaluator.evaluate(clip.keyframes, KeyframeProperty.POS_X, playheadMs, clip.posX) * size.width
    val py = KeyframeEvaluator.evaluate(clip.keyframes, KeyframeProperty.POS_Y, playheadMs, clip.posY) * size.height
    val kScale = KeyframeEvaluator.evaluate(clip.keyframes, KeyframeProperty.SCALE, playheadMs, 1f)
    val rot = KeyframeEvaluator.evaluate(clip.keyframes, KeyframeProperty.ROTATION, playheadMs, clip.rotationDeg)
    val op = (KeyframeEvaluator.evaluate(clip.keyframes, KeyframeProperty.OPACITY, playheadMs, clip.opacity) * transAlpha).coerceIn(0f, 1f)

    val boxW = size.width * 0.56f * clip.scaleX * kScale * transScale
    val boxH = size.height * 0.68f * clip.scaleY * kScale * transScale

    val maskPath = when (clip.maskType) {
        MaskShapeType.NONE -> null
        MaskShapeType.OVAL -> Path().apply {
            addOval(
                androidx.compose.ui.geometry.Rect(
                    clip.maskCenterX * size.width - clip.maskRadiusX * size.width,
                    clip.maskCenterY * size.height - clip.maskRadiusY * size.height,
                    clip.maskCenterX * size.width + clip.maskRadiusX * size.width,
                    clip.maskCenterY * size.height + clip.maskRadiusY * size.height
                )
            )
        }
        MaskShapeType.RECTANGLE, MaskShapeType.POLYGON_ROTO -> Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    clip.maskCenterX * size.width - clip.maskRadiusX * size.width,
                    clip.maskCenterY * size.height - clip.maskRadiusY * size.height,
                    clip.maskCenterX * size.width + clip.maskRadiusX * size.width,
                    clip.maskCenterY * size.height + clip.maskRadiusY * size.height,
                    CornerRadius(24f, 24f)
                )
            )
        }
        MaskShapeType.SPLIT_WIPE -> Path().apply {
            addRect(androidx.compose.ui.geometry.Rect(0f, 0f, clip.maskCenterX * size.width, size.height))
        }
    }

    val wipeClip = if (clip.transitionType == ClipTransitionType.WIPE_LEFT && transProg < 1f) {
        Path().apply { addRect(androidx.compose.ui.geometry.Rect(0f, 0f, size.width * transProg, size.height)) }
    } else null

    val drawBlock: DrawScope.() -> Unit = {
        rotate(rot, pivot = Offset(px, py)) {
            if (bitmap != null && !bitmap.isRecycled) {
                drawIntoCanvas { canvas ->
                    val effectiveMatrix = ColorMatrix(paintMatrix)
                    effectiveMatrix.postConcat(ColorMatrix().apply { setSaturation(clip.filterPreset.saturation) })
                    val paint = Paint().apply {
                        alpha = (op * 255).toInt()
                        colorFilter = ColorMatrixColorFilter(effectiveMatrix)
                    }
                    val srcRect = android.graphics.Rect(
                        (clip.cropLeft * bitmap.width).toInt().coerceIn(0, bitmap.width - 2),
                        (clip.cropTop * bitmap.height).toInt().coerceIn(0, bitmap.height - 2),
                        (clip.cropRight * bitmap.width).toInt().coerceIn(1, bitmap.width),
                        (clip.cropBottom * bitmap.height).toInt().coerceIn(1, bitmap.height)
                    )
                    val dst = android.graphics.Rect(
                        (px - boxW / 2f).roundToInt(),
                        (py - boxH / 2f).roundToInt(),
                        (px + boxW / 2f).roundToInt(),
                        (py + boxH / 2f).roundToInt()
                    )
                    canvas.nativeCanvas.drawBitmap(bitmap, srcRect, dst, paint)
                }
                if (clip.filterPreset != ClipFilterPreset.ORIGINAL && clip.filterPreset.tintHex != 0L) {
                    drawRect(
                        color = Color(clip.filterPreset.tintHex),
                        topLeft = Offset(px - boxW / 2f, py - boxH / 2f),
                        size = Size(boxW, boxH)
                    )
                }
            } else {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(RoyalPurple.copy(alpha = 0.32f * op), ElectricCyan.copy(alpha = 0.22f * op))
                    ),
                    topLeft = Offset(px - boxW / 2f, py - boxH / 2f),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }

            if (clip.transitionType == ClipTransitionType.FLASH && transProg < 0.7f) {
                drawRect(
                    color = Color.White.copy(alpha = (1f - transProg) * 0.55f),
                    topLeft = Offset(px - boxW / 2f, py - boxH / 2f),
                    size = Size(boxW, boxH)
                )
            }

            if (isSelected) {
                drawRoundRect(
                    color = ElectricCyan.copy(alpha = 0.8f),
                    topLeft = Offset(px - boxW / 2f, py - boxH / 2f),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                )
            }
        }
    }

    val activeClip = maskPath ?: wipeClip
    if (activeClip != null) {
        clipPath(activeClip) { drawBlock() }
        if (maskPath != null && isSelected) {
            drawPath(maskPath, color = StudioGold.copy(alpha = 0.75f), style = Stroke(width = 2f))
        }
    } else {
        drawBlock()
    }
}

private fun DrawScope.drawActorAndClones(
    actor: ActorLayerConfig,
    actorBitmap: Bitmap?,
    faceBitmap: Bitmap?,
    playheadMs: Long,
    castShadow: Boolean,
    isSelected: Boolean
) {
    val basePosX = KeyframeEvaluator.evaluate(actor.keyframes, KeyframeProperty.POS_X, playheadMs, actor.posX)
    val basePosY = KeyframeEvaluator.evaluate(actor.keyframes, KeyframeProperty.POS_Y, playheadMs, actor.posY)
    val baseScale = KeyframeEvaluator.evaluate(actor.keyframes, KeyframeProperty.SCALE, playheadMs, actor.scale)
    val clones = actor.cloneCount.coerceIn(1, 15)

    for (cIdx in (clones - 1) downTo 0) {
        val ringSide = if (cIdx == 0) 0 else if (cIdx % 2 == 1) (cIdx + 1) / 2 else -cIdx / 2
        val rowDepth = abs(ringSide)
        val cx = (basePosX + ringSide * actor.cloneSpreadX) * size.width
        val cy = (basePosY - rowDepth * actor.cloneSpreadY) * size.height
        val depthScale = (1f - rowDepth * actor.cloneDepthScaleStep).coerceAtLeast(0.45f) * baseScale

        val bodyW = size.height * 0.24f * actor.widthMultiplier * depthScale
        val bodyH = size.height * 0.60f * actor.heightMultiplier * depthScale
        val cloneAlpha = if (cIdx == 0) 1f else (0.94f - rowDepth * 0.08f).coerceAtLeast(0.55f)

        val occlusionClip = if (actor.cloneOcclusionMaskEnabled && clones > 1) {
            val slotHalfW = (size.width * (actor.cloneSpreadX - actor.cloneMaskGap * 0.4f).coerceAtLeast(0.06f)) * 0.85f
            Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        cx - slotHalfW.coerceAtLeast(bodyW * 0.55f),
                        cy - bodyH * 0.65f,
                        cx + slotHalfW.coerceAtLeast(bodyW * 0.55f),
                        cy + bodyH * 0.55f,
                        CornerRadius(16f, 16f)
                    )
                )
            }
        } else null

        val renderSingleInstance: DrawScope.() -> Unit = {
            if (castShadow && actor.shadowOpacity > 0.02f) {
                val shadowDx = cos(Math.toRadians(actor.shadowAngleDeg.toDouble())).toFloat() * bodyH * 0.25f
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(Color.Black.copy(alpha = actor.shadowOpacity * cloneAlpha), Color.Transparent),
                        center = Offset(cx + shadowDx, cy + bodyH * 0.44f),
                        radius = bodyW * 0.9f
                    ),
                    topLeft = Offset(cx + shadowDx - bodyW * 0.75f, cy + bodyH * 0.36f),
                    size = Size(bodyW * 1.5f, bodyH * 0.16f)
                )
            }

            rotate(actor.rotationDeg, pivot = Offset(cx, cy)) {
                if (actorBitmap != null && !actorBitmap.isRecycled) {
                    val imgSize = IntSize(actorBitmap.width, actorBitmap.height)
                    val dstTopLeft = IntOffset((cx - bodyW / 2f).roundToInt(), (cy - bodyH / 2f).roundToInt())
                    val dstSize = IntSize(bodyW.roundToInt().coerceAtLeast(4), bodyH.roundToInt().coerceAtLeast(4))
                    drawImage(
                        image = actorBitmap.asImageBitmap(),
                        srcSize = imgSize,
                        dstOffset = dstTopLeft,
                        dstSize = dstSize,
                        alpha = cloneAlpha
                    )
                } else {
                    val rimColor = Color(actor.rimLightHex).copy(alpha = actor.rimIntensity * cloneAlpha)
                    val fillColor = Color(actor.clothingColorHex).copy(alpha = 0.85f * cloneAlpha)

                    val headR = bodyW * 0.28f
                    val headCenter = Offset(cx + actor.perspectiveSkewX * 30f, cy - bodyH * 0.35f)
                    drawCircle(fillColor, radius = headR, center = headCenter)
                    drawCircle(rimColor, radius = headR, center = headCenter, style = Stroke(width = 2.5f))

                    val torsoTop = headCenter.y + headR * 1.1f
                    val torsoH = bodyH * 0.42f
                    drawRoundRect(fillColor, Offset(cx - bodyW * 0.42f, torsoTop), Size(bodyW * 0.84f, torsoH), CornerRadius(18f, 18f))
                    drawRoundRect(rimColor, Offset(cx - bodyW * 0.42f, torsoTop), Size(bodyW * 0.84f, torsoH), CornerRadius(18f, 18f), Stroke(width = 2.5f))

                    val legTop = torsoTop + torsoH * 0.92f
                    val legH = bodyH * 0.38f
                    drawRoundRect(fillColor, Offset(cx - bodyW * 0.34f, legTop), Size(bodyW * 0.26f, legH), CornerRadius(10f, 10f))
                    drawRoundRect(fillColor, Offset(cx + bodyW * 0.08f, legTop), Size(bodyW * 0.26f, legH), CornerRadius(10f, 10f))
                }

                if (isSelected && cIdx == 0) {
                    drawRoundRect(
                        color = StudioGold,
                        topLeft = Offset(cx - bodyW * 0.55f, cy - bodyH * 0.52f),
                        size = Size(bodyW * 1.1f, bodyH * 1.04f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                    )
                }

                if (actor.faceSwapEnabled) {
                    val fx = cx + actor.faceOffsetX * bodyW
                    val fy = cy + actor.faceOffsetY * bodyH
                    val fw = bodyW * actor.faceScale
                    val fh = fw * 1.24f

                    rotate(actor.faceRotationDeg, pivot = Offset(fx, fy)) {
                        if (faceBitmap != null && !faceBitmap.isRecycled) {
                            val faceOval = Path().apply {
                                addOval(androidx.compose.ui.geometry.Rect(fx - fw / 2f, fy - fh / 2f, fx + fw / 2f, fy + fh / 2f))
                            }
                            clipPath(faceOval) {
                                drawImage(
                                    image = faceBitmap.asImageBitmap(),
                                    dstOffset = IntOffset((fx - fw / 2f).roundToInt(), (fy - fh / 2f).roundToInt()),
                                    dstSize = IntSize(fw.roundToInt().coerceAtLeast(4), fh.roundToInt().coerceAtLeast(4)),
                                    alpha = cloneAlpha
                                )
                            }
                        }
                    }
                }
            }
        }

        if (occlusionClip != null) {
            clipPath(occlusionClip) { renderSingleInstance() }
        } else {
            renderSingleInstance()
        }
    }
}

private fun DrawScope.draw3DPerspectiveFloorGrid(horizonY: Float) {
    val hy = size.height * horizonY
    val vanish = Offset(size.width * 0.5f, hy)
    val gridColor = ElectricCyan.copy(alpha = 0.26f)
    for (i in -5..5) {
        val bottomX = size.width * 0.5f + i * (size.width * 0.14f)
        drawLine(gridColor, vanish, Offset(bottomX, size.height), strokeWidth = 1.2f)
    }
    for (r in 1..5) {
        val y = hy + (size.height - hy) * (r * r / 25f)
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.2f)
    }
}

private fun DrawScope.drawPostProcessGrading(grade: ColorGradingState, playheadMs: Long) {
    if (grade.temperature > 0.03f) {
        drawRect(Color(0xFFFF9E00).copy(alpha = grade.temperature * 0.16f), blendMode = BlendMode.Screen)
    } else if (grade.temperature < -0.03f) {
        drawRect(Color(0xFF00B4D8).copy(alpha = -grade.temperature * 0.16f), blendMode = BlendMode.Screen)
    }
    if (grade.lensFlareIntensity > 0.05f) {
        val flareY = size.height * 0.34f
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    ElectricCyan.copy(alpha = 0.22f * grade.lensFlareIntensity),
                    Color.White.copy(alpha = 0.38f * grade.lensFlareIntensity),
                    ElectricCyan.copy(alpha = 0.22f * grade.lensFlareIntensity),
                    Color.Transparent
                )
            ),
            topLeft = Offset(0f, flareY - 8f),
            size = Size(size.width, 16f)
        )
    }
    if (grade.vignette > 0.02f) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = (grade.vignette * 0.85f).coerceIn(0f, 0.9f))),
                center = center,
                radius = size.maxDimension * 0.68f
            )
        )
    }
    if (grade.filmGrain > 0.03f) {
        val rng = kotlin.random.Random((playheadMs / 40L).toInt())
        val specks = (grade.filmGrain * 65).toInt().coerceIn(5, 65)
        for (i in 0 until specks) {
            val gx = rng.nextFloat() * size.width
            val gy = rng.nextFloat() * size.height
            drawCircle(Color.White.copy(alpha = 0.12f * grade.filmGrain), radius = 1.1f, center = Offset(gx, gy))
        }
    }
}

private fun buildColorMatrix(grade: ColorGradingState): ColorMatrix {
    val cm = ColorMatrix()
    cm.setSaturation(grade.saturation.coerceIn(0f, 2f))
    val contrast = grade.contrast.coerceIn(0.4f, 2.0f)
    val translate = (-0.5f * contrast + 0.5f + grade.exposure * 0.35f) * 255f
    val cMatrix = ColorMatrix(
        floatArrayOf(
            contrast, 0f, 0f, 0f, translate,
            0f, contrast, 0f, 0f, translate,
            0f, 0f, contrast, 0f, translate,
            0f, 0f, 0f, 1f, 0f
        )
    )
    cm.postConcat(cMatrix)
    return cm
}

fun formatTimecode(ms: Long, fps: Int): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    val frames = (((ms % 1000L) * fps) / 1000L).coerceIn(0L, (fps - 1).toLong())
    return "%02d:%02d:%02d".format(mins, secs, frames)
}
