package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.RaqeemApp
import com.example.ui.RaqeemViewModel

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_OPEN_AUDIO_STUDIO = "extra_open_audio_studio"
        const val EXTRA_LAUNCH_DESTINATION = "extra_launch_destination"

        const val DEST_PRAYER_TIMES = "prayer_times"
        const val DEST_MUSHAF = "mushaf"
        const val DEST_FARAIDI = "faraidi"
        const val DEST_TASBEEH = "tasbeeh"
        const val DEST_CALENDAR = "calendar"
    }

    private var openAudioStudioSignal by mutableIntStateOf(0)
    private var launchDestinationCounter = 0
    private var launchDestinationRequest by mutableStateOf<Pair<String, Int>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLinkIntent(intent)
        setContent {
            val viewModel: RaqeemViewModel = viewModel()
            RaqeemApp(
                viewModel = viewModel,
                openAudioStudioSignal = openAudioStudioSignal,
                launchDestinationRequest = launchDestinationRequest
            )
        }
        window?.decorView?.postOnAnimation {
            runCatching { reportFullyDrawn() }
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
        val rawDest = intent?.getStringExtra(EXTRA_LAUNCH_DESTINATION)
        val safeDest = com.example.service.RaqeemSecurityGuard.validateLaunchDestination(rawDest)
        if (safeDest != null) {
            launchDestinationCounter += 1
            launchDestinationRequest = safeDest to launchDestinationCounter
        }
        if (rawDest != null) {
            intent?.removeExtra(EXTRA_LAUNCH_DESTINATION)
        }
    }
}
