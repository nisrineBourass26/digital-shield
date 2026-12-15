package com.digitalshield.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.digitalshield.app.filter.WebFilterVpnService
import com.digitalshield.app.parent.ParentSettings
import com.digitalshield.app.ui.Brand
import com.digitalshield.app.ui.ContentProtectionScreen
import com.digitalshield.app.ui.DigitalShieldTheme
import com.digitalshield.app.ui.DisclosureContent
import com.digitalshield.app.ui.DisclosureScreen
import com.digitalshield.app.ui.FeatureCard
import com.digitalshield.app.ui.HelpScreen
import com.digitalshield.app.ui.HeroHeader
import com.digitalshield.app.ui.ParentAreaScreen
import com.digitalshield.app.ui.ProtectionBanner
import com.digitalshield.app.ui.ReportScreen
import com.digitalshield.app.ui.ScreenTimeScreen
import com.digitalshield.app.ui.SectionTitle

enum class Screen(
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: ImageVector,
    val color: Color
) {
    Home(
        "Digital Shield", "", "Protecting children in their digital life.",
        Icons.Filled.Home, Brand.Indigo
    ),
    ScreenTime(
        "Screen time", "See how long apps are used",
        "How long each app was used today, compared with the limits of an age profile.",
        Icons.Filled.Timer, Brand.Teal
    ),
    ContentProtection(
        "Content protection", "Blocked websites on this phone",
        "Blocks inappropriate websites on this phone.",
        Icons.Filled.Language, Brand.Sky
    ),
    Cyberbullying(
        "Report cyberbullying", "Check a message that hurt you",
        "Paste a message that hurt or scared you. The analysis happens on this phone only.",
        Icons.Filled.Report, Brand.Orange
    ),
    SuspiciousContact(
        "Suspicious contact", "Check a stranger's message or link",
        "Paste a message from someone you do not know, or a link you received. The analysis happens on this phone only.",
        Icons.Filled.ReportProblem, Brand.Violet
    ),
    Help(
        "I need help", "Talk to someone you trust",
        "You can always ask for help. You are not in trouble.",
        Icons.Filled.SupportAgent, Brand.Pink
    ),
    About(
        "How Digital Shield protects me", "What the app does and does not do", "",
        Icons.Filled.Info, Brand.Indigo
    ),
    ParentArea(
        "Parent area", "Settings protected by a PIN",
        "Settings for parents. Protected by a PIN.",
        Icons.Filled.AdminPanelSettings, Brand.Navy
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DigitalShieldTheme {
                DigitalShieldApp()
            }
        }
    }
}

@Composable
fun DigitalShieldApp() {
    val context = LocalContext.current
    val parentSettings = remember { ParentSettings(context) }
    var accepted by remember { mutableStateOf(parentSettings.disclosureAccepted) }
    var current by remember { mutableStateOf(Screen.Home) }

    BackHandler(enabled = accepted && current != Screen.Home) {
        current = Screen.Home
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (accepted && current != Screen.Home) {
            ScreenTopBar(current) { current = Screen.Home }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!accepted) {
                HeroHeader()
                DisclosureScreen(
                    onAccept = {
                        parentSettings.disclosureAccepted = true
                        accepted = true
                    }
                )
            } else {
                when (current) {
                    Screen.Home -> HomeContent(onOpen = { current = it })
                    Screen.ScreenTime -> {
                        Text(current.description)
                        ScreenTimeScreen()
                    }
                    Screen.ContentProtection -> {
                        Text(current.description)
                        ContentProtectionScreen(parentMode = false)
                    }
                    Screen.Cyberbullying, Screen.SuspiciousContact -> {
                        ReportScreen(
                            prompt = current.description,
                            onNeedHelp = { current = Screen.Help }
                        )
                    }
                    Screen.Help -> {
                        Text(current.description)
                        HelpScreen()
                    }
                    Screen.About -> DisclosureContent()
                    Screen.ParentArea -> {
                        Text(current.description)
                        ParentAreaScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeContent(onOpen: (Screen) -> Unit) {
    HeroHeader()
    ProtectionBanner(on = WebFilterVpnService.isRunning)

    SectionTitle("Protection tools")
    listOf(
        Screen.ScreenTime,
        Screen.ContentProtection,
        Screen.Cyberbullying,
        Screen.SuspiciousContact
    ).forEach { screen ->
        FeatureCard(
            icon = screen.icon,
            color = screen.color,
            title = screen.title,
            subtitle = screen.subtitle,
            onClick = { onOpen(screen) }
        )
    }

    SectionTitle("Support")
    listOf(Screen.Help, Screen.About, Screen.ParentArea).forEach { screen ->
        FeatureCard(
            icon = screen.icon,
            color = screen.color,
            title = screen.title,
            subtitle = screen.subtitle,
            onClick = { onOpen(screen) }
        )
    }
}

@Composable
private fun ScreenTopBar(screen: Screen, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brand.gradient)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }
        Icon(screen.icon, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(10.dp))
        Text(
            screen.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
