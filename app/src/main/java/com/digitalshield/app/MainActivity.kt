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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.digitalshield.app.ui.ContentProtectionScreen
import com.digitalshield.app.ui.ReportScreen
import com.digitalshield.app.ui.ScreenTimeScreen

enum class Screen(val title: String, val description: String) {
    Home("Digital Shield", "Protecting children in their digital life."),
    ScreenTime("Screen time", "How long each app was used today, compared with the limits of an age profile."),
    ContentProtection("Content protection", "Blocks inappropriate websites on this phone."),
    Cyberbullying(
        "Report cyberbullying",
        "Paste a message that hurt or scared you. The analysis happens on this phone only."
    ),
    SuspiciousContact(
        "Suspicious contact",
        "Paste a message from someone you do not know, or a link you received. The analysis happens on this phone only."
    )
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (current) {
                Screen.Home -> {
                    Text(current.description)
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
                }
                Screen.ScreenTime -> {
                    Text(current.description)
                    ScreenTimeScreen()
                    Button(onClick = { current = Screen.Home }) {
                        Text("Back")
                    }
                }
                Screen.ContentProtection -> {
                    Text(current.description)
                    ContentProtectionScreen()
                    Button(onClick = { current = Screen.Home }) {
                        Text("Back")
                    }
                }
                Screen.Cyberbullying, Screen.SuspiciousContact -> {
                    ReportScreen(prompt = current.description)
                    Button(onClick = { current = Screen.Home }) {
                        Text("Back")
                    }
                }
            }
        }
    }
}
