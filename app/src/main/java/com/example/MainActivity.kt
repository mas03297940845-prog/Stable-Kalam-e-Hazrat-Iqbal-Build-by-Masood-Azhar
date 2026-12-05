package com.example

import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notifications.DailySherAlarmReceiver
import com.example.ui.KalamApp
import com.example.ui.viewmodel.KalamViewModel
import com.example.util.LocalCrashReporter
import com.example.widget.UnlockRefreshReceiver

class MainActivity : ComponentActivity() {

    private val unlockReceiver = UnlockRefreshReceiver()
    private var unlockReceiverRegistered = false
    private var initialPoemIdState by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocalCrashReporter.installUncaughtHandler(applicationContext)
        enableEdgeToEdge()
        initialPoemIdState = intent?.getStringExtra(DailySherAlarmReceiver.EXTRA_POEM_ID)

        val filter = IntentFilter(Intent.ACTION_USER_PRESENT)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(unlockReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(unlockReceiver, filter)
        }
        unlockReceiverRegistered = true

        setContent {
            val viewModel: KalamViewModel = viewModel()
            KalamApp(
                viewModel = viewModel,
                systemInDarkTheme = isSystemInDarkTheme(),
                initialPoemId = initialPoemIdState
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val poemId = intent.getStringExtra(DailySherAlarmReceiver.EXTRA_POEM_ID)
        if (!poemId.isNullOrBlank()) {
            initialPoemIdState = poemId
        }
    }

    override fun onDestroy() {
        if (unlockReceiverRegistered) {
            runCatching { unregisterReceiver(unlockReceiver) }
            unlockReceiverRegistered = false
        }
        super.onDestroy()
    }
}
