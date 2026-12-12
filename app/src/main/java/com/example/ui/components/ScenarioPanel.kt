package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EmotionType
import com.example.model.FeedbackState
import com.example.model.GamePhase
import com.example.model.GameUiState
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.FeedbackErrorBg
import com.example.ui.theme.FeedbackErrorBorder
import com.example.ui.theme.FeedbackErrorText
import com.example.ui.theme.FeedbackSuccessBg
import com.example.ui.theme.FeedbackSuccessBorder
import com.example.ui.theme.FeedbackSuccessText
import com.example.ui.theme.PlumPrimary
import com.example.ui.theme.PlumPrimaryDeep
import com.example.ui.theme.SoftWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScenarioPanel(
    uiState: GameUiState,
    onSpinClick: () -> Unit,
    onEmotionSelected: (EmotionType) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val dashedBorderColor = MaterialTheme.colorScheme.outlineVariant
    val cardTintColor = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Step Instruction Pill
            val stepText = when (uiState.phase) {
                GamePhase.READY -> if (uiState.currentQuestionNumber == 0) {
                    stringResource(R.string.step_ready_first)
                } else {
                    stringResource(R.string.step_ready_next)
                }
                GamePhase.SPINNING -> stringResource(R.string.step_spinning)
                GamePhase.ANSWERING -> stringResource(R.string.step_answering)
                GamePhase.TRANSITION, GamePhase.FINISHED -> stringResource(R.string.step_correct)
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = when (uiState.phase) {
                            GamePhase.ANSWERING -> Icons.Rounded.TouchApp
                            GamePhase.TRANSITION, GamePhase.FINISHED -> Icons.Rounded.CheckCircle
                            else -> Icons.Rounded.AutoAwesome
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stepText,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Dashed Storybook Sentence Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 104.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(cardTintColor)
                    .drawBehind {
                        drawRoundRect(
                            color = dashedBorderColor,
                            cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f)
                            )
                        )
                    }
                    .padding(horizontal = 18.dp, vertical = 18.dp)
                    .testTag("scenario_sentence_box"),
                contentAlignment = Alignment.Center
            ) {
                val displaySentence = when {
                    uiState.phase == GamePhase.SPINNING -> stringResource(R.string.prompt_preparing)
                    uiState.currentQuestion != null -> "“${uiState.currentQuestion.sentence}”"
                    else -> stringResource(R.string.prompt_welcome)
                }

                AnimatedContent(
                    targetState = displaySentence,
                    transitionSpec = {
                        (fadeIn(tween(240)) + scaleIn(
                            initialScale = 0.93f,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                        )) togetherWith fadeOut(tween(140))
                    },
                    label = "sentence_transition"
                ) { text ->
                    Text(
                        text = text,
                        style = if (uiState.currentQuestion != null && uiState.phase != GamePhase.SPINNING) {
                            MaterialTheme.typography.headlineSmall
                        } else {
                            MaterialTheme.typography.bodyLarge
                        },
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Quick-Pick Emotion Chips
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.quick_pick_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EmotionType.chipDisplayOrder.forEach { emotion ->
                        EmotionChoiceChip(
                            emotion = emotion,
                            enabled = uiState.canPickEmotion,
                            isHighlighted = uiState.highlightedCorrectEmotion == emotion,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onEmotionSelected(emotion)
                            }
                        )
                    }
                }
            }

            // Dynamic Feedback Banner
            AnimatedVisibility(
                visible = uiState.feedback != FeedbackState.None,
                enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.95f),
                exit = fadeOut(tween(180))
            ) {
                when (val fb = uiState.feedback) {
                    is FeedbackState.Correct -> {
                        val emotionName = stringResource(fb.emotion.labelRes)
                        FeedbackBanner(
                            text = stringResource(R.string.feedback_correct, emotionName, fb.pointsEarned),
                            bgColor = FeedbackSuccessBg,
                            borderColor = FeedbackSuccessBorder,
                            textColor = FeedbackSuccessText,
                            isSuccess = true
                        )
                    }
                    is FeedbackState.Wrong -> {
                        val chosenName = stringResource(fb.chosenEmotion.labelRes)
                        FeedbackBanner(
                            text = stringResource(R.string.feedback_wrong, chosenName),
                            bgColor = FeedbackErrorBg,
                            borderColor = FeedbackErrorBorder,
                            textColor = FeedbackErrorText,
                            isSuccess = false
                        )
                    }
                    FeedbackState.None -> Unit
                }
            }

            // Tactile Primary Spin CTA Button
            val buttonLabel = when (uiState.phase) {
                GamePhase.READY -> if (uiState.currentQuestionNumber == 0) {
                    stringResource(R.string.btn_spin_start)
                } else {
                    stringResource(R.string.btn_spin_next)
                }
                GamePhase.SPINNING -> stringResource(R.string.btn_spinning)
                GamePhase.ANSWERING -> stringResource(R.string.btn_pick_emotion)
                GamePhase.TRANSITION, GamePhase.FINISHED -> stringResource(R.string.step_correct)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (uiState.canSpin) {
                            Brush.horizontalGradient(listOf(PlumPrimary, PlumPrimaryDeep))
                        } else {
                            Brush.horizontalGradient(
                                listOf(
                                    PlumPrimary.copy(alpha = 0.42f),
                                    PlumPrimaryDeep.copy(alpha = 0.42f)
                                )
                            )
                        }
                    )
            ) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSpinClick()
                    },
                    enabled = uiState.canSpin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("main_spin_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = SoftWhite,
                        disabledContainerColor = Color.Transparent,
                        disabledContentColor = SoftWhite.copy(alpha = 0.85f)
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = buttonLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmotionChoiceChip(
    emotion: EmotionType,
    enabled: Boolean,
    isHighlighted: Boolean,
    onClick: () -> Unit
) {
    val chipShape = RoundedCornerShape(16.dp)
    val label = stringResource(emotion.labelRes)

    Box(
        modifier = Modifier
            .alpha(if (enabled || isHighlighted) 1f else 0.52f)
            .clip(chipShape)
            .background(emotion.deepAccentColor)
            .padding(bottom = 3.dp)
            .clip(chipShape)
            .background(emotion.sliceColor)
            .border(
                width = if (isHighlighted) 2.5.dp else 1.dp,
                color = if (isHighlighted) EspressoInk else emotion.deepAccentColor.copy(alpha = 0.35f),
                shape = chipShape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("choice_chip_${emotion.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EmotionCharacterAvatar(
                emotion = emotion,
                size = 28.dp,
                showBadgeBackdrop = true
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = EspressoInk
            )
        }
    }
}

@Composable
private fun FeedbackBanner(
    text: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    isSuccess: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("feedback_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.Lightbulb,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}
