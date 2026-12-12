package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.EmotionType
import com.example.ui.theme.CharEyeDark
import com.example.ui.theme.CharHairBrown
import com.example.ui.theme.CharHairClipPink
import com.example.ui.theme.CharMouthRed
import com.example.ui.theme.CharOverallsPlum
import com.example.ui.theme.CharShirtLime
import com.example.ui.theme.CharSkinAngry
import com.example.ui.theme.CharSkinBlush
import com.example.ui.theme.CharSkinLight
import com.example.ui.theme.CharSkinOutline
import com.example.ui.theme.CharSteamGray
import com.example.ui.theme.CharTearBlue
import com.example.ui.theme.SoftWhite

/**
 * Custom storybook vector illustration of the expressive character for each of the 5 emotions.
 * Stays crisp at any scale and always renders upright on the spinning wheel.
 */
@Composable
fun EmotionCharacterAvatar(
    emotion: EmotionType,
    size: Dp = 64.dp,
    showBadgeBackdrop: Boolean = true,
    contentDescriptionText: String? = null,
    modifier: Modifier = Modifier
) {
    val semanticsMod = if (contentDescriptionText != null) {
        modifier.semantics { contentDescription = contentDescriptionText }
    } else {
        modifier
    }

    Canvas(modifier = semanticsMod.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val s = minOf(w, h) / 100f

        // Optional soft white medallion backing for crisp contrast over wheel rim
        if (showBadgeBackdrop) {
            drawCircle(
                color = Color.Black.copy(alpha = 0.12f),
                radius = 47f * s,
                center = Offset(50f * s, 53f * s)
            )
            drawCircle(
                color = SoftWhite,
                radius = 46f * s,
                center = Offset(50f * s, 50f * s)
            )
            drawCircle(
                color = emotion.sliceColor.copy(alpha = 0.25f),
                radius = 42f * s,
                center = Offset(50f * s, 50f * s)
            )
        }

        // Emotion-specific background action marks (scared lines / angry steam puffs)
        when (emotion) {
            EmotionType.KORKMUS -> drawScaredMarks(s)
            EmotionType.KIZGIN -> drawAngrySteam(s)
            else -> Unit
        }

        // Back Hair Silhouette
        val hairPath = Path().apply {
            moveTo(22f * s, 52f * s)
            quadraticTo(22f * s, 16f * s, 50f * s, 16f * s)
            quadraticTo(78f * s, 16f * s, 78f * s, 52f * s)
            lineTo(83f * s, 70f * s)
            quadraticTo(68f * s, 74f * s, 50f * s, 74f * s)
            quadraticTo(32f * s, 74f * s, 17f * s, 70f * s)
            close()
        }
        drawPath(hairPath, color = CharHairBrown)

        // Shoulders / Lime Shirt
        drawRoundRect(
            color = CharShirtLime,
            topLeft = Offset(34f * s, 69f * s),
            size = Size(32f * s, 20f * s),
            cornerRadius = CornerRadius(9f * s, 9f * s)
        )

        // Plum Overall Straps & Bib
        drawLine(
            color = CharOverallsPlum,
            start = Offset(38f * s, 71f * s),
            end = Offset(38f * s, 87f * s),
            strokeWidth = 4.5f * s,
            cap = StrokeCap.Round
        )
        drawLine(
            color = CharOverallsPlum,
            start = Offset(62f * s, 71f * s),
            end = Offset(62f * s, 87f * s),
            strokeWidth = 4.5f * s,
            cap = StrokeCap.Round
        )
        drawRoundRect(
            color = CharOverallsPlum,
            topLeft = Offset(39f * s, 78f * s),
            size = Size(22f * s, 11f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s)
        )

        // Face Circle
        val skinColor = if (emotion == EmotionType.KIZGIN) CharSkinAngry else CharSkinLight
        drawCircle(
            color = skinColor,
            radius = 23f * s,
            center = Offset(50f * s, 48f * s)
        )

        // Front Bangs
        val bangsPath = Path().apply {
            moveTo(27f * s, 43f * s)
            quadraticTo(41f * s, 26f * s, 54f * s, 31f * s)
            quadraticTo(66f * s, 26f * s, 73f * s, 43f * s)
            quadraticTo(62f * s, 23f * s, 48f * s, 23f * s)
            quadraticTo(34f * s, 23f * s, 27f * s, 43f * s)
            close()
        }
        drawPath(bangsPath, color = CharHairBrown)

        // Pink Hairclip
        rotate(degrees = -24f, pivot = Offset(66f * s, 27f * s)) {
            drawRoundRect(
                color = CharHairClipPink,
                topLeft = Offset(61f * s, 25f * s),
                size = Size(10f * s, 4f * s),
                cornerRadius = CornerRadius(2f * s, 2f * s)
            )
        }

        // Facial Expressions per Emotion
        when (emotion) {
            EmotionType.HUZURLU -> drawPeacefulFace(s)
            EmotionType.KORKMUS -> drawScaredFace(s)
            EmotionType.KIZGIN -> drawAngryFace(s)
            EmotionType.UZGUN -> drawSadFace(s)
            EmotionType.MUTLU -> drawHappyFace(s)
        }
    }
}

