package com.digitalshield.app.ui

import android.app.Activity
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.digitalshield.app.filter.BlockCategory
import com.digitalshield.app.filter.FilterSettings
import com.digitalshield.app.filter.WebFilterVpnService
import kotlinx.coroutines.delay

@Composable
fun ContentProtectionScreen(parentMode: Boolean = false) {
    val context = LocalContext.current
    val settings = remember { FilterSettings(context) }

    var running by remember { mutableStateOf(WebFilterVpnService.isRunning) }
    var categories by remember { mutableStateOf(settings.categories()) }
    var customBlocked by remember { mutableStateOf(settings.customBlocked().sorted()) }
    var customAllowed by remember { mutableStateOf(settings.customAllowed().sorted()) }
    var blockedToday by remember { mutableStateOf(settings.blockedToday()) }
    var recent by remember { mutableStateOf(settings.recentBlocked()) }
    var newDomain by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    fun refresh() {
        running = WebFilterVpnService.isRunning
        categories = settings.categories()
        customBlocked = settings.customBlocked().sorted()
        customAllowed = settings.customAllowed().sorted()
        blockedToday = settings.blockedToday()
        recent = settings.recentBlocked()
    }

    val vpnPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            settings.enabled = true
            WebFilterVpnService.start(context)
            running = true
        }
    }

    fun turnOn() {
        val permissionIntent = VpnService.prepare(context)
        if (permissionIntent != null) {
            vpnPermission.launch(permissionIntent)
        } else {
            settings.enabled = true
            WebFilterVpnService.start(context)
            running = true
        }
    }

    fun turnOff() {
        settings.enabled = false
        WebFilterVpnService.stop(context)
        running = false
    }

    LaunchedEffect(Unit) {
        while (true) {
            refresh()
            delay(2000)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = (if (running) Color(0xFF2E7D32) else Color(0xFF757575)).copy(alpha = 0.12f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (running) "Website protection is ON" else "Website protection is OFF",
                    fontWeight = FontWeight.Bold
                )
                if (parentMode) {
                    Switch(
                        checked = running,
                        onCheckedChange = { on -> if (on) turnOn() else turnOff() }
                    )
                }
            }
        }

        if (parentMode) {
            Text("Blocked categories", fontWeight = FontWeight.Bold)
            BlockCategory.values().forEach { category ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(category.label)
                    Switch(
                        checked = category in categories,
                        onCheckedChange = { on ->
                            settings.setCategory(category, on)
                            categories = settings.categories()
                        }
                    )
                }
            }
        } else {
            val names = categories.joinToString(", ") { it.label }
            Text(
                if (names.isEmpty()) "No categories are blocked right now." else "Blocked for you: $names",
                fontWeight = FontWeight.Bold
            )
            if (!running) {
                Text("Protection is off. Ask your parent to turn it on.")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Blocked today: $blockedToday", fontWeight = FontWeight.Bold)
                if (recent.isEmpty()) {
                    Text("Nothing blocked yet today.")
                } else {
                    recent.take(10).forEach { Text("• $it") }
                }
            }
        }

        if (parentMode) {
            Text("Your own lists", fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = newDomain,
                onValueChange = {
                    newDomain = it
                    message = ""
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Website, for example example.com") }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (settings.addCustomBlocked(newDomain)) {
                            newDomain = ""
                            message = "Added to the blocked list."
                            refresh()
                        } else {
                            message = "Please type a website like example.com."
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Block") }
                OutlinedButton(
                    onClick = {
                        if (settings.addCustomAllowed(newDomain)) {
                            newDomain = ""
                            message = "Added to the always-allowed list."
                            refresh()
                        } else {
                            message = "Please type a website like example.com."
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Always allow") }
            }
            if (message.isNotEmpty()) Text(message)

            if (customBlocked.isNotEmpty()) {
                Text("Always blocked:")
                customBlocked.forEach { domain ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(domain)
                        TextButton(onClick = {
                            settings.removeCustomBlocked(domain)
                            refresh()
                        }) { Text("Remove") }
                    }
                }
            }
            if (customAllowed.isNotEmpty()) {
                Text("Always allowed:")
                customAllowed.forEach { domain ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(domain)
                        TextButton(onClick = {
                            settings.removeCustomAllowed(domain)
                            refresh()
                        }) { Text("Remove") }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("What this does", fontWeight = FontWeight.Bold)
                Text(
                    "When protection is on, websites in the blocked categories and your own blocked list " +
                        "cannot be opened on this phone. Your parent chose these settings."
                )
                Text(
                    "Digital Shield only looks at website names, never at pages, messages or passwords, " +
                        "and nothing leaves this phone.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Limits: it cannot see inside apps, and a browser with its own \"Secure DNS\" setting " +
                        "or a phone with strict \"Private DNS\" can bypass it.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
