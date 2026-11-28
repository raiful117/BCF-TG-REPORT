package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ReportRunEntity
import com.example.data.local.SessionEntity
import com.example.data.model.LogLevel
import com.example.data.model.RandomGmailGenerator
import com.example.data.model.ReportChannel
import com.example.data.model.ReportLogEntry
import com.example.data.model.ReportReason
import com.example.data.model.ReportTargetMode
import com.example.data.model.TargetInfo
import com.example.data.model.TelegramModerationRouting
import com.example.data.model.TelegramValidation
import com.example.data.remote.ReportDispatchResult
import com.example.data.repository.BcfRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface TargetLookupState {
    data object Idle : TargetLookupState
    data object Loading : TargetLookupState
    data class Resolved(val info: TargetInfo) : TargetLookupState
    data class Error(
        val message: String,
        val fallbackHandle: String? = null,
        val fallbackPostId: Int? = null
    ) : TargetLookupState
}

data class ReportExecutionState(
    val isRunning: Boolean = false,
    val isCompleted: Boolean = false,
    val totalRequested: Int = 0,
    val sentCount: Int = 0,
    val failedCount: Int = 0,
    val floodWaitRemainingSec: Int = 0,
    val lastError: String? = null,
    val logs: List<ReportLogEntry> = emptyList()
)

data class ReportUiState(
    val selectedChannel: ReportChannel = ReportChannel.MIXED_ALL,
    val selectedSessionId: Long? = null,
    val targetMode: ReportTargetMode = ReportTargetMode.PEER_USERNAME,
    val targetInput: String = "",
    val inputError: String? = null,
    val targetState: TargetLookupState = TargetLookupState.Idle,
    val isTargetConfirmed: Boolean = false,
    val selectedReason: ReportReason = ReportReason.SCAM_OR_SPAM,
    val reportCount: Int = 10,
    val evidenceComment: String = "",
    val contactEmail: String = RandomGmailGenerator.generate(),
    val contactPhone: String = "",
    val selectedEmailRecipients: Set<String> = setOf(
        TelegramModerationRouting.primaryEmailFor(ReportReason.SCAM_OR_SPAM)
    ),
    val isWebSupportSheetOpen: Boolean = false,
    val execution: ReportExecutionState = ReportExecutionState()
)

