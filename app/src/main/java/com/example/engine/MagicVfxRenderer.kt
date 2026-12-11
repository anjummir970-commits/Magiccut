package com.example.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.MagicEffectInstance
import com.example.model.MagicEffectKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

object MagicVfxRenderer {

    fun DrawScope.renderEffect(
        effect: MagicEffectInstance,
        playheadMs: Long
    ) {
        if (!effect.enabled) return
        if (playheadMs < effect.startMs || playheadMs > effect.startMs + effect.durationMs) return

        val elapsedSec = ((playheadMs - effect.startMs).coerceAtLeast(0L) / 1000f) * effect.speed
        val cx = effect.originX * size.width
        val cy = effect.originY * size.height
        val tx = effect.targetX * size.width
        val ty = effect.targetY * size.height
        val baseR = effect.radius * size.minDimension
        val primary = Color(effect.primaryColorHex)
        val secondary = Color(effect.secondaryColorHex)
        val alphaBoost = effect.intensity.coerceIn(0.1f, 1.4f)

        when (effect.kind) {
            MagicEffectKind.MAGIC_PORTAL, MagicEffectKind.MAGIC_SHIELD -> {
                drawMagicMandalaOrPortal(
                    center = Offset(cx, cy),
                    radius = baseR,
                    elapsedSec = elapsedSec,
                    primary = primary,
                    secondary = secondary,
                    intensity = alphaBoost,
                    particleCount = effect.particleCount,
                    isPortal = effect.kind == MagicEffectKind.MAGIC_PORTAL
                )
            }
            MagicEffectKind.LIGHTNING_BOLT -> {
                drawLightningStorm(
                    start = Offset(cx, cy),
                    end = Offset(tx, ty),
                    elapsedSec = elapsedSec,
                    primary = primary,
                    secondary = secondary,
                    intensity = alphaBoost,
                    turbulence = effect.turbulence
                )
            }
            MagicEffectKind.FIREBALL -> {
                drawFireballAndEmbers(
                    center = Offset(cx, cy),
                    radius = baseR,
                    elapsedSec = elapsedSec,
                    primary = Color(0xFFFF6D00),
                    core = Color(0xFFFFF3B0),
                    intensity = alphaBoost,
                    particleCount = effect.particleCount
                )
            }
            MagicEffectKind.EARTH_BLAST, MagicEffectKind.GROUND_CRACK, MagicEffectKind.ROCK_BARRAGE -> {
                drawEarthAndBoulders(
                    center = Offset(cx, cy),
                    radius = baseR,
                    elapsedSec = elapsedSec,
                    lavaColor = primary,
                    intensity = alphaBoost,
                    particleCount = effect.particleCount
                )
            }
            MagicEffectKind.WATER_SURGE -> {
                drawWaterBlast(
                    start = Offset(cx, cy),
                    end = Offset(tx, ty),
                    radius = baseR,
                    elapsedSec = elapsedSec,
                    primary = primary,
                    secondary = secondary,
                    intensity = alphaBoost
                )
            }
            MagicEffectKind.ICE_SHARDS -> {
                drawIceShards(
                    center = Offset(cx, cy),
                    radius = baseR,
                    elapsedSec = elapsedSec,
                    primary = Color(0xFF80FFDB),
                    secondary = primary,
                    intensity = alphaBoost
                )
            }
            MagicEffectKind.WIND_TORNADO -> {
                drawTornadoVortex(
                    center = Offset(cx, cy),
                    radius = baseR,
                    elapsedSec = elapsedSec,
                    primary = primary,
                    intensity = alphaBoost
                )
            }
            MagicEffectKind.ENERGY_BEAM -> {
                drawEnergyBeam(
                    start = Offset(cx, cy),
                    end = Offset(tx, ty),
                    radius = baseR * 0.35f,
                    elapsedSec = elapsedSec,
                    primary = primary,
                    secondary = secondary,
                    intensity = alphaBoost
                )
            }
            MagicEffectKind.GLOWING_EYES -> {
                val eyeGap = baseR * 0.22f
                drawEyeOrHandGlow(Offset(cx - eyeGap, cy), baseR * 0.24f, elapsedSec, primary, alphaBoost)
                drawEyeOrHandGlow(Offset(cx + eyeGap, cy), baseR * 0.24f, elapsedSec, primary, alphaBoost)
            }
            MagicEffectKind.GLOWING_HANDS, MagicEffectKind.LEVITATION_AURA, MagicEffectKind.SUPERHERO_TRANSFORM -> {
                drawEyeOrHandGlow(Offset(cx, cy), baseR * 0.85f, elapsedSec, primary, alphaBoost)
                drawSparkParticles(Offset(cx, cy), baseR * 1.2f, elapsedSec, secondary, effect.particleCount, alphaBoost)
            }
            MagicEffectKind.SHOCKWAVE_RING -> {
                drawShockwavePulse(Offset(cx, cy), baseR * 1.5f, elapsedSec, primary, secondary, alphaBoost)
            }
            MagicEffectKind.TELEPORT_DISSOLVE, MagicEffectKind.INVISIBILITY_CLOAK -> {
                drawTeleportDissolve(Offset(cx, cy), baseR, elapsedSec, primary, secondary, effect.particleCount, alphaBoost)
            }
            MagicEffectKind.SMOKE_DUST -> {
                drawSmokePlume(Offset(cx, cy), baseR, elapsedSec, Color(0xFFB8C0CC), alphaBoost)
            }
            MagicEffectKind.SPARK_SHOWER -> {
                drawSparkParticles(Offset(cx, cy), baseR * 1.4f, elapsedSec, primary, effect.particleCount, alphaBoost)
            }
        }
    }

