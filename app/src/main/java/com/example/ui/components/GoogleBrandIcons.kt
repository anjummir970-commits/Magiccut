package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val GoogleBlue = Color(0xFF4285F4)
private val GoogleRed = Color(0xFFEA4335)
private val GoogleYellow = Color(0xFFFBBC05)
private val GoogleGreen = Color(0xFF34A853)

/**
 * Multicolor Google "G" emblem inside a crisp white circular badge.
 */
@Composable
fun GoogleGLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    contentDescriptionText: String? = "Google Logo"
) {
    Box(
        modifier = modifier
            .size(size)
            .background(Color.White, CircleShape)
            .padding(size * 0.16f)
            .semantics {
                if (contentDescriptionText != null) {
                    contentDescription = contentDescriptionText
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
            val w = this.size.width
            val h = this.size.height
            val strokeWidth = w * 0.23f
            val inset = strokeWidth / 2f
            val arcSize = Size(w - strokeWidth, h - strokeWidth)
            val topLeft = Offset(inset, inset)

            // Red top-left arc
            drawArc(
                color = GoogleRed,
                startAngle = -152f,
                sweepAngle = 112f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            // Yellow left-bottom arc
            drawArc(
                color = GoogleYellow,
                startAngle = 148f,
                sweepAngle = 62f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            // Green bottom-right arc
            drawArc(
                color = GoogleGreen,
                startAngle = 36f,
                sweepAngle = 116f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            // Blue right arc
            drawArc(
                color = GoogleBlue,
                startAngle = -6f,
                sweepAngle = 46f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            // Blue horizontal bar
            val cy = h * 0.52f
            drawLine(
                color = GoogleBlue,
                start = Offset(w * 0.50f, cy),
                end = Offset(w - inset * 0.4f, cy),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Butt
            )
        }
    }
}

/**
 * Multicolor Google Photos 4-petal pinwheel badge.
 */
@Composable
fun GooglePhotosPinwheelBadge(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    contentDescriptionText: String? = "Google Photos Logo"
) {
    Box(
        modifier = modifier
            .size(size)
            .background(Color.White, CircleShape)
            .padding(size * 0.14f)
            .semantics {
                if (contentDescriptionText != null) {
                    contentDescription = contentDescriptionText
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = minOf(cx, cy)

            // Top petal (Red)
            val redPath = Path().apply {
                moveTo(cx, cy)
                lineTo(cx, 0f)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(cx - r * 0.5f, 0f, cx + r * 0.5f, cy),
                    startAngleDegrees = -90f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                close()
            }
            drawPath(redPath, GoogleRed)

            // Right petal (Yellow)
            val yellowPath = Path().apply {
                moveTo(cx, cy)
                lineTo(this@Canvas.size.width, cy)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(cx, cy - r * 0.5f, this@Canvas.size.width, cy + r * 0.5f),
                    startAngleDegrees = 0f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                close()
            }
            drawPath(yellowPath, GoogleYellow)

            // Bottom petal (Green)
            val greenPath = Path().apply {
                moveTo(cx, cy)
                lineTo(cx, this@Canvas.size.height)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(cx - r * 0.5f, cy, cx + r * 0.5f, this@Canvas.size.height),
                    startAngleDegrees = 90f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                close()
            }
            drawPath(greenPath, GoogleGreen)

            // Left petal (Blue)
            val bluePath = Path().apply {
                moveTo(cx, cy)
                lineTo(0f, cy)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(0f, cy - r * 0.5f, cx, cy + r * 0.5f),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                close()
            }
            drawPath(bluePath, GoogleBlue)
        }
    }
}
