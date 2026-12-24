package io.github.arjade25.slopfilter.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.arjade25.slopfilter.data.RulesRepository
import io.github.arjade25.slopfilter.domain.UserRules
import io.github.arjade25.slopfilter.service.SlopAccessibilityService
import kotlinx.coroutines.launch

private val TABS = listOf("Rules", "Blocklist", "Keywords", "Debug")

@Composable
fun HomeScreen(repository: RulesRepository) {
    var tab by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        ServiceStatusCard()
        TabRow(selectedTabIndex = tab) {
            TABS.forEachIndexed { i, title ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(title) })
            }
        }
        when (tab) {
            0 -> RulesTab(repository)
            1 -> BlocklistTab(repository)
            2 -> KeywordsTab(repository)
            else -> DebugScreen()
        }
    }
}

@Composable
private fun ServiceStatusCard() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(isServiceEnabled(context)) }
    LifecycleResumeEffect(Unit) {
        enabled = isServiceEnabled(context)
        onPauseOrDispose { }
    }
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (enabled) "SlopFilter is on" else "SlopFilter is off",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                if (enabled) "It's watching Instagram Reels for your rules."
                else "Turn on \"SlopFilter Reel reader\" in Accessibility settings.",
            )
            if (!enabled) {
                Button(onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }) { Text("Open Accessibility settings") }
            }
        }
    }
}

private fun isServiceEnabled(context: Context): Boolean {
    val enabled = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
    ) ?: return false
    val ours = "${context.packageName}/${SlopAccessibilityService::class.java.name}"
    return enabled.split(':').any { it.equals(ours, ignoreCase = true) }
}

@Composable
private fun RulesTab(repository: RulesRepository) {
    val rules by repository.rules.collectAsState(initial = UserRules())
    val scope = rememberCoroutineScope()
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SwitchRow("Filter Reels", "Master switch for all rules.", rules.filterEnabled) {
            scope.launch { repository.setFilterEnabled(it) }
        }
        SwitchRow(
            "Hide AI-labelled Reels",
            "Covers Reels that Instagram marks with \"AI info\".",
            rules.hideAiLabelled,
        ) { scope.launch { repository.setHideAiLabelled(it) } }
        Text(
            "Creators on your blocklist and Reels matching your keywords are always covered while filtering is on.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun BlocklistTab(repository: RulesRepository) {
    val creators by repository.blockedCreators.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    EditableList(
        label = "Instagram handle",
        items = creators.map { "@${it.handle}" },
        onAdd = { scope.launch { repository.blockCreator(it) } },
        onRemove = { scope.launch { repository.unblockCreator(it.removePrefix("@")) } },
    )
}

@Composable
private fun KeywordsTab(repository: RulesRepository) {
    val keywords by repository.keywords.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    EditableList(
        label = "Keyword or #hashtag",
        hint = "Matches whole words in the caption and hashtags. Use #tag for one exact hashtag, " +
            "and end a word with * to match its start (ai* also matches \"aiart\").",
        items = keywords.map { it.keyword },
        onAdd = { scope.launch { repository.addKeyword(it) } },
        onRemove = { scope.launch { repository.removeKeyword(it) } },
    )
}

@Composable
private fun EditableList(
    label: String,
    items: List<String>,
    hint: String? = null,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
) {
    var input by remember { mutableStateOf("") }
    Column(Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text(label) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.padding(4.dp))
            Button(onClick = {
                if (input.isNotBlank()) onAdd(input)
                input = ""
            }) { Text("Add") }
        }
        if (hint != null) {
            Text(hint, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodySmall)
        }
        if (items.isEmpty()) {
            Text("Nothing here yet.", Modifier.padding(top = 16.dp))
        }
        LazyColumn {
            items(items) { item ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(item, Modifier.weight(1f))
                    TextButton(onClick = { onRemove(item) }) { Text("Remove") }
                }
                HorizontalDivider()
            }
        }
    }
}
