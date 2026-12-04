package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.model.DoorPattern
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamPaper
import com.example.ui.theme.DeepRose
import com.example.ui.theme.MarbleBase
import com.example.ui.theme.MarbleVeinDeep
import com.example.ui.theme.MarbleVeinLight
import com.example.ui.theme.PastelPink
import com.example.ui.theme.RoseGold
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftRose
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Draws a rich pink-and-cream marble surface with subtle rose-gold veining,
 * matching the physical Advent Calendar keepsake box aesthetic.
 */
fun Modifier.pinkMarbleSurface(
    seed: Int = 7,
    intensity: Float = 1f
): Modifier = this.drawBehind {
    drawPinkMarble(seed = seed, intensity = intensity)
}

fun DrawScope.drawPinkMarble(seed: Int, intensity: Float = 1f) {
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                CreamPaper,
                MarbleBase,
                PastelPink.copy(alpha = 0.92f)
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )
    )

    val rng = Random(seed * 97 + 13)
    // Flowing translucent rose marble ribbons
    for (i in 0 until 5) {
        val startY = size.height * rng.nextFloat()
        val endY = size.height * rng.nextFloat()
        val c1x = size.width * (0.25f + rng.nextFloat() * 0.25f)
        val c1y = size.height * rng.nextFloat()
        val c2x = size.width * (0.55f + rng.nextFloat() * 0.25f)
        val c2y = size.height * rng.nextFloat()

        val path = Path().apply {
            moveTo(-size.width * 0.1f, startY)
            cubicTo(c1x, c1y, c2x, c2y, size.width * 1.1f, endY)
        }

        val strokeW = (size.minDimension * (0.14f + rng.nextFloat() * 0.24f)).coerceAtLeast(12f)
        drawPath(
            path = path,
            color = (if (i % 2 == 0) MarbleVeinLight else MarbleVeinDeep)
                .copy(alpha = (0.24f + rng.nextFloat() * 0.18f) * intensity),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
    }

    // Fine rose-gold mineral vein
    val goldPath = Path().apply {
        moveTo(0f, size.height * (0.2f + rng.nextFloat() * 0.6f))
        quadraticTo(
            size.width * 0.45f,
            size.height * (0.15f + rng.nextFloat() * 0.7f),
            size.width,
            size.height * (0.2f + rng.nextFloat() * 0.6f)
        )
    }
    drawPath(
        path = goldPath,
        color = SoftGold.copy(alpha = 0.25f * intensity),
        style = Stroke(width = 1.6f)
    )
}

/**
 * Draws the bespoke door pattern inspired by the physical pink Advent Calendar photograph.
 */
