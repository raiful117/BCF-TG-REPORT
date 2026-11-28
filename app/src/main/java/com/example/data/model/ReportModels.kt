package com.example.data.model

enum class ReportReason(
    val number: Int,
    val label: String,
    val tlObject: String
) {
    DONT_LIKE(1, "I don't like it", "InputReportReasonOther"),
    CHILD_ABUSE(2, "Child abuse", "InputReportReasonChildAbuse"),
    VIOLENCE(3, "Violence", "InputReportReasonViolence"),
    ILLEGAL_GOODS(4, "Illegal goods", "InputReportReasonIllegalDrugs"),
    ILLEGAL_ADULT(5, "Illegal adult content", "InputReportReasonPornography"),
    PERSONAL_DATA(6, "Personal data", "InputReportReasonPersonalDetails"),
    TERRORISM(7, "Terrorism", "InputReportReasonViolence"),
    SCAM_OR_SPAM(8, "Scam or spam", "InputReportReasonSpam"),
    COPYRIGHT(9, "Copyright", "InputReportReasonCopyright"),
    OTHER(10, "Other", "InputReportReasonOther")
}

enum class ReportTargetMode(val label: String, val pathHint: String) {
    PEER_USERNAME("Channel / Group / User", "account.ReportPeerRequest"),
    POST_LINK("Post Link", "messages.ReportRequest")
}

data class TargetInfo(
    val title: String,
    val username: String?,
    val type: String,
    val id: Long,
    val members: Int?,
    val description: String?,
    val postId: Int? = null,
    val resolvedViaLiveHttp: Boolean = false
)

enum class LogLevel {
    INFO,
    SUCCESS,
    WARNING,
    ERROR
}

data class ReportLogEntry(
    val id: Long,
    val timestamp: String,
    val prefix: String,
    val message: String,
    val level: LogLevel
)

enum class SessionLoginStep {
    CREDENTIALS,
    OTP,
    TWO_FACTOR
}

data class ParsedPostLink(
    val username: String,
    val postId: Int
)

object TelegramValidation {
    private val HEX_32_REGEX = Regex("^[0-9a-fA-F]{32}$")
    private val PHONE_REGEX = Regex("^\\+[1-9][0-9]{6,14}$")
    private val USERNAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]{3,31}$")

    // Well-known leaked tutorial/public api_id values blocked by Telegram (ApiIdPublishedFloodError)
    private val KNOWN_LEAKED_API_IDS = setOf(4, 6, 17349, 2040, 2496, 21724)

    fun validateSessionName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Session name is required"
            trimmed.any { !it.isLetterOrDigit() && it != '_' && it != '-' } ->
                "Use letters, numbers, underscores, or hyphens only"
            else -> null
        }
    }

    fun validateApiId(raw: String): Pair<Int?, String?> {
        val trimmed = raw.trim()
        val parsed = trimmed.toIntOrNull()
        return when {
            trimmed.isEmpty() -> null to "api_id is required"
            parsed == null || parsed <= 0 -> null to "api_id must be a positive number"
            else -> parsed to null
        }
    }

    fun isKnownLeakedApiId(apiId: Int): Boolean = apiId in KNOWN_LEAKED_API_IDS

    fun validateApiHash(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "api_hash is required"
            !HEX_32_REGEX.matches(trimmed) -> "api_hash must be 32 hexadecimal characters"
            else -> null
        }
    }

    fun validatePhone(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "Phone number is required"
            !trimmed.startsWith("+") -> "Phone must start with + (e.g. +880...)"
            !PHONE_REGEX.matches(trimmed) -> "Enter a valid E.164 phone number (+countrycode...)"
            else -> null
        }
    }

    fun validateUsername(raw: String): Pair<String?, String?> {
        val cleaned = raw.trim().removePrefix("https://t.me/").removePrefix("@").trim('/')
        return when {
            cleaned.isEmpty() -> null to "Enter a Telegram username"
            !USERNAME_REGEX.matches(cleaned) -> null to "Username must be 4–32 chars (letters, digits, _)"
            else -> cleaned to null
        }
    }

    fun parsePostLink(raw: String): Pair<ParsedPostLink?, String?> {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("https://t.me/")) {
            return null to "Must start with https://t.me/"
        }
        val path = trimmed.removePrefix("https://t.me/").trimEnd('/')
        val parts = path.split("/")
        if (parts.size != 2 || parts[0].isBlank() || parts[1].toIntOrNull() == null) {
            return null to "Format must be https://t.me/chan/12345"
        }
        val postId = parts[1].toInt()
        if (postId <= 0) {
            return null to "Post ID must be a positive integer"
        }
        return ParsedPostLink(parts[0].removePrefix("@"), postId) to null
    }

    fun defaultComment(target: String, postId: Int?, reasonName: String): String {
        return if (postId != null) {
            "Reported post $postId in @$target for $reasonName"
        } else {
            "Reported @$target for $reasonName"
        }
    }

    fun isValidEmail(raw: String): Boolean {
        val trimmed = raw.trim()
        return trimmed.contains("@") &&
            trimmed.substringBefore("@").isNotBlank() &&
            trimmed.substringAfter("@").contains(".")
    }
}

