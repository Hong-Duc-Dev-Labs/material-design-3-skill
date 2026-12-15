package com.md3eval.skyline.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.md3eval.skyline.data.WeatherKind
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class SkyGlyphKind { LOCATION, REFRESH, CHECK, CLOSE, TRASH, PLUS, CITIES }

@Composable
fun SkyGlyph(
    kind: SkyGlyphKind,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val s = min(this.size.width, this.size.height)
        val w = s * 0.1f
        val stroke = Stroke(width = w.coerceAtLeast(1.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (kind) {
            SkyGlyphKind.LOCATION -> drawLocation(tint, s, stroke)
            SkyGlyphKind.REFRESH -> drawRefresh(tint, s, stroke)
            SkyGlyphKind.CHECK -> {
                val path = Path().apply {
                    moveTo(s * 0.2f, s * 0.54f)
                    lineTo(s * 0.42f, s * 0.76f)
                    lineTo(s * 0.82f, s * 0.27f)
                }
                drawPath(path, tint, style = stroke)
            }
            SkyGlyphKind.CLOSE -> {
                drawLine(tint, Offset(s * 0.24f, s * 0.24f), Offset(s * 0.76f, s * 0.76f), stroke.width, StrokeCap.Round)
                drawLine(tint, Offset(s * 0.76f, s * 0.24f), Offset(s * 0.24f, s * 0.76f), stroke.width, StrokeCap.Round)
            }
            SkyGlyphKind.TRASH -> drawTrash(tint, s, stroke)
            SkyGlyphKind.PLUS -> {
                drawLine(tint, Offset(s * 0.5f, s * 0.22f), Offset(s * 0.5f, s * 0.78f), stroke.width, StrokeCap.Round)
                drawLine(tint, Offset(s * 0.22f, s * 0.5f), Offset(s * 0.78f, s * 0.5f), stroke.width, StrokeCap.Round)
            }
            SkyGlyphKind.CITIES -> {
                for (i in 0..2) {
                    val y = s * (0.28f + i * 0.22f)
                    drawCircle(tint, radius = s * 0.045f, center = Offset(s * 0.22f, y))
                    drawLine(tint, Offset(s * 0.38f, y), Offset(s * 0.8f, y), stroke.width, StrokeCap.Round)
                }
            }
        }
    }
}

private fun DrawScope.drawLocation(tint: Color, s: Float, stroke: Stroke) {
    val cx = s * 0.5f
    val cy = s * 0.38f
    val r = s * 0.21f
    drawCircle(tint, radius = r, center = Offset(cx, cy), style = stroke)
    drawCircle(tint, radius = s * 0.07f, center = Offset(cx, cy))
    drawLine(tint, Offset(cx - r * 0.72f, cy + r * 0.72f), Offset(cx, s * 0.88f), stroke.width, StrokeCap.Round)
    drawLine(tint, Offset(cx + r * 0.72f, cy + r * 0.72f), Offset(cx, s * 0.88f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawRefresh(tint: Color, s: Float, stroke: Stroke) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = s * 0.31f
    drawArc(
        color = tint,
        startAngle = -55f,
        sweepAngle = 285f,
        useCenter = false,
        topLeft = Offset(cx - r, cy - r),
        size = Size(r * 2f, r * 2f),
        style = stroke,
    )
    val endRad = Math.toRadians((-55f + 285f).toDouble())
    val ex = cx + r * cos(endRad).toFloat()
    val ey = cy + r * sin(endRad).toFloat()
    drawLine(tint, Offset(ex, ey), Offset(ex - s * 0.17f, ey - s * 0.01f), stroke.width, StrokeCap.Round)
    drawLine(tint, Offset(ex, ey), Offset(ex + s * 0.01f, ey - s * 0.17f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawTrash(tint: Color, s: Float, stroke: Stroke) {
    drawLine(tint, Offset(s * 0.18f, s * 0.28f), Offset(s * 0.82f, s * 0.28f), stroke.width, StrokeCap.Round)
    drawLine(tint, Offset(s * 0.4f, s * 0.18f), Offset(s * 0.6f, s * 0.18f), stroke.width, StrokeCap.Round)
    val body = Path().apply {
        moveTo(s * 0.26f, s * 0.28f)
        lineTo(s * 0.32f, s * 0.84f)
        lineTo(s * 0.68f, s * 0.84f)
        lineTo(s * 0.74f, s * 0.28f)
    }
    drawPath(body, tint, style = stroke)
    drawLine(tint, Offset(s * 0.43f, s * 0.42f), Offset(s * 0.45f, s * 0.7f), stroke.width, StrokeCap.Round)
    drawLine(tint, Offset(s * 0.57f, s * 0.42f), Offset(s * 0.55f, s * 0.7f), stroke.width, StrokeCap.Round)
}

@Composable
fun WeatherGlyph(
    kind: WeatherKind,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    tint: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val s = min(this.size.width, this.size.height)
        when (kind) {
            WeatherKind.SUNNY -> drawSun(tint, s, cx = s * 0.5f, cy = s * 0.5f, radius = s * 0.17f, rays = true)
            WeatherKind.CLEAR -> drawMoon(tint, s)
            WeatherKind.CLOUDY -> {
                drawCloudOutline(tint, cx = s * 0.62f, cy = s * 0.38f, scale = s * 0.68f)
                drawCloud(tint, cx = s * 0.45f, cy = s * 0.56f, scale = s * 0.88f)
            }
            WeatherKind.RAIN -> {
                drawCloud(tint, cx = s * 0.5f, cy = s * 0.42f, scale = s * 0.86f)
                val w = (s * 0.075f).coerceAtLeast(1.5f)
                drawLine(tint, Offset(s * 0.34f, s * 0.74f), Offset(s * 0.28f, s * 0.9f), w, StrokeCap.Round)
                drawLine(tint, Offset(s * 0.52f, s * 0.74f), Offset(s * 0.46f, s * 0.9f), w, StrokeCap.Round)
                drawLine(tint, Offset(s * 0.7f, s * 0.74f), Offset(s * 0.64f, s * 0.9f), w, StrokeCap.Round)
            }
            WeatherKind.PARTLY_CLOUDY -> {
                drawSun(tint, s, cx = s * 0.35f, cy = s * 0.34f, radius = s * 0.12f, rays = true)
                drawCloud(tint, cx = s * 0.55f, cy = s * 0.56f, scale = s * 0.8f)
            }
        }
    }
}

private fun DrawScope.drawSun(
    tint: Color,
    s: Float,
    cx: Float,
    cy: Float,
    radius: Float,
    rays: Boolean,
) {
    drawCircle(tint, radius = radius, center = Offset(cx, cy))
    if (!rays) return
    val inner = radius * 1.55f
    val outer = radius * 2.15f
    val strokeWidth = (radius * 0.42f).coerceAtLeast(s * 0.045f)
    for (i in 0 until 8) {
        val angle = Math.toRadians((i * 45.0))
        val dx = cos(angle).toFloat()
        val dy = sin(angle).toFloat()
        drawLine(
            color = tint,
            start = Offset(cx + dx * inner, cy + dy * inner),
            end = Offset(cx + dx * outer, cy + dy * outer),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawMoon(tint: Color, s: Float) {
    val full = Path().apply { addOval(Rect(s * 0.2f, s * 0.18f, s * 0.78f, s * 0.76f)) }
    val cut = Path().apply { addOval(Rect(s * 0.36f, s * 0.1f, s * 0.92f, s * 0.66f)) }
    val crescent = Path.combine(PathOperation.Difference, full, cut)
    drawPath(crescent, tint)
    drawCircle(tint, radius = s * 0.035f, center = Offset(s * 0.78f, s * 0.24f))
    drawCircle(tint, radius = s * 0.025f, center = Offset(s * 0.28f, s * 0.78f))
    drawCircle(tint, radius = s * 0.02f, center = Offset(s * 0.82f, s * 0.62f))
}

private fun DrawScope.drawCloud(tint: Color, cx: Float, cy: Float, scale: Float) {
    val s = scale
    drawRoundRect(
        color = tint,
        topLeft = Offset(cx - 0.33f * s, cy - 0.02f * s),
        size = Size(0.66f * s, 0.24f * s),
        cornerRadius = CornerRadius(0.11f * s, 0.11f * s),
    )
    drawCircle(tint, radius = 0.17f * s, center = Offset(cx - 0.12f * s, cy - 0.05f * s))
    drawCircle(tint, radius = 0.22f * s, center = Offset(cx + 0.06f * s, cy - 0.11f * s))
    drawCircle(tint, radius = 0.14f * s, center = Offset(cx + 0.24f * s, cy + 0.01f * s))
}

private fun DrawScope.drawCloudOutline(tint: Color, cx: Float, cy: Float, scale: Float) {
    val s = scale
    val stroke = Stroke(width = (s * 0.075f).coerceAtLeast(1.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawRoundRect(
        color = tint,
        topLeft = Offset(cx - 0.33f * s, cy - 0.02f * s),
        size = Size(0.66f * s, 0.24f * s),
        cornerRadius = CornerRadius(0.11f * s, 0.11f * s),
        style = stroke,
    )
    drawCircle(tint, radius = 0.17f * s, center = Offset(cx - 0.12f * s, cy - 0.05f * s), style = stroke)
    drawCircle(tint, radius = 0.22f * s, center = Offset(cx + 0.06f * s, cy - 0.11f * s), style = stroke)
    drawCircle(tint, radius = 0.14f * s, center = Offset(cx + 0.24f * s, cy + 0.01f * s), style = stroke)
}
