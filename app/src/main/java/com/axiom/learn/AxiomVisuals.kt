package com.axiom.learn

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

internal enum class AxiomMascotMood { HAPPY, THINKING, CELEBRATE }

internal var AxiomAnimationsEnabled by androidx.compose.runtime.mutableStateOf(true)

/** Illustrated Axiom companions with breathing, floating, tilt and sparkle animation. */
@Composable
internal fun AxiomMascot(
    modifier: Modifier = Modifier,
    owl: Boolean = false,
    orbit: Boolean = false,
    mood: AxiomMascotMood = AxiomMascotMood.HAPPY,
    animationsEnabled: Boolean = AxiomAnimationsEnabled
) {
    val resource = when {
        orbit -> R.drawable.mascot_orbit
        owl && mood == AxiomMascotMood.CELEBRATE -> R.drawable.mascot_nova_celebrate
        owl -> R.drawable.mascot_nova
        mood == AxiomMascotMood.THINKING -> R.drawable.mascot_finn_thinking
        else -> R.drawable.mascot_finn
    }
    val transition = rememberInfiniteTransition(label = "axiom-companion")
    val bob by transition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(tween(1450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "companion-float"
    )
    val tilt by transition.animateFloat(
        initialValue = -1.7f,
        targetValue = 1.7f,
        animationSpec = infiniteRepeatable(tween(2300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "companion-tilt"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1050, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sparkle-pulse"
    )
    val tint = when {
        orbit -> Color(0xFF9677E8)
        owl -> Color(0xFF45A5D3)
        else -> Color(0xFFE87535)
    }

    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = minOf(size.width, size.height) * 0.39f
            drawCircle(
                color = tint.copy(alpha = if (animationsEnabled) 0.10f else 0.06f),
                radius = radius,
                center = Offset(size.width * 0.5f, size.height * 0.54f)
            )
            if (animationsEnabled) {
                val points = listOf(
                    Offset(size.width * 0.19f, size.height * 0.24f),
                    Offset(size.width * 0.81f, size.height * 0.34f),
                    Offset(size.width * 0.76f, size.height * 0.76f)
                )
                points.forEachIndexed { index, point ->
                    val scale = if (index == 1) pulse else 1.15f - pulse * 0.15f
                    drawCircle(Color(0xFFFFD166).copy(alpha = 0.82f), 2.2.dp.toPx() * scale, point)
                    drawLine(
                        Color(0xFFFFD166).copy(alpha = 0.75f),
                        point - Offset(5.dp.toPx() * scale, 0f),
                        point + Offset(5.dp.toPx() * scale, 0f),
                        strokeWidth = 1.1.dp.toPx()
                    )
                    drawLine(
                        Color(0xFFFFD166).copy(alpha = 0.75f),
                        point - Offset(0f, 5.dp.toPx() * scale),
                        point + Offset(0f, 5.dp.toPx() * scale),
                        strokeWidth = 1.1.dp.toPx()
                    )
                }
            }
        }
        Image(
            painter = painterResource(resource),
            contentDescription = when {
                orbit -> "Orbit, Axiom robot companion"
                owl -> "Nova, Axiom owl companion"
                else -> "Finn, Axiom fox companion"
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = if (animationsEnabled) bob.dp.toPx() else 0f
                    rotationZ = if (animationsEnabled) tilt else 0f
                    val breathing = if (animationsEnabled) 1f + (pulse - 0.82f) * 0.035f else 1f
                    scaleX = breathing
                    scaleY = breathing
                },
            contentScale = ContentScale.Fit
        )
    }
}
