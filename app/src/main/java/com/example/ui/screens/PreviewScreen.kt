package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.ResumeProfile
import com.example.ui.ResumeViewModel
import com.example.ui.Screen
import com.example.util.HtmlResumeGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(
    viewModel: ResumeViewModel,
    modifier: Modifier = Modifier
) {
    val resume by viewModel.currentResume.collectAsState()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val htmlContent = remember(resume) {
        HtmlResumeGenerator.generateHtml(resume)
    }

    val templates = listOf(
        TemplateOption("modern", "Modern Blue", "#1A56DB", true),
        TemplateOption("classic", "Classic Black", "#111111", true),
        TemplateOption("creative", "Creative Purple", "#7E3AF2", false)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live HTML Preview", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.Editor) }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(HtmlResumeGenerator.generateMarkdown(resume)))
                            Toast.makeText(context, "Markdown copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("action_copy_markdown")
                    ) {
                        Icon(Icons.Default.ContentCopy, "Copy Markdown", tint = MaterialTheme.colorScheme.primary)
                    }

                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, resume.title)
                                putExtra(Intent.EXTRA_TEXT, HtmlResumeGenerator.generateMarkdown(resume))
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Resume Text"))
                        },
                        modifier = Modifier.testTag("action_share_resume")
                    ) {
                        Icon(Icons.Default.Share, "Share", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            // Copy formatted html to clipboard
                            clipboard.setText(AnnotatedString(htmlContent))
                            Toast.makeText(context, "Full HTML Source copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.Code, null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy HTML", fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            triggerNativePrint(context, htmlContent, resume.title)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("action_print_pdf")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export PDF (Sys Print)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Hot Template Switcher Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                    .padding(vertical = 12.dp, horizontal = 16.dp)
            ) {
                Text(
                    "Choose Resume Template style:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    templates.forEach { option ->
                        val selected = resume.templateId == option.id
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    viewModel.updateCurrentResume(
                                        resume.copy(
                                            templateId = option.id,
                                            primaryColor = option.colorHex
                                        )
                                    )
                                    viewModel.saveResume()
                                }
                                .testTag("template_card_${option.id}"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                1.5.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(option.colorHex)))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = option.name.split(" ")[0], // abbreviation
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // ATS Warning Badge
                val currentOpt = templates.firstOrNull { it.id == resume.templateId }
                if (currentOpt?.atsFriendly == false) {
                    Row(
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Creative split sidebars are less ATS-friendly. Classic or Modern are recommended for portals.",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // HTML Web Preview Screen Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFFE5E7EB)) // Soft grey surrounding backdrop like real paper
                    .padding(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("webview_preview_root"),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                webViewClient = WebViewClient()
                                settings.javaScriptEnabled = true
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false
                            }
                        },
                        update = { webView ->
                            webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

// Data holder for dynamic styling in selector
data class TemplateOption(
    val id: String,
    val name: String,
    val colorHex: String,
    val atsFriendly: Boolean
)

// Trigger Native Chromium Page print manager framework
fun triggerNativePrint(context: Context, html: String, title: String) {
    val activity = context as? Activity ?: return
    activity.runOnUiThread {
        val webView = WebView(activity)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val printJobName = "${title.replace(" ", "_")}_Resume"
                val printAdapter = webView.createPrintDocumentAdapter(printJobName)
                
                printManager.print(
                    printJobName,
                    printAdapter,
                    PrintAttributes.Builder().build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
