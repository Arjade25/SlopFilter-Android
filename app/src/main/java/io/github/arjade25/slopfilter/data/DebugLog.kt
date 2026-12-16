package io.github.arjade25.slopfilter.data

import io.github.arjade25.slopfilter.domain.NodeText
import io.github.arjade25.slopfilter.domain.ReelSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class DebugEntry(
    val timestamp: Long,
    val snapshot: ReelSnapshot,
    val decision: String,
    val rawNodes: List<NodeText>,
)

/** In-memory log of what the service read, shown on the Debug screen. Never written to disk. */
object DebugLog {
    private const val MAX_ENTRIES = 30
    private val _entries = MutableStateFlow<List<DebugEntry>>(emptyList())
    val entries: StateFlow<List<DebugEntry>> = _entries

    fun record(entry: DebugEntry) {
        _entries.update { (listOf(entry) + it).take(MAX_ENTRIES) }
    }

    fun clear() {
        _entries.value = emptyList()
    }
}
