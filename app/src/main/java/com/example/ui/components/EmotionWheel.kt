package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.EmotionType
import com.example.model.FloatingScoreEvent
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.FeedbackSuccessText
import com.example.ui.theme.HubGlowDeep
import com.example.ui.theme.HubGlowLight
import com.example.ui.theme.HubGlowMid
import com.example.ui.theme.SoftWhite
import com.example.viewmodel.EmotionWheelViewModel
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private val WheelSpinEasing = CubicBezierEasing(0.15f, 0.88f, 0.28f, 1.03f)

@Composable
fun EmotionWheel(
    targetAngle: Float,
    spinSequenceId: Int,
    canSpin: Boolean,
    canPickEmotion: Boolean,
    highlightedCorrectEmotion: EmotionType?,
    shakingWrongEmotion: EmotionType?,
    wrongShakeCounter: Int,
    floatingScoreEvent: FloatingScoreEvent?,
    onSpinClick: () -> Unit,
    onSliceSelected: (EmotionType) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val wheelRotation = remember { Animatable(0f) }
    val shakeOffsetPx = remember { Animatable(0f) }
    val correctPulse = remember { Animatable(1f) }
    val floatingProgress = remember { Animatable(1f) }

    // Spin smoothly whenever spinSequenceId increments
    LaunchedEffect(spinSequenceId) {
        if (spinSequenceId > 0) {
            wheelRotation.animateTo(
                targetValue = targetAngle,
                animationSpec = tween(
                    durationMillis = EmotionWheelViewModel.SPIN_DURATION_MS.toInt(),
                    easing = WheelSpinEasing
                )
            )
        }
    }

    // Gentle shake on wrong answer
    LaunchedEffect(wrongShakeCounter) {
        if (wrongShakeCounter > 0) {
            shakeOffsetPx.snapTo(0f)
            shakeOffsetPx.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 360
                    (-14f) at 60
                    14f at 130
                    (-9f) at 200
                    9f at 270
                    0f at 360
                }
            )
        }
    }

    // Celebratory pulse on correct slice
    LaunchedEffect(highlightedCorrectEmotion) {
        if (highlightedCorrectEmotion != null) {
            correctPulse.snapTo(1f)
            correctPulse.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = 700
                    1.07f at 175
                    0.99f at 350
                    1.05f at 525
                    1f at 700
                }
            )
        }
    }

    // Floating +10 Puan! animation
    LaunchedEffect(floatingScoreEvent?.id) {
        if (floatingScoreEvent != null) {
            floatingProgress.snapTo(0f)
            floatingProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )
        }
    }

    // Gentle idle breathing for the center hub when ready to spin
    val idleTransition = rememberInfiniteTransition(label = "hub_idle")
    val hubPulseScale by idleTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (canSpin) 1.07f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hub_scale"
    )

    val wheelCd = stringResource(R.string.cd_wheel_graphic)

    BoxWithConstraints(
        modifier = modifier
            .offset { IntOffset(shakeOffsetPx.value.roundToInt(), 0) }
            .semantics { contentDescription = wheelCd },
        contentAlignment = Alignment.Center
    ) {
        val stageSizeDp = minOf(maxWidth, maxHeight)
        val density = LocalDensity.current
        val stagePx = with(density) { stageSizeDp.toPx() }
        val wheelRadiusPx = stagePx * 0.405f
        val innerHubRadiusPx = wheelRadiusPx * 0.30f
        val avatarSizeDp = (stageSizeDp * 0.185f).coerceIn(48.dp, 74.dp)
        val hubSizeDp = (stageSizeDp * 0.22f).coerceIn(58.dp, 86.dp)
        val labelFontSp = (stageSizeDp.value * 0.041f).coerceIn(11.5f, 17f).sp

        val currentAngle = wheelRotation.value
        val centerX = stagePx / 2f
        val centerY = stagePx / 2f

        Box(
            modifier = Modifier
                .size(stageSizeDp)
                .testTag("emotion_wheel_canvas")
                .pointerInput(canPickEmotion) {
                    detectTapGestures { tapOffset ->
                        if (!canPickEmotion) return@detectTapGestures
                        val dx = tapOffset.x - centerX
                        val dy = tapOffset.y - centerY
                        val dist = hypot(dx, dy)
                        if (dist in innerHubRadiusPx..(wheelRadiusPx * 1.15f)) {
                            val tapAngleDeg = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
                            val unrotatedAngle = tapAngleDeg - wheelRotation.value
                            val tappedEmotion = EmotionType.fromUnrotatedAngle(unrotatedAngle)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSliceSelected(tappedEmotion)
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Wheel Slices Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseRadius = wheelRadiusPx

                // Warm outer drop shadow
                drawCircle(
                    color = Color(0xFF4A3420).copy(alpha = 0.14f),
                    radius = baseRadius + 6.dp.toPx(),
                    center = Offset(center.x, center.y + 6.dp.toPx())
                )

                // White rim ring behind slices
                drawCircle(
                    color = SoftWhite,
                    radius = baseRadius + 4.dp.toPx(),
                    center = center
                )

                EmotionType.entries.forEach { emotion ->
                    val isCorrect = highlightedCorrectEmotion == emotion
                    val isWrong = shakingWrongEmotion == emotion && shakeOffsetPx.value != 0f
                    val sliceRadius = if (isCorrect) baseRadius * correctPulse.value else baseRadius
                    val topLeft = Offset(center.x - sliceRadius, center.y - sliceRadius)
                    val arcSize = Size(sliceRadius * 2f, sliceRadius * 2f)
                    val startAngle = emotion.startAngleDeg + currentAngle

                    drawArc(
                        color = if (isWrong) emotion.sliceColor.copy(alpha = 0.72f) else emotion.sliceColor,
                        startAngle = startAngle,
                        sweepAngle = EmotionType.SWEEP_ANGLE_DEG,
                        useCenter = true,
                        topLeft = topLeft,
                        size = arcSize
                    )

                    // Subtle white slice divider & rim highlight
                    drawArc(
                        color = SoftWhite.copy(alpha = 0.85f),
                        startAngle = startAngle,
                        sweepAngle = EmotionType.SWEEP_ANGLE_DEG,
                        useCenter = true,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // Celebratory glowing ring on correct slice
                    if (isCorrect) {
                        drawArc(
                            color = SoftWhite,
                            startAngle = startAngle,
                            sweepAngle = EmotionType.SWEEP_ANGLE_DEG,
                            useCenter = true,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = 5.5.dp.toPx())
                        )
                    }
                }

                // Subtle glossy sheen near top half of wheel
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SoftWhite.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(center.x - baseRadius * 0.25f, center.y - baseRadius * 0.35f),
                        radius = baseRadius * 0.9f
                    ),
                    radius = baseRadius,
                    center = center
                )
            }

            // Upright Emotion Labels inside each slice (orbit with wheel while staying 0 deg upright)
            EmotionType.entries.forEach { emotion ->
                val rad = Math.toRadians((emotion.centerAngleDeg + currentAngle).toDouble())
                val labelRadius = wheelRadiusPx * 0.57f
                val dx = (cos(rad) * labelRadius).roundToInt()
                val dy = (sin(rad) * labelRadius).roundToInt()

                Text(
                    text = stringResource(emotion.labelRes),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = labelFontSp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = EspressoInk.copy(alpha = 0.88f),
                    maxLines = 1,
                    modifier = Modifier.offset { IntOffset(dx, dy) }
                )
            }

            // Upright Character Portraits around outer rim (orbit with wheel while staying 0 deg upright)
            EmotionType.entries.forEach { emotion ->
                val rad = Math.toRadians((emotion.centerAngleDeg + currentAngle).toDouble())
                val isCorrect = highlightedCorrectEmotion == emotion
                val avatarRadius = wheelRadiusPx * (if (isCorrect) 0.99f else 0.95f)
                val dx = (cos(rad) * avatarRadius).roundToInt()
                val dy = (sin(rad) * avatarRadius).roundToInt()

                EmotionCharacterAvatar(
                    emotion = emotion,
                    size = avatarSizeDp,
                    showBadgeBackdrop = true,
                    contentDescriptionText = stringResource(emotion.labelRes),
                    modifier = Modifier
                        .offset { IntOffset(dx, dy) }
                        .scale(if (isCorrect) correctPulse.value else 1f)
                )
            }

            // Glossy Purple Center Spin Hub
            val hubInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(hubSizeDp)
                    .scale(hubPulseScale)
                    .shadow(
                        elevation = if (canSpin) 10.dp else 4.dp,
                        shape = CircleShape,
                        ambientColor = HubGlowDeep,
                        spotColor = HubGlowDeep
                    )
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(HubGlowLight, HubGlowMid, HubGlowDeep),
                            center = Offset(24f, 24f),
                            radius = 180f
                        )
                    )
                    .border(width = 3.5.dp, color = SoftWhite, shape = CircleShape)
                    .clickable(
                        enabled = canSpin,
                        interactionSource = hubInteraction,
                        indication = ripple(bounded = true, color = SoftWhite),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSpinClick()
                        }
                    )
                    .testTag("wheel_center_hub_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.hub_spin),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = (stageSizeDp.value * 0.036f).coerceIn(11f, 15f).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = SoftWhite
                )
            }

            // Floating +10 Puan! / +5 Puan! Pop-up over the wheel
            if (floatingScoreEvent != null && floatingProgress.value < 0.99f) {
                val p = floatingProgress.value
                val risePx = (-110f * p).roundToInt()
                val alpha = (1f - (p * p)).coerceIn(0f, 1f)
                val scale = 0.85f + 0.35f * (1f - kotlin.math.abs(p - 0.35f))

                Box(
                    modifier = Modifier
                        .offset { IntOffset(0, risePx - 24) }
                        .scale(scale)
                        .clip(RoundedCornerShape(999.dp))
                        .background(SoftWhite.copy(alpha = 0.94f * alpha))
                        .border(
                            width = 2.dp,
                            color = FeedbackSuccessText.copy(alpha = 0.5f * alpha),
                            shape = RoundedCornerShape(999.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.floating_points, floatingScoreEvent.points),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = FeedbackSuccessText.copy(alpha = alpha)
                    )
                }
            }
        }
    }
}