fun DrawScope.drawDoorPattern(pattern: DoorPattern, dayNumber: Int, isLocked: Boolean) {
    val alphaFactor = if (isLocked) 0.78f else 1f
    val blush = BlushPink.copy(alpha = alphaFactor)
    val rose = SoftRose.copy(alpha = 0.65f * alphaFactor)
    val cream = CreamPaper.copy(alpha = 0.92f * alphaFactor)
    val gold = SoftGold.copy(alpha = 0.85f * alphaFactor)

    when (pattern) {
        DoorPattern.MARBLE -> {
            drawPinkMarble(seed = dayNumber, intensity = alphaFactor)
        }

        DoorPattern.CHEVRON -> {
            drawRect(color = cream)
            val bandHeight = (size.height / 4.2f).coerceAtLeast(16f)
            val teeth = 5
            val stepX = size.width / teeth
            var y = -bandHeight
            while (y < size.height + bandHeight) {
                val path = Path().apply {
                    moveTo(0f, y)
                    for (t in 0 until teeth) {
                        val peakX = t * stepX + stepX / 2f
                        val nextX = (t + 1) * stepX
                        lineTo(peakX, y + bandHeight * 0.45f)
                        lineTo(nextX, y)
                    }
                    lineTo(size.width, y + bandHeight * 0.52f)
                    for (t in teeth - 1 downTo 0) {
                        val peakX = t * stepX + stepX / 2f
                        val prevX = t * stepX
                        lineTo(peakX, y + bandHeight * 0.97f)
                        lineTo(prevX, y + bandHeight * 0.52f)
                    }
                    close()
                }
                drawPath(path = path, color = SoftRose.copy(alpha = 0.52f * alphaFactor))
                y += bandHeight * 1.05f
            }
        }

        DoorPattern.VERTICAL_STRIPE -> {
            drawRect(color = cream)
            val stripes = 7
            val stripeW = size.width / stripes
            for (i in 0 until stripes step 2) {
                drawRect(
                    color = SoftRose.copy(alpha = 0.48f * alphaFactor),
                    topLeft = Offset(i * stripeW, 0f),
                    size = Size(stripeW, size.height)
                )
            }
        }

        DoorPattern.HORIZONTAL_STRIPE -> {
            drawRect(color = cream)
            val stripes = 6
            val stripeH = size.height / stripes
            for (i in 0 until stripes step 2) {
                drawRect(
                    color = SoftRose.copy(alpha = 0.5f * alphaFactor),
                    topLeft = Offset(0f, i * stripeH),
                    size = Size(size.width, stripeH)
                )
            }
        }

        DoorPattern.DIAGONAL_STRIPE -> {
            drawRect(color = cream)
            val step = (size.minDimension / 4f).coerceAtLeast(14f)
            var offset = -size.height
            while (offset < size.width + size.height) {
                drawLine(
                    color = SoftRose.copy(alpha = 0.45f * alphaFactor),
                    start = Offset(offset, 0f),
                    end = Offset(offset - size.height, size.height),
                    strokeWidth = step * 0.45f
                )
                offset += step
            }
        }

        DoorPattern.SCALLOP -> {
            drawRect(color = cream)
            val rows = 5
            val rowH = size.height / rows
            val cols = 4
            val waveW = size.width / cols
            for (r in 0 until rows + 1) {
                val baseY = r * rowH
                val path = Path().apply {
                    moveTo(0f, baseY)
                    for (c in 0 until cols) {
                        val x1 = c * waveW + waveW * 0.5f
                        val x2 = (c + 1) * waveW
                        val yCtrl = if (c % 2 == 0) baseY - rowH * 0.35f else baseY + rowH * 0.35f
                        quadraticTo(x1, yCtrl, x2, baseY)
                    }
                }
                drawPath(
                    path = path,
                    color = SoftRose.copy(alpha = 0.55f * alphaFactor),
                    style = Stroke(width = rowH * 0.42f, cap = StrokeCap.Round)
                )
            }
        }

        DoorPattern.POLKA_DOTS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(blush, PastelPink.copy(alpha = alphaFactor)))
            )
            val cols = 5
            val rows = 5
            val dx = size.width / cols
            val dy = size.height / rows
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val shift = if (r % 2 == 0) dx * 0.25f else dx * 0.7f
                    drawCircle(
                        color = if ((r + c) % 3 == 0) gold.copy(alpha = 0.5f) else cream.copy(alpha = 0.7f),
                        radius = (size.minDimension * 0.045f).coerceIn(3f, 7f),
                        center = Offset((c * dx + shift) % size.width, r * dy + dy * 0.5f)
                    )
                }
            }
        }

        DoorPattern.SNOWFLAKES -> {
            drawRect(
                brush = Brush.linearGradient(
                    listOf(SoftRose.copy(alpha = 0.62f * alphaFactor), blush)
                )
            )
            val positions = listOf(
                Offset(size.width * 0.2f, size.height * 0.22f),
                Offset(size.width * 0.78f, size.height * 0.25f),
                Offset(size.width * 0.24f, size.height * 0.78f),
                Offset(size.width * 0.76f, size.height * 0.76f)
            )
            positions.forEachIndexed { idx, center ->
                val radius = size.minDimension * if (idx % 2 == 0) 0.11f else 0.08f
                drawSnowflakeStar(center, radius, cream.copy(alpha = 0.85f))
            }
        }

        DoorPattern.CHRISTMAS_TREE -> {
            drawRect(color = MarbleBase.copy(alpha = alphaFactor))
            val cx = size.width / 2f
            val topY = size.height * 0.14f
            val bottomY = size.height * 0.82f
            val treeH = bottomY - topY
            val maxW = size.width * 0.56f
            val treePath = Path().apply {
                moveTo(cx, topY)
                lineTo(cx + maxW * 0.34f, topY + treeH * 0.35f)
                lineTo(cx + maxW * 0.18f, topY + treeH * 0.35f)
                lineTo(cx + maxW * 0.44f, topY + treeH * 0.68f)
                lineTo(cx + maxW * 0.24f, topY + treeH * 0.68f)
                lineTo(cx + maxW * 0.52f, bottomY)
                lineTo(cx - maxW * 0.52f, bottomY)
                lineTo(cx - maxW * 0.24f, topY + treeH * 0.68f)
                lineTo(cx - maxW * 0.44f, topY + treeH * 0.68f)
                lineTo(cx - maxW * 0.18f, topY + treeH * 0.35f)
                lineTo(cx - maxW * 0.34f, topY + treeH * 0.35f)
                close()
            }
            drawPath(treePath, color = SoftRose.copy(alpha = 0.52f * alphaFactor))
            drawSnowflakeStar(Offset(cx, topY - 4f), 6f, gold)
        }

        DoorPattern.GIFT_BOW -> {
            drawRect(color = blush)
            // Ribbon cross
            drawRect(
                color = cream.copy(alpha = 0.78f),
                topLeft = Offset(size.width * 0.46f, 0f),
                size = Size(size.width * 0.08f, size.height)
            )
            drawRect(
                color = cream.copy(alpha = 0.78f),
                topLeft = Offset(0f, size.height * 0.46f),
                size = Size(size.width, size.height * 0.08f)
            )
            // Small bow loop accent near top
            val bowY = size.height * 0.22f
            val cx = size.width * 0.5f
            drawCircle(
                color = rose,
                radius = size.minDimension * 0.08f,
                center = Offset(cx - 10f, bowY)
            )
            drawCircle(
                color = rose,
                radius = size.minDimension * 0.08f,
                center = Offset(cx + 10f, bowY)
            )
        }

        DoorPattern.GARLAND -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(blush, MarbleBase.copy(alpha = alphaFactor)))
            )
            val garlandPath = Path().apply {
                moveTo(0f, size.height * 0.12f)
                quadraticTo(size.width * 0.5f, size.height * 0.36f, size.width, size.height * 0.12f)
            }
            drawPath(
                path = garlandPath,
                color = DeepRose.copy(alpha = 0.42f * alphaFactor),
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
            for (i in 1..4) {
                val t = i / 5f
                val bx = size.width * t
                val by = size.height * (0.12f + 0.18f * sin(t * PI).toFloat())
                drawCircle(
                    color = if (i % 2 == 0) gold else cream,
                    radius = 5f,
                    center = Offset(bx, by + 6f)
                )
            }
        }
    }
}

