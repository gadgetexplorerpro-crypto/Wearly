package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.R

/**
 * Manages Wearly's GitHub-hosted legal & Google Play Data Safety URLs:
 * - Privacy Policy URL
 * - Terms & Conditions URL
 * - Delete Account URL
 * - Delete Data URL
 */
object WearlyLegalConfig {
    private const val PREFS_NAME = "wearly_legal_urls_prefs"
    private const val KEY_GITHUB_BASE_URL = "github_legal_base_url"

    const val PRIVACY_VERSION = "1.0"
    const val TERMS_VERSION = "1.0"

    fun getDefaultBaseUrl(context: Context): String {
        return context.getString(R.string.default_github_base_url).trimEnd('/')
    }

    fun getGithubBaseUrl(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_GITHUB_BASE_URL, null)?.trim()?.trimEnd('/')
        return if (!saved.isNullOrBlank()) saved else getDefaultBaseUrl(context)
    }

    fun saveGithubBaseUrl(context: Context, baseUrl: String): String {
        val normalized = normalizeBaseUrl(baseUrl, getDefaultBaseUrl(context))
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GITHUB_BASE_URL, normalized)
            .apply()
        return normalized
    }

    fun normalizeBaseUrl(rawInput: String, fallback: String): String {
        val trimmed = rawInput.trim().trimEnd('/')
        if (trimmed.isBlank()) return fallback
        return if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun buildGithubPagesBaseUrl(username: String, repository: String): String {
        val cleanUser = username.trim().lowercase()
        val cleanRepo = repository.trim()
        return if (cleanUser.isBlank()) {
            ""
        } else if (cleanRepo.isBlank() || cleanRepo.equals("$cleanUser.github.io", ignoreCase = true)) {
            "https://$cleanUser.github.io"
        } else {
            "https://$cleanUser.github.io/$cleanRepo"
        }
    }

    fun privacyPolicyUrl(baseUrl: String): String = "${baseUrl.trimEnd('/')}/privacy-policy.html"
    fun termsUrl(baseUrl: String): String = "${baseUrl.trimEnd('/')}/terms.html"
    fun deleteAccountUrl(baseUrl: String): String = "${baseUrl.trimEnd('/')}/delete-account.html"
    fun deleteDataUrl(baseUrl: String): String = "${baseUrl.trimEnd('/')}/delete-data.html"

    fun openUrlInBrowser(context: Context, url: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun copyUrlToClipboard(context: Context, label: String, url: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, url))
    }
}
