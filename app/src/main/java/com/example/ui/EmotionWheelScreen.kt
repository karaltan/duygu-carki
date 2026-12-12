package com.example.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.EmotionType
import com.example.model.GamePhase
import com.example.model.GameUiState
import com.example.ui.components.EmotionWheel
import com.example.ui.components.GameFinishedDialog
import com.example.ui.components.GameHeaderBar
import com.example.ui.components.ScenarioPanel
import com.example.ui.theme.DarkPlumBackground
import com.example.ui.theme.DarkPlumSurface
import com.example.ui.theme.EmotionHuzurluFill
import com.example.ui.theme.EmotionKorkmusFill
import com.example.ui.theme.EmotionMutluFill
import com.example.ui.theme.EmotionUzgunFill
import com.example.ui.theme.WarmCreamBottom
import com.example.ui.theme.WarmCreamTop
import com.example.viewmodel.EmotionWheelViewModel

@Composable
fun EmotionWheelRoute(
    viewModel: EmotionWheelViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    EmotionWheelScreen(
        uiState = uiState,
        onSpinClick = viewModel::spinWheel,
        onEmotionSelected = viewModel::selectEmotion,
        onToggleSound = viewModel::toggleSound,
        onRestartClick = viewModel::restartGame
    )
}

@Composable
fun EmotionWheelScreen(
    uiState: GameUiState,
    onSpinClick: () -> Unit,
    onEmotionSelected: (EmotionType) -> Unit,
    onToggleSound: () -> Unit,
    onRestartClick: () -> Unit
) {
    val darkTheme = isSystemInDarkTheme()
    val bgTop = if (darkTheme) DarkPlumBackground else WarmCreamTop
    val bgBottom = if (darkTheme) DarkPlumSurface else WarmCreamBottom

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(bgTop, bgBottom)
                    )
                )
                // Soft pastel decorative classroom backdrop circles
                val dotAlpha = if (darkTheme) 0.08f else 0.14f
                drawCircle(
                    color = EmotionHuzurluFill.copy(alpha = dotAlpha),
                    radius = size.minDimension * 0.32f,
                    center = Offset(size.width * 0.06f, size.height * 0.10f)
                )
                drawCircle(
                    color = EmotionKorkmusFill.copy(alpha = dotAlpha),
                    radius = size.minDimension * 0.26f,
                    center = Offset(size.width * 0.94f, size.height * 0.22f)
                )
                drawCircle(
                    color = EmotionMutluFill.copy(alpha = dotAlpha),
                    radius = size.minDimension * 0.24f,
                    center = Offset(size.width * 0.10f, size.height * 0.88f)
                )
                drawCircle(
                    color = EmotionUzgunFill.copy(alpha = dotAlpha),
                    radius = size.minDimension * 0.28f,
                    center = Offset(size.width * 0.92f, size.height * 0.90f)
                )
            }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val availableWidth = maxWidth
            val isWideLayout = availableWidth >= 700.dp

            if (isWideLayout) {
                // Expanded / Tablet / Landscape 2-column classroom layout
                val wheelSize = minOf(availableWidth * 0.44f, 400.dp)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 980.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    GameHeaderBar(
                        uiState = uiState,
                        onToggleSound = onToggleSound,
                        onRestartClick = onRestartClick
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            EmotionWheel(
                                targetAngle = uiState.targetWheelAngle,
                                spinSequenceId = uiState.spinSequenceId,
                                canSpin = uiState.canSpin,
                                canPickEmotion = uiState.canPickEmotion,
                                highlightedCorrectEmotion = uiState.highlightedCorrectEmotion,
                                shakingWrongEmotion = uiState.shakingWrongEmotion,
                                wrongShakeCounter = uiState.wrongShakeCounter,
                                floatingScoreEvent = uiState.floatingScoreEvent,
                                onSpinClick = onSpinClick,
                                onSliceSelected = onEmotionSelected,
                                modifier = Modifier.size(wheelSize)
                            )
                        }

                        ScenarioPanel(
                            uiState = uiState,
                            onSpinClick = onSpinClick,
                            onEmotionSelected = onEmotionSelected,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            } else {
                // Compact / Phone Portrait Layout
                val wheelSize = (availableWidth * 0.88f).coerceIn(268.dp, 370.dp)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GameHeaderBar(
                        uiState = uiState,
                        onToggleSound = onToggleSound,
                        onRestartClick = onRestartClick
                    )

                    EmotionWheel(
                        targetAngle = uiState.targetWheelAngle,
                        spinSequenceId = uiState.spinSequenceId,
                        canSpin = uiState.canSpin,
                        canPickEmotion = uiState.canPickEmotion,
                        highlightedCorrectEmotion = uiState.highlightedCorrectEmotion,
                        shakingWrongEmotion = uiState.shakingWrongEmotion,
                        wrongShakeCounter = uiState.wrongShakeCounter,
                        floatingScoreEvent = uiState.floatingScoreEvent,
                        onSpinClick = onSpinClick,
                        onSliceSelected = onEmotionSelected,
                        modifier = Modifier.size(wheelSize)
                    )

                    ScenarioPanel(
                        uiState = uiState,
                        onSpinClick = onSpinClick,
                        onEmotionSelected = onEmotionSelected
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (uiState.phase == GamePhase.FINISHED) {
        GameFinishedDialog(
            uiState = uiState,
            onReplayClick = onRestartClick
        )
    }
}
