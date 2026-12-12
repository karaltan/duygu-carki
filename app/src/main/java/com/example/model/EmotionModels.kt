package com.example.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.EmotionHuzurluDeep
import com.example.ui.theme.EmotionHuzurluFill
import com.example.ui.theme.EmotionKizginDeep
import com.example.ui.theme.EmotionKizginFill
import com.example.ui.theme.EmotionKorkmusDeep
import com.example.ui.theme.EmotionKorkmusFill
import com.example.ui.theme.EmotionMutluDeep
import com.example.ui.theme.EmotionMutluFill
import com.example.ui.theme.EmotionUzgunDeep
import com.example.ui.theme.EmotionUzgunFill

/**
 * The 5 emotions ordered clockwise starting at the top slice (-90 degrees),
 * matching the reference emotion wheel layout.
 */
enum class EmotionType(
    val sliceIndex: Int,
    val startAngleDeg: Float,
    val centerAngleDeg: Float,
    @StringRes val labelRes: Int,
    val sliceColor: Color,
    val deepAccentColor: Color
) {
    HUZURLU(
        sliceIndex = 0,
        startAngleDeg = -126f,
        centerAngleDeg = -90f,
        labelRes = R.string.emotion_huzurlu,
        sliceColor = EmotionHuzurluFill,
        deepAccentColor = EmotionHuzurluDeep
    ),
    KORKMUS(
        sliceIndex = 1,
        startAngleDeg = -54f,
        centerAngleDeg = -18f,
        labelRes = R.string.emotion_korkmus,
        sliceColor = EmotionKorkmusFill,
        deepAccentColor = EmotionKorkmusDeep
    ),
    KIZGIN(
        sliceIndex = 2,
        startAngleDeg = 18f,
        centerAngleDeg = 54f,
        labelRes = R.string.emotion_kizgin,
        sliceColor = EmotionKizginFill,
        deepAccentColor = EmotionKizginDeep
    ),
    UZGUN(
        sliceIndex = 3,
        startAngleDeg = 90f,
        centerAngleDeg = 126f,
        labelRes = R.string.emotion_uzgun,
        sliceColor = EmotionUzgunFill,
        deepAccentColor = EmotionUzgunDeep
    ),
    MUTLU(
        sliceIndex = 4,
        startAngleDeg = 162f,
        centerAngleDeg = 198f,
        labelRes = R.string.emotion_mutlu,
        sliceColor = EmotionMutluFill,
        deepAccentColor = EmotionMutluDeep
    );

    companion object {
        const val SWEEP_ANGLE_DEG = 72f

        /** Order used in quick-pick chips for easy classroom scanning */
        val chipDisplayOrder: List<EmotionType> = listOf(
            MUTLU, HUZURLU, UZGUN, KORKMUS, KIZGIN
        )

        /**
         * Resolves which emotion slice lies at a given unrotated polar angle (degrees, 0 = 3 o'clock,
         * increasing clockwise like Canvas drawArc).
         */
        fun fromUnrotatedAngle(angleDeg: Float): EmotionType {
            val shifted = ((angleDeg + 126f) % 360f + 360f) % 360f
            val index = (shifted / SWEEP_ANGLE_DEG).toInt().coerceIn(0, entries.lastIndex)
            return entries[index]
        }
    }
}

data class EmotionQuestion(
    val id: Int,
    val sentence: String,
    val emotion: EmotionType
)

enum class GamePhase {
    READY,
    SPINNING,
    ANSWERING,
    TRANSITION,
    FINISHED
}

sealed interface FeedbackState {
    data object None : FeedbackState
    data class Correct(val emotion: EmotionType, val pointsEarned: Int) : FeedbackState
    data class Wrong(val chosenEmotion: EmotionType) : FeedbackState
}

data class FloatingScoreEvent(
    val id: Long,
    val points: Int,
    val emotion: EmotionType
)

data class GameUiState(
    val phase: GamePhase = GamePhase.READY,
    val totalQuestions: Int = 10,
    val currentQuestionNumber: Int = 0,
    val currentQuestion: EmotionQuestion? = null,
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val firstTryCorrectCount: Int = 0,
    val wrongAttemptsOnCurrent: Int = 0,
    val targetWheelAngle: Float = 0f,
    val spinSequenceId: Int = 0,
    val feedback: FeedbackState = FeedbackState.None,
    val highlightedCorrectEmotion: EmotionType? = null,
    val shakingWrongEmotion: EmotionType? = null,
    val wrongShakeCounter: Int = 0,
    val floatingScoreEvent: FloatingScoreEvent? = null,
    val soundEnabled: Boolean = true
) {
    val canSpin: Boolean
        get() = phase == GamePhase.READY && currentQuestionNumber < totalQuestions

    val canPickEmotion: Boolean
        get() = phase == GamePhase.ANSWERING

    val maxPossibleScore: Int
        get() = totalQuestions * 10

    val earnedStars: Int
        get() = when {
            score >= (maxPossibleScore * 0.8f).toInt() -> 3
            score >= (maxPossibleScore * 0.5f).toInt() -> 2
            else -> 1
        }
}