    private fun DrawScope.drawMagicMandalaOrPortal(
        center: Offset,
        radius: Float,
        elapsedSec: Float,
        primary: Color,
        secondary: Color,
        intensity: Float,
        particleCount: Int,
        isPortal: Boolean
    ) {
        val pulse = 0.94f + 0.06f * sin(elapsedSec * 4.5f)
        val r = radius * pulse
        val a = (0.85f * intensity).coerceIn(0.1f, 1f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (isPortal) Color(0xFF04020B) else primary.copy(alpha = 0.28f * a),
                    secondary.copy(alpha = 0.35f * a),
                    primary.copy(alpha = 0.65f * a),
                    Color.Transparent
                ),
                center = center,
                radius = r * 1.35f
            ),
            radius = r * 1.35f,
            center = center
        )

        drawCircle(
            color = primary.copy(alpha = a),
            radius = r,
            center = center,
            style = Stroke(width = 4.5f)
        )
        drawCircle(
            color = secondary.copy(alpha = 0.8f * a),
            radius = r * 0.78f,
            center = center,
            style = Stroke(width = 2.5f)
        )

        // Rotating Sacred Square & Triangle Runes
        val deg = (elapsedSec * 48f) % 360f
        rotate(degrees = deg, pivot = center) {
            val side = r * 1.36f
            drawRect(
                color = primary.copy(alpha = 0.75f * a),
                topLeft = Offset(center.x - side / 2f, center.y - side / 2f),
                size = Size(side, side),
                style = Stroke(width = 2.2f)
            )
        }
        rotate(degrees = -deg * 1.4f, pivot = center) {
            val path = Path().apply {
                for (i in 0..2) {
                    val ang = Math.toRadians((i * 120.0) - 90.0)
                    val px = center.x + (r * 0.95f * cos(ang)).toFloat()
                    val py = center.y + (r * 0.95f * sin(ang)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(path, color = secondary.copy(alpha = 0.85f * a), style = Stroke(width = 2.5f))
        }

        // Tangent Sparks around Ring
        val sparkN = particleCount.coerceIn(12, 72)
        for (i in 0 until sparkN) {
            val theta = (i.toFloat() / sparkN) * 2f * PI.toFloat() + elapsedSec * 2.2f
            val tangentOffset = ((elapsedSec * 40f + i * 17f) % 28f)
            val rx = center.x + r * cos(theta) - sin(theta) * tangentOffset
            val ry = center.y + r * sin(theta) + cos(theta) * tangentOffset
            drawCircle(
                color = Color(0xFFFFE599).copy(alpha = (1f - tangentOffset / 28f) * a),
                radius = 2.5f,
                center = Offset(rx, ry)
            )
        }
    }

    private fun DrawScope.drawLightningStorm(
        start: Offset,
        end: Offset,
        elapsedSec: Float,
        primary: Color,
        secondary: Color,
        intensity: Float,
        turbulence: Float
    ) {
        val frameSeed = (elapsedSec * 18f).toInt()
        val rng = Random(frameSeed * 97 + 13)
        val a = (0.9f * intensity).coerceIn(0.15f, 1f)

        val segments = 14
        val mainPath = Path()
        mainPath.moveTo(start.x, start.y)

        val dx = end.x - start.x
        val dy = end.y - start.y
        val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        val nx = -dy / len
        val ny = dx / len
        val jitterAmp = (len * 0.14f) * turbulence.coerceIn(0.2f, 1.3f)

        for (i in 1 until segments) {
            val t = i.toFloat() / segments
            val jitter = (rng.nextFloat() - 0.5f) * 2f * jitterAmp
            val px = start.x + dx * t + nx * jitter
            val py = start.y + dy * t + ny * jitter
            mainPath.lineTo(px, py)

            if (i % 3 == 0) {
                val branchPath = Path()
                branchPath.moveTo(px, py)
                val bx = px + (rng.nextFloat() - 0.3f) * jitterAmp * 2.2f
                val by = py + (rng.nextFloat() - 0.2f) * jitterAmp * 2.2f
                branchPath.lineTo(bx, by)
                drawPath(branchPath, color = secondary.copy(alpha = 0.65f * a), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            }
        }
        mainPath.lineTo(end.x, end.y)

        drawPath(mainPath, color = primary.copy(alpha = 0.38f * a), style = Stroke(width = 16f, cap = StrokeCap.Round))
        drawPath(mainPath, color = primary.copy(alpha = 0.85f * a), style = Stroke(width = 6f, cap = StrokeCap.Round))
        drawPath(mainPath, color = Color.White.copy(alpha = a), style = Stroke(width = 2.4f, cap = StrokeCap.Round))
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White.copy(alpha = a), primary.copy(alpha = 0.4f * a), Color.Transparent), center = end, radius = 48f),
            radius = 48f,
            center = end
        )
    }

    private fun DrawScope.drawFireballAndEmbers(
        center: Offset,
        radius: Float,
        elapsedSec: Float,
        primary: Color,
        core: Color,
        intensity: Float,
        particleCount: Int
    ) {
        val flicker = 0.9f + 0.12f * sin(elapsedSec * 15f)
        val r = radius * flicker
        val a = intensity.coerceIn(0.15f, 1f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(core.copy(alpha = a), primary.copy(alpha = 0.82f * a), Color(0xFFD00000).copy(alpha = 0.45f * a), Color.Transparent),
                center = center,
                radius = r * 1.45f
            ),
            radius = r * 1.45f,
            center = center
        )

        val rng = Random(42)
        val n = particleCount.coerceIn(16, 80)
        for (i in 0 until n) {
            val life = ((elapsedSec * 0.9f + rng.nextFloat()) % 1f)
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val spread = r * 0.6f * life
            val ex = center.x + cos(angle) * spread + sin(elapsedSec * 4f + i) * 10f
            val ey = center.y + sin(angle) * spread - life * r * 1.6f
            drawCircle(
                color = if (i % 2 == 0) core.copy(alpha = (1f - life) * a) else primary.copy(alpha = (1f - life) * a),
                radius = (1f - life) * 6f + 1.5f,
                center = Offset(ex, ey)
            )
        }
    }

    private fun DrawScope.drawEarthAndBoulders(
        center: Offset,
        radius: Float,
        elapsedSec: Float,
        lavaColor: Color,
        intensity: Float,
        particleCount: Int
    ) {
        val a = intensity.coerceIn(0.15f, 1f)
        // Branching ground tectonic cracks
        val crackCount = 7
        for (i in 0 until crackCount) {
            val ang = (i.toFloat() / crackCount) * 2f * PI.toFloat() + 0.25f
            val path = Path().apply {
                moveTo(center.x, center.y)
                val midX = center.x + cos(ang + 0.14f) * radius * 0.65f
                val midY = center.y + sin(ang + 0.14f) * radius * 0.35f
                lineTo(midX, midY)
                lineTo(center.x + cos(ang) * radius * 1.35f, center.y + sin(ang) * radius * 0.65f)
            }
            drawPath(path, color = lavaColor.copy(alpha = 0.7f * a), style = Stroke(width = 7f, cap = StrokeCap.Round))
            drawPath(path, color = Color(0xFFFFE066).copy(alpha = a), style = Stroke(width = 2.2f, cap = StrokeCap.Round))
        }

        // Flying boulders with parabolic trajectory
        val rng = Random(91)
        val rocks = (particleCount / 3).coerceIn(8, 28)
        for (i in 0 until rocks) {
            val t = (elapsedSec * 0.65f + i * 0.13f) % 1f
            val vx = (rng.nextFloat() - 0.5f) * radius * 2.4f
            val vy = -(0.6f + rng.nextFloat() * 1.1f) * radius
            val rx = center.x + vx * t
            val ry = center.y + vy * t + 0.9f * radius * t * t
            val rockSize = 7f + rng.nextFloat() * 14f
            rotate(degrees = elapsedSec * 140f + i * 33f, pivot = Offset(rx, ry)) {
                drawRect(
                    color = Color(0xFF4B3D33).copy(alpha = (1f - t * 0.4f) * a),
                    topLeft = Offset(rx - rockSize / 2f, ry - rockSize / 2f),
                    size = Size(rockSize, rockSize * 0.8f)
                )
            }
        }
    }

    private fun DrawScope.drawWaterBlast(
        start: Offset,
        end: Offset,
        radius: Float,
        elapsedSec: Float,
        primary: Color,
        secondary: Color,
        intensity: Float
    ) {
        val a = intensity.coerceIn(0.15f, 1f)
        for (w in 0..3) {
            val path = Path().apply {
                moveTo(start.x, start.y)
                val ctrlX = (start.x + end.x) / 2f + sin(elapsedSec * 6f + w) * 35f
                val ctrlY = (start.y + end.y) / 2f - cos(elapsedSec * 5f + w) * 35f
                quadraticTo(ctrlX, ctrlY, end.x, end.y)
            }
            drawPath(
                path = path,
                color = if (w % 2 == 0) primary.copy(alpha = 0.65f * a) else secondary.copy(alpha = 0.55f * a),
                style = Stroke(width = (18f - w * 3f), cap = StrokeCap.Round)
            )
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.8f * a), primary.copy(alpha = 0.5f * a), Color.Transparent), center = end, radius = radius * 0.7f),
            radius = radius * 0.7f,
            center = end
        )
    }

    private fun DrawScope.drawIceShards(
        center: Offset,
        radius: Float,
        elapsedSec: Float,
        primary: Color,
        secondary: Color,
        intensity: Float
    ) {
        val a = intensity.coerceIn(0.15f, 1f)
        val count = 12
        for (i in 0 until count) {
            val ang = (i.toFloat() / count) * 2f * PI.toFloat() + elapsedSec * 0.35f
            val tip = Offset(center.x + cos(ang) * radius * 1.15f, center.y + sin(ang) * radius * 1.15f)
            val left = Offset(center.x + cos(ang - 0.14f) * radius * 0.35f, center.y + sin(ang - 0.14f) * radius * 0.35f)
            val right = Offset(center.x + cos(ang + 0.14f) * radius * 0.35f, center.y + sin(ang + 0.14f) * radius * 0.35f)
            val path = Path().apply {
                moveTo(center.x, center.y)
                lineTo(left.x, left.y)
                lineTo(tip.x, tip.y)
                lineTo(right.x, right.y)
                close()
            }
            drawPath(path, color = primary.copy(alpha = 0.55f * a))
            drawPath(path, color = Color.White.copy(alpha = 0.85f * a), style = Stroke(width = 1.6f))
        }
        drawCircle(color = secondary.copy(alpha = 0.25f * a), radius = radius * 0.5f, center = center)
    }

    private fun DrawScope.drawTornadoVortex(
        center: Offset,
        radius: Float,
        elapsedSec: Float,
        primary: Color,
        intensity: Float
    ) {
        val a = intensity.coerceIn(0.15f, 1f)
        val rings = 14
        for (i in 0 until rings) {
            val frac = i.toFloat() / rings
            val ringY = center.y + radius * (0.7f - frac * 1.7f)
            val ringW = radius * (0.25f + frac * 1.15f)
            val sway = sin(elapsedSec * 5f + frac * 4f) * 18f
            drawOval(
                color = primary.copy(alpha = (0.35f + 0.35f * frac) * a),
                topLeft = Offset(center.x + sway - ringW / 2f, ringY - 8f),
                size = Size(ringW, 18f),
                style = Stroke(width = 2.6f)
            )
        }
    }

    private fun DrawScope.drawEnergyBeam(
        start: Offset,
        end: Offset,
        radius: Float,
        elapsedSec: Float,
        primary: Color,
        secondary: Color,
        intensity: Float
    ) {
        val a = intensity.coerceIn(0.15f, 1f)
        val pulse = 1f + 0.18f * sin(elapsedSec * 22f)
        drawLine(secondary.copy(alpha = 0.35f * a), start, end, strokeWidth = radius * 1.4f * pulse, cap = StrokeCap.Round)
        drawLine(primary.copy(alpha = 0.8f * a), start, end, strokeWidth = radius * 0.7f * pulse, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = a), start, end, strokeWidth = radius * 0.28f, cap = StrokeCap.Round)
        drawCircle(Color.White.copy(alpha = a), radius = radius * 0.5f, center = start)
        drawCircle(primary.copy(alpha = 0.75f * a), radius = radius * 0.9f * pulse, center = end)
    }

    private fun DrawScope.drawEyeOrHandGlow(
        center: Offset,
        radius: Float,
        elapsedSec: Float,
        primary: Color,
        intensity: Float
    ) {
        val pulse = 0.9f + 0.12f * sin(elapsedSec * 9f)
        val a = intensity.coerceIn(0.15f, 1f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = a), primary.copy(alpha = 0.75f * a), Color.Transparent),
                center = center,
                radius = radius * pulse
            ),
            radius = radius * pulse,
            center = center
        )
    }

    private fun DrawScope.drawShockwavePulse(
        center: Offset,
        maxRadius: Float,
        elapsedSec: Float,
        primary: Color,
        secondary: Color,
        intensity: Float
    ) {
        val phase = (elapsedSec * 0.85f) % 1f
        val r = maxRadius * phase
        val a = ((1f - phase) * intensity).coerceIn(0f, 1f)
        drawCircle(color = primary.copy(alpha = a), radius = r, center = center, style = Stroke(width = 8f * (1f - phase) + 2f))
        drawCircle(color = secondary.copy(alpha = a * 0.7f), radius = r * 0.78f, center = center, style = Stroke(width = 3f))
    }

    private fun DrawScope.drawTeleportDissolve(
        center: Offset,
        radius: Float,
        elapsedSec: Float,
        primary: Color,
        secondary: Color,
        particleCount: Int,
        intensity: Float
    ) {
        val a = intensity.coerceIn(0.15f, 1f)
        val rng = Random(108)
        val n = particleCount.coerceIn(24, 90)
        for (i in 0 until n) {
            val t = (elapsedSec * 0.9f + rng.nextFloat()) % 1f
            val px = center.x + (rng.nextFloat() - 0.5f) * radius * 1.4f
            val py = center.y + (rng.nextFloat() - 0.5f) * radius * 2.1f - t * radius * 0.9f
            drawCircle(
                color = if (i % 2 == 0) primary.copy(alpha = (1f - t) * a) else secondary.copy(alpha = (1f - t) * a),
                radius = 3.5f * (1f - t * 0.5f),
                center = Offset(px, py)
            )
        }
    }

    private fun DrawScope.drawSmokePlume(
        center: Offset,
        radius: Float,
        elapsedSec: Float,
        smokeColor: Color,
        intensity: Float
    ) {
        val a = (0.45f * intensity).coerceIn(0.1f, 0.85f)
        for (i in 0..8) {
            val phase = (elapsedSec * 0.35f + i * 0.11f) % 1f
            val px = center.x + sin(phase * 5f + i) * radius * 0.45f
            val py = center.y - phase * radius * 1.5f
            val puffR = radius * (0.35f + phase * 0.65f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(smokeColor.copy(alpha = (1f - phase) * a), Color.Transparent),
                    center = Offset(px, py),
                    radius = puffR
                ),
                radius = puffR,
                center = Offset(px, py)
            )
        }
    }

    private fun DrawScope.drawSparkParticles(
        center: Offset,
        radius: Float,
        elapsedSec: Float,
        color: Color,
        particleCount: Int,
        intensity: Float
    ) {
        val rng = Random(77)
        val a = intensity.coerceIn(0.15f, 1f)
        val n = particleCount.coerceIn(16, 96)
        for (i in 0 until n) {
            val t = (elapsedSec * 1.1f + rng.nextFloat()) % 1f
            val ang = rng.nextFloat() * 2f * PI.toFloat()
            val dist = radius * t
            val px = center.x + cos(ang) * dist
            val py = center.y + sin(ang) * dist + 0.35f * radius * t * t
            drawCircle(
                color = color.copy(alpha = (1f - t) * a),
                radius = 3f,
                center = Offset(px, py)
            )
        }
    }
}
