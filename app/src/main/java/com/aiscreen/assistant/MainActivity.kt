package com.aiscreen.assistant

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.aiscreen.assistant.capture.ScreenCaptureService
import com.aiscreen.assistant.overlay.OverlayService
import com.aiscreen.assistant.ui.AssistantTheme
import com.aiscreen.assistant.ui.AssistantViewModel
import com.aiscreen.assistant.ui.ConfigScreen
import com.aiscreen.assistant.ui.HistoryScreen
import com.aiscreen.assistant.ui.MainScreen

class MainActivity : ComponentActivity() {
    private val viewModel: AssistantViewModel by viewModels()
    private val overlayGrantedState = mutableStateOf(false)

    private val captureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val cfg = viewModel.config.value
            val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                action = ScreenCaptureService.ACTION_START
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, result.data)
                putExtra(ScreenCaptureService.EXTRA_INTERVAL_MS, cfg.captureIntervalMs)
                putExtra(ScreenCaptureService.EXTRA_DIFF_THRESHOLD, cfg.frameDiffThresholdPct)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
            if (Settings.canDrawOverlays(this)) {
                startService(Intent(this, OverlayService::class.java))
            }
            viewModel.setRunning(true)
        }
    }

    private val notifLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onResume() {
        super.onResume()
        overlayGrantedState.value = Settings.canDrawOverlays(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overlayGrantedState.value = Settings.canDrawOverlays(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            AssistantTheme {
                var screen by remember { mutableStateOf("main") }
                val config by viewModel.config.collectAsState()
                val running by viewModel.isRunning.collectAsState()
                val status by viewModel.status.collectAsState()
                val history by viewModel.history.collectAsState()
                val overlayGranted by overlayGrantedState

                when (screen) {
                    "config" -> ConfigScreen(
                        config = config,
                        onBack = { screen = "main" },
                        onSave = { updated, key -> viewModel.saveConfig(updated, key) }
                    )
                    "history" -> HistoryScreen(
                        items = history,
                        onBack = { screen = "main" },
                        onClear = { viewModel.clearHistory() }
                    )
                    else -> MainScreen(
                        config = config,
                        isRunning = running,
                        status = status,
                        overlayGranted = overlayGranted,
                        hasApiKey = viewModel.hasKeyFor(config.provider),
                        onStart = { requestCapture() },
                        onStop = { stopAssistant() },
                        onRequestOverlay = {
                            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                        },
                        onOpenConfig = { screen = "config" },
                        onOpenHistory = { screen = "history" }
                    )
                }
            }
        }
    }

    private fun requestCapture() {
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        captureLauncher.launch(manager.createScreenCaptureIntent())
    }

    private fun stopAssistant() {
        startService(Intent(this, ScreenCaptureService::class.java).apply {
            action = ScreenCaptureService.ACTION_STOP
        })
        startService(Intent(this, OverlayService::class.java).apply {
            action = OverlayService.ACTION_HIDE
        })
        viewModel.setRunning(false)
    }
}