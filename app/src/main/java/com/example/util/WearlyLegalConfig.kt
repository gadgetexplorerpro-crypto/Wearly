package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

/**
 * Manages Wearly's legal document versions and support contact details.
 */
object WearlyLegalConfig {
    const val APP_NAME = "Wearly"
    const val APP_VERSION = "4.0"
    const val SUPPORT_EMAIL = "gadgetexplorerpro@gmail.com"
    const val PRIVACY_VERSION = "1.0"
    const val TERMS_VERSION = "1.0"

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
