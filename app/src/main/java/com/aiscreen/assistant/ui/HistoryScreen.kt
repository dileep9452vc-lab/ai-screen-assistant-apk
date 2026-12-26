package com.aiscreen.assistant.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiscreen.assistant.data.AnswerHistoryEntity

@Composable
fun HistoryScreen(
    items: List<AnswerHistoryEntity>,
    onBack: () -> Unit,
    onClear: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = BgCharcoal) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("History", color = TextPrimary, fontSize = 18.sp)
                Row {
                    if (items.isNotEmpty()) TextButton(onClick = onClear) { Text("Clear", color = TextMuted) }
                    TextButton(onClick = onBack) { Text("Back", color = TextMuted) }
                }
            }
            if (items.isEmpty()) {
                Text("No saved responses yet.", color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 24.dp))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(items, key = { it.id }) { row ->
                        Surface(color = SurfaceGraphite, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(row.question, color = TextPrimary, fontSize = 13.sp, maxLines = 2)
                                Text(
                                    "Answer: ${row.suggestedAnswer} · ${(row.confidence * 100).toInt()}% · ${row.latencyMs}ms",
                                    color = AccentBlue,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}