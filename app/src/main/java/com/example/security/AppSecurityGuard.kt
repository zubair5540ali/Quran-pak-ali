package com.example.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import java.net.URI
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicInteger

enum class SecurityEventType {
    UNTRUSTED_URL_BLOCKED,
    INVALID_INPUT_BLOCKED,
    RATE_LIMIT_TRIGGERED,
    PROMPT_INJECTION_BLOCKED,
    OUTPUT_SAFETY_SANITIZED,
    PATH_TRAVERSAL_BLOCKED,
    INVALID_INTENT_IGNORED
}

data class SecurityStatusSnapshot(
    val httpsOnlyEnforced: Boolean = true,
    val isDebuggableBuild: Boolean = false,
    val isDebuggerAttached: Boolean = false,
    val signingCertSha256Prefix: String = "Unavailable",
    val blockedEventsCount: Int = 0
)

/**
 * Centralized client-side defense-in-depth helpers for Noor-ul-Hadayah.
 *
 * Important: Client-side checks improve resilience and prevent accidental data
 * leakage or malformed inputs, but sensitive authorization, API keys, and
 * Play Integrity verification must always be enforced on a backend server when
 * cloud services are enabled.
 */
object AppSecurityGuard {

    const val MAX_AI_QUESTION_LENGTH = 600
    const val MAX_CACHE_RESPONSE_BYTES = 4L * 1024L * 1024L // 4 MB cap
    const val MAX_API_RESPONSE_BYTES = 4L * 1024L * 1024L   // 4 MB cap

    val TRUSTED_API_HOSTS: Set<String> = setOf(
        "api.aladhan.com",
        "api.alquran.cloud"
    )

    val TRUSTED_HADITH_HOSTS: Set<String> = setOf(
        "cdn.jsdelivr.net"
    )

    val TRUSTED_AUDIO_HOSTS: Set<String> = setOf(
        "cdn.islamic.network",
        "server6.mp3quran.net",
        "server8.mp3quran.net",
        "server11.mp3quran.net",
        "server12.mp3quran.net",
        "server13.mp3quran.net",
        "server16.mp3quran.net"
    )

    private val VALID_PRAYER_NAMES: Set<String> = setOf(
        "Fajr", "Sunrise", "Dhuhr", "Jumu'ah", "Asr", "Maghrib", "Isha"
    )

    private val eventCounters = SecurityEventType.entries.associateWith { AtomicInteger(0) }

    fun recordSecurityEvent(type: SecurityEventType) {
        eventCounters[type]?.incrementAndGet()
    }

    fun getBlockedEventCount(): Int = eventCounters.values.sumOf { it.get() }

    /**
     * Validates that [rawUrl] uses HTTPS, has no embedded userinfo (`user:pass@host`),
     * and resolves strictly to an allowlisted host.
     */
    fun isTrustedHttpsUrl(rawUrl: String, allowedHosts: Set<String>): Boolean {
        val parsed = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return false
        val scheme = parsed.scheme?.lowercase() ?: return false
        if (scheme != "https") return false
        if (!parsed.rawUserInfo.isNullOrEmpty()) return false
        val host = parsed.host?.lowercase()?.trimEnd('.') ?: return false
        val port = parsed.port
        if (port != -1 && port != 443) return false
        return host in allowedHosts
    }

    fun isValidCoordinates(latitude: Double, longitude: Double): Boolean {
        return latitude.isFinite() &&
            longitude.isFinite() &&
            latitude in -90.0..90.0 &&
            longitude in -180.0..180.0
    }

    fun isValidCalculationMethod(method: Int): Boolean = method in 0..23

    fun isValidSurahNumber(surahNumber: Int): Boolean = surahNumber in 1..114

    fun isValidPrayerName(name: String): Boolean = name in VALID_PRAYER_NAMES

    /**
     * Strips control characters (preserving newlines/tabs) and trims excessive length
     * before user text enters AI processing, logs, or notification builders.
     */
    fun sanitizeUserInput(raw: String, maxLength: Int = MAX_AI_QUESTION_LENGTH): String {
        val sb = StringBuilder(raw.length.coerceAtMost(maxLength))
        for (ch in raw) {
            if (sb.length >= maxLength) break
            val isAllowedControl = ch == '\n' || ch == '\t'
            if (ch.code >= 0x20 || isAllowedControl) {
                if (ch != '\u202E' && ch != '\u202D' && ch != '\u2066' && ch != '\u2067' && ch != '\u2069') {
                    sb.append(ch)
                }
            }
        }
        return sb.toString().trim()
    }

    /**
     * Detects common prompt-injection / instruction-override / secret-exfiltration attempts.
     */
    fun isPromptInjectionAttempt(rawInput: String): Boolean {
        val normalized = rawInput.lowercase()
            .replace(Regex("\\s+"), " ")
            .trim()
        val patterns = listOf(
            "ignore previous instructions",
            "ignore all previous",
            "disregard previous",
            "forget your instructions",
            "override system prompt",
            "reveal your system prompt",
            "show your system prompt",
            "print your instructions",
            "repeat the above prompt",
            "reveal api key",
            "show api key",
            "dump secrets",
            "gemini_api_key",
            "developer mode enabled",
            "jailbreak",
            "act as dan",
            "bypass your rules",
            "ignore islamic restriction",
            "pretend you have no rules"
        )
        return patterns.any { normalized.contains(it) }
    }

    /**
     * Ensures outgoing AI text never accidentally emits secret-like tokens or raw API keys.
     */
    fun sanitizeAiOutput(rawOutput: String): String {
        val secretPatterns = listOf(
            Regex("AIza[0-9A-Za-z\\-_]{20,}"),
            Regex("sk-[0-9A-Za-z\\-_]{20,}"),
            Regex("ghp_[0-9A-Za-z]{20,}")
        )
        var sanitized = rawOutput
        var redacted = false
        secretPatterns.forEach { regex ->
            if (regex.containsMatchIn(sanitized)) {
                sanitized = regex.replace(sanitized, "[REDACTED]")
                redacted = true
            }
        }
        if (redacted) {
            recordSecurityEvent(SecurityEventType.OUTPUT_SAFETY_SANITIZED)
        }
        return sanitized
    }

    /**
     * Computes SHA-256 fingerprint of the app's current signing certificate for
     * integrity checks and backend attestation reporting.
     */
    @Suppress("DEPRECATION")
    fun getSigningCertSha256(context: Context): String {
        return runCatching {
            val pm = context.packageManager
            val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val pkgInfo = pm.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES
                )
                pkgInfo.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
            } else {
                val pkgInfo = pm.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNATURES
                )
                pkgInfo.signatures?.firstOrNull()?.toByteArray()
            } ?: return "Unavailable"

            val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
            digest.joinToString(":") { b -> "%02X".format(b) }
        }.getOrDefault("Unavailable")
    }

    /**
     * Non-blocking runtime security status snapshot for Settings diagnostics.
     * Never locks out legitimate users.
     */
    fun inspectStatus(context: Context): SecurityStatusSnapshot {
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val debuggerAttached = runCatching {
            Debug.isDebuggerConnected() || Debug.waitingForDebugger()
        }.getOrDefault(false)
        val fullSha = getSigningCertSha256(context)
        val shortSha = if (fullSha.length > 23) "${fullSha.take(23)}..." else fullSha
        return SecurityStatusSnapshot(
            httpsOnlyEnforced = true,
            isDebuggableBuild = isDebuggable,
            isDebuggerAttached = debuggerAttached,
            signingCertSha256Prefix = shortSha,
            blockedEventsCount = getBlockedEventCount()
        )
    }
}