private fun DrawScope.drawSnowflakeStar(center: Offset, radius: Float, color: Color) {
    for (i in 0 until 6) {
        val angle = (i * 60.0) * PI / 180.0
        val end = Offset(
            center.x + (cos(angle) * radius).toFloat(),
            center.y + (sin(angle) * radius).toFloat()
        )
        drawLine(color = color, start = center, end = end, strokeWidth = 2f, cap = StrokeCap.Round)
    }
}

private data class SnowflakeParticle(
    val xFraction: Float,
    val initialY: Float,
    val speed: Float,
    val radius: Float,
    val swayAmplitude: Float,
    val alpha: Float
)

/**
 * Gentle winter snowfall overlay optimized for mid-range devices.
 */
@Composable
fun SnowfallOverlay(
    enabled: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val particles = remember {
        val rng = Random(20261205)
        List(32) {
            SnowflakeParticle(
                xFraction = rng.nextFloat(),
                initialY = rng.nextFloat(),
                speed = 0.45f + rng.nextFloat() * 0.8f,
                radius = 2.2f + rng.nextFloat() * 3.8f,
                swayAmplitude = 8f + rng.nextFloat() * 14f,
                alpha = 0.35f + rng.nextFloat() * 0.45f
            )
        }
    }

    if (reducedMotion) {
        Canvas(modifier = modifier.fillMaxSize()) {
            particles.forEach { p ->
                drawCircle(
                    color = Color.White.copy(alpha = p.alpha * 0.6f),
                    radius = p.radius,
                    center = Offset(p.xFraction * size.width, p.initialY * size.height)
                )
            }
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "snowfall")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snowPhase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEachIndexed { idx, p ->
            val yProgress = (p.initialY + phase * p.speed) % 1f
            val xSway = sin(phase * 2f * PI * p.speed + idx).toFloat() * p.swayAmplitude
            val center = Offset(
                x = (p.xFraction * size.width + xSway).coerceIn(0f, size.width),
                y = yProgress * size.height
            )
            drawCircle(
                color = Color.White.copy(alpha = p.alpha),
                radius = p.radius,
                center = center
            )
        }
    }
}

/**
 * Soft glowing rose-gold and cream bokeh particles for romantic gift atmosphere.
 */
@Composable
fun FloatingBokehParticles(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val orbs = remember {
        val rng = Random(1225)
        List(14) { idx ->
            Triple(
                Offset(rng.nextFloat(), rng.nextFloat()),
                10f + rng.nextFloat() * 24f,
                if (idx % 2 == 0) ChampagneGold else BlushPink
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "bokeh")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bokehPulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        orbs.forEachIndexed { idx, (pos, radius, tint) ->
            val drift = if (reducedMotion) 0f else sin(pulse * PI + idx).toFloat() * 14f
            val alpha = if (reducedMotion) 0.22f else 0.16f + 0.16f * sin(pulse * PI + idx * 0.7).toFloat().coerceAtLeast(0f)
            val center = Offset(pos.x * size.width + drift * 0.5f, pos.y * size.height + drift)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tint.copy(alpha = alpha), Color.Transparent),
                    center = center,
                    radius = radius * 2.2f
                ),
                radius = radius * 2.2f,
                center = center
            )
        }
    }
}
