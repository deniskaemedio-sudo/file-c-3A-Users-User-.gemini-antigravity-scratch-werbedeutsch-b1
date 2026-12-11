package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.example.notifications.StudyReminderManager
import com.example.ui.WerbeDeutschApp

class MainActivity : ComponentActivity() {
    private var openTrainerTrigger by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (consumeOpenTrainerIntent(intent)) {
            openTrainerTrigger += 1
        }
        enableEdgeToEdge()
        setContent {
            WerbeDeutschApp(openTrainerTrigger = openTrainerTrigger)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (consumeOpenTrainerIntent(intent)) {
            openTrainerTrigger += 1
        }
    }

    private fun consumeOpenTrainerIntent(candidate: Intent?): Boolean {
        if (candidate == null) return false
        val shouldOpen = candidate.getBooleanExtra(StudyReminderManager.EXTRA_OPEN_TRAINER, false)
        if (shouldOpen) {
            candidate.removeExtra(StudyReminderManager.EXTRA_OPEN_TRAINER)
        }
        return shouldOpen
    }
}
