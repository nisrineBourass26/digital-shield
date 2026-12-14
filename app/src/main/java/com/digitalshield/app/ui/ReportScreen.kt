package com.digitalshield.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.digitalshield.app.analysis.AnalysisResult
import com.digitalshield.app.analysis.Language
import com.digitalshield.app.analysis.RiskAnalyzer
import com.digitalshield.app.analysis.RiskLevel

/** Paste a message, tap Analyze, read the result. Everything runs on the phone. */
@Composable
fun ReportScreen(prompt: String) {
    var text by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<AnalysisResult?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
            Text("Analyze")
        }

        result?.let { ResultCard(it) }
    }
}

@Composable
private fun ResultCard(result: AnalysisResult) {
    val title: String
    val color: Color
    when (result.level) {
        RiskLevel.LOW -> {
            title = "Low risk"
            color = Color(0xFF2E7D32)
        }
        RiskLevel.MEDIUM -> {
            title = "Medium risk"
            color = Color(0xFFEF6C00)
        }
        RiskLevel.HIGH -> {
            title = "High risk"
            color = Color(0xFFC62828)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = color)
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
