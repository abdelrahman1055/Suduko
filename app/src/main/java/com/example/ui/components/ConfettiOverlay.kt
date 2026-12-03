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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val xStart: Float,
    val yOffset: Float,
    val speed: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val sizeDp: Float,
    val color: Color,
    val rotationSpeed: Float
)

@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val particles = remember {
        val rng = Random(42)
        val palette = listOf(
            Color(0xFF0F6B4E),
            Color(0xFFF5B041),
            Color(0xFF2980B9),
            Color(0xFFE74C3C),
            Color(0xFF9B59B6),
            Color(0xFF2ECC71)
        )
        List(56) {
            ConfettiParticle(
                xStart = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.7f + rng.nextFloat() * 0.9f,
                swayAmp = 14f + rng.nextFloat() * 24f,
                swayFreq = 2f + rng.nextFloat() * 4f,
                sizeDp = 6f + rng.nextFloat() * 7f,
                color = palette[rng.nextInt(palette.size)],
                rotationSpeed = (rng.nextFloat() - 0.5f) * 360f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_t"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        for (p in particles) {
            val yNorm = (p.yOffset + time * p.speed) % 1.15f - 0.08f
            val x = p.xStart * size.width + sin(time * p.swayFreq * 6.28f) * p.swayAmp
            val y = yNorm * size.height
            val px = p.sizeDp * density
            rotate(degrees = time * p.rotationSpeed, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color.copy(alpha = 0.88f),
                    topLeft = Offset(x - px / 2f, y - px / 4f),
                    size = Size(px, px * 0.6f)
                )
            }
        }
    }
}
