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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.digitalshield.app.filter.WebFilterVpnService
import com.digitalshield.app.parent.ParentSettings
import com.digitalshield.app.ui.ContentProtectionScreen
import com.digitalshield.app.ui.DisclosureContent
import com.digitalshield.app.ui.DisclosureScreen
import com.digitalshield.app.ui.HelpScreen
import com.digitalshield.app.ui.ParentAreaScreen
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
    ),
    Help("I need help", "You can always ask for help. You are not in trouble."),
    About("How Digital Shield protects me", ""),
    ParentArea("Parent area", "Settings for parents. Protected by a PIN.")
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
    val context = LocalContext.current
    val parentSettings = remember { ParentSettings(context) }
    var accepted by remember { mutableStateOf(parentSettings.disclosureAccepted) }
    var current by remember { mutableStateOf(Screen.Home) }

    BackHandler(enabled = accepted && current != Screen.Home) {
        current = Screen.Home
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (accepted) current.title else "Digital Shield") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!accepted) {
                DisclosureScreen(
                    onAccept = {
                        parentSettings.disclosureAccepted = true
                        accepted = true
                    }
                )
            } else {
                when (current) {
                    Screen.Home -> {
                        Text(current.description)
                        if (!WebFilterVpnService.isRunning) {
                            Text(
                                "Website protection is OFF. A parent can turn it on in the Parent area.",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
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
                        BackButton { current = Screen.Home }
                    }
                    Screen.ContentProtection -> {
                        Text(current.description)
                        ContentProtectionScreen(parentMode = false)
                        BackButton { current = Screen.Home }
                    }
                    Screen.Cyberbullying, Screen.SuspiciousContact -> {
                        ReportScreen(
                            prompt = current.description,
                            onNeedHelp = { current = Screen.Help }
                        )
                        BackButton { current = Screen.Home }
                    }
                    Screen.Help -> {
                        Text(current.description)
                        HelpScreen()
                        BackButton { current = Screen.Home }
                    }
                    Screen.About -> {
                        DisclosureContent()
                        BackButton { current = Screen.Home }
                    }
                    Screen.ParentArea -> {
                        Text(current.description)
                        ParentAreaScreen()
                        BackButton { current = Screen.Home }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    Button(onClick = onClick) {
        Text("Back")
    }
}
