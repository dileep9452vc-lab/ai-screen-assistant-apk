package com.aiscreen.assistant.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiscreen.assistant.domain.AiConfig
import com.aiscreen.assistant.domain.AiProviderType

@Composable
fun ConfigScreen(
    config: AiConfig,
    onBack: () -> Unit,
    onSave: (AiConfig, String?) -> Unit
) {
    var selected by remember { mutableStateOf(config.provider) }
    var model by remember { mutableStateOf(config.model) }
    var baseUrl by remember { mutableStateOf(config.baseUrl) }
    var apiKey by remember { mutableStateOf("") }
    var interval by remember { mutableStateOf(config.captureIntervalMs.toString()) }

    Surface(modifier = Modifier.fillMaxSize(), color = BgCharcoal) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("API Configuration", color = TextPrimary, fontSize = 18.sp)
                TextButton(onClick = onBack) { Text("Back", color = TextMuted) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AiProviderType.entries.forEach { provider ->
                    TextButton(onClick = {
                        selected = provider
                        model = provider.defaultModel
                        baseUrl = provider.defaultBaseUrl
                    }) {
                        Text(provider.name.take(6), color = if (selected == provider) AccentBlue else TextMuted, fontSize = 12.sp)
                    }
                }
            }

            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text("API Key (encrypted via Android Keystore)") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("Base URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = interval, onValueChange = { interval = it }, label = { Text("Capture interval (ms)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

            Text(
                "Only extracted text from recognized questions is sent to your chosen AI endpoint. Raw screenshots are never saved or uploaded.",
                color = TextMuted,
                fontSize = 12.sp
            )

            Button(
                onClick = {
                    val updated = config.copy(
                        provider = selected,
                        model = model,
                        baseUrl = baseUrl,
                        captureIntervalMs = interval.toLongOrNull() ?: 2_500L
                    )
                    onSave(updated, apiKey.takeIf { it.isNotBlank() })
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Save configuration")
            }
        }
    }
}