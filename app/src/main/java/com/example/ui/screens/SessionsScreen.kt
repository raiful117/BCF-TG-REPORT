package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SessionEntity
import com.example.data.model.SessionLoginStep
import com.example.ui.components.StatusPill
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
import com.example.ui.viewmodel.AddSessionUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionsScreen(
    sessions: List<SessionEntity>,
    addState: AddSessionUiState,
    feedbackMessage: String?,
    onOpenAddSheet: () -> Unit,
    onCloseAddSheet: () -> Unit,
    onSessionNameChange: (String) -> Unit,
    onApiIdChange: (String) -> Unit,
    onApiHashChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onTwoFactorChange: (String) -> Unit,
    onToggleSimulate2Fa: (Boolean) -> Unit,
    onBackToCredentials: () -> Unit,
    onSubmitCredentials: () -> Unit,
    onSubmitOtp: () -> Unit,
    onSubmitTwoFactor: () -> Unit,
    onDeleteSession: (SessionEntity) -> Unit,
    onClearFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var sessionToDelete by remember { mutableStateOf<SessionEntity?>(null) }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            snackbarHostState.showSnackbar(feedbackMessage)
            onClearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onOpenAddSheet,
                modifier = Modifier.testTag("add_session_fab"),
                containerColor = CyberCyan,
                contentColor = ObsidianBg,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.cd_add_session)
                    )
                },
                text = { Text("Add Session") }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "SESSION MANAGER",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyberCyan
                        )
                        Text(
                            text = "Manage Telegram API credentials, OTP sessions, and 2FA-authenticated accounts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                if (sessions.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(1.dp, ObsidianOutline),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Security,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "No sessions saved yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Generate your own api_id & api_hash at my.telegram.org and add a session to start dispatching reports.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Button(
                                    onClick = onOpenAddSheet,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("empty_sessions_add_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CyberCyan,
                                        contentColor = ObsidianBg
                                    )
                                ) {
                                    Text("Add First Session")
                                }
                            }
                        }
                    }
                } else {
                    items(sessions, key = { it.id }) { session ->
                        SessionCard(
                            session = session,
                            onDeleteClick = { sessionToDelete = session }
                        )
                    }
                }
            }
        }
    }

    if (addState.isSheetOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onCloseAddSheet,
            sheetState = sheetState,
            containerColor = ObsidianSurface
        ) {
            AddSessionSheetContent(
                state = addState,
                onSessionNameChange = onSessionNameChange,
                onApiIdChange = onApiIdChange,
                onApiHashChange = onApiHashChange,
                onPhoneChange = onPhoneChange,
                onOtpChange = onOtpChange,
                onTwoFactorChange = onTwoFactorChange,
                onToggleSimulate2Fa = onToggleSimulate2Fa,
                onBackToCredentials = onBackToCredentials,
                onSubmitCredentials = onSubmitCredentials,
                onSubmitOtp = onSubmitOtp,
                onSubmitTwoFactor = onSubmitTwoFactor,
                onCancel = onCloseAddSheet
            )
        }
    }

    sessionToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { sessionToDelete = null },
            containerColor = ObsidianSurface,
            title = { Text("Delete '${target.name}'?", color = TextPrimary) },
            text = {
                Text(
                    "This removes the stored session '${target.name}.session' (${target.phone}) from this device.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSession(target)
                        sessionToDelete = null
                    }
                ) {
                    Text("Delete", color = CrimsonAlert)
                }
            },
            dismissButton = {
                TextButton(onClick = { sessionToDelete = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SessionCard(
    session: SessionEntity,
    onDeleteClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("session_card_${session.name}"),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, ObsidianOutline),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = if (session.isAuthorized) NeonGreen else CrimsonAlert,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${session.name}.session",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontFamily = JetBrainsMonoFamily
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        label = if (session.isAuthorized) "AUTHORIZED" else "UNAUTHORIZED",
                        color = if (session.isAuthorized) NeonGreen else CrimsonAlert
                    )
                    if (session.hasTwoFactor) {
                        StatusPill(label = "2FA", color = CyberViolet)
                    }
                }

                Text(
                    text = "Phone: ${session.phone} • API ID: ${session.apiId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = "UID: ${session.telegramUserId} • Saved ${dateFormat.format(Date(session.createdAt))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("delete_session_${session.name}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_session),
                    tint = CrimsonAlert
                )
            }
        }
    }
}

@Composable
private fun AddSessionSheetContent(
    state: AddSessionUiState,
    onSessionNameChange: (String) -> Unit,
    onApiIdChange: (String) -> Unit,
    onApiHashChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onTwoFactorChange: (String) -> Unit,
    onToggleSimulate2Fa: (Boolean) -> Unit,
    onBackToCredentials: () -> Unit,
    onSubmitCredentials: () -> Unit,
    onSubmitOtp: () -> Unit,
    onSubmitTwoFactor: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val myTelegramUrl = stringResource(R.string.my_telegram_url)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (state.step) {
                    SessionLoginStep.CREDENTIALS -> "ADD SESSION — CREDENTIALS"
                    SessionLoginStep.OTP -> "VERIFY OTP CODE"
                    SessionLoginStep.TWO_FACTOR -> "2FA PASSWORD REQUIRED"
                },
                style = MaterialTheme.typography.titleSmall,
                color = CyberCyan
            )
            if (state.step != SessionLoginStep.CREDENTIALS) {
                IconButton(
                    onClick = onBackToCredentials,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to credentials",
                        tint = TextSecondary
                    )
                }
            }
        }

        state.statusMessage?.let { status ->
            Surface(
                color = CyberCyan.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f))
            ) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberCyan,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        state.errorMessage?.let { err ->
            Surface(
                color = CrimsonAlert.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f))
            ) {
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonAlert,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        when (state.step) {
            SessionLoginStep.CREDENTIALS -> {
                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(myTelegramUrl)))
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Use your own api_id & api_hash from my.telegram.org",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberWarning,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Filled.OpenInNew,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = state.sessionName,
                    onValueChange = onSessionNameChange,
                    label = { Text("Session Name (e.g. main)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("session_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = ObsidianOutline
                    )
                )

                OutlinedTextField(
                    value = state.apiIdInput,
                    onValueChange = onApiIdChange,
                    label = { Text("api_id (numeric)") },
                    leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("api_id_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = ObsidianOutline
                    )
                )

                OutlinedTextField(
                    value = state.apiHashInput,
                    onValueChange = onApiHashChange,
                    label = { Text("api_hash (32 hex chars)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("api_hash_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = ObsidianOutline
                    )
                )

                OutlinedTextField(
                    value = state.phoneInput,
                    onValueChange = onPhoneChange,
                    label = { Text("Phone (+880...)") },
                    leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("phone_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = ObsidianOutline
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Account has 2FA password",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Switch(
                        checked = state.simulateTwoFactorPrompt,
                        onCheckedChange = onToggleSimulate2Fa
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = onSubmitCredentials,
                        enabled = !state.isLoading,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("send_code_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan,
                            contentColor = ObsidianBg
                        )
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = ObsidianBg
                            )
                        } else {
                            Text("Send Code")
                        }
                    }
                }
            }

            SessionLoginStep.OTP -> {
                OutlinedTextField(
                    value = state.otpInput,
                    onValueChange = onOtpChange,
                    label = { Text("OTP Code (from Telegram app)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("otp_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = ObsidianOutline
                    )
                )
                Button(
                    onClick = onSubmitOtp,
                    enabled = !state.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("verify_otp_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = ObsidianBg
                    )
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = ObsidianBg
                        )
                    } else {
                        Text("Verify OTP & Sign In")
                    }
                }
            }

            SessionLoginStep.TWO_FACTOR -> {
                OutlinedTextField(
                    value = state.twoFactorInput,
                    onValueChange = onTwoFactorChange,
                    label = { Text("2FA Cloud Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("two_factor_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = ObsidianOutline
                    )
                )
                Button(
                    onClick = onSubmitTwoFactor,
                    enabled = !state.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("verify_two_factor_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = ObsidianBg
                    )
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = ObsidianBg
                        )
                    } else {
                        Text("Unlock & Save Session")
                    }
                }
            }
        }
    }
}
