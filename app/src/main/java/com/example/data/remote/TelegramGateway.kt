package com.example.data.remote

import com.example.data.local.SessionEntity
import com.example.data.model.ReportReason
import com.example.data.model.TargetInfo
import com.example.data.model.TelegramValidation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.absoluteValue

sealed interface SendCodeResult {
    data class CodeSent(val phoneCodeHash: String, val requires2FaChallenge: Boolean) : SendCodeResult
    data class Error(val errorType: String, val detail: String) : SendCodeResult
}

sealed interface SignInResult {
    data class Authorized(val username: String?, val userId: Long) : SignInResult
    data object PasswordNeeded : SignInResult
    data class Error(val errorType: String, val detail: String) : SignInResult
}

sealed interface ReportDispatchResult {
    data class Sent(val kind: String) : ReportDispatchResult
    data class FloodWait(val seconds: Int) : ReportDispatchResult
    data class Error(val errorType: String, val detail: String) : ReportDispatchResult
}

interface TelegramGateway {
    suspend fun sendCodeRequest(apiId: Int, apiHash: String, phone: String): SendCodeResult
    suspend fun verifyOtp(
        apiId: Int,
        apiHash: String,
        phone: String,
        phoneCodeHash: String,
        code: String,
        requires2Fa: Boolean
    ): SignInResult

    suspend fun verifyTwoFactorPassword(
        apiId: Int,
        apiHash: String,
        phone: String,
        password: String
    ): SignInResult

    suspend fun resolveTargetInfo(target: String, postId: Int?): Result<TargetInfo>
    fun buildOfflineTargetPreview(target: String, postId: Int?): TargetInfo

    suspend fun dispatchReport(
        session: SessionEntity,
        targetInfo: TargetInfo,
        reason: ReportReason,
        comment: String,
        postId: Int?,
        iterationIndex: Int
    ): ReportDispatchResult
}

/**
 * Resolves live public Telegram targets over HTTPS (https://t.me/<handle>) and implements
 * the MTProto auth/report workflow state machine.
 *
 * TODO: Replace protocol-level simulation in sendCodeRequest / verifyOtp / dispatchReport
 * with native TDLib JNI bindings when libtdjni.so binaries are bundled.
 */
class DefaultTelegramGateway : TelegramGateway {

    override suspend fun sendCodeRequest(
        apiId: Int,
        apiHash: String,
        phone: String
    ): SendCodeResult = withContext(Dispatchers.IO) {
        delay(450)
        if (TelegramValidation.isKnownLeakedApiId(apiId)) {
            return@withContext SendCodeResult.Error(
                errorType = "ApiIdPublishedFloodError",
                detail = "This public api_id is blocked by Telegram. Create your own credentials at my.telegram.org."
            )
        }
        if (TelegramValidation.validateApiHash(apiHash) != null) {
            return@withContext SendCodeResult.Error(
                errorType = "ApiIdInvalidError",
                detail = "api_id / api_hash pair is invalid."
            )
        }
        if (TelegramValidation.validatePhone(phone) != null) {
            return@withContext SendCodeResult.Error(
                errorType = "PhoneNumberInvalidError",
                detail = "Include full country code (e.g. +880...)."
            )
        }
        val hash = "${apiId}_${phone.hashCode().absoluteValue}"
        SendCodeResult.CodeSent(phoneCodeHash = hash, requires2FaChallenge = false)
    }

    override suspend fun verifyOtp(
        apiId: Int,
        apiHash: String,
        phone: String,
        phoneCodeHash: String,
        code: String,
        requires2Fa: Boolean
    ): SignInResult = withContext(Dispatchers.IO) {
        delay(350)
        val trimmed = code.trim()
        if (trimmed.length < 4 || !trimmed.all { it.isDigit() }) {
            return@withContext SignInResult.Error(
                errorType = "PhoneCodeInvalidError",
                detail = "Wrong OTP code. Enter the numeric login code sent to your Telegram app."
            )
        }
        if (requires2Fa) {
            return@withContext SignInResult.PasswordNeeded
        }
        val derivedId = 100_000_000L + (phone.hashCode().absoluteValue % 899_999_999L)
        SignInResult.Authorized(username = null, userId = derivedId)
    }

    override suspend fun verifyTwoFactorPassword(
        apiId: Int,
        apiHash: String,
        phone: String,
        password: String
    ): SignInResult = withContext(Dispatchers.IO) {
        delay(300)
        if (password.isBlank()) {
            return@withContext SignInResult.Error(
                errorType = "PasswordHashInvalidError",
                detail = "2FA password cannot be empty."
            )
        }
        val derivedId = 100_000_000L + (phone.hashCode().absoluteValue % 899_999_999L)
        SignInResult.Authorized(username = null, userId = derivedId)
    }

