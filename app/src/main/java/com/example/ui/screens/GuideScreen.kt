package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ReportReason
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class TroubleshootingItem(
    val title: String,
    val resolution: String
)

private val TROUBLESHOOTING_ITEMS = listOf(
    TroubleshootingItem(
        title = "ApiIdPublishedFloodError",
        resolution = "Public tutorial api_id values are blocked by Telegram. Generate your own API credentials at my.telegram.org."
    ),
    TroubleshootingItem(
        title = "messages.ReportRequest vs account.ReportPeerRequest",
        resolution = "Post links use messages.ReportRequest(peer, id=[msg], option=bytes(reason), message). Channels, groups, users, and bots use account.ReportPeerRequest(peer, reason, message)."
    ),
    TroubleshootingItem(
        title = "FloodWaitError",
        resolution = "Telegram rate limit triggered. The engine automatically sleeps fw.seconds + 5s before resuming. Lower report counts or space out runs to avoid account restrictions."
    ),
    TroubleshootingItem(
        title = "Session not authorized",
        resolution = "Delete the affected session in the Sessions tab and re-authorize via Add Session."
    )
)

@Composable
fun GuideScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val channelUrl = stringResource(R.string.channel_url)
    val developerUrl = stringResource(R.string.developer_url)
    val myTelegramUrl = stringResource(R.string.my_telegram_url)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "OPERATOR GUIDE & CREDITS",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyberCyan
                    )
                    Text(
                        text = "API credential setup, verified Telethon report paths, TL reason mappings, and troubleshooting.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // Connect cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("open_channel_card"),
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(channelUrl)))
                        },
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = stringResource(R.string.cd_open_channel),
                                    tint = CyberCyan
                                )
                                Icon(
                                    imageVector = Icons.Filled.OpenInNew,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text("Channel", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Text("BLACK_CYBER_FORCE", style = MaterialTheme.typography.bodySmall, color = CyberCyan)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("open_developer_card"),
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(developerUrl)))
                        },
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, CyberViolet.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = stringResource(R.string.cd_open_developer),
                                    tint = NeonGreen
                                )
                                Icon(
                                    imageVector = Icons.Filled.OpenInNew,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text("Developer", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Text(stringResource(R.string.developer_handle), style = MaterialTheme.typography.bodySmall, color = NeonGreen)
                        }
                    }
                }
            }

            // API Credentials steps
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
                                text = "YOUR OWN API CREDENTIALS",
                                style = MaterialTheme.typography.titleSmall,
                                color = AmberWarning
                            )
                            Surface(
                                color = CyberCyan.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp),
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(myTelegramUrl)))
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("my.telegram.org", style = MaterialTheme.typography.labelMedium, color = CyberCyan)
                                    Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(12.dp))
                                }
                            }
                        }

                        val steps = listOf(
                            "1. Open my.telegram.org",
                            "2. Log in with your phone number (OTP sent to Telegram app)",
                            "3. Click API development tools",
                            "4. Create an application (any name / platform)",
                            "5. Copy api_id and 32-char api_hash",
                            "6. Enter them in Sessions -> Add Session"
                        )
                        steps.forEach { step ->
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Report Paths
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
                        Text(
                            text = "VERIFIED REPORT PATHS",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyberCyan
                        )
                        PathSummaryRow(
                            input = "Post link (t.me/chan/123)",
                            call = "messages.ReportRequest(peer, id=[msg], option=bytes(reason), message)",
                            scope = "Single post"
                        )
                        HorizontalDivider(color = ObsidianOutline)
                        PathSummaryRow(
                            input = "Username (Channel / Group / User / Bot)",
                            call = "account.ReportPeerRequest(peer, reason, message)",
                            scope = "Whole entity"
                        )
                        HorizontalDivider(color = ObsidianOutline)
                        PathSummaryRow(
                            input = "Direct Web (No api_id / api_hash)",
                            call = "https://telegram.org/support (WebView auto-fill + random Gmail)",
                            scope = "Web form"
                        )
                        HorizontalDivider(color = ObsidianOutline)
                        PathSummaryRow(
                            input = "Email Moderation (No api_id / api_hash)",
                            call = "abuse@telegram.org • stopca@telegram.org • dmca@telegram.org • support@telegram.org",
                            scope = "Email app"
                        )
                    }
                }
            }

            // Reason Presets TL Table
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "10 REASON PRESETS -> TL OBJECTS",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyberCyan
                        )
                        ReportReason.entries.forEach { reason ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${reason.number}. ${reason.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = reason.tlObject,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonGreen,
                                    fontFamily = JetBrainsMonoFamily
                                )
                            }
                        }
                    }
                }
            }

            // Troubleshooting
            item {
                Text(
                    text = "TROUBLESHOOTING",
                    style = MaterialTheme.typography.titleSmall,
                    color = CyberCyan
                )
            }

            items(TROUBLESHOOTING_ITEMS) { item ->
                TroubleshootingCard(item)
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PathSummaryRow(
    input: String,
    call: String,
    scope: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = input,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(label = scope, color = NeonGreen)
        }
        Text(
            text = call,
            style = MaterialTheme.typography.bodySmall,
            color = CyberCyan,
            fontFamily = JetBrainsMonoFamily
        )
    }
}

@Composable
private fun TroubleshootingCard(item: TroubleshootingItem) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceHigh),
        border = BorderStroke(1.dp, ObsidianOutline),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = CyberCyan
                )
            }
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = item.resolution,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
