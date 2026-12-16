package io.github.arjade25.slopfilter.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.github.arjade25.slopfilter.data.DebugEntry
import io.github.arjade25.slopfilter.data.DebugLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Shows what the service read from Instagram, newest first.
 * Instagram's view ids change often; use the raw list to retune ReelTextParser.
 */
@Composable
fun DebugScreen() {
    val entries by DebugLog.entries.collectAsState()
    Column(Modifier.padding(16.dp)) {
        TextButton(onClick = { DebugLog.clear() }) { Text("Clear") }
        if (entries.isEmpty()) {
            Text("Nothing read yet. Turn the service on and open Reels in Instagram.")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(entries) { DebugCard(it) }
        }
    }
}

@Composable
private fun DebugCard(entry: DebugEntry) {
    var expanded by remember { mutableStateOf(false) }
    val time = remember(entry.timestamp) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(entry.timestamp))
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("$time  ${entry.decision}", style = MaterialTheme.typography.titleSmall)
            Text("Handle: ${entry.snapshot.handle ?: "not found"}")
            Text("Caption: ${entry.snapshot.caption?.take(120) ?: "not found"}")
            Text("Hashtags: ${entry.snapshot.hashtags.joinToString(" ") { "#$it" }.ifEmpty { "none" }}")
            Text("AI label: ${if (entry.snapshot.hasAiLabel) "yes" else "no"}   Ad: ${if (entry.snapshot.isAd) "yes" else "no"}")
            TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Hide raw texts" else "Show raw texts (${entry.rawNodes.size})")
            }
            if (expanded) {
                entry.rawNodes.forEach { node ->
                    Text(
                        "${node.viewId?.substringAfter(":id/") ?: "-"} | ${node.text ?: ""} | ${node.contentDescription ?: ""}",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