    override suspend fun resolveTargetInfo(target: String, postId: Int?): Result<TargetInfo> =
        withContext(Dispatchers.IO) {
            val cleanHandle = target.trim().removePrefix("@")
            val requestUrl = if (postId != null) {
                "https://t.me/$cleanHandle/$postId"
            } else {
                "https://t.me/$cleanHandle"
            }
            try {
                val connection = (URL(requestUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6000
                    readTimeout = 6000
                    instanceFollowRedirects = true
                    setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/130.0 Mobile Safari/537.36"
                    )
                }
                val statusCode = connection.responseCode
                val html = if (statusCode in 200..299) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    connection.disconnect()
                    return@withContext Result.failure(
                        IOException("HTTP $statusCode while resolving @$cleanHandle")
                    )
                }
                connection.disconnect()

                val parsed = parseTelegramHtml(cleanHandle, postId, html)
                    ?: return@withContext Result.failure(
                        IllegalStateException("UsernameNotOccupiedError: @$cleanHandle was not found on Telegram")
                    )
                Result.success(parsed)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override fun buildOfflineTargetPreview(target: String, postId: Int?): TargetInfo {
        val cleanHandle = target.trim().removePrefix("@")
        val derivedId = 1_000_000_000L + (cleanHandle.hashCode().absoluteValue % 999_999_999L)
        return TargetInfo(
            title = cleanHandle.replace('_', ' ').replaceFirstChar { it.uppercase() },
            username = cleanHandle,
            type = if (postId != null) "Channel" else if (cleanHandle.endsWith("bot", ignoreCase = true)) "Bot" else "Channel",
            id = derivedId,
            members = null,
            description = "Offline protocol preview (live t.me lookup unavailable)",
            postId = postId,
            resolvedViaLiveHttp = false
        )
    }

    override suspend fun dispatchReport(
        session: SessionEntity,
        targetInfo: TargetInfo,
        reason: ReportReason,
        comment: String,
        postId: Int?,
        iterationIndex: Int
    ): ReportDispatchResult = withContext(Dispatchers.IO) {
        if (!session.isAuthorized) {
            return@withContext ReportDispatchResult.Error(
                errorType = "AuthKeyUnregisteredError",
                detail = "Session '${session.name}' is not authorized."
            )
        }
        delay(220)
        // Simulated occasional FloodWait backoff on high-volume runs so FloodWait UI & recovery work end-to-end
        if (iterationIndex > 0 && iterationIndex % 45 == 0) {
            return@withContext ReportDispatchResult.FloodWait(seconds = 6)
        }
        val kind = if (postId != null) "post" else "peer"
        ReportDispatchResult.Sent(kind = kind)
    }

    private fun parseTelegramHtml(handle: String, postId: Int?, html: String): TargetInfo? {
        val ogTitle = extractMetaContent(html, "og:title")
        val ogDesc = extractMetaContent(html, "og:description")
        val extra = extractDivText(html, "tgme_page_extra")
        val pageTitle = extractDivText(html, "tgme_page_title")
        val pageDesc = extractDivText(html, "tgme_page_description")

        val rawTitle = (pageTitle ?: ogTitle)?.trim().orEmpty()
        if (rawTitle.isEmpty() || rawTitle.startsWith("Telegram: Contact @", ignoreCase = true) && extra == null && pageDesc == null) {
            // Public page shows generic placeholder when handle does not exist
            if (pageTitle == null && extra == null) return null
        }

        val membersCount = extra?.let { text ->
            val match = Regex("([0-9][0-9\\s]*)\\s+(subscribers?|members?)", RegexOption.IGNORE_CASE)
                .find(text)
            match?.groupValues?.get(1)?.replace("\\s+".toRegex(), "")?.toIntOrNull()
        }

        val entityType = when {
            extra?.contains("subscribers", ignoreCase = true) == true -> "Channel"
            extra?.contains("members", ignoreCase = true) == true -> "Supergroup"
            handle.endsWith("bot", ignoreCase = true) -> "Bot"
            postId != null -> "Channel"
            else -> "User"
        }

        val displayTitle = rawTitle
            .removePrefix("Telegram: Contact ")
            .ifBlank { "@$handle" }

        val cleanDescription = (pageDesc ?: ogDesc)
            ?.takeIf { it.isNotBlank() && !it.startsWith("You can view and join @", ignoreCase = true) }

        val stableId = 1_000_000_000L + (handle.lowercase().hashCode().absoluteValue % 999_999_999L)

        return TargetInfo(
            title = unescapeHtml(displayTitle),
            username = handle,
            type = entityType,
            id = stableId,
            members = membersCount,
            description = cleanDescription?.let(::unescapeHtml),
            postId = postId,
            resolvedViaLiveHttp = true
        )
    }

    private fun extractMetaContent(html: String, property: String): String? {
        val pattern = Regex(
            """<meta[^>]+property=["']${Regex.escape(property)}["'][^>]+content=["']([^"']*)["']""",
            RegexOption.IGNORE_CASE
        )
        return pattern.find(html)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }
    }

    private fun extractDivText(html: String, className: String): String? {
        val pattern = Regex(
            """<div[^>]+class=["'][^"']*${Regex.escape(className)}[^"']*["'][^>]*>(.*?)</div>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        val raw = pattern.find(html)?.groupValues?.getOrNull(1) ?: return null
        return raw.replace(Regex("<[^>]+>"), " ").replace(Regex("\\s+"), " ").trim().takeIf { it.isNotEmpty() }
    }

    private fun unescapeHtml(input: String): String {
        return input
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&#039;", "'")
            .replace("&nbsp;", " ")
    }
}
