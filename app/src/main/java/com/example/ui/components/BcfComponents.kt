package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LogLevel
import com.example.data.model.ReportLogEntry
import com.example.data.model.TargetInfo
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
import com.example.ui.viewmodel.ReportExecutionState
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CommandHeroBanner(
    activeSessionCount: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, ObsidianOutline, RoundedCornerShape(18.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_banner_1795805720579),
            contentDescription = stringResource(R.string.cd_hero_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.94f),
                            ObsidianBg.copy(alpha = 0.72f),
                            ObsidianBg.copy(alpha = 0.45f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = CyberCyan.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.tool_banner_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = CyberCyan
                        )
                    }
                }
                Surface(
                    color = if (activeSessionCount > 0) NeonGreen.copy(alpha = 0.14f) else AmberWarning.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "$activeSessionCount SESSIONS",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (activeSessionCount > 0) NeonGreen else AmberWarning,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "BCF Report Automation",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "BLACK_CYBER_FORCE • @BcS_RaiFuL",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun TargetInfoCard(
    info: TargetInfo,
    isConfirmed: Boolean,
    onConfirmToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val numberFormat = NumberFormat.getNumberInstance(Locale.US)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("target_info_card"),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isConfirmed) NeonGreen.copy(alpha = 0.7f) else CyberCyan.copy(alpha = 0.55f)
        ),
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
                    text = "TARGET INFO",
                    style = MaterialTheme.typography.titleSmall,
                    color = CyberCyan
                )
                Surface(
                    color = if (info.resolvedViaLiveHttp) NeonGreen.copy(alpha = 0.14f) else CyberViolet.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (info.resolvedViaLiveHttp) "LIVE T.ME INTEL" else "OFFLINE PREVIEW",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (info.resolvedViaLiveHttp) NeonGreen else Color(0xFFD2B8FF),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            HorizontalDivider(color = ObsidianOutline)

            TargetInfoRow("Title", info.title)
            TargetInfoRow("Username", info.username?.let { "@$it" } ?: "—")
            TargetInfoRow("Type", info.type)
            TargetInfoRow("ID", info.id.toString())
            TargetInfoRow("Members", info.members?.let { numberFormat.format(it) } ?: "—")
            if (info.postId != null) {
                TargetInfoRow("Post ID", info.postId.toString())
            }
            if (!info.description.isNullOrBlank()) {
                TargetInfoRow("About", info.description)
            }

            HorizontalDivider(color = ObsidianOutline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Proceed to report this target?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                if (isConfirmed) {
                    OutlinedButton(
                        onClick = { onConfirmToggle(false) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("target_confirmed_button"),
                        border = BorderStroke(1.dp, NeonGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Confirmed")
                    }
                } else {
                    Button(
                        onClick = { onConfirmToggle(true) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("confirm_target_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Confirm (Y)")
                    }
                }
            }
        }
    }
}

@Composable
private fun TargetInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label.padEnd(9),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            fontFamily = JetBrainsMonoFamily
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = NeonGreen,
            fontFamily = JetBrainsMonoFamily,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun TerminalConsoleCard(
    execution: ReportExecutionState,
    onStop: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    LaunchedEffect(execution.logs.size) {
        if (execution.logs.isNotEmpty()) {
            listState.animateScrollToItem(execution.logs.lastIndex)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("terminal_console_card"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF090D12)),
        border = BorderStroke(1.dp, ObsidianOutline),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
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
                    Icon(
                        imageVector = Icons.Filled.Terminal,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "EXECUTION CONSOLE",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(
                        label = "${execution.sentCount}/${execution.totalRequested} OK",
                        color = NeonGreen
                    )
                    if (execution.failedCount > 0) {
                        StatusPill(
                            label = "${execution.failedCount} FAIL",
                            color = CrimsonAlert
                        )
                    }
                    if (!execution.isRunning && execution.logs.isNotEmpty()) {
                        IconButton(
                            onClick = onClear,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("clear_console_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = stringResource(R.string.cd_clear_logs),
                                tint = TextSecondary
                            )
                        }
                    }
                }
            }

            if (execution.totalRequested > 0) {
                val progress = ((execution.sentCount + execution.failedCount).toFloat() / execution.totalRequested.toFloat())
                    .coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = if (execution.failedCount > 0 && execution.sentCount == 0) CrimsonAlert else NeonGreen,
                    trackColor = ObsidianSurfaceHigh
                )
            }

            AnimatedVisibility(visible = execution.floodWaitRemainingSec > 0) {
                Surface(
                    color = AmberWarning.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "FloodWait auto-backoff active — resuming in ${execution.floodWaitRemainingSec}s",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberWarning
                        )
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 240.dp)
                    .background(ObsidianBg, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(execution.logs, key = { it.id }) { entry ->
                    ConsoleLine(entry)
                }
            }

            if (execution.isRunning) {
                OutlinedButton(
                    onClick = onStop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("stop_report_button"),
                    border = BorderStroke(1.dp, CrimsonAlert),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_stop_report),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Interrupt Run (Ctrl+C)")
                }
            }
        }
    }
}

@Composable
private fun ConsoleLine(entry: ReportLogEntry) {
    val lineColor = when (entry.level) {
        LogLevel.INFO -> CyberCyan
        LogLevel.SUCCESS -> NeonGreen
        LogLevel.WARNING -> AmberWarning
        LogLevel.ERROR -> CrimsonAlert
    }
    Text(
        text = "${entry.timestamp}  ${entry.prefix} ${entry.message}",
        style = MaterialTheme.typography.bodySmall,
        color = lineColor,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = if (entry.level == LogLevel.SUCCESS) FontWeight.Medium else FontWeight.Normal
    )
}

@Composable
fun StatusPill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
