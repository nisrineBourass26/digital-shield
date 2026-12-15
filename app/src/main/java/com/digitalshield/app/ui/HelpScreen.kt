package com.digitalshield.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.digitalshield.app.help.HelpMessage
import com.digitalshield.app.help.HelpResources

@Composable
fun HelpScreen() {
    val context = LocalContext.current
    val childLine = HelpResources.childLine

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("You are not in trouble. If something online scares or hurts you, you can ask for help.")

        Button(
            onClick = { shareText(context, HelpMessage.generic(), "Send to a trusted adult") },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Message a trusted adult") }

        Text("Child helpline", fontWeight = FontWeight.Bold)
        Text("${childLine.name}: ${childLine.displayNumber}. ${childLine.description}")
        Button(
            onClick = { dialNumber(context, childLine.dialNumber) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Call ${childLine.displayNumber}") }
        OutlinedButton(
            onClick = { openLink(context, HelpResources.CHILD_LINE_WEBSITE) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Open 2511.ma") }

        Text("If you are in danger right now", fontWeight = FontWeight.Bold)
        HelpResources.emergency.forEach { line ->
            Text("${line.name}: ${line.description}")
            Button(
                onClick = { dialNumber(context, line.dialNumber) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Call ${line.displayNumber}") }
        }

        Text(
            "These numbers are for Morocco. The call button opens your phone and you still press call yourself.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