class ReportViewModel(
    private val repository: BcfRepository
) : ViewModel() {

    val sessions: StateFlow<List<SessionEntity>> = repository.sessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val recentRuns: StateFlow<List<ReportRunEntity>> = repository.recentRuns
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    private var activeReportJob: Job? = null
    private var logSequence = 0L
    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.US)

    fun selectChannel(channel: ReportChannel) {
        if (_uiState.value.execution.isRunning) return
        _uiState.update { it.copy(selectedChannel = channel) }
    }

    fun selectSession(sessionId: Long) {
        _uiState.update { it.copy(selectedSessionId = sessionId) }
    }

    fun selectTargetMode(mode: ReportTargetMode) {
        if (_uiState.value.execution.isRunning) return
        _uiState.update {
            it.copy(
                targetMode = mode,
                targetInput = "",
                inputError = null,
                targetState = TargetLookupState.Idle,
                isTargetConfirmed = false
            )
        }
    }

    fun updateTargetInput(value: String) {
        _uiState.update {
            it.copy(
                targetInput = value,
                inputError = null,
                targetState = TargetLookupState.Idle,
                isTargetConfirmed = false
            )
        }
    }

    fun fetchTargetInfo() {
        val state = _uiState.value
        val resolvedHandle: String
        val resolvedPostId: Int?

        when (state.targetMode) {
            ReportTargetMode.PEER_USERNAME -> {
                val (handle, err) = TelegramValidation.validateUsername(state.targetInput)
                if (handle == null || err != null) {
                    _uiState.update { it.copy(inputError = err ?: "Invalid username") }
                    return
                }
                resolvedHandle = handle
                resolvedPostId = null
            }
            ReportTargetMode.POST_LINK -> {
                val (parsed, err) = TelegramValidation.parsePostLink(state.targetInput)
                if (parsed == null || err != null) {
                    _uiState.update { it.copy(inputError = err ?: "Invalid post link") }
                    return
                }
                resolvedHandle = parsed.username
                resolvedPostId = parsed.postId
            }
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    inputError = null,
                    targetState = TargetLookupState.Loading,
                    isTargetConfirmed = false
                )
            }
            val result = repository.resolveTarget(resolvedHandle, resolvedPostId)
            result.fold(
                onSuccess = { info ->
                    _uiState.update {
                        it.copy(
                            targetState = TargetLookupState.Resolved(info),
                            isTargetConfirmed = false
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            targetState = TargetLookupState.Error(
                                message = error.message ?: "Failed to resolve target",
                                fallbackHandle = resolvedHandle,
                                fallbackPostId = resolvedPostId
                            ),
                            isTargetConfirmed = false
                        )
                    }
                }
            )
        }
    }

    fun useOfflinePreview(handle: String, postId: Int?) {
        val preview = repository.buildOfflineTargetPreview(handle, postId)
        _uiState.update {
            it.copy(
                targetState = TargetLookupState.Resolved(preview),
                isTargetConfirmed = false
            )
        }
    }

    fun setTargetConfirmed(confirmed: Boolean) {
        _uiState.update { it.copy(isTargetConfirmed = confirmed) }
    }

    fun selectReason(reason: ReportReason) {
        _uiState.update { state ->
            val updatedRecipients = if (state.selectedEmailRecipients.size <= 1) {
                setOf(TelegramModerationRouting.primaryEmailFor(reason))
            } else {
                state.selectedEmailRecipients
            }
            state.copy(
                selectedReason = reason,
                selectedEmailRecipients = updatedRecipients
            )
        }
    }

    fun updateReportCount(count: Int) {
        val clamped = count.coerceIn(1, 500)
        _uiState.update { it.copy(reportCount = clamped) }
    }

    fun updateEvidenceComment(comment: String) {
        _uiState.update { it.copy(evidenceComment = comment) }
    }

    fun updateContactEmail(email: String) {
        _uiState.update { it.copy(contactEmail = email) }
    }

    fun randomizeContactEmail() {
        _uiState.update { it.copy(contactEmail = RandomGmailGenerator.generate()) }
    }

    fun updateContactPhone(phone: String) {
        _uiState.update { it.copy(contactPhone = phone) }
    }

    fun toggleEmailRecipient(email: String) {
        _uiState.update { state ->
            val next = if (email in state.selectedEmailRecipients) {
                if (state.selectedEmailRecipients.size > 1) state.selectedEmailRecipients - email else state.selectedEmailRecipients
            } else {
                state.selectedEmailRecipients + email
            }
            state.copy(selectedEmailRecipients = next)
        }
    }

    fun selectAllEmailRecipients() {
        _uiState.update { state ->
            val all = TelegramModerationRouting.ALL_EMAILS.toSet()
            val next = if (state.selectedEmailRecipients.size == all.size) {
                setOf(TelegramModerationRouting.primaryEmailFor(state.selectedReason))
            } else {
                all
            }
            state.copy(selectedEmailRecipients = next)
        }
    }

    fun openWebSupportSheet() {
        val resolved = (_uiState.value.targetState as? TargetLookupState.Resolved)?.info ?: return
        val email = _uiState.value.contactEmail.trim().ifEmpty { RandomGmailGenerator.generate() }
        _uiState.update { state ->
            val logs = state.execution.logs + createLog(
                prefix = "[*]",
                message = "opening telegram.org/support for @${resolved.username ?: "target"} using $email",
                level = LogLevel.INFO
            )
            state.copy(
                contactEmail = email,
                isWebSupportSheetOpen = true,
                execution = state.execution.copy(logs = logs.takeLast(500))
            )
        }
    }

    fun closeWebSupportSheet() {
        _uiState.update { it.copy(isWebSupportSheetOpen = false) }
    }

    fun logWebSupportAutoFill() {
        val state = _uiState.value
        val resolved = (state.targetState as? TargetLookupState.Resolved)?.info ?: return
        val handle = resolved.username ?: "target"
        val entry = createLog(
            prefix = "[+]",
            message = "web support form pre-filled (${state.contactEmail}) -> tap Submit on telegram.org/support",
            level = LogLevel.SUCCESS
        )
        _uiState.update {
            it.copy(
                execution = it.execution.copy(
                    logs = (it.execution.logs + entry).takeLast(500)
                )
            )
        }
        viewModelScope.launch {
            repository.recordReportRun(
                ReportRunEntity(
                    sessionName = "web (${state.contactEmail})",
                    targetDisplay = if (resolved.postId != null) "@$handle/${resolved.postId}" else "@$handle",
                    targetType = resolved.type,
                    dispatchPath = "telegram.org/support",
                    reasonName = state.selectedReason.label,
                    totalRequested = 1,
                    sentCount = 1,
                    failedCount = 0
                )
            )
        }
    }

    fun logEmailDispatchLaunched() {
        val state = _uiState.value
        val resolved = (state.targetState as? TargetLookupState.Resolved)?.info ?: return
        val handle = resolved.username ?: "target"
        val recipients = state.selectedEmailRecipients.joinToString(", ")
        val entry = createLog(
            prefix = "[+]",
            message = "email report composer opened -> $recipients (from ${state.contactEmail})",
            level = LogLevel.SUCCESS
        )
        _uiState.update {
            it.copy(
                execution = it.execution.copy(
                    logs = (it.execution.logs + entry).takeLast(500)
                )
            )
        }
        viewModelScope.launch {
            repository.recordReportRun(
                ReportRunEntity(
                    sessionName = "email (${state.selectedEmailRecipients.size} addr)",
                    targetDisplay = if (resolved.postId != null) "@$handle/${resolved.postId}" else "@$handle",
                    targetType = resolved.type,
                    dispatchPath = recipients,
                    reasonName = state.selectedReason.label,
                    totalRequested = state.selectedEmailRecipients.size,
                    sentCount = state.selectedEmailRecipients.size,
                    failedCount = 0
                )
            )
        }
    }

    fun clearLogs() {
        if (_uiState.value.execution.isRunning) return
        _uiState.update { it.copy(execution = ReportExecutionState()) }
    }

    fun clearRunHistory() {
        viewModelScope.launch {
            repository.clearRunHistory()
        }
    }

    fun startReportDispatch(activeSession: SessionEntity) {
        val current = _uiState.value
        val resolved = (current.targetState as? TargetLookupState.Resolved)?.info ?: return
        if (!current.isTargetConfirmed || current.execution.isRunning) return

        val handle = resolved.username ?: current.targetInput.trim().removePrefix("@")
        val postId = resolved.postId
        val reason = current.selectedReason
        val count = current.reportCount.coerceIn(1, 500)
        val finalComment = if (postId != null) {
            TelegramValidation.defaultComment(handle, postId, reason.label)
        } else {
            current.evidenceComment.trim().ifEmpty {
                TelegramValidation.defaultComment(handle, null, reason.label)
            }
        }

        activeReportJob?.cancel()
        activeReportJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    execution = ReportExecutionState(
                        isRunning = true,
                        isCompleted = false,
                        totalRequested = count,
                        sentCount = 0,
                        failedCount = 0,
                        logs = listOf(
                            createLog(
                                prefix = "[*]",
                                message = "account: ${activeSession.username ?: activeSession.phone} (${activeSession.name})",
                                level = LogLevel.INFO
                            ),
                            createLog(
                                prefix = "[*]",
                                message = "sending $count reports -> @$handle [${reason.label}]",
                                level = LogLevel.INFO
                            )
                        )
                    )
                )
            }

            var ok = 0
            var fail = 0
            var lastErr: String? = null
            var i = 0
            val dispatchPath = if (postId != null) "messages.ReportRequest" else "account.ReportPeerRequest"

            try {
                while (i < count) {
                    when (
                        val result = repository.dispatchSingleReport(
                            session = activeSession,
                            targetInfo = resolved,
                            reason = reason,
                            comment = finalComment,
                            postId = postId,
                            iterationIndex = i
                        )
                    ) {
                        is ReportDispatchResult.Sent -> {
                            ok++
                            i++
                            appendLog(
                                prefix = "[+]",
                                message = "report $i/$count sent (${result.kind})",
                                level = LogLevel.SUCCESS,
                                sent = ok,
                                failed = fail
                            )
                            if (i < count) {
                                delay(2000)
                            }
                        }
                        is ReportDispatchResult.FloodWait -> {
                            val totalWait = result.seconds + 5
                            appendLog(
                                prefix = "[!]",
                                message = "flood wait ${result.seconds}s — resting (${totalWait}s total)",
                                level = LogLevel.WARNING,
                                sent = ok,
                                failed = fail
                            )
                            for (sec in totalWait downTo 1) {
                                _uiState.update {
                                    it.copy(execution = it.execution.copy(floodWaitRemainingSec = sec))
                                }
                                delay(1000)
                            }
                            _uiState.update {
                                it.copy(execution = it.execution.copy(floodWaitRemainingSec = 0))
                            }
                        }
                        is ReportDispatchResult.Error -> {
                            fail++
                            i++
                            lastErr = "${result.errorType}: ${result.detail}"
                            appendLog(
                                prefix = "[x]",
                                message = lastErr,
                                level = LogLevel.ERROR,
                                sent = ok,
                                failed = fail,
                                lastError = lastErr
                            )
                        }
                    }
                }

                appendLog(
                    prefix = "[+]",
                    message = "done — $ok/$count sent, $fail failed",
                    level = if (ok > 0) LogLevel.SUCCESS else LogLevel.ERROR,
                    sent = ok,
                    failed = fail,
                    lastError = lastErr
                )
                if (fail > 0 && lastErr != null) {
                    appendLog(
                        prefix = "[!]",
                        message = "last error: $lastErr",
                        level = LogLevel.WARNING,
                        sent = ok,
                        failed = fail,
                        lastError = lastErr
                    )
                }

                _uiState.update {
                    it.copy(
                        execution = it.execution.copy(
                            isRunning = false,
                            isCompleted = true,
                            floodWaitRemainingSec = 0
                        )
                    )
                }

                repository.recordReportRun(
                    ReportRunEntity(
                        sessionName = activeSession.name,
                        targetDisplay = if (postId != null) "@$handle/$postId" else "@$handle",
                        targetType = resolved.type,
                        dispatchPath = dispatchPath,
                        reasonName = reason.label,
                        totalRequested = count,
                        sentCount = ok,
                        failedCount = fail,
                        lastError = lastErr
                    )
                )
            } catch (_: CancellationException) {
                appendLog(
                    prefix = "[*]",
                    message = "interrupted — $ok/$count sent, $fail failed",
                    level = LogLevel.WARNING,
                    sent = ok,
                    failed = fail,
                    lastError = lastErr
                )
                _uiState.update {
                    it.copy(
                        execution = it.execution.copy(
                            isRunning = false,
                            isCompleted = true,
                            floodWaitRemainingSec = 0
                        )
                    )
                }
                if (ok > 0 || fail > 0) {
                    repository.recordReportRun(
                        ReportRunEntity(
                            sessionName = activeSession.name,
                            targetDisplay = if (postId != null) "@$handle/$postId" else "@$handle",
                            targetType = resolved.type,
                            dispatchPath = dispatchPath,
                            reasonName = reason.label,
                            totalRequested = count,
                            sentCount = ok,
                            failedCount = fail,
                            lastError = "Interrupted by operator"
                        )
                    )
                }
            }
        }
    }

    fun stopReportDispatch() {
        activeReportJob?.cancel()
        activeReportJob = null
    }

    private fun appendLog(
        prefix: String,
        message: String,
        level: LogLevel,
        sent: Int,
        failed: Int,
        lastError: String? = _uiState.value.execution.lastError
    ) {
        val entry = createLog(prefix, message, level)
        _uiState.update { state ->
            state.copy(
                execution = state.execution.copy(
                    sentCount = sent,
                    failedCount = failed,
                    lastError = lastError,
                    logs = (state.execution.logs + entry).takeLast(500)
                )
            )
        }
    }

    private fun createLog(prefix: String, message: String, level: LogLevel): ReportLogEntry {
        logSequence++
        return ReportLogEntry(
            id = logSequence,
            timestamp = timeFormatter.format(Date()),
            prefix = prefix,
            message = message,
            level = level
        )
    }

    class Factory(private val repository: BcfRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReportViewModel(repository) as T
        }
    }
}
