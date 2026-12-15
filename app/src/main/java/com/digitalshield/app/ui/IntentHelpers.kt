package com.digitalshield.app.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/** Opens the phone's share sheet so the child picks WhatsApp, SMS or anything else, and can edit the text first. */
fun shareText(context: Context, text: String, chooserTitle: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startSafely(context, Intent.createChooser(send, chooserTitle))
}

/** Opens the dialer with the number filled in. The child still has to press the call button. */
fun dialNumber(context: Context, number: String) {
    startSafely(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
}

fun openLink(context: Context, url: String) {
    startSafely(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}

private fun startSafely(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // no app can handle it on this phone
    }
}
