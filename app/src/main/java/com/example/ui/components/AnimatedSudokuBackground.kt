package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.localization.formatDigit
import com.example.ui.theme.LocalNumberStyle
import com.example.ui.theme.numberFontFamily
import kotlin.math.PI
import kotlin.math.sin

private data class FloatingDigit(
    val digit: Int,
    val xFraction: Float,
    val yFraction: Float,
    val speedFactor: Float,
    val phase: Float,
    val sizeSp: Float
)

@Composable
fun AnimatedSudokuBackground(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val background = MaterialTheme.colorScheme.background
    val numberStyle = LocalNumberStyle.current
    val textMeasurer = rememberTextMeasurer()

    val infiniteTransition = rememberInfiniteTransition(label = "bg_float")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_progress"
    )

    val glyphs = remember {
        listOf(
            FloatingDigit(9, 0.12f, 0.14f, 1.0f, 0.1f, 38f),
            FloatingDigit(4, 0.84f, 0.18f, 1.3f, 1.2f, 30f),
            FloatingDigit(7, 0.22f, 0.42f, 0.9f, 2.4f, 28f),
            FloatingDigit(1, 0.78f, 0.52f, 1.1f, 3.1f, 44f),
            FloatingDigit(5, 0.14f, 0.76f, 1.2f, 4.0f, 34f),
            FloatingDigit(8, 0.86f, 0.84f, 0.8f, 5.2f, 32f),
            FloatingDigit(3, 0.50f, 0.28f, 1.4f, 1.9f, 24f),
            FloatingDigit(6, 0.48f, 0.70f, 1.0f, 3.8f, 26f)
        )
    }

    val digitFont = numberFontFamily(numberStyle)

    Canvas(modifier = modifier.fillMaxSize()) {
        // Soft atmospheric gradient wash
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    primary.copy(alpha = 0.08f),
                    secondary.copy(alpha = 0.04f),
                    background
                ),
                center = Offset(size.width * 0.5f, size.height * 0.22f),
                radius = size.maxDimension * 0.78f
            )
        )

        // Subtle calm architectural grid lines
        val step = size.width / 6f
        val lineColor = primary.copy(alpha = 0.045f)
        for (i in 1..5) {
            val x = step * i
            drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f)
        }
        val rowStep = size.height / 9f
        for (j in 1..8) {
            val y = rowStep * j
            drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
        }

        // Floating translucent digits
        val angleBase = progress * 2f * PI.toFloat()
        for (g in glyphs) {
            val dy = sin(angleBase * g.speedFactor + g.phase) * 18f
            val dx = sin(angleBase * g.speedFactor + g.phase + 1.2f) * 8f
            val label = formatDigit(g.digit, numberStyle)
            val measured = textMeasurer.measure(
                text = label,
                style = TextStyle(
                    fontFamily = digitFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = g.sizeSp.sp
                )
            )
            drawText(
                textLayoutResult = measured,
                color = primary.copy(alpha = 0.075f),
                topLeft = Offset(
                    x = (g.xFraction * size.width) - (measured.size.width / 2f) + dx,
                    y = (g.yFraction * size.height) - (measured.size.height / 2f) + dy
                )
            )
        }
    }
}
