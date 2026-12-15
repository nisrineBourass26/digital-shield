package com.digitalshield.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Plain-language explanation for the child of exactly what the app does. */
@Composable
fun DisclosureContent() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("This app helps keep you safe online. Here is exactly what it does:")

        InfoRow(
            Icons.Filled.Timer, Brand.Teal, "Screen time",
            "It counts how long you use apps such as TikTok, Instagram, WhatsApp and Facebook, " +
                "and shows the limits your parent chose. It never reads your messages."
        )
        InfoRow(
            Icons.Filled.Language, Brand.Sky, "Websites",
            "It can block websites that are not suitable for your age. It only looks at website names. " +
                "It does not see what you do on a website."
        )
        InfoRow(
            Icons.Filled.VerifiedUser, Brand.Violet, "Checking a message",
            "If you paste a message or link into Digital Shield, it checks it on this phone and tells you " +
                "if it looks risky. Nothing is sent anywhere."
        )
        InfoRow(
            Icons.Filled.AdminPanelSettings, Brand.Indigo, "Your parent",
            "Your parent can change the settings with a PIN. They cannot read your private messages through this app."
        )
        InfoRow(
            Icons.Filled.SupportAgent, Brand.Pink, "Asking for help",
            "You can use the \"I need help\" button at any time. You are never in trouble for asking."
        )

        Text(
            "Digital Shield is an automatic helper, not a judge. It can make mistakes. " +
                "If something worries you, talk to a trusted adult.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun DisclosureScreen(onAccept: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            "Welcome!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        DisclosureContent()
        Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) {
            Text("I understand")
        }
    }
}
