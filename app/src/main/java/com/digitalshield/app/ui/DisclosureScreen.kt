package com.digitalshield.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("This app helps keep you safe online. Here is exactly what it does:")

        Text("Screen time", fontWeight = FontWeight.Bold)
        Text(
            "It counts how long you use apps such as TikTok, Instagram, WhatsApp and Facebook, " +
                "and shows the limits your parent chose. It never reads your messages."
        )

        Text("Websites", fontWeight = FontWeight.Bold)
        Text(
            "It can block websites that are not suitable for your age. It only looks at website names. " +
                "It does not see what you do on a website."
        )

        Text("Checking a message", fontWeight = FontWeight.Bold)
        Text(
            "If you paste a message or link into Digital Shield, it checks it on this phone and tells you " +
                "if it looks risky. Nothing is sent anywhere."
        )

        Text("Your parent", fontWeight = FontWeight.Bold)
        Text(
            "Your parent can change the settings with a PIN. They cannot read your private messages through this app."
        )

        Text("Asking for help", fontWeight = FontWeight.Bold)
        Text("You can use the \"I need help\" button at any time. You are never in trouble for asking.")

        Text(
            "Digital Shield is an automatic helper, not a judge. It can make mistakes. " +
                "If something worries you, talk to a trusted adult.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun DisclosureScreen(onAccept: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Welcome to Digital Shield", style = MaterialTheme.typography.headlineSmall)
        DisclosureContent()
        Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) {
            Text("I understand")
        }
    }
}
