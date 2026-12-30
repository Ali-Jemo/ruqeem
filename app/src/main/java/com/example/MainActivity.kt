package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.RaqeemApp
import com.example.ui.RaqeemViewModel

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_OPEN_AUDIO_STUDIO = "extra_open_audio_studio"
    }

    private var openAudioStudioSignal by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLinkIntent(intent)
        setContent {
            val viewModel: RaqeemViewModel = viewModel()
            RaqeemApp(
                viewModel = viewModel,
                openAudioStudioSignal = openAudioStudioSignal
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_OPEN_AUDIO_STUDIO, false) == true) {
            openAudioStudioSignal += 1
            intent.removeExtra(EXTRA_OPEN_AUDIO_STUDIO)
        }
    }
}