enum class ReportChannel(val label: String, val subtitle: String) {
    MIXED_ALL("Mixed (All)", "Web + Email + Session"),
    WEB_SUPPORT("Direct Web", "telegram.org/support"),
    EMAIL_REPORT("Email", "abuse@telegram.org"),
    SESSION_MTPROTO("Session API", "api_id / api_hash")
}

object TelegramModerationRouting {
    const val TELEGRAM_SUPPORT_URL = "https://telegram.org/support"

    val ALL_EMAILS = listOf(
        "abuse@telegram.org",
        "stopca@telegram.org",
        "dmca@telegram.org",
        "support@telegram.org"
    )

    fun primaryEmailFor(reason: ReportReason): String = when (reason) {
        ReportReason.CHILD_ABUSE -> "stopca@telegram.org"
        ReportReason.COPYRIGHT -> "dmca@telegram.org"
        else -> "abuse@telegram.org"
    }

    fun buildReportSubject(targetInfo: TargetInfo, reason: ReportReason): String {
        val handle = targetInfo.username?.let { "@$it" } ?: targetInfo.title
        val postSuffix = targetInfo.postId?.let { " (Post #$it)" } ?: ""
        return "Telegram Abuse Report: $handle$postSuffix — ${reason.label}"
    }

    fun buildStructuredReportBody(
        targetInfo: TargetInfo,
        reason: ReportReason,
        evidenceComment: String,
        contactEmail: String
    ): String {
        val handle = targetInfo.username ?: "unknown"
        val targetUrl = if (targetInfo.postId != null) {
            "https://t.me/$handle/${targetInfo.postId}"
        } else {
            "https://t.me/$handle"
        }
        val customNote = evidenceComment.trim().ifEmpty {
            TelegramValidation.defaultComment(handle, targetInfo.postId, reason.label)
        }
        return buildString {
            appendLine("Hello Telegram Moderation Team,")
            appendLine()
            appendLine("Please review the following Telegram target for violating Telegram Terms of Service:")
            appendLine("- Target URL: $targetUrl")
            appendLine("- Title: ${targetInfo.title}")
            appendLine("- Entity Type: ${targetInfo.type}")
            appendLine("- Entity ID: ${targetInfo.id}")
            targetInfo.members?.let { appendLine("- Members/Subscribers: $it") }
            appendLine("- Violation Category: ${reason.label} (${reason.tlObject})")
            appendLine("- Evidence / Details: $customNote")
            if (contactEmail.isNotBlank()) {
                appendLine("- Contact Email: ${contactEmail.trim()}")
            }
            appendLine()
            append("Thank you for investigating this report.")
        }
    }
}

object RandomGmailGenerator {
    private val FIRST_PARTS = listOf(
        "alex", "rafiq", "sadia", "tariq", "nadia", "karim", "farhan",
        "mehedi", "nusrat", "hasan", "tanvir", "zahin", "arafat", "sumon"
    )
    private val SECOND_PARTS = listOf(
        "ops", "sec", "dev", "mail", "user", "hub", "net", "tech", "report", "desk"
    )

    fun generate(): String {
        val first = FIRST_PARTS.random()
        val second = SECOND_PARTS.random()
        val digits = (1000..9999).random()
        return "$first.$second$digits@gmail.com"
    }
}

