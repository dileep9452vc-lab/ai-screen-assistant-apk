package com.aiscreen.assistant.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiscreen.assistant.domain.AiConfig
import com.aiscreen.assistant.domain.AiProviderType
import com.aiscreen.assistant.domain.ExplanationLanguage
import com.aiscreen.assistant.domain.OcrLanguageMode

@Composable
fun ConfigScreen(
    config: AiConfig,
    hasSavedKey: Boolean,
    connectionTest: ConnectionTestState,
    onTestConnection: (AiConfig, String) -> Unit,
    onSave: (AiConfig, String?) -> Unit
) {
    val accent = parseComposeColor(config.overlayColorHex)
    var selected by remember { mutableStateOf(config.provider) }
    var model by remember { mutableStateOf(config.model) }
    var baseUrl by remember { mutableStateOf(config.baseUrl) }
    var apiKey by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var interval by remember { mutableStateOf(config.captureIntervalMs.toString()) }
    var langMode by remember { mutableStateOf(config.languageMode) }
    var expLang by remember { mutableStateOf(config.explanationLanguage) }
    var threshold by remember { mutableDoubleStateOf(config.confidenceThreshold) }
    var autoMinimize by remember { mutableStateOf(config.autoMinimizeWhenIdle) }
    var enableCache by remember { mutableStateOf(config.enableCache) }
    var saveHistory by remember { mutableStateOf(config.saveHistory) }
    var savedBanner by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accent,
        unfocusedBorderColor = BorderHairline,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = accent,
        unfocusedLabelColor = TextMuted
    )

    fun buildDraft(): AiConfig = config.copy(
        provider = selected,
        model = model.trim().ifBlank { selected.defaultModel },
        baseUrl = baseUrl.trim().ifBlank { selected.defaultBaseUrl },
        captureIntervalMs = interval.toLongOrNull()?.coerceIn(650L, 10_000L) ?: 950L,
        languageMode = langMode,
        explanationLanguage = expLang,
        confidenceThreshold = threshold,
        autoMinimizeWhenIdle = autoMinimize,
        enableCache = enableCache,
        saveHistory = saveHistory
    )

    Surface(modifier = Modifier.fillMaxSize(), color = BgCharcoal) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text("AI & Engine Config", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Keys stay encrypted in Android Keystore", color = TextMuted, fontSize = 11.5.sp)
            }

            Surface(
                color = SurfaceGraphite,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AI Provider", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    val providers = listOf(
                        AiProviderType.GEMINI to "Gemini",
                        AiProviderType.OPENAI_COMPATIBLE to "OpenAI",
                        AiProviderType.ANTHROPIC to "Claude",
                        AiProviderType.CUSTOM to "Custom"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        providers.forEach { (provider, label) ->
                            val active = selected == provider
                            Button(
                                onClick = {
                                    selected = provider
                                    model = provider.defaultModel
                                    baseUrl = provider.defaultBaseUrl
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (active) accent.copy(alpha = 0.22f) else SurfaceElevated,
                                    contentColor = if (active) accent else TextMuted
                                ),
                                border = BorderStroke(1.dp, if (active) accent else BorderHairline),
                                modifier = Modifier.weight(1f)
                            ) { Text(label, fontSize = 11.5.sp, maxLines = 1) }
                        }
                    }

                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it; savedBanner = false },
                        label = { Text(if (hasSavedKey) "API Key (leave blank to keep saved)" else "API Key") },
                        visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showKey = !showKey }) {
                                Icon(if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null, tint = TextMuted)
                            }
                        },
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (selected == AiProviderType.GEMINI) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("gemini-2.5-flash-lite" to "Flash-Lite (Fast)", "gemini-2.5-flash" to "2.5 Flash").forEach { (m, label) ->
                                val active = model == m
                                OutlinedButton(
                                    onClick = { model = m },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (active) accent else BorderHairline),
                                    modifier = Modifier.weight(1f)
                                ) { Text(label, fontSize = 11.sp, color = if (active) accent else TextMuted, maxLines = 1) }
                            }
                        }
                    }

                    OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model") }, colors = fieldColors, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("Base URL") }, colors = fieldColors, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(), singleLine = true)

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { onTestConnection(buildDraft(), apiKey) },
                            enabled = connectionTest !is ConnectionTestState.Testing,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderHairline)
                        ) {
                            if (connectionTest is ConnectionTestState.Testing) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = accent)
                                Spacer(Modifier.width(6.dp))
                                Text("Testing…", fontSize = 12.sp, color = TextPrimary)
                            } else {
                                Text("Test connection", fontSize = 12.sp, color = accent, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        when (connectionTest) {
                            is ConnectionTestState.Success -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("OK · ${connectionTest.latencyMs}ms", color = AccentEmerald, fontSize = 12.sp)
                            }
                            is ConnectionTestState.Error -> Text(connectionTest.message.take(38), color = AccentRed, fontSize = 11.5.sp)
                            else -> {}
                        }
                    }
                }
            }

            Surface(
                color = SurfaceGraphite,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("OCR Language", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OcrLanguageMode.entries.forEach { mode ->
                            val active = langMode == mode
                            Button(
                                onClick = { langMode = mode },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (active) accent.copy(alpha = 0.22f) else SurfaceElevated,
                                    contentColor = if (active) accent else TextMuted
                                ),
                                border = BorderStroke(1.dp, if (active) accent else BorderHairline),
                                modifier = Modifier.weight(1f)
                            ) { Text(if (mode == OcrLanguageMode.BILINGUAL) "Hi+En" else mode.label, fontSize = 11.sp, maxLines = 1) }
                        }
                    }

                    Text("Explanation language", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        ExplanationLanguage.entries.forEach { mode ->
                            val active = expLang == mode
                            OutlinedButton(
                                onClick = { expLang = mode },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (active) accent else BorderHairline),
                                modifier = Modifier.weight(1f)
                            ) { Text(mode.label, fontSize = 11.5.sp, color = if (active) accent else TextMuted, maxLines = 1) }
                        }
                    }

                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Uncertainty threshold", color = TextPrimary, fontSize = 13.sp)
                            Text("${(threshold * 100).toInt()}%", color = accent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = threshold.toFloat(),
                            onValueChange = { threshold = it.toDouble() },
                            valueRange = 0.35f..0.90f,
                            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent, inactiveTrackColor = SurfaceElevated)
                        )
                    }

                    OutlinedTextField(
                        value = interval,
                        onValueChange = { interval = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Scan interval (ms, 650–10000)") },
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    ConfigSwitch("Smart answer cache", "Instant results for repeated questions", enableCache, accent) { enableCache = it }
                    ConfigSwitch("Auto-minimize Full pill", "Collapse pill when no question is visible", autoMinimize, accent) { autoMinimize = it }
                    ConfigSwitch("Save answer history", "Keep recent questions locally", saveHistory, accent) { saveHistory = it }
                }
            }

            if (savedBanner) {
                Text("Configuration saved.", color = AccentEmerald, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
            }

            Button(
                onClick = {
                    onSave(buildDraft(), apiKey.takeIf { it.isNotBlank() })
                    apiKey = ""
                    savedBanner = true
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("Save configuration", color = onAccentText(accent), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun ConfigSwitch(title: String, subtitle: String, checked: Boolean, accent: androidx.compose.ui.graphics.Color, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 13.sp)
            Text(subtitle, color = TextMuted, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = accent))
    }
}