private fun DrawScope.drawScaredMarks(s: Float) {
    val stroke = 2.4f * s
    drawLine(CharEyeDark, Offset(13f * s, 25f * s), Offset(21f * s, 32f * s), stroke, StrokeCap.Round)
    drawLine(CharEyeDark, Offset(23f * s, 16f * s), Offset(27f * s, 25f * s), stroke, StrokeCap.Round)
    drawLine(CharEyeDark, Offset(10f * s, 37f * s), Offset(18f * s, 39f * s), stroke, StrokeCap.Round)
}

private fun DrawScope.drawAngrySteam(s: Float) {
    drawCircle(SoftWhite, radius = 6f * s, center = Offset(16f * s, 35f * s))
    drawCircle(CharSteamGray, radius = 6f * s, center = Offset(16f * s, 35f * s), style = Stroke(1.6f * s))
    drawCircle(SoftWhite, radius = 6f * s, center = Offset(84f * s, 35f * s))
    drawCircle(CharSteamGray, radius = 6f * s, center = Offset(84f * s, 35f * s), style = Stroke(1.6f * s))
}

private fun DrawScope.drawPeacefulFace(s: Float) {
    // Gentle curved closed eyes
    val leftEye = Path().apply {
        moveTo(37f * s, 47f * s)
        quadraticTo(41f * s, 42f * s, 45f * s, 47f * s)
    }
    val rightEye = Path().apply {
        moveTo(55f * s, 47f * s)
        quadraticTo(59f * s, 42f * s, 63f * s, 47f * s)
    }
    drawPath(leftEye, CharEyeDark, style = Stroke(2.4f * s, cap = StrokeCap.Round))
    drawPath(rightEye, CharEyeDark, style = Stroke(2.4f * s, cap = StrokeCap.Round))

    // Rosy cheeks
    drawCircle(CharSkinBlush.copy(alpha = 0.65f), radius = 3.8f * s, center = Offset(36f * s, 54f * s))
    drawCircle(CharSkinBlush.copy(alpha = 0.65f), radius = 3.8f * s, center = Offset(64f * s, 54f * s))

    // Soft serene smile
    val smile = Path().apply {
        moveTo(45f * s, 57f * s)
        quadraticTo(50f * s, 61.5f * s, 55f * s, 57f * s)
    }
    drawPath(smile, CharMouthRed, style = Stroke(2.4f * s, cap = StrokeCap.Round))
}

private fun DrawScope.drawScaredFace(s: Float) {
    // Wide eyes with white catchlights
    drawCircle(CharEyeDark, radius = 3.4f * s, center = Offset(41f * s, 46f * s))
    drawCircle(CharEyeDark, radius = 3.4f * s, center = Offset(59f * s, 46f * s))
    drawCircle(SoftWhite, radius = 1.2f * s, center = Offset(40f * s, 45f * s))
    drawCircle(SoftWhite, radius = 1.2f * s, center = Offset(58f * s, 45f * s))

    // Raised worried eyebrows
    drawLine(CharEyeDark, Offset(36f * s, 40f * s), Offset(44f * s, 38f * s), 2f * s, StrokeCap.Round)
    drawLine(CharEyeDark, Offset(56f * s, 38f * s), Offset(64f * s, 40f * s), 2f * s, StrokeCap.Round)

    // Surprised O mouth
    drawOval(
        color = CharMouthRed,
        topLeft = Offset(45f * s, 53f * s),
        size = Size(10f * s, 12.5f * s)
    )

    // Hands pressed to cheeks
    drawCircle(CharSkinLight, radius = 5.5f * s, center = Offset(33f * s, 61f * s))
    drawCircle(CharSkinOutline, radius = 5.5f * s, center = Offset(33f * s, 61f * s), style = Stroke(1.5f * s))
    drawCircle(CharSkinLight, radius = 5.5f * s, center = Offset(67f * s, 61f * s))
    drawCircle(CharSkinOutline, radius = 5.5f * s, center = Offset(67f * s, 61f * s), style = Stroke(1.5f * s))
}

private fun DrawScope.drawAngryFace(s: Float) {
    // Furrowed angry eyebrows
    drawLine(CharEyeDark, Offset(35f * s, 41f * s), Offset(45f * s, 45.5f * s), 2.8f * s, StrokeCap.Round)
    drawLine(CharEyeDark, Offset(65f * s, 41f * s), Offset(55f * s, 45.5f * s), 2.8f * s, StrokeCap.Round)

    // Eyes
    drawCircle(CharEyeDark, radius = 2.9f * s, center = Offset(41f * s, 48.5f * s))
    drawCircle(CharEyeDark, radius = 2.9f * s, center = Offset(59f * s, 48.5f * s))

    // Shouting / gritted mouth
    val mouth = Path().apply {
        moveTo(40f * s, 61f * s)
        quadraticTo(50f * s, 52.5f * s, 60f * s, 61f * s)
        close()
    }
    drawPath(mouth, color = CharMouthRed)
    drawLine(SoftWhite, Offset(44.5f * s, 57.5f * s), Offset(55.5f * s, 57.5f * s), 2.2f * s, StrokeCap.Round)

    // Clenched fists
    drawCircle(CharSkinLight, radius = 5.5f * s, center = Offset(27f * s, 69f * s))
    drawCircle(CharSkinOutline, radius = 5.5f * s, center = Offset(27f * s, 69f * s), style = Stroke(1.5f * s))
    drawCircle(CharSkinLight, radius = 5.5f * s, center = Offset(73f * s, 69f * s))
    drawCircle(CharSkinOutline, radius = 5.5f * s, center = Offset(73f * s, 69f * s), style = Stroke(1.5f * s))
}

private fun DrawScope.drawSadFace(s: Float) {
    // Drooping eyes
    val leftEye = Path().apply {
        moveTo(36f * s, 47.5f * s)
        quadraticTo(41f * s, 51.5f * s, 45.5f * s, 47.5f * s)
    }
    val rightEye = Path().apply {
        moveTo(54.5f * s, 47.5f * s)
        quadraticTo(59f * s, 51.5f * s, 64f * s, 47.5f * s)
    }
    drawPath(leftEye, CharEyeDark, style = Stroke(2.4f * s, cap = StrokeCap.Round))
    drawPath(rightEye, CharEyeDark, style = Stroke(2.4f * s, cap = StrokeCap.Round))

    // Teardrops
    val leftTear = Path().apply {
        moveTo(39f * s, 52f * s)
        quadraticTo(36.5f * s, 57.5f * s, 39f * s, 59.5f * s)
        quadraticTo(41.5f * s, 57.5f * s, 39f * s, 52f * s)
        close()
    }
    val rightTear = Path().apply {
        moveTo(61f * s, 52f * s)
        quadraticTo(58.5f * s, 57.5f * s, 61f * s, 59.5f * s)
        quadraticTo(63.5f * s, 57.5f * s, 61f * s, 52f * s)
        close()
    }
    drawPath(leftTear, CharTearBlue)
    drawPath(rightTear, CharTearBlue)

    // Sad frown
    val frown = Path().apply {
        moveTo(44f * s, 62f * s)
        quadraticTo(50f * s, 56.5f * s, 56f * s, 62f * s)
    }
    drawPath(frown, CharMouthRed, style = Stroke(2.4f * s, cap = StrokeCap.Round))
}

private fun DrawScope.drawHappyFace(s: Float) {
    // Joyful laughing curved eyes
    val leftEye = Path().apply {
        moveTo(36.5f * s, 46.5f * s)
        quadraticTo(40.5f * s, 40.5f * s, 44.5f * s, 46.5f * s)
    }
    val rightEye = Path().apply {
        moveTo(55.5f * s, 46.5f * s)
        quadraticTo(59.5f * s, 40.5f * s, 63.5f * s, 46.5f * s)
    }
    drawPath(leftEye, CharEyeDark, style = Stroke(2.6f * s, cap = StrokeCap.Round))
    drawPath(rightEye, CharEyeDark, style = Stroke(2.6f * s, cap = StrokeCap.Round))

    // Bright rosy cheeks
    drawCircle(CharSkinBlush.copy(alpha = 0.72f), radius = 4.2f * s, center = Offset(35f * s, 53.5f * s))
    drawCircle(CharSkinBlush.copy(alpha = 0.72f), radius = 4.2f * s, center = Offset(65f * s, 53.5f * s))

    // Big joyful open smile with teeth highlight
    val smile = Path().apply {
        moveTo(39.5f * s, 54.5f * s)
        quadraticTo(50f * s, 68f * s, 60.5f * s, 54.5f * s)
        close()
    }
    drawPath(smile, CharMouthRed)
    drawPath(
        smile,
        CharMouthRed,
        style = Stroke(1.2f * s, join = StrokeJoin.Round)
    )
    drawLine(SoftWhite, Offset(42.5f * s, 56f * s), Offset(57.5f * s, 56f * s), 2.4f * s, StrokeCap.Round)
}
