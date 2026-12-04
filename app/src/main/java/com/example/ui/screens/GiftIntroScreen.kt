package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.FloatingBokehParticles
import com.example.ui.components.SnowfallOverlay
import com.example.ui.components.pinkMarbleSurface
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamPaper
import com.example.ui.theme.DeepGold
import com.example.ui.theme.DeepRose
import com.example.ui.theme.EspressoRose
import com.example.ui.theme.MarbleVeinDeep
import com.example.ui.theme.PastelPink
import com.example.ui.theme.RoseGold
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftRose
import com.example.ui.theme.VelvetBerry
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GiftIntroScreen(
    snowfallEnabled: Boolean,
    reducedMotion: Boolean,
    onGiftOpened: () -> Unit
) {
    var isOpening by remember { mutableStateOf(false) }

    val lidOpenProgress = remember { Animatable(0f) }
    val particleBurstProgress = remember { Animatable(0f) }
    val zoomScale = remember { Animatable(1f) }
    val screenFade = remember { Animatable(1f) }

    val transition = rememberInfiniteTransition(label = "giftFloat")
    val floatOffset by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    val glowAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    LaunchedEffect(isOpening) {
        if (isOpening) {
            if (reducedMotion) {
                lidOpenProgress.snapTo(1f)
                delay(250L)
                onGiftOpened()
            } else {
                // Step 1: Animate gift lid opening & release glowing particles
                launch {
                    lidOpenProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(650, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    delay(180L)
                    particleBurstProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(900, easing = FastOutSlowInEasing)
                    )
                }
                delay(520L)
                // Step 2: Zoom smoothly toward the glowing gift & transition to calendar
                launch {
                    zoomScale.animateTo(
                        targetValue = 2.4f,
                        animationSpec = tween(650, easing = FastOutSlowInEasing)
                    )
                }
                delay(260L)
                screenFade.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(380)
                )
                onGiftOpened()
            }
        }
    }

    val burstParticles = remember {
        val rng = Random(2026)
        List(28) {
            val angle = rng.nextDouble() * 2.0 * PI
            val speed = 0.55f + rng.nextFloat() * 0.75f
            val size = 5f + rng.nextFloat() * 9f
            val color = if (it % 2 == 0) ChampagneGold else SoftRose
            Triple(angle, speed, Pair(size, color))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(screenFade.value)
            .pinkMarbleSurface(seed = 20, intensity = 0.92f)
    ) {
        FloatingBokehParticles(reducedMotion = reducedMotion)
        SnowfallOverlay(enabled = snowfallEnabled, reducedMotion = reducedMotion)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "For Nicole",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepRose,
                    letterSpacing = androidx.compose.ui.unit.TextUnit(2.5f, androidx.compose.ui.unit.TextUnitType.Sp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.gift_intro_title),
                    style = MaterialTheme.typography.displayLarge,
                    color = EspressoRose,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.gift_intro_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = VelvetBerry.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }

            // 3D Pink Gift Box with animated lid & particle release
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .graphicsLayer {
                        scaleX = zoomScale.value
                        scaleY = zoomScale.value
                        translationY = if (reducedMotion || isOpening) 0f else floatOffset
                    },
                contentAlignment = Alignment.Center
            ) {
                // Soft glowing backdrop halo
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                ChampagneGold.copy(alpha = glowAlpha),
                                BlushPink.copy(alpha = glowAlpha * 0.45f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.56f
                        ),
                        radius = size.minDimension * 0.56f,
                        center = center
                    )

                    // Bursting particles when opened
                    val burst = particleBurstProgress.value
                    if (burst > 0f) {
                        burstParticles.forEach { (angle, speed, style) ->
                            val dist = burst * size.minDimension * 0.52f * speed
                            val px = center.x + (cos(angle) * dist).toFloat()
                            val py = center.y - 20f + (sin(angle) * dist).toFloat() - burst * 40f
                            val pAlpha = (1f - burst).coerceIn(0f, 1f)
                            drawCircle(
                                color = style.second.copy(alpha = pAlpha),
                                radius = style.first * (1f - burst * 0.3f),
                                center = Offset(px, py)
                            )
                        }
                    }

                    // 3D Box Base (front & right perspective bevel)
                    val boxLeft = size.width * 0.22f
                    val boxTop = size.height * 0.42f
                    val boxW = size.width * 0.52f
                    val boxH = size.height * 0.36f
                    val depthX = size.width * 0.08f
                    val depthY = size.height * 0.05f

                    // Drop shadow
                    drawOval(
                        color = VelvetBerry.copy(alpha = 0.16f),
                        topLeft = Offset(boxLeft - 6f, boxTop + boxH - 4f),
                        size = Size(boxW + depthX + 16f, 26f)
                    )

                    // Inner glow spilling out as lid opens
                    if (lidOpenProgress.value > 0f) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(
                                    ChampagneGold.copy(alpha = lidOpenProgress.value * 0.9f),
                                    Color.Transparent
                                )
                            ),
                            topLeft = Offset(boxLeft + 8f, boxTop - 40f * lidOpenProgress.value),
                            size = Size(boxW - 16f, 44f * lidOpenProgress.value)
                        )
                    }

                    // Side 3D face
                    val sidePath = Path().apply {
                        moveTo(boxLeft + boxW, boxTop)
                        lineTo(boxLeft + boxW + depthX, boxTop - depthY)
                        lineTo(boxLeft + boxW + depthX, boxTop + boxH - depthY)
                        lineTo(boxLeft + boxW, boxTop + boxH)
                        close()
                    }
                    drawPath(
                        path = sidePath,
                        brush = Brush.verticalGradient(listOf(MarbleVeinDeep, DeepRose.copy(alpha = 0.72f)))
                    )

                    // Front face
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            listOf(PastelPink, BlushPink),
                            start = Offset(boxLeft, boxTop),
                            end = Offset(boxLeft + boxW, boxTop + boxH)
                        ),
                        topLeft = Offset(boxLeft, boxTop),
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(10f, 10f)
                    )

                    // Vertical Rose-Gold Ribbon on front face
                    val ribbonW = boxW * 0.16f
                    drawRect(
                        brush = Brush.horizontalGradient(listOf(RoseGold, SoftGold, DeepGold)),
                        topLeft = Offset(boxLeft + (boxW - ribbonW) / 2f, boxTop),
                        size = Size(ribbonW, boxH)
                    )
                }

                // Animated 3D Gift Lid + Bow
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val open = lidOpenProgress.value
                            translationY = -open * 115f
                            translationX = open * 24f
                            rotationZ = -open * 16f
                            rotationX = open * 32f
                            cameraDistance = 12f * density
                        }
                ) {
                    val lidLeft = size.width * 0.19f
                    val lidTop = size.height * 0.34f
                    val lidW = size.width * 0.58f
                    val lidH = size.height * 0.11f
                    val depthX = size.width * 0.08f
                    val depthY = size.height * 0.05f

                    // Lid top face (3D perspective)
                    val lidTopPath = Path().apply {
                        moveTo(lidLeft, lidTop)
                        lineTo(lidLeft + depthX, lidTop - depthY)
                        lineTo(lidLeft + lidW + depthX, lidTop - depthY)
                        lineTo(lidLeft + lidW, lidTop)
                        close()
                    }
                    drawPath(
                        path = lidTopPath,
                        brush = Brush.linearGradient(listOf(CreamPaper, PastelPink))
                    )

                    // Lid right side face
                    val lidSidePath = Path().apply {
                        moveTo(lidLeft + lidW, lidTop)
                        lineTo(lidLeft + lidW + depthX, lidTop - depthY)
                        lineTo(lidLeft + lidW + depthX, lidTop + lidH - depthY)
                        lineTo(lidLeft + lidW, lidTop + lidH)
                        close()
                    }
                    drawPath(path = lidSidePath, color = DeepRose)

                    // Lid front face
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(SoftRose, DeepRose)),
                        topLeft = Offset(lidLeft, lidTop),
                        size = Size(lidW, lidH),
                        cornerRadius = CornerRadius(10f, 10f)
                    )

                    // Ribbon across lid
                    val ribbonW = lidW * 0.15f
                    drawRect(
                        brush = Brush.horizontalGradient(listOf(RoseGold, SoftGold, DeepGold)),
                        topLeft = Offset(lidLeft + (lidW - ribbonW) / 2f, lidTop),
                        size = Size(ribbonW, lidH)
                    )

                    // Sculpted Rose-Gold Bow on top
                    val bowCenter = Offset(lidLeft + lidW * 0.54f, lidTop - depthY * 0.55f)
                    val leftLoop = Path().apply {
                        moveTo(bowCenter.x, bowCenter.y)
                        cubicTo(
                            bowCenter.x - 42f, bowCenter.y - 36f,
                            bowCenter.x - 56f, bowCenter.y + 8f,
                            bowCenter.x - 4f, bowCenter.y + 4f
                        )
                        close()
                    }
                    val rightLoop = Path().apply {
                        moveTo(bowCenter.x, bowCenter.y)
                        cubicTo(
                            bowCenter.x + 42f, bowCenter.y - 36f,
                            bowCenter.x + 56f, bowCenter.y + 8f,
                            bowCenter.x + 4f, bowCenter.y + 4f
                        )
                        close()
                    }
                    drawPath(leftLoop, brush = Brush.linearGradient(listOf(ChampagneGold, RoseGold)))
                    drawPath(rightLoop, brush = Brush.linearGradient(listOf(ChampagneGold, RoseGold)))
                    drawCircle(color = DeepGold, radius = 9f, center = bowCenter)
                }
            }

            Button(
                onClick = { if (!isOpening) isOpening = true },
                enabled = !isOpening,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    disabledContainerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .height(58.dp)
                    .background(
                        brush = Brush.horizontalGradient(listOf(SoftRose, DeepRose)),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .testTag("open_gift_button")
            ) {
                Text(
                    text = if (isOpening) "Opening..." else stringResource(R.string.gift_intro_button),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
