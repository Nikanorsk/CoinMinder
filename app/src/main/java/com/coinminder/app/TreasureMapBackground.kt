package com.coinminder.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.random.Random

private val WoodDark = Color(0xFF3B2508)
private val WoodMid = Color(0xFF5C3A14)
private val WoodLight = Color(0xFF7A5230)

private val ParchmentBase = Color(0xFFE8D5A3)
private val ParchmentLight = Color(0xFFF5ECD5)
private val ParchmentDark = Color(0xFFBFA47A)
private val BurnEdge = Color(0xFF6B4226)
private val BurnEdgeLight = Color(0xFF8B6340)
private val SpeckleColor = Color(0xFF8B7355)
private val StainColor = Color(0xFFC4A96A)

data class Speckle(
    val normalizedX: Float,
    val normalizedY: Float,
    val radius: Float,
    val alpha: Float,
    val dark: Boolean,
)

data class Stain(
    val normalizedCx: Float,
    val normalizedCy: Float,
    val radiusX: Float,
    val radiusY: Float,
    val alpha: Float,
    val color: Color,
)

data class Fiber(
    val x1: Float, val y1: Float,
    val x2: Float, val y2: Float,
    val cx: Float, val cy: Float,
    val alpha: Float,
)

data class DeckleJitter(
    val top: List<Float>,
    val right: List<Float>,
    val bottom: List<Float>,
    val left: List<Float>,
)

private data class ParchmentData(
    val speckles: List<Speckle>,
    val stains: List<Stain>,
    val fibers: List<Fiber>,
    val deckle: DeckleJitter,
)

@Composable
fun TreasureMapBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val data = remember {
        val rand = Random(42)
        ParchmentData(
            speckles = List(180) {
                Speckle(
                    normalizedX = rand.nextFloat(),
                    normalizedY = rand.nextFloat(),
                    radius = rand.nextFloat() * 1.8f + 0.5f,
                    alpha = rand.nextFloat() * 0.06f + 0.02f,
                    dark = rand.nextBoolean(),
                )
            },
            stains = List(8) {
                Stain(
                    normalizedCx = rand.nextFloat(),
                    normalizedCy = rand.nextFloat(),
                    radiusX = rand.nextFloat() * 80f + 30f,
                    radiusY = rand.nextFloat() * 60f + 20f,
                    alpha = rand.nextFloat() * 0.08f + 0.03f,
                    color = if (rand.nextBoolean()) StainColor else BurnEdgeLight,
                )
            },
            fibers = List(12) {
                val startX = rand.nextFloat()
                val startY = rand.nextFloat()
                val len = rand.nextFloat() * 0.06f + 0.02f
                val angle = rand.nextFloat() * Math.PI.toFloat() * 2f
                Fiber(
                    x1 = startX, y1 = startY,
                    x2 = startX + len * kotlin.math.cos(angle),
                    y2 = startY + len * kotlin.math.sin(angle),
                    cx = startX + len * 0.5f * kotlin.math.cos(angle) + (rand.nextFloat() - 0.5f) * 0.02f,
                    cy = startY + len * 0.5f * kotlin.math.sin(angle) + (rand.nextFloat() - 0.5f) * 0.02f,
                    alpha = rand.nextFloat() * 0.04f + 0.01f,
                )
            },
            deckle = generateDeckle(rand, segments = 60),
        )
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawWoodBackground()
            drawParchment(data.speckles, data.stains, data.fibers, data.deckle)
        }
        content()
    }
}

private fun generateDeckle(rand: Random, segments: Int): DeckleJitter {
    fun jitter(count: Int) = List(count) {
        (rand.nextFloat() - 0.5f) * 12f
    }
    return DeckleJitter(
        top = jitter(segments),
        right = jitter(segments),
        bottom = jitter(segments),
        left = jitter(segments),
    )
}

