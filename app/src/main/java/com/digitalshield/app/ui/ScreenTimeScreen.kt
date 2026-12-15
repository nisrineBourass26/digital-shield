package com.digitalshield.app.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.digitalshield.app.parent.ParentSettings
import com.digitalshield.app.screentime.AgeProfiles
import com.digitalshield.app.screentime.AppDecision
import com.digitalshield.app.screentime.AppStatus
import com.digitalshield.app.screentime.DefaultPolicies
import com.digitalshield.app.screentime.KnownApps
import com.digitalshield.app.screentime.ScreenTimeEngine
import com.digitalshield.app.usage.UsageReader
import java.time.LocalTime

private val trackedApps = listOf(
    KnownApps.TIKTOK,
    KnownApps.INSTAGRAM,
    KnownApps.WHATSAPP,
    KnownApps.FACEBOOK
)

/** The child's view: today's usage against the limits of the age profile the parent chose. */
@Composable
fun ScreenTimeScreen() {
    val context = LocalContext.current
    val reader = remember { UsageReader(context) }
    val parent = remember { ParentSettings(context) }
    var hasPermission by remember { mutableStateOf(reader.hasPermission()) }
    var usage by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var profileIndex by remember { mutableStateOf(parent.ageProfileIndex) }

    fun refresh() {
        profileIndex = parent.ageProfileIndex
        hasPermission = reader.hasPermission()
        usage = if (hasPermission) reader.todayUsageSeconds() else emptyMap()
    }

    LaunchedEffect(Unit) { refresh() }

    val profile = AgeProfiles.all[profileIndex]
    val policy = DefaultPolicies.forAge(profile.representativeAge)
    val now = LocalTime.now()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Age profile: ${profile.label} (chosen by your parent)", fontWeight = FontWeight.Bold)

        if (ScreenTimeEngine.isBedtime(now, policy.bedtime)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFC62828).copy(alpha = 0.12f))
            ) {
                Text(
                    "Bedtime is active until ${policy.bedtime.end}.",
                    modifier = Modifier.padding(12.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        } else if (policy.bedtime.enabled) {
            Text("Bedtime for this profile: ${policy.bedtime.start} to ${policy.bedtime.end}")
        }

        if (!hasPermission) {
            Text(
                "To show how long each app is used, Android needs you to allow \"Usage access\" " +
                    "for Digital Shield. It only reads the time spent per app, never messages or content."
            )
            Button(
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Allow usage access") }
            OutlinedButton(
                onClick = { refresh() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("I allowed it, refresh") }
        } else {
            OutlinedButton(
                onClick = { refresh() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Refresh") }

            trackedApps.forEach { packageName ->
                val decision = ScreenTimeEngine.evaluateApp(
                    policy, packageName, usage[packageName] ?: 0L, now
                )
                AppUsageCard(decision)
            }

            Text(
                "This version shows usage and warnings. It does not lock apps.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun AppUsageCard(decision: AppDecision) {
    val color = when (decision.status) {
        AppStatus.OK -> Color(0xFF2E7D32)
        AppStatus.WARNING -> Color(0xFFEF6C00)
        AppStatus.LIMIT_REACHED -> Color(0xFFC62828)
        AppStatus.BEDTIME -> Color(0xFFC62828)
    }
    val limit = decision.limitMinutes
    val limitText = when {
        limit == null -> "no limit"
        limit == 0 -> "not allowed at this age"
        else -> "limit $limit min"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(KnownApps.nameOf(decision.packageName), fontWeight = FontWeight.Bold)
            Text("Used today: ${decision.usedMinutes} min, $limitText")
            if (limit != null && limit > 0) {
                val fraction = (decision.usedMinutes.toFloat() / limit).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth(),
                    color = color
                )
            }
            Text(decision.message, color = color)
        }
    }
}
