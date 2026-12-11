package com.example.engine

import com.example.model.InterpolationCurve
import com.example.model.KeyframePoint
import com.example.model.KeyframeProperty
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

object KeyframeEvaluator {

    fun evaluate(
        keyframes: List<KeyframePoint>,
        property: KeyframeProperty,
        timeMs: Long,
        fallback: Float
    ): Float {
        val matching = keyframes
            .filter { it.property == property }
            .sortedBy { it.timeMs }

        if (matching.isEmpty()) return fallback
        if (matching.size == 1) return matching.first().value
        if (timeMs <= matching.first().timeMs) return matching.first().value
        if (timeMs >= matching.last().timeMs) return matching.last().value

        for (i in 0 until matching.size - 1) {
            val a = matching[i]
            val b = matching[i + 1]
            if (timeMs in a.timeMs..b.timeMs) {
                val span = (b.timeMs - a.timeMs).coerceAtLeast(1L).toFloat()
                val rawT = ((timeMs - a.timeMs).toFloat() / span).coerceIn(0f, 1f)
                val easedT = applyCurve(rawT, b.curve)
                return a.value + (b.value - a.value) * easedT
            }
        }
        return fallback
    }

    fun applyCurve(t: Float, curve: InterpolationCurve): Float {
        return when (curve) {
            InterpolationCurve.LINEAR -> t
            InterpolationCurve.EASE_IN -> t * t * t
            InterpolationCurve.EASE_OUT -> 1f - (1f - t).pow(3)
            InterpolationCurve.EASE_IN_OUT ->
                if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).pow(3) / 2f
            InterpolationCurve.BEZIER_SPRING -> {
                val c4 = (2f * PI.toFloat()) / 3f
                if (t <= 0f) 0f
                else if (t >= 1f) 1f
                else (2.0.pow((-10f * t).toDouble()).toFloat() * sin((t * 10f - 0.75f) * c4) + 1f)
            }
        }
    }
}
