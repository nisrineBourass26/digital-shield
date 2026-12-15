package com.digitalshield.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.digitalshield.app.parent.ParentLock
import com.digitalshield.app.parent.ParentSettings
import com.digitalshield.app.parent.PinPolicy
import com.digitalshield.app.parent.PinResult
import com.digitalshield.app.screentime.AgeProfiles

/** Settings that only a parent should change. Opens with a PIN; leaving the screen locks it again. */
@Composable
fun ParentAreaScreen() {
    val context = LocalContext.current
    val parent = remember { ParentSettings(context) }
    val lock = remember { ParentLock(parent) }
    var hasPin by remember { mutableStateOf(lock.hasPin()) }
    var unlocked by remember { mutableStateOf(false) }

    if (!hasPin) {
        PinSetupForm(
            onSave = { pin ->
                if (lock.setPin(pin)) {
                    hasPin = true
                    unlocked = true
                }
            }
        )
    } else if (!unlocked) {
        PinEntryForm(lock = lock, onUnlocked = { unlocked = true })
    } else {
        ParentPanel(parent = parent, lock = lock, onLock = { unlocked = false })
    }
}

@Composable
private fun PinField(value: String, label: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { typed ->
            if (typed.length <= 6 && typed.all { it in '0'..'9' }) onChange(typed)
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(label) },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
    )
}

@Composable
private fun PinSetupForm(onSave: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Create a parent PIN", fontWeight = FontWeight.Bold)
        Text(
            "Choose 4 to 6 digits that your child does not know. You need the PIN to change any setting. " +
                "If you forget it, the app has to be reinstalled."
        )
        PinField(pin, "New PIN") { pin = it }
        PinField(confirm, "Repeat the PIN") { confirm = it }
        if (pin.isNotEmpty() && confirm.isNotEmpty() && pin != confirm) {
            Text("The two PINs are different.")
        }
        Button(
            onClick = { onSave(pin) },
            enabled = PinPolicy.isValid(pin) && pin == confirm,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save PIN") }
    }
}

@Composable
private fun PinEntryForm(lock: ParentLock, onUnlocked: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Enter the parent PIN", fontWeight = FontWeight.Bold)
        PinField(pin, "PIN") {
            pin = it
            message = ""
        }
        Button(
            onClick = {
                when (val result = lock.check(pin)) {
                    PinResult.Correct -> onUnlocked()
                    is PinResult.Wrong -> {
                        message = "Wrong PIN. ${result.attemptsLeft} attempt(s) left."
                        pin = ""
                    }
                    is PinResult.Locked -> {
                        message = "Too many wrong attempts. Try again in ${result.secondsLeft} seconds."
                        pin = ""
                    }
                }
            },
            enabled = pin.length >= 4,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Unlock") }
        if (message.isNotEmpty()) Text(message)
    }
}

@Composable
private fun ParentPanel(parent: ParentSettings, lock: ParentLock, onLock: () -> Unit) {
    var profileIndex by remember { mutableStateOf(parent.ageProfileIndex) }
    var changingPin by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Parent area is unlocked", fontWeight = FontWeight.Bold)

        Text("Age profile", fontWeight = FontWeight.Bold)
        Text("Sets the daily limits and bedtime shown in Screen time.")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AgeProfiles.all.forEachIndexed { index, profile ->
                if (index == profileIndex) {
                    Button(
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(profile.label) }
                } else {
                    OutlinedButton(
                        onClick = {
                            profileIndex = index
                            parent.ageProfileIndex = index
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(profile.label) }
                }
            }
        }

        Text("Website protection", fontWeight = FontWeight.Bold)
        ContentProtectionScreen(parentMode = true)

        if (changingPin) {
            ChangePinForm(lock = lock, onDone = { changingPin = false })
        } else {
            OutlinedButton(
                onClick = { changingPin = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Change PIN") }
        }

        Button(onClick = onLock, modifier = Modifier.fillMaxWidth()) {
            Text("Lock parent area")
        }
        Text(
            "Digital Shield cannot stop a child from uninstalling the app or switching the VPN off in Android settings. " +
                "If protection is off, the home screen shows a warning.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ChangePinForm(lock: ParentLock, onDone: () -> Unit) {
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Change PIN", fontWeight = FontWeight.Bold)
        PinField(current, "Current PIN") { current = it }
        PinField(next, "New PIN") { next = it }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    when (val result = lock.check(current)) {
                        PinResult.Correct -> {
                            if (lock.setPin(next)) {
                                onDone()
                            } else {
                                message = "The new PIN must be 4 to 6 digits."
                            }
                        }
                        is PinResult.Wrong -> message = "Wrong current PIN. ${result.attemptsLeft} attempt(s) left."
                        is PinResult.Locked -> message = "Too many wrong attempts. Try again in ${result.secondsLeft} seconds."
                    }
                },
                enabled = current.length >= 4 && next.length >= 4,
                modifier = Modifier.weight(1f)
            ) { Text("Save") }
            OutlinedButton(
                onClick = onDone,
                modifier = Modifier.weight(1f)
            ) { Text("Cancel") }
        }
        if (message.isNotEmpty()) Text(message)
    }
}
