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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

internal enum class AxiomHeroMood { HAPPY, THINKING, CELEBRATE }

internal var AxiomAnimationsEnabled by androidx.compose.runtime.mutableStateOf(true)

/** Shared Axiom anime characters. The left crop is Alex; the right crop is Rina. */
@Composable
internal fun AxiomHero(
    modifier: Modifier = Modifier,
    female: Boolean = false,
    mood: AxiomHeroMood = AxiomHeroMood.HAPPY,
    animationsEnabled: Boolean = AxiomAnimationsEnabled
) {
    val transition = rememberInfiniteTransition(label = "axiom-hero")
    val bob by if (animationsEnabled) {
        transition.animateFloat(
            initialValue = -2.5f,
            targetValue = if (mood == AxiomHeroMood.CELEBRATE) 4.5f else 2.5f,
            animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "hero-float"
        )
    } else remember { androidx.compose.runtime.mutableStateOf(0f) }
    val tilt by if (animationsEnabled) {
        transition.animateFloat(
            initialValue = -1.1f,
            targetValue = 1.1f,
            animationSpec = infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "hero-tilt"
        )
    } else remember { androidx.compose.runtime.mutableStateOf(0f) }
    val glow by if (animationsEnabled) {
        transition.animateFloat(
            initialValue = 0.10f,
            targetValue = 0.24f,
            animationSpec = infiniteRepeatable(tween(1250), RepeatMode.Reverse),
            label = "hero-glow"
        )
    } else remember { androidx.compose.runtime.mutableStateOf(0.14f) }

    Box(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF17102F))
    ) {
        Image(
            painter = painterResource(R.drawable.axiom_heroes),
            contentDescription = if (female) "Rina, Axiom companion" else "Alex, Axiom companion",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = bob.dp.toPx()
                    rotationZ = if (animationsEnabled) tilt else 0f
                    scaleX = if (animationsEnabled) 1.025f else 1f
                    scaleY = if (animationsEnabled) 1.025f else 1f
                },
            contentScale = ContentScale.Crop,
            alignment = if (female) Alignment.CenterEnd else Alignment.CenterStart
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF25104E).copy(alpha = glow),
                            Color.Transparent,
                            Color(0xFF090817).copy(alpha = 0.24f)
                        )
                    )
                )
        )
        if (animationsEnabled) {
            Canvas(Modifier.fillMaxSize()) {
                val sparkles = listOf(
                    Offset(size.width * 0.12f, size.height * 0.19f),
                    Offset(size.width * 0.82f, size.height * 0.22f),
                    Offset(size.width * 0.68f, size.height * 0.79f)
                )
                sparkles.forEachIndexed { index, point ->
                    val pulse = 0.65f + glow * (if (index == 1) 2.5f else 1.5f)
                    drawCircle(Color(0xFFB88CFF).copy(alpha = 0.72f), 2.dp.toPx() * pulse, point)
                    drawLine(Color(0xFFB88CFF).copy(alpha = 0.48f), point - Offset(5.dp.toPx(), 0f), point + Offset(5.dp.toPx(), 0f), 1.dp.toPx())
                    drawLine(Color(0xFFB88CFF).copy(alpha = 0.48f), point - Offset(0f, 5.dp.toPx()), point + Offset(0f, 5.dp.toPx()), 1.dp.toPx())
                }
            }
        }
    }
}

/** Compact circular or square avatar crop for profile and account surfaces. */
@Composable
internal fun AxiomHeroAvatar(
    modifier: Modifier = Modifier,
    female: Boolean = false,
    animationsEnabled: Boolean = AxiomAnimationsEnabled
) {
    Image(
        painter = painterResource(
            if (female) R.drawable.axiom_avatar_rina else R.drawable.axiom_avatar_alex
        ),
        contentDescription = if (female) "Rina, Axiom profile avatar" else "Alex, Axiom profile avatar",
        modifier = modifier
            .clip(CircleShape)
            .graphicsLayer {
                val pulse = if (animationsEnabled) 1.012f else 1f
                scaleX = pulse
                scaleY = pulse
            },
        contentScale = ContentScale.Crop
    )
}

/** Ambient orbit decoration retained as an abstract visual, not a character. */
@Composable
internal fun AxiomOrbitBackdrop(
    modifier: Modifier = Modifier,
    animationsEnabled: Boolean = AxiomAnimationsEnabled
) {
    val transition = rememberInfiniteTransition(label = "axiom-orbit-backdrop")
    val phase by if (animationsEnabled) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing), RepeatMode.Restart),
            label = "orbit-phase"
        )
    } else remember { androidx.compose.runtime.mutableStateOf(28f) }

    Canvas(modifier) {
        val center = Offset(size.width * 0.84f, size.height * 0.52f)
        val radius = minOf(size.width, size.height) * 0.39f
        drawCircle(
            color = Color(0xFFB58BFF).copy(alpha = 0.17f),
            radius = radius,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2.dp.toPx())
        )
        drawCircle(
            color = Color(0xFF6A4BC4).copy(alpha = 0.15f),
            radius = radius * 0.68f,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
        )
        val angle = Math.toRadians(phase.toDouble())
        val satellite = Offset(
            center.x + kotlin.math.cos(angle).toFloat() * radius,
            center.y + kotlin.math.sin(angle).toFloat() * radius * 0.52f
        )
        drawCircle(Color(0xFFFFC56C).copy(alpha = 0.9f), 4.dp.toPx(), satellite)
        drawCircle(Color.White.copy(alpha = 0.08f), radius * 0.25f, center + Offset(-radius * 0.25f, -radius * 0.16f))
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
            animationSpec = infiniteRepeatable(tween(1700, easing = LinearEasing), RepeatMode.Restart),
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
