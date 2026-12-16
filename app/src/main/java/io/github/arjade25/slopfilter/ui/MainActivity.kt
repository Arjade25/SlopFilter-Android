package io.github.arjade25.slopfilter.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import io.github.arjade25.slopfilter.SlopFilterApp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as SlopFilterApp).repository
        setContent {
            MaterialTheme {
                Surface {
                    val accepted by repository.disclosureAccepted.collectAsState(initial = null)
                    val scope = rememberCoroutineScope()
                    when (accepted) {
                        null -> Unit // still loading
                        false -> DisclosureScreen(
                            onAccept = { scope.launch { repository.setDisclosureAccepted(true) } },
                            onDecline = { finish() },
                        )
                        true -> HomeScreen(repository)
                    }
                }
            }
        }
    }
}
