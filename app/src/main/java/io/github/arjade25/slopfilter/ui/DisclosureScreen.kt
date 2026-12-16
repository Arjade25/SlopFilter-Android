package io.github.arjade25.slopfilter.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Prominent disclosure shown before the user is sent to Accessibility settings,
 * as Google Play asks of apps that use the AccessibilityService API but are not accessibility tools.
 */
@Composable
fun DisclosureScreen(onAccept: () -> Unit, onDecline: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Before you turn on SlopFilter", style = MaterialTheme.typography.headlineSmall)
        Text(
            "SlopFilter uses Android's Accessibility Service to read the Instagram Reel on your screen: " +
                "the creator's name, the caption, hashtags and Instagram's \"AI info\" label.",
        )
        Text(
            "It uses this only to cover Reels that match rules you set: creators you block, " +
                "Reels Instagram labels as AI, and keywords you choose.",
        )
        Text(
            "Everything stays on this phone. SlopFilter never taps, swipes, likes or changes anything " +
                "in Instagram, and it does not read other apps.",
        )
        Text("SlopFilter is not an accessibility tool for people with disabilities.")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onDecline) { Text("Not now") }
            Button(onClick = onAccept) { Text("I agree") }
        }
    }
}
