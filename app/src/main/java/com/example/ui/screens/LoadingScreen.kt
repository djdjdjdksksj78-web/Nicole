package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.components.FloatingBokehParticles
import com.example.ui.components.pinkMarbleSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamPaper
import com.example.ui.theme.DeepRose
import com.example.ui.theme.RoseGold
import com.example.ui.theme.SoftRose
import com.example.ui.theme.VelvetBerry

@Composable
fun LoadingScreen() {
    val transition = rememberInfiniteTransition(label = "loadingPulse")
    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pinkMarbleSurface(seed = 28, intensity = 0.85f)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        FloatingBokehParticles(reducedMotion = false)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .scale(scale)
                    .shadow(16.dp, CircleShape, ambientColor = DeepRose, spotColor = DeepRose)
                    .background(
                        brush = Brush.linearGradient(listOf(CreamPaper, ChampagneGold)),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = "Loading gift",
                    tint = DeepRose,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Nicole's Advent",
                style = MaterialTheme.typography.headlineMedium,
                color = VelvetBerry
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Unwrapping your keepsake...",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftRose.copy(alpha = 0.9f)
            )
        }
    }
}
