package com.axiom.learn

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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
    val bob by if (animationsEnabled) {
        transition.animateFloat(
            initialValue = if (mood == AxiomMascotMood.CELEBRATE) -5f else -3.5f,
            targetValue = if (mood == AxiomMascotMood.CELEBRATE) 5f else 3.5f,
            animationSpec = infiniteRepeatable(tween(1450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "companion-float"
        )
    } else remember { androidx.compose.runtime.mutableStateOf(0f) }
    val tilt by if (animationsEnabled) {
        transition.animateFloat(
            initialValue = -1.7f,
            targetValue = 1.7f,
            animationSpec = infiniteRepeatable(tween(2300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "companion-tilt"
        )
    } else remember { androidx.compose.runtime.mutableStateOf(0f) }
    val pulse by if (animationsEnabled) {
        transition.animateFloat(
            initialValue = 0.82f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1050, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "sparkle-pulse"
        )
    } else remember { androidx.compose.runtime.mutableStateOf(0.91f) }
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
        AnimatedContent(
            targetState = resource,
            transitionSpec = {
                (fadeIn(tween(if (animationsEnabled) 260 else 0)) + scaleIn(initialScale = 0.92f, animationSpec = tween(if (animationsEnabled) 260 else 0))) togetherWith
                    (fadeOut(tween(if (animationsEnabled) 180 else 0)) + scaleOut(targetScale = 1.02f, animationSpec = tween(if (animationsEnabled) 180 else 0)))
            },
            label = "companion-mood-transition"
        ) { imageResource ->
            Image(
                painter = painterResource(imageResource),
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
}

/** Animated orbital illustration used behind the main learning hub cards. */
@Composable
internal fun AxiomOrbitBackdrop(
    modifier: Modifier = Modifier,
    animationsEnabled: Boolean = AxiomAnimationsEnabled
) {
    val transition = rememberInfiniteTransition(label = "axiom-orbit-backdrop")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24_000, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "orbit-phase"
    )
    Canvas(modifier) {
        val center = Offset(size.width * 0.84f, size.height * 0.52f)
        val radius = minOf(size.width, size.height) * 0.39f
        drawCircle(
            color = Color(0xFFB5E9E3).copy(alpha = 0.16f),
            radius = radius,
            center = center,
            style = Stroke(width = 1.2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 8.dp.toPx())))
        )
        drawCircle(
            color = Color(0xFFB5E9E3).copy(alpha = 0.10f),
            radius = radius * 0.68f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        val angle = Math.toRadians(if (animationsEnabled) phase.toDouble() else 28.0)
        val satellite = Offset(
            center.x + kotlin.math.cos(angle).toFloat() * radius,
            center.y + kotlin.math.sin(angle).toFloat() * radius * 0.52f
        )
        drawCircle(Color(0xFFFFD166).copy(alpha = 0.9f), 4.dp.toPx(), satellite)
        drawCircle(Color.White.copy(alpha = 0.10f), radius * 0.25f, center + Offset(-radius * 0.25f, -radius * 0.16f))
        val star = Offset(size.width * 0.67f, size.height * 0.18f)
        drawLine(Color(0xFFFFD166).copy(alpha = .72f), star + Offset(-5.dp.toPx(), 0f), star + Offset(5.dp.toPx(), 0f), 1.4.dp.toPx())
        drawLine(Color(0xFFFFD166).copy(alpha = .72f), star + Offset(0f, -5.dp.toPx()), star + Offset(0f, 5.dp.toPx()), 1.4.dp.toPx())
    }
}


/** Lightweight reward particles for lesson completion and achievement moments. */
@Composable
internal fun AxiomConfetti(
    modifier: Modifier = Modifier,
    animationsEnabled: Boolean = AxiomAnimationsEnabled
) {
    val transition = rememberInfiniteTransition(label = "axiom-confetti")
    val phase by if (animationsEnabled) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                tween(1700, easing = LinearEasing),
                RepeatMode.Restart
            ),
            label = "confetti-fall"
        )
    } else remember { androidx.compose.runtime.mutableStateOf(0.18f) }

    Canvas(modifier) {
        val colors = listOf(
            Color(0xFF58CC02),
            Color(0xFF28A9E8),
            Color(0xFFFFA52E),
            Color(0xFF9B7CF5),
            Color(0xFFFF6B8A)
        )
        for (index in 0 until 22) {
            val seed = (index * 37 % 100) / 100f
            val offset = (index * 19 % 100) / 100f
            val progress = if (animationsEnabled) (phase + offset) % 1f else seed
            val x = size.width * seed + kotlin.math.sin((phase + offset) * 6.28318f).toFloat() * size.width * 0.025f
            val y = size.height * progress
            val radius = (2.2f + (index % 3) * 1.1f).dp.toPx()
            drawCircle(
                color = colors[index % colors.size].copy(alpha = if (animationsEnabled) 0.9f else 0.45f),
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}
