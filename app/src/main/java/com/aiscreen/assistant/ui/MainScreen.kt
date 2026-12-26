package com.aiscreen.assistant.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiscreen.assistant.domain.AiConfig
import com.aiscreen.assistant.domain.AssistantStatus

@Composable
fun MainScreen(
    config: AiConfig,
    isRunning: Boolean,
    status: AssistantStatus,
    overlayGranted: Boolean,
    hasApiKey: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onRequestOverlay: () -> Unit,
    onOpenConfig: () -> Unit,
    onOpenHistory: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = BgCharcoal) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("AI Screen Assistant", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Row {
                    TextButton(onClick = onOpenHistory) { Text("History", color = TextMuted) }
                    TextButton(onClick = onOpenConfig) { Text("Config", color = TextMuted) }
                }
            }

            Surface(color = SurfaceGraphite, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (isRunning) "Assistant active" else "Ready", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text("${config.provider.displayName} · ${config.model}", color = TextMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onStart,
                            enabled = !isRunning,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                        ) { Text("Start") }
                        OutlinedButton(
                            onClick = onStop,
                            enabled = isRunning,
                            modifier = Modifier.weight(1f)
                        ) { Text("Stop", color = TextPrimary) }
                    }
                }
            }

            Surface(color = SurfaceGraphite, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusLine("Overlay permission", if (overlayGranted) "Granted" else "Required", onRequestOverlay.takeIf { !overlayGranted })
                    StatusLine("API key (Keystore)", if (hasApiKey) "Saved" else "Missing", onOpenConfig.takeIf { !hasApiKey })
                    StatusLine(
                        "Engine state",
                        when (status) {
                            AssistantStatus.Idle -> "Idle"
                            AssistantStatus.Listening -> "Monitoring"
                            AssistantStatus.Analyzing -> "Analyzing"
                            is AssistantStatus.Answered -> "Answer: ${status.answer.suggestedAnswer} (${(status.answer.confidence * 100).toInt()}%)"
                            is AssistantStatus.Error -> "Error: ${status.message}"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusLine(label: String, value: String, action: (() -> Unit)? = null) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextMuted, fontSize = 13.sp)
        if (action != null) {
            TextButton(onClick = action) { Text(value, color = AccentBlue, fontSize = 13.sp) }
        } else {
            Text(value, color = TextPrimary, fontSize = 13.sp)
        }
    }
}