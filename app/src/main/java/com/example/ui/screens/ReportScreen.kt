package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ReportRunEntity
import com.example.data.local.SessionEntity
import com.example.data.model.ReportChannel
import com.example.data.model.ReportReason
import com.example.data.model.ReportTargetMode
import com.example.data.model.TelegramModerationRouting
import com.example.data.model.TelegramValidation
import com.example.ui.components.CommandHeroBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.TargetInfoCard
import com.example.ui.components.TerminalConsoleCard
import com.example.ui.components.WebSupportSheet
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ReportUiState
import com.example.ui.viewmodel.TargetLookupState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportScreen(
    uiState: ReportUiState,
    sessions: List<SessionEntity>,
    recentRuns: List<ReportRunEntity>,
    onSelectChannel: (ReportChannel) -> Unit,
    onSelectSession: (Long) -> Unit,
    onNavigateToSessions: () -> Unit,
    onSelectMode: (ReportTargetMode) -> Unit,
    onTargetInputChanged: (String) -> Unit,
    onFetchTargetInfo: () -> Unit,
    onUseOfflinePreview: (String, Int?) -> Unit,
    onConfirmTarget: (Boolean) -> Unit,
    onSelectReason: (ReportReason) -> Unit,
    onCountChanged: (Int) -> Unit,
    onEvidenceCommentChanged: (String) -> Unit,
    onContactEmailChanged: (String) -> Unit,
    onRandomizeGmail: () -> Unit,
    onContactPhoneChanged: (String) -> Unit,
    onToggleEmailRecipient: (String) -> Unit,
    onMixAllEmailRecipients: () -> Unit,
    onOpenWebSupportSheet: () -> Unit,
    onCloseWebSupportSheet: () -> Unit,
    onWebSupportAutoFill: () -> Unit,
    onEmailComposerLaunched: () -> Unit,
    onStartReport: (SessionEntity) -> Unit,
    onStopReport: () -> Unit,
    onClearLogs: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val activeSession = sessions.firstOrNull { it.id == uiState.selectedSessionId }
        ?: sessions.firstOrNull { it.isAuthorized }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CommandHeroBanner(activeSessionCount = sessions.count { it.isAuthorized })
            }

            // Channel Selector (Mixed, Direct Web, Email, Session API)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "REPORT CHANNEL",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberCyan
                            )
                            StatusPill(
                                label = if (uiState.selectedChannel == ReportChannel.SESSION_MTPROTO) {
                                    "API ID REQUIRED"
                                } else {
                                    "NO API ID NEEDED"
                                },
                                color = if (uiState.selectedChannel == ReportChannel.SESSION_MTPROTO) {
                                    AmberWarning
                                } else {
                                    NeonGreen
                                }
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReportChannel.entries.forEach { channel ->
                                val selected = uiState.selectedChannel == channel
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectChannel(channel) },
                                    enabled = !uiState.execution.isRunning,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("channel_chip_${channel.name.lowercase()}"),
                                    label = {
                                        Column {
                                            Text(
                                                text = channel.label,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            Text(
                                                text = channel.subtitle,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) NeonGreen else TextSecondary
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberCyan.copy(alpha = 0.16f),
                                        selectedLabelColor = CyberCyan,
                                        containerColor = ObsidianSurfaceHigh,
                                        labelColor = TextPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Protocol notice banner
            item {
                Surface(
                    color = CyberViolet.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, CyberViolet.copy(alpha = 0.38f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = when (uiState.selectedChannel) {
                                ReportChannel.MIXED_ALL ->
                                    "Mixed Mode: Report directly on telegram.org/support with random Gmail, launch Email reports, and optionally run Session API dispatch — no api_id/api_hash required."
                                ReportChannel.WEB_SUPPORT ->
                                    "Direct Web Mode: Loads telegram.org/support inside the app and pre-fills your target report & random Gmail without needing api_id or api_hash."
                                ReportChannel.EMAIL_REPORT ->
                                    "Email Mode: Generates structured abuse reports routed to Telegram moderation emails (abuse@, stopca@, dmca@, support@) using your Email/Gmail app."
                                ReportChannel.SESSION_MTPROTO ->
                                    "Session API Mode: Channel Intel fetches live public metadata from t.me. MTProto session auth & dispatch run in Android protocol simulation mode."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // 1. Session Picker (Shown in SESSION_MTPROTO or optionally in MIXED_ALL)
            if (uiState.selectedChannel == ReportChannel.SESSION_MTPROTO ||
                uiState.selectedChannel == ReportChannel.MIXED_ALL
            ) {
                item {
                    val isOptional = uiState.selectedChannel == ReportChannel.MIXED_ALL
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, ObsidianOutline),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "1. ACTIVE SESSION",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CyberCyan
                                    )
                                    if (isOptional) {
                                        StatusPill(label = "OPTIONAL", color = TextSecondary)
                                    }
                                }
                                TextButton(
                                    onClick = onNavigateToSessions,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("manage_sessions_link")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PersonAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add / Manage")
                                }
                            }

                            if (sessions.isEmpty()) {
                                Surface(
                                    color = if (isOptional) ObsidianSurfaceHigh else CrimsonAlert.copy(alpha = 0.1f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isOptional) ObsidianOutline else CrimsonAlert.copy(alpha = 0.4f)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = if (isOptional) {
                                                "No MTProto session added — Web Support & Email reporting still work below without api_id/api_hash."
                                            } else {
                                                "[!] No session configured — add one first"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isOptional) TextSecondary else CrimsonAlert
                                        )
                                        OutlinedButton(
                                            onClick = onNavigateToSessions,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag("empty_add_session_cta"),
                                            border = BorderStroke(1.dp, CyberCyan)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PersonAdd,
                                                contentDescription = stringResource(R.string.cd_add_session),
                                                tint = CyberCyan,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Add Telegram Session (Optional)", color = CyberCyan)
                                        }
                                    }
                                }
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    sessions.forEach { session ->
                                        val selected = activeSession?.id == session.id
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSelectSession(session.id) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("session_chip_${session.name}"),
                                            label = {
                                                Text(
                                                    text = "${session.name} (${session.phone})",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NeonGreen.copy(alpha = 0.16f),
                                                selectedLabelColor = NeonGreen,
                                                containerColor = ObsidianSurfaceHigh,
                                                labelColor = TextPrimary
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Target Lookup
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "2. TARGET INTEL",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberCyan
                            )
                            StatusPill(
                                label = uiState.targetMode.pathHint,
                                color = CyberViolet
                            )
                        }

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ReportTargetMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = uiState.targetMode == mode,
                                    onClick = { onSelectMode(mode) },
                                    enabled = !uiState.execution.isRunning,
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = ReportTargetMode.entries.size
                                    ),
                                    modifier = Modifier.testTag("mode_segment_${mode.name.lowercase()}"),
                                    icon = {
                                        Icon(
                                            imageVector = if (mode == ReportTargetMode.PEER_USERNAME) {
                                                Icons.Filled.AlternateEmail
                                            } else {
                                                Icons.Filled.Link
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                ) {
                                    Text(
                                        text = if (mode == ReportTargetMode.PEER_USERNAME) "Username" else "Post Link",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = uiState.targetInput,
                            onValueChange = onTargetInputChanged,
                            enabled = !uiState.execution.isRunning,
                            label = {
                                Text(
                                    if (uiState.targetMode == ReportTargetMode.PEER_USERNAME) {
                                        "Channel / Group / User (@username)"
                                    } else {
                                        "Post Link (https://t.me/chan/12345)"
                                    }
                                )
                            },
                            placeholder = {
                                Text(
                                    if (uiState.targetMode == ReportTargetMode.PEER_USERNAME) {
                                        "@BLACK_CYBER_FORCE"
                                    } else {
                                        "https://t.me/BLACK_CYBER_FORCE/1"
                                    }
                                )
                            },
                            isError = uiState.inputError != null,
                            supportingText = uiState.inputError?.let { err ->
                                { Text(err, color = CrimsonAlert) }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("target_input_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = ObsidianOutline,
                                focusedLabelColor = CyberCyan
                            )
                        )

                        Button(
                            onClick = onFetchTargetInfo,
                            enabled = !uiState.execution.isRunning &&
                                uiState.targetState !is TargetLookupState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("fetch_target_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberCyan,
                                contentColor = ObsidianBg
                            )
                        ) {
                            if (uiState.targetState is TargetLookupState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = ObsidianBg
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Fetching Target Info...")
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = stringResource(R.string.cd_fetch_target),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Fetch Target Info")
                            }
                        }
                    }
                }
            }

            // Target Error or Resolved Info Box
            when (val lookup = uiState.targetState) {
                is TargetLookupState.Error -> {
                    item {
                        Surface(
                            color = CrimsonAlert.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "[x] ${lookup.message}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrimsonAlert
                                )
                                if (lookup.fallbackHandle != null) {
                                    OutlinedButton(
                                        onClick = {
                                            onUseOfflinePreview(
                                                lookup.fallbackHandle,
                                                lookup.fallbackPostId
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("offline_preview_button"),
                                        border = BorderStroke(1.dp, AmberWarning),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarning)
                                    ) {
                                        Text("Use Offline Target Preview")
                                    }
                                }
                            }
                        }
                    }
                }
                is TargetLookupState.Resolved -> {
                    item {
                        TargetInfoCard(
                            info = lookup.info,
                            isConfirmed = uiState.isTargetConfirmed,
                            onConfirmToggle = onConfirmTarget
                        )
                    }
                }
                else -> Unit
            }

            // 3. Shared Report Configuration + Channel Dispatch Cards
            if (uiState.targetState is TargetLookupState.Resolved && uiState.isTargetConfirmed) {
                val resolvedInfo = uiState.targetState.info
                val handle = resolvedInfo.username ?: "target"
                val autoPostComment = resolvedInfo.postId?.let {
                    TelegramValidation.defaultComment(handle, it, uiState.selectedReason.label)
                }
                val structuredBody = TelegramModerationRouting.buildStructuredReportBody(
                    targetInfo = resolvedInfo,
                    reason = uiState.selectedReason,
                    evidenceComment = autoPostComment ?: uiState.evidenceComment,
                    contactEmail = uiState.contactEmail
                )
                val emailSubject = TelegramModerationRouting.buildReportSubject(
                    targetInfo = resolvedInfo,
                    reason = uiState.selectedReason
                )

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, ObsidianOutline),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "3. REASON & EVIDENCE",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberCyan
                            )

                            Text(
                                text = "Reason Preset (1–10)",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ReportReason.entries.forEach { reason ->
                                    val selected = uiState.selectedReason == reason
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .clickable(enabled = !uiState.execution.isRunning) {
                                                onSelectReason(reason)
                                            }
                                            .testTag("reason_item_${reason.number}"),
                                        color = if (selected) CyberCyan.copy(alpha = 0.14f) else ObsidianSurfaceHigh,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) CyberCyan else ObsidianOutline
                                        ),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = "${reason.number}.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (selected) CyberCyan else TextSecondary,
                                                    fontFamily = JetBrainsMonoFamily
                                                )
                                                Text(
                                                    text = reason.label,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextPrimary
                                                )
                                            }
                                            Text(
                                                text = reason.tlObject.removePrefix("InputReportReason"),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) NeonGreen else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = autoPostComment ?: uiState.evidenceComment,
                                onValueChange = onEvidenceCommentChanged,
                                enabled = autoPostComment == null && !uiState.execution.isRunning,
                                label = {
                                    Text(
                                        if (autoPostComment != null) {
                                            "Auto Post Evidence Comment"
                                        } else {
                                            "Evidence Comment (Optional)"
                                        }
                                    )
                                },
                                placeholder = {
                                    Text(
                                        TelegramValidation.defaultComment(
                                            handle,
                                            null,
                                            uiState.selectedReason.label
                                        )
                                    )
                                },
                                maxLines = 3,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("evidence_comment_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberCyan,
                                    unfocusedBorderColor = ObsidianOutline
                                )
                            )
                        }
                    }
                }

                // Direct Web Support Card (No API ID / Hash needed)
                if (uiState.selectedChannel == ReportChannel.WEB_SUPPORT ||
                    uiState.selectedChannel == ReportChannel.MIXED_ALL
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Language,
                                            contentDescription = null,
                                            tint = CyberCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "DIRECT WEB SUPPORT",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = CyberCyan
                                        )
                                    }
                                    StatusPill(label = "NO API ID", color = NeonGreen)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = uiState.contactEmail,
                                        onValueChange = onContactEmailChanged,
                                        label = { Text("Gmail / Contact Email") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("contact_email_input"),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyberCyan,
                                            unfocusedBorderColor = ObsidianOutline
                                        )
                                    )
                                    OutlinedButton(
                                        onClick = onRandomizeGmail,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("randomize_gmail_button"),
                                        border = BorderStroke(1.dp, CyberCyan)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Casino,
                                            contentDescription = stringResource(R.string.cd_randomize_gmail),
                                            tint = CyberCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Random", color = CyberCyan)
                                    }
                                }

                                OutlinedTextField(
                                    value = uiState.contactPhone,
                                    onValueChange = onContactPhoneChanged,
                                    label = { Text("Contact Phone (Optional)") },
                                    placeholder = { Text("+88017...") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("contact_phone_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberCyan,
                                        unfocusedBorderColor = ObsidianOutline
                                    )
                                )

                                Button(
                                    onClick = onOpenWebSupportSheet,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("open_web_support_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CyberCyan,
                                        contentColor = ObsidianBg
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Language,
                                        contentDescription = stringResource(R.string.cd_open_web_support),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Open & Auto-Fill telegram.org/support")
                                }
                            }
                        }
                    }
                }

                // Email Report Card (No API ID / Hash needed)
                if (uiState.selectedChannel == ReportChannel.EMAIL_REPORT ||
                    uiState.selectedChannel == ReportChannel.MIXED_ALL
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(1.dp, CyberViolet.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Email,
                                            contentDescription = null,
                                            tint = NeonGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "EMAIL MODERATION REPORT",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = NeonGreen
                                        )
                                    }
                                    TextButton(
                                        onClick = onMixAllEmailRecipients,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("mix_all_emails_button")
                                    ) {
                                        Text(
                                            text = if (uiState.selectedEmailRecipients.size ==
                                                TelegramModerationRouting.ALL_EMAILS.size
                                            ) {
                                                "Primary Only"
                                            } else {
                                                "Mix All Emails"
                                            },
                                            color = CyberCyan
                                        )
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TelegramModerationRouting.ALL_EMAILS.forEach { recipient ->
                                        val selected = recipient in uiState.selectedEmailRecipients
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onToggleEmailRecipient(recipient) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("email_chip_${recipient.substringBefore("@")}"),
                                            label = {
                                                Text(
                                                    text = recipient,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontFamily = JetBrainsMonoFamily
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NeonGreen.copy(alpha = 0.16f),
                                                selectedLabelColor = NeonGreen,
                                                containerColor = ObsidianSurfaceHigh,
                                                labelColor = TextPrimary
                                            )
                                        )
                                    }
                                }

                                Surface(
                                    color = ObsidianSurfaceHigh,
                                    border = BorderStroke(1.dp, ObsidianOutline),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Subject: $emailSubject",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CyberCyan
                                        )
                                        Text(
                                            text = structuredBody,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 5,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val recipients = uiState.selectedEmailRecipients.toTypedArray()
                                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                                data = Uri.parse("mailto:")
                                                putExtra(Intent.EXTRA_EMAIL, recipients)
                                                putExtra(Intent.EXTRA_SUBJECT, emailSubject)
                                                putExtra(Intent.EXTRA_TEXT, structuredBody)
                                            }
                                            try {
                                                context.startActivity(
                                                    Intent.createChooser(emailIntent, "Send Telegram Report Email")
                                                )
                                                onEmailComposerLaunched()
                                            } catch (_: Exception) {
                                                clipboard.setText(AnnotatedString(structuredBody))
                                                Toast.makeText(
                                                    context,
                                                    "No email app found — report copied to clipboard",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("send_email_report_button"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NeonGreen,
                                            contentColor = ObsidianBg
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Email,
                                            contentDescription = stringResource(R.string.cd_send_email_report),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Send Email")
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(structuredBody))
                                            Toast.makeText(
                                                context,
                                                "Report copied to clipboard",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("copy_email_body_button"),
                                        border = BorderStroke(1.dp, ObsidianOutline)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = stringResource(R.string.cd_copy_report),
                                            tint = TextPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copy", color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }

                // Session MTProto Dispatch Card
                if (uiState.selectedChannel == ReportChannel.SESSION_MTPROTO ||
                    uiState.selectedChannel == ReportChannel.MIXED_ALL
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(1.dp, ObsidianOutline),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "SESSION MTPROTO DISPATCH",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CyberCyan
                                    )
                                    StatusPill(
                                        label = if (activeSession != null) activeSession.name else "NO SESSION",
                                        color = if (activeSession != null) NeonGreen else AmberWarning
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Report Count (1–500)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary
                                    )
                                    OutlinedTextField(
                                        value = uiState.reportCount.toString(),
                                        onValueChange = { raw ->
                                            val parsed = raw.filter { it.isDigit() }.toIntOrNull()
                                            if (parsed != null) onCountChanged(parsed)
                                        },
                                        enabled = !uiState.execution.isRunning,
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .width(96.dp)
                                            .testTag("report_count_input"),
                                        textStyle = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = JetBrainsMonoFamily
                                        )
                                    )
                                }
                                Slider(
                                    value = uiState.reportCount.toFloat(),
                                    onValueChange = { onCountChanged(it.roundToInt()) },
                                    valueRange = 1f..500f,
                                    enabled = !uiState.execution.isRunning,
                                    modifier = Modifier.testTag("report_count_slider"),
                                    colors = SliderDefaults.colors(
                                        thumbColor = CyberCyan,
                                        activeTrackColor = CyberCyan
                                    )
                                )

                                Button(
                                    onClick = {
                                        if (activeSession != null) {
                                            onStartReport(activeSession)
                                        } else {
                                            onNavigateToSessions()
                                        }
                                    },
                                    enabled = !uiState.execution.isRunning,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("dispatch_reports_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (activeSession != null) NeonGreen else ObsidianSurfaceHigh,
                                        contentColor = if (activeSession != null) ObsidianBg else CyberCyan
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = stringResource(R.string.cd_start_report),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (activeSession != null) {
                                            "Dispatch ${uiState.reportCount} Session Reports"
                                        } else {
                                            "Add Session (Optional for Mixed)"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Console
            if (uiState.execution.logs.isNotEmpty() || uiState.execution.isRunning) {
                item {
                    TerminalConsoleCard(
                        execution = uiState.execution,
                        onStop = onStopReport,
                        onClear = onClearLogs
                    )
                }
            }

            // Recent Run History
            if (recentRuns.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "RECENT DISPATCH RUNS",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextSecondary
                            )
                        }
                        TextButton(
                            onClick = onClearHistory,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Clear", color = TextSecondary)
                        }
                    }
                }

                items(recentRuns, key = { it.id }) { run ->
                    RecentRunCard(run)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (uiState.isWebSupportSheetOpen && uiState.targetState is TargetLookupState.Resolved) {
        val resolvedInfo = uiState.targetState.info
        val handle = resolvedInfo.username ?: "target"
        val autoPostComment = resolvedInfo.postId?.let {
            TelegramValidation.defaultComment(handle, it, uiState.selectedReason.label)
        }
        val structuredBody = TelegramModerationRouting.buildStructuredReportBody(
            targetInfo = resolvedInfo,
            reason = uiState.selectedReason,
            evidenceComment = autoPostComment ?: uiState.evidenceComment,
            contactEmail = uiState.contactEmail
        )
        WebSupportSheet(
            contactEmail = uiState.contactEmail,
            contactPhone = uiState.contactPhone,
            reportBody = structuredBody,
            onDismiss = onCloseWebSupportSheet,
            onAutoFillTriggered = onWebSupportAutoFill
        )
    }
}

@Composable
private fun RecentRunCard(run: ReportRunEntity) {
    val formatter = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, ObsidianOutline),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Flag,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = run.targetDisplay,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                }
                Text(
                    text = "${run.reasonName} • ${run.sessionName} • ${formatter.format(Date(run.timestamp))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusPill(
                label = "${run.sentCount}/${run.totalRequested}",
                color = if (run.sentCount > 0) NeonGreen else CrimsonAlert
            )
        }
    }
}
