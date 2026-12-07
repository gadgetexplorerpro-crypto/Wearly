package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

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

    fun isPlaceholderBaseUrl(context: Context, baseUrl: String): Boolean {
        val normalized = baseUrl.trim().trimEnd('/')
        return normalized.isBlank() ||
            normalized.equals(getDefaultBaseUrl(context), ignoreCase = true)
    }

    /**
     * Normalizes user-entered URLs so GitHub repo URLs (https://github.com/user/repo)
     * or page URLs (.../privacy-policy.html) convert cleanly into the GitHub Pages base URL.
     */
    fun normalizeBaseUrl(rawInput: String, fallback: String): String {
        var trimmed = rawInput.trim().trimEnd('/')
        if (trimmed.isBlank()) return fallback

        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
            trimmed = "https://$trimmed"
        }

        // Convert standard https://github.com/<owner>/<repo>(/tree/main/docs)? URLs
        // to the corresponding GitHub Pages base URL https://<owner>.github.io/<repo>.
        val parsed = runCatching { Uri.parse(trimmed) }.getOrNull()
        if (parsed?.host.equals("github.com", ignoreCase = true)) {
            val segments = parsed?.pathSegments.orEmpty()
            if (segments.size >= 2) {
                val owner = segments[0].lowercase()
                val repo = segments[1]
                return buildGithubPagesBaseUrl(owner, repo)
            }
        }

        val knownPages = listOf(
            "/privacy-policy.html",
            "/terms.html",
            "/delete-account.html",
            "/delete-data.html",
            "/index.html"
        )
        knownPages.forEach { suffix ->
            if (trimmed.endsWith(suffix, ignoreCase = true)) {
                trimmed = trimmed.dropLast(suffix.length)
            }
        }

        return trimmed.trimEnd('/')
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

    /**
     * Checks whether a URL responds with HTTP 2xx/3xx instead of 404 or connection failure.
     */
    suspend fun checkUrlStatus(url: String): Int = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                connectTimeout = 2500
                readTimeout = 2500
                instanceFollowRedirects = true
            }
            val code = connection.responseCode
            connection.disconnect()
            if (code == HttpURLConnection.HTTP_BAD_METHOD) {
                val getConn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 2500
                    readTimeout = 2500
                    instanceFollowRedirects = true
                }
                val getCode = getConn.responseCode
                getConn.disconnect()
                getCode
            } else {
                code
            }
        }.getOrDefault(-1)
    }

    fun isSuccessStatus(httpCode: Int): Boolean = httpCode in 200..399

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