private fun DrawScope.drawWoodBackground() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(WoodDark, WoodMid, WoodDark),
            startY = 0f,
            endY = h,
        )
    )
    val plankCount = 5
    val plankWidth = w / plankCount
    for (i in 0 until plankCount) {
        val x = i * plankWidth
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    WoodDark.copy(alpha = 0.3f),
                    Color.Transparent,
                    WoodDark.copy(alpha = 0.2f),
                ),
                startX = x,
                endX = x + plankWidth,
            ),
            topLeft = Offset(x, 0f),
            size = Size(plankWidth, h),
        )
        drawLine(
            color = WoodDark.copy(alpha = 0.4f),
            start = Offset(x, 0f),
            end = Offset(x, h),
            strokeWidth = 2f,
        )
    }
    for (i in 0 until plankCount) {
        val yCenter = (i + 0.5f) * (h / plankCount)
        drawLine(
            color = WoodDark.copy(alpha = 0.15f),
            start = Offset(0f, yCenter),
            end = Offset(w, yCenter),
            strokeWidth = 1f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 16f)),
        )
    }
}

private fun DrawScope.drawParchment(
    speckles: List<Speckle>,
    stains: List<Stain>,
    fibers: List<Fiber>,
    deckle: DeckleJitter,
) {
    val w = size.width
    val h = size.height
    val margin = 12f

    val decklePath = buildDecklePath(w, h, margin, deckle)

    drawShadow(decklePath)

    clipPath(decklePath) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(ParchmentLight, ParchmentBase, ParchmentDark),
                center = Offset(w * 0.45f, h * 0.4f),
                radius = maxOf(w, h) * 0.85f,
            ),
            size = Size(w, h),
        )

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    BurnEdge.copy(alpha = 0.15f),
                    BurnEdge.copy(alpha = 0.35f),
                ),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = maxOf(w, h) * 0.72f,
            ),
            size = Size(w, h),
        )

        val edgeGradientWidth = minOf(w, h) * 0.12f
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(BurnEdge.copy(alpha = 0.25f), Color.Transparent),
                startY = 0f,
                endY = edgeGradientWidth,
            ),
            topLeft = Offset.Zero,
            size = Size(w, edgeGradientWidth),
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, BurnEdge.copy(alpha = 0.25f)),
                startY = h - edgeGradientWidth,
                endY = h,
            ),
            topLeft = Offset(0f, h - edgeGradientWidth),
            size = Size(w, edgeGradientWidth),
        )
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(BurnEdge.copy(alpha = 0.25f), Color.Transparent),
                startX = 0f,
                endX = edgeGradientWidth,
            ),
            topLeft = Offset.Zero,
            size = Size(edgeGradientWidth, h),
        )
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, BurnEdge.copy(alpha = 0.25f)),
                startX = w - edgeGradientWidth,
                endX = w,
            ),
            topLeft = Offset(w - edgeGradientWidth, 0f),
            size = Size(edgeGradientWidth, h),
        )

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    ParchmentLight.copy(alpha = 0.3f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.3f, h * 0.25f),
                radius = w * 0.4f,
            ),
            topLeft = Offset.Zero,
            size = Size(w, h),
        )

        drawStains(stains, w, h)

        speckles.forEach { s ->
            drawCircle(
                color = if (s.dark) SpeckleColor else BurnEdgeLight,
                radius = s.radius,
                center = Offset(s.normalizedX * w, s.normalizedY * h),
                alpha = s.alpha,
            )
        }

        drawFibers(fibers, w, h)

        drawCreases(w, h)
    }

    drawEdgeBurn(decklePath, w, h)
}

private fun DrawScope.buildDecklePath(
    w: Float, h: Float, margin: Float, deckle: DeckleJitter,
): Path {
    val path = Path()

    val topPoints = decklePathEdge(margin, margin, w - margin, margin, deckle.top, horizontal = true)
    val rightPoints = decklePathEdge(w - margin, margin, w - margin, h - margin, deckle.right, horizontal = false)
    val bottomPoints = decklePathEdge(w - margin, h - margin, margin, h - margin, deckle.bottom, horizontal = true)
    val leftPoints = decklePathEdge(margin, h - margin, margin, margin, deckle.left, horizontal = false)

    path.moveTo(topPoints.first().x, topPoints.first().y)
    topPoints.drop(1).forEach { path.lineTo(it.x, it.y) }
    rightPoints.forEach { path.lineTo(it.x, it.y) }
    bottomPoints.forEach { path.lineTo(it.x, it.y) }
    leftPoints.forEach { path.lineTo(it.x, it.y) }
    path.close()

    return path
}

