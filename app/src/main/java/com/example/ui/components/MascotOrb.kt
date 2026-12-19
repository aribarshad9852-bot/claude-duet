package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MascotMood
import com.example.ui.theme.DuetTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/**
 * Upgraded signature Claude Duet terracotta orb with ambient radial warmth, haptics,
 * and 5 expressive animated states (IDLE, THINKING, SPEAKING, PLAYFUL, HAPPY).
 */
@Composable
fun MascotOrb(
    mood: MascotMood,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    showStatusLabel: Boolean = true,
    showHalo: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val colors = DuetTheme.colors
    val haptic = LocalHapticFeedback.current
    var tappedBounce by remember { mutableStateOf(false) }

    LaunchedEffect(tappedBounce) {
        if (tappedBounce) {
            delay(240)
            tappedBounce = false
        }
    }

    val scale by animateFloatAsState(
        targetValue = when {
            tappedBounce -> 0.89f
            mood == MascotMood.SPEAKING -> 1.05f
            mood == MascotMood.HAPPY -> 1.06f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "mascot_scale",
    )

    val discScale by animateFloatAsState(
        targetValue = if (mood == MascotMood.THINKING) 0.0f else 1.0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "disc_morph",
    )

    val orbBgColor by animateColorAsState(
        targetValue = colors.mascotOrbBg,
        animationSpec = tween(300),
        label = "orb_bg",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "mascot_wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mood) {
                    MascotMood.THINKING -> 1600
                    MascotMood.SPEAKING -> 900
                    MascotMood.PLAYFUL -> 750
                    MascotMood.HAPPY -> 1200
                    MascotMood.IDLE -> 3600
                },
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )

    val breath by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val clickableModifier = if (onClick != null) {
            Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    tappedBounce = true
                    onClick()
                },
            )
        } else {
            Modifier
        }

        Box(contentAlignment = Alignment.Center) {
            // Subtle warm radial atmosphere behind orb
            if (showHalo) {
                val glowAlpha = when (mood) {
                    MascotMood.THINKING -> 0.24f
                    MascotMood.SPEAKING -> 0.28f
                    MascotMood.HAPPY -> 0.26f
                    else -> if (colors.isDark) 0.14f else 0.09f
                }
                Box(
                    modifier = Modifier
                        .size(size * 1.42f)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    colors.accent.copy(alpha = glowAlpha),
                                    Color.Transparent,
                                ),
                            ),
                            shape = CircleShape,
                        ),
                )
            }

            Box(
                modifier = Modifier
                    .size(size)
                    .scale(scale)
                    .then(
                        if (!colors.isDark) {
                            Modifier.shadow(
                                elevation = 10.dp,
                                shape = CircleShape,
                                ambientColor = Color.Black.copy(alpha = 0.08f),
                                spotColor = Color.Black.copy(alpha = 0.08f),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(CircleShape)
                    .background(orbBgColor)
                    .border(
                        width = if (mood == MascotMood.HAPPY) 1.5.dp else 1.dp,
                        color = when {
                            mood == MascotMood.HAPPY -> colors.accent.copy(alpha = 0.7f)
                            colors.isDark -> colors.border.copy(alpha = 0.65f)
                            else -> colors.border
                        },
                        shape = CircleShape,
                    )
                    .then(clickableModifier)
                    .semantics { contentDescription = "Claude Duet companion" }
                    .testTag("mascot_orb"),
                contentAlignment = Alignment.Center,
            ) {
                val accentColor = colors.accent
                val waveColor = colors.mascotWaveColor
                val ribbonWhite = if (colors.isDark) Color(0xFFFAF9F5) else Color(0xFF1A1918)

                Canvas(modifier = Modifier.size(size)) {
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val orbR = this.size.minDimension / 2f
                    val discR = orbR * 0.44f

                    if (discScale > 0.05f) {
                        // Terracotta solid disc
                        drawCircle(
                            color = accentColor,
                            radius = discR * discScale,
                            center = Offset(cx, cy),
                        )

                        val waveWidth = discR * 2.55f
                        val startX = cx - waveWidth / 2f
                        val steps = 42
                        val path = Path()

                        if (mood == MascotMood.HAPPY) {
                            // Joyful smiling upward curve + subtle pulse
                            val amp = discR * (0.28f + 0.05f * sin(phase))
                            for (i in 0..steps) {
                                val t = i.toFloat() / steps
                                val x = startX + t * waveWidth
                                val u = (t - 0.5f) * 2f
                                val y = cy + (1f - u * u) * amp * 0.9f - amp * 0.25f
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                        } else {
                            val amp = when (mood) {
                                MascotMood.SPEAKING -> discR * 0.42f
                                MascotMood.PLAYFUL -> discR * 0.38f
                                else -> discR * (0.25f + 0.03f * breath)
                            }
                            for (i in 0..steps) {
                                val t = i.toFloat() / steps
                                val x = startX + t * waveWidth
                                val angle = when (mood) {
                                    MascotMood.SPEAKING -> (t * 2.8f * PI.toFloat()) - phase * 1.8f
                                    MascotMood.PLAYFUL -> (t * 2.2f * PI.toFloat()) - phase * 2f
                                    else -> (t * 1.85f * PI.toFloat()) + 0.35f + sin(phase) * 0.22f
                                }
                                val envelope = sin(t * PI.toFloat()).coerceIn(0.15f, 1f)
                                val y = cy + sin(angle) * amp * if (mood == MascotMood.IDLE) 1f else envelope
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                        }

                        drawPath(
                            path = path,
                            color = waveColor,
                            style = Stroke(
                                width = (discR * 0.22f).coerceAtLeast(3.5f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    } else {
                        // THINKING state: Coiled double-loop ribbon animation
                        val loopCount = 2
                        val spanW = orbR * 1.25f
                        val loopR = orbR * 0.21f
                        val path = Path()
                        val totalSteps = 80
                        for (i in 0..totalSteps) {
                            val t = i.toFloat() / totalSteps
                            val baseU = (t - 0.5f) * 2f
                            val theta = t * loopCount * 2f * PI.toFloat() - phase
                            val x = cx + baseU * (spanW * 0.44f) + cos(theta) * loopR * 0.68f
                            val y = cy + sin(theta) * loopR * 1.05f + sin(t * PI.toFloat() * 2f + phase) * orbR * 0.08f
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }

                        drawPath(
                            path = path,
                            color = accentColor,
                            style = Stroke(
                                width = (orbR * 0.14f).coerceAtLeast(4f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )

                        val innerPath = Path()
                        for (i in 0..totalSteps) {
                            val t = i.toFloat() / totalSteps
                            val baseU = (t - 0.5f) * 2f
                            val theta = t * loopCount * 2f * PI.toFloat() - phase + 0.85f
                            val x = cx + baseU * (spanW * 0.42f) + cos(theta) * loopR * 0.58f
                            val y = cy + sin(theta) * loopR * 0.90f
                            if (i == 0) innerPath.moveTo(x, y) else innerPath.lineTo(x, y)
                        }
                        drawPath(
                            path = innerPath,
                            color = ribbonWhite,
                            style = Stroke(
                                width = (orbR * 0.065f).coerceAtLeast(2f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }
                }
            }
        }

        if (showStatusLabel) {
            AnimatedVisibility(
                visible = mood == MascotMood.THINKING,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(180)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Thinking it through",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                        color = colors.textPrimary.copy(alpha = 0.92f),
                    )
                }
            }
        }
    }
}

@Composable
fun MascotMiniIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    val colors = DuetTheme.colors
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension / 2f
        drawCircle(color = colors.accent, radius = r, center = Offset(cx, cy))
        val path = Path().apply {
            moveTo(cx - r * 1.05f, cy + r * 0.12f)
            cubicTo(
                cx - r * 0.35f, cy - r * 0.52f,
                cx + r * 0.35f, cy + r * 0.52f,
                cx + r * 1.05f, cy - r * 0.12f,
            )
        }
        drawPath(
            path = path,
            color = if (colors.isDark) Color(0xFF141413) else Color(0xFFF6F5F0),
            style = Stroke(width = (r * 0.28f).coerceAtLeast(2f), cap = StrokeCap.Round),
        )
    }
}
