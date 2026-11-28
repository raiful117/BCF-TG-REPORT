package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.model.TelegramModerationRouting
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebSupportSheet(
    contactEmail: String,
    contactPhone: String,
    reportBody: String,
    onDismiss: () -> Unit,
    onAutoFillTriggered: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var loadProgress by remember { mutableIntStateOf(0) }
    var statusBanner by remember { mutableStateOf("Loading official telegram.org/support form...") }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val runAutoFill: () -> Unit = {
        val wv = webViewRef
        if (wv != null) {
            val escapedMsg = JSONObject.quote(reportBody)
            val escapedEmail = JSONObject.quote(contactEmail.trim())
            val escapedPhone = JSONObject.quote(contactPhone.trim())
            val js = """
                (function() {
                    var msgEl = document.querySelector('#support_problem, textarea[name="message"], textarea');
                    var emailEl = document.querySelector('#support_email, input[name="email"], input[type="email"]');
                    var phoneEl = document.querySelector('#support_phone, input[name="phone"], input[type="tel"]');
                    var filled = 0;
                    if (msgEl) {
                        msgEl.value = $escapedMsg;
                        msgEl.dispatchEvent(new Event('input', { bubbles: true }));
                        filled++;
                    }
                    if (emailEl) {
                        emailEl.value = $escapedEmail;
                        emailEl.dispatchEvent(new Event('input', { bubbles: true }));
                        filled++;
                    }
                    if (phoneEl && $escapedPhone.length > 0) {
                        phoneEl.value = $escapedPhone;
                        phoneEl.dispatchEvent(new Event('input', { bubbles: true }));
                    }
                    return filled;
                })();
            """.trimIndent()
            wv.evaluateJavascript(js) { result ->
                val count = result?.toIntOrNull() ?: 0
                statusBanner = if (count > 0) {
                    "Auto-filled $count form fields. Review & tap Submit below."
                } else {
                    "Form fields not detected yet — use Copy Report to paste manually."
                }
            }
            onAutoFillTriggered()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(bottom = 12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "TELEGRAM WEB SUPPORT",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyberCyan
                        )
                        Text(
                            text = TelegramModerationRouting.TELEGRAM_SUPPORT_URL,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                }
                IconButton(
                    onClick = {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(TelegramModerationRouting.TELEGRAM_SUPPORT_URL)
                            )
                        )
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = stringResource(R.string.cd_open_web_support),
                        tint = CyberCyan
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_web_support_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close web support",
                        tint = TextSecondary
                    )
                }
            }

            if (loadProgress in 1..99) {
                LinearProgressIndicator(
                    progress = { loadProgress / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = CyberCyan,
                    trackColor = ObsidianSurfaceHigh
                )
            }

            Surface(
                color = ObsidianSurfaceHigh,
                border = BorderStroke(1.dp, ObsidianOutline),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = statusBanner,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonGreen
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = runAutoFill,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("autofill_web_form_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberCyan,
                                contentColor = ObsidianBg
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoFixHigh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Auto-Fill Form")
                        }
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(reportBody))
                                statusBanner = "Report text copied to clipboard."
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("copy_web_report_button"),
                            border = BorderStroke(1.dp, ObsidianOutline)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_report),
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy", color = TextPrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("telegram_support_webview"),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = newProgress
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val host = request?.url?.host ?: return false
                                return if (host.endsWith("telegram.org") || host.endsWith("t.me")) {
                                    false
                                } else {
                                    ctx.startActivity(Intent(Intent.ACTION_VIEW, request.url))
                                    true
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                statusBanner = "Page ready — auto-filling fields..."
                                runAutoFill()
                            }
                        }
                        loadUrl(TelegramModerationRouting.TELEGRAM_SUPPORT_URL)
                        webViewRef = this
                    }
                }
            )
        }
    }
}