private fun decklePathEdge(
    startX: Float, startY: Float,
    endX: Float, endY: Float,
    jitters: List<Float>,
    horizontal: Boolean,
): List<Offset> {
    val points = mutableListOf<Offset>()
    val count = jitters.size
    for (i in 0..count) {
        val t = i.toFloat() / count
        val baseX = startX + (endX - startX) * t
        val baseY = startY + (endY - startY) * t
        val jitter = if (i in jitters.indices) jitters[i] else 0f
        if (horizontal) {
            points.add(Offset(baseX, baseY + jitter))
        } else {
            points.add(Offset(baseX + jitter, baseY))
        }
    }
    return points
}

private fun DrawScope.drawShadow(path: Path) {
    for (i in 5 downTo 1) {
        drawPath(
            path = path,
            color = Color.Black.copy(alpha = 0.08f),
        )
    }
}

private fun DrawScope.drawStains(stains: List<Stain>, w: Float, h: Float) {
    stains.forEach { stain ->
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(stain.color.copy(alpha = stain.alpha), Color.Transparent),
                center = Offset(stain.normalizedCx * w, stain.normalizedCy * h),
                radius = maxOf(stain.radiusX, stain.radiusY),
            ),
            topLeft = Offset(
                stain.normalizedCx * w - stain.radiusX,
                stain.normalizedCy * h - stain.radiusY,
            ),
            size = Size(stain.radiusX * 2, stain.radiusY * 2),
        )
    }
}

private fun DrawScope.drawFibers(fibers: List<Fiber>, w: Float, h: Float) {
    fibers.forEach { fiber ->
        val path = Path().apply {
            moveTo(fiber.x1 * w, fiber.y1 * h)
            quadraticTo(
                fiber.cx * w, fiber.cy * h,
                fiber.x2 * w, fiber.y2 * h,
            )
        }
        drawPath(
            path = path,
            color = SpeckleColor.copy(alpha = fiber.alpha),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 0.8f,
                cap = StrokeCap.Round,
            ),
        )
    }
}

private fun DrawScope.drawCreases(w: Float, h: Float) {
    val creaseColor = BurnEdge.copy(alpha = 0.06f)

    drawLine(
        color = creaseColor,
        start = Offset(w * 0.5f, h * 0.02f),
        end = Offset(w * 0.5f, h * 0.98f),
        strokeWidth = 1.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 6f)),
    )
    drawLine(
        color = creaseColor,
        start = Offset(w * 0.02f, h * 0.5f),
        end = Offset(w * 0.98f, h * 0.5f),
        strokeWidth = 1.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 6f)),
    )

    val cornerSize = minOf(w, h) * 0.15f
    val cornerAlpha = 0.04f
    val cornerColor = BurnEdge.copy(alpha = cornerAlpha)

    listOf(
        Offset(0f, 0f) to Offset(cornerSize, cornerSize),
        Offset(w, 0f) to Offset(w - cornerSize, cornerSize),
        Offset(0f, h) to Offset(cornerSize, h - cornerSize),
        Offset(w, h) to Offset(w - cornerSize, h - cornerSize),
    ).forEach { (start, end) ->
        drawLine(color = cornerColor, start = start, end = end, strokeWidth = 1f)
    }
}

private fun DrawScope.drawEdgeBurn(path: Path, w: Float, h: Float) {
    drawPath(
        path = path,
        color = BurnEdge.copy(alpha = 0.5f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 2.5f,
            cap = StrokeCap.Round,
        ),
    )
    drawPath(
        path = path,
        color = BurnEdge.copy(alpha = 0.2f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 5f,
            cap = StrokeCap.Round,
        ),
    )
}
