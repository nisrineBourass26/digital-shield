package com.digitalshield.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.digitalshield.app.analysis.AnalysisResult
import com.digitalshield.app.analysis.Language
import com.digitalshield.app.analysis.RiskAnalyzer
import com.digitalshield.app.analysis.RiskLevel
import com.digitalshield.app.help.HelpMessage

/** Paste a message, tap Analyze, read the result. Everything runs on the phone. */
@Composable
fun ReportScreen(prompt: String, onNeedHelp: () -> Unit) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<AnalysisResult?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(prompt)

        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                result = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 140.dp),
            label = { Text("Paste the message or conversation") }
        )

        Button(
            onClick = { result = RiskAnalyzer.analyze(text) },
            enabled = text.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Analyze")
        }

        result?.let { analysis ->
            ResultCard(analysis)

            if (analysis.level != RiskLevel.LOW) {
                Button(
                    onClick = {
                        val message = HelpMessage.fromAnalysis(
                            analysis.level,
                            analysis.indicators.map { it.label }
                        )
                        shareText(context, message, "Send to a trusted adult")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Tell a trusted adult")
                }
                Text(
                    "This sends only a short note. The message itself is not included, and you can edit the note first.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            OutlinedButton(
                onClick = onNeedHelp,
                modifier = Modifier.fillMaxWidth()
            ) { Text("I need more help") }
        }
    }
}

@Composable
private fun ResultCard(result: AnalysisResult) {
    val title: String
    val color: Color
    val icon: ImageVector
    when (result.level) {
        RiskLevel.LOW -> {
            title = "Low risk"
            color = Brand.Green
            icon = Icons.Filled.CheckCircle
        }
        RiskLevel.MEDIUM -> {
            title = "Medium risk"
            color = Color(0xFFEF6C00)
            icon = Icons.Filled.Warning
        }
        RiskLevel.HIGH -> {
            title = "High risk"
            color = Brand.Red
            icon = Icons.Filled.Error
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(36.dp))
                Spacer(Modifier.width(10.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
            }
            Text("Language: " + languageLabel(result.language))

            if (result.reasons.isNotEmpty()) {
                Text("Why:", fontWeight = FontWeight.Bold)
                result.reasons.forEach { Text("• $it") }
            }

            Text(result.recommendedAction)

            if (result.requiresHumanReview) {
                Text("A trusted adult should look at this.", fontWeight = FontWeight.Bold)
            }

            Text(
                "This is an automatic estimate, not a verdict. It can be wrong.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun languageLabel(language: Language): String = when (language) {
    Language.ARABIC -> "Arabic"
    Language.DARIJA_LATIN -> "Darija (Latin letters)"
    Language.FRENCH -> "French"
    Language.ENGLISH -> "English"
    Language.UNKNOWN -> "Not detected"
}
