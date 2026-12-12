package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsPlayer
import com.example.data.QuestionBank
import com.example.data.SoundPreferencesRepository
import com.example.model.EmotionQuestion
import com.example.model.EmotionType
import com.example.model.FeedbackState
import com.example.model.FloatingScoreEvent
import com.example.model.GamePhase
import com.example.model.GameUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class EmotionWheelViewModel(
    private val soundPrefs: SoundPreferencesRepository,
    private val soundPlayer: SoundEffectsPlayer
) : ViewModel() {

    companion object {
        const val TOTAL_QUESTIONS = 10
        const val SPIN_DURATION_MS = 1600L
        private const val NEXT_ROUND_DELAY_MS = 950L
        private const val FINISH_DIALOG_DELAY_MS = 1150L
    }

    private var sessionDeck: List<EmotionQuestion> =
        QuestionBank.buildBalancedSessionDeck(TOTAL_QUESTIONS)

    private val _uiState = MutableStateFlow(
        GameUiState(totalQuestions = TOTAL_QUESTIONS)
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var activeTransitionJob: Job? = null
    private var scoreEventCounter = 0L

    init {
        viewModelScope.launch {
            soundPrefs.soundEnabledFlow.collect { enabled ->
                _uiState.update { it.copy(soundEnabled = enabled) }
            }
        }
    }

    fun spinWheel() {
        val current = _uiState.value
        if (!current.canSpin) return

        activeTransitionJob?.cancel()

        // Spin 3 full rotations + 1..5 random 72-degree slices so wheel landing
        // stays independent of the question's true emotion answer.
        val extraSteps = Random.nextInt(1, 6)
        val deltaDegrees = 1080f + extraSteps * EmotionType.SWEEP_ANGLE_DEG
        val nextQuestionIndex = current.currentQuestionNumber

        _uiState.update { state ->
            state.copy(
                phase = GamePhase.SPINNING,
                wrongAttemptsOnCurrent = 0,
                targetWheelAngle = state.targetWheelAngle + deltaDegrees,
                spinSequenceId = state.spinSequenceId + 1,
                feedback = FeedbackState.None,
                highlightedCorrectEmotion = null,
                shakingWrongEmotion = null
            )
        }

        soundPlayer.playSpinTicks(_uiState.value.soundEnabled)

        activeTransitionJob = viewModelScope.launch {
            delay(SPIN_DURATION_MS + 40L)
            val nextQuestion = sessionDeck.getOrNull(nextQuestionIndex)
                ?: QuestionBank.allQuestions.random()
            _uiState.update { state ->
                state.copy(
                    phase = GamePhase.ANSWERING,
                    currentQuestion = nextQuestion,
                    currentQuestionNumber = nextQuestionIndex + 1
                )
            }
        }
    }

    fun selectEmotion(chosen: EmotionType) {
        val current = _uiState.value
        val activeQuestion = current.currentQuestion ?: return
        if (!current.canPickEmotion) return

        if (chosen == activeQuestion.emotion) {
            activeTransitionJob?.cancel()
            val isFirstTry = current.wrongAttemptsOnCurrent == 0
            val earnedPoints = if (isFirstTry) 10 else 5
            val newStreak = current.streak + 1
            val newBestStreak = maxOf(current.bestStreak, newStreak)
            val newFirstTryCount = current.firstTryCorrectCount + if (isFirstTry) 1 else 0
            val eventId = ++scoreEventCounter

            _uiState.update { state ->
                state.copy(
                    phase = GamePhase.TRANSITION,
                    score = state.score + earnedPoints,
                    streak = newStreak,
                    bestStreak = newBestStreak,
                    firstTryCorrectCount = newFirstTryCount,
                    feedback = FeedbackState.Correct(
                        emotion = chosen,
                        pointsEarned = earnedPoints
                    ),
                    highlightedCorrectEmotion = chosen,
                    shakingWrongEmotion = null,
                    floatingScoreEvent = FloatingScoreEvent(
                        id = eventId,
                        points = earnedPoints,
                        emotion = chosen
                    )
                )
            }

            soundPlayer.playSuccessChime(_uiState.value.soundEnabled)

            val isFinished = current.currentQuestionNumber >= current.totalQuestions
            activeTransitionJob = viewModelScope.launch {
                if (isFinished) {
                    delay(FINISH_DIALOG_DELAY_MS)
                    _uiState.update { it.copy(phase = GamePhase.FINISHED) }
                    soundPlayer.playVictoryFanfare(_uiState.value.soundEnabled)
                } else {
                    delay(NEXT_ROUND_DELAY_MS)
                    _uiState.update {
                        it.copy(
                            phase = GamePhase.READY,
                            highlightedCorrectEmotion = null
                        )
                    }
                }
            }
        } else {
            _uiState.update { state ->
                state.copy(
                    wrongAttemptsOnCurrent = state.wrongAttemptsOnCurrent + 1,
                    streak = 0,
                    feedback = FeedbackState.Wrong(chosenEmotion = chosen),
                    shakingWrongEmotion = chosen,
                    wrongShakeCounter = state.wrongShakeCounter + 1
                )
            }
            soundPlayer.playTryAgainTone(_uiState.value.soundEnabled)
        }
    }

    fun toggleSound() {
        val nextEnabled = !_uiState.value.soundEnabled
        _uiState.update { it.copy(soundEnabled = nextEnabled) }
        viewModelScope.launch {
            soundPrefs.setSoundEnabled(nextEnabled)
        }
    }

    fun restartGame() {
        activeTransitionJob?.cancel()
        sessionDeck = QuestionBank.buildBalancedSessionDeck(TOTAL_QUESTIONS)
        _uiState.update { current ->
            GameUiState(
                totalQuestions = TOTAL_QUESTIONS,
                targetWheelAngle = current.targetWheelAngle,
                soundEnabled = current.soundEnabled
            )
        }
    }

    class Factory(
        private val soundPrefs: SoundPreferencesRepository,
        private val soundPlayer: SoundEffectsPlayer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EmotionWheelViewModel(soundPrefs, soundPlayer) as T
        }
    }
}
