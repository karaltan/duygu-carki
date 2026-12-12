package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.audio.SoundEffectsPlayer
import com.example.data.SoundPreferencesRepository
import com.example.ui.EmotionWheelRoute
import com.example.ui.theme.DuyguCarkiTheme
import com.example.viewmodel.EmotionWheelViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: EmotionWheelViewModel by viewModels {
        EmotionWheelViewModel.Factory(
            soundPrefs = SoundPreferencesRepository(applicationContext),
            soundPlayer = SoundEffectsPlayer()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DuyguCarkiTheme {
                EmotionWheelRoute(viewModel = viewModel)
            }
        }
    }
}
