package com.digitalshield.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class Screen(val title: String, val description: String) {
    Home("Digital Shield", "Protecting children in their digital life."),
    ScreenTime("Screen time", "Coming next: app usage statistics and daily limits."),
    ContentProtection("Content protection", "Coming later: website and domain filtering."),
    Cyberbullying("Report cyberbullying", "Coming later: analyze a message or screenshot shared by the child."),
    SuspiciousContact("Suspicious contact", "Coming later: detect risky requests and suspicious links.")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DigitalShieldApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalShieldApp() {
    var current by remember { mutableStateOf(Screen.Home) }

    BackHandler(enabled = current != Screen.Home) {
        current = Screen.Home
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(current.title) }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(current.description)

            if (current == Screen.Home) {
                Screen.values()
                    .filter { it != Screen.Home }
                    .forEach { screen ->
                        Button(
                            onClick = { current = screen },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(screen.title)
                        }
                    }
            } else {
                Button(onClick = { current = Screen.Home }) {
                    Text("Back")
                }
            }
        }
    }
}
