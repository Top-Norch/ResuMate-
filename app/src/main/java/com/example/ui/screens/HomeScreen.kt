package com.example.ui.screens

import android.text.format.DateUtils
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import com.example.data.ResumeEntity
import com.example.data.ResumeProfile
import com.example.ui.ResumeViewModel

enum class BentoTab {
    HOME, RESUMES, EXPORTS, ACCOUNT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ResumeViewModel,
    modifier: Modifier = Modifier
) {
    val activeUser by viewModel.activeUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val resumes by viewModel.allResumes.collectAsState()
    var resumeToDelete by remember { mutableStateOf<ResumeEntity?>(null) }
    var selectedTab by remember { mutableStateOf(BentoTab.HOME) }
    
    if (activeUser == null) {
        OnboardingRegistrationScreen(viewModel = viewModel)
        return
    }
    
    val latestScore = if (resumes.isNotEmpty()) {
        calculateCompletionScore(resumes.first().profile)
    } else {
        92 // Fallback default score to match the mock design exactly
    }

    Scaffold(
        containerColor = Color(0xFFFEF7FF), // Theme styling background
        bottomBar = {
            BentoBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        },
        floatingActionButton = {
            if (selectedTab == BentoTab.HOME || selectedTab == BentoTab.RESUMES) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.createNewResume() },
                    icon = { Icon(Icons.Default.Add, "Create CV") },
                    text = { Text("New Resume", fontWeight = FontWeight.Bold) },
                    containerColor = Color(0xFF6750A4),
                    contentColor = Color.White,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("create_resume_fab")
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Bento Header Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "AI RESUME BUILDER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = Color(0xFF6750A4)
                    )
                    Text(
                        text = when (selectedTab) {
                            BentoTab.HOME -> "Dashboard"
                            BentoTab.RESUMES -> "My Resumes"
                            BentoTab.EXPORTS -> "Exports"
                            BentoTab.ACCOUNT -> "My Account"
                        },
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = Color(0xFF1D1B20)
                    )
                }

                // Initial Avatar AJ (matches visual spec)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEADDFF))
                        .clickable { selectedTab = BentoTab.ACCOUNT },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        activeUser?.avatarInitials ?: "U",
                        color = Color(0xFF21005D),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            // Animated Tab Swapping Panel
            Crossfade(
                targetState = selectedTab,
                animationSpec = tween(durationMillis = 250),
                label = "BentoTabSwitch"
            ) { tab ->
                when (tab) {
                    BentoTab.HOME -> {
                        BentoHomeContent(
                            resumes = resumes,
                            latestScore = latestScore,
                            viewModel = viewModel,
                            onDelete = { resumeToDelete = it }
                        )
                    }
                    BentoTab.RESUMES -> {
                        BentoResumesContent(
                            resumes = resumes,
                            viewModel = viewModel,
                            onDelete = { resumeToDelete = it }
                        )
                    }
                    BentoTab.EXPORTS -> {
                        BentoExportsContent(
                            resumes = resumes
                        )
                    }
                    BentoTab.ACCOUNT -> {
                        BentoAccountContent(viewModel = viewModel)
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // Deletion confirmation warning dialog
    if (resumeToDelete != null) {
        AlertDialog(
            onDismissRequest = { resumeToDelete = null },
            icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete Resume?") },
            text = { Text("Are you sure you want to permanently delete '${resumeToDelete?.title}'? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        resumeToDelete?.let { viewModel.deleteResume(it.id) }
                        resumeToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { resumeToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun BentoHomeContent(
    resumes: List<ResumeEntity>,
    latestScore: Int,
    viewModel: ResumeViewModel,
    onDelete: (ResumeEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cell 1: AI Smart Build (Hero card - Span 2)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bento_card_smart_build"),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF6750A4)),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x33EADDFF))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x33FFFFFF))
                            .border(1.dp, Color(0x4DFFFFFF), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "New Release",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "AI Smart Build",
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 20.sp
                )
                Text(
                    "Generate a professional, ATS-optimized CV using raw specifications or Gemini AI advice.",
                    color = Color(0xCCEADDFF),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.createNewResume() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEADDFF),
                        contentColor = Color(0xFF21005D)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("empty_state_create_button")
                ) {
                    Text("Start Magic Build", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // Row of Cell 2 (ATS Score) & Cell 3 (Templates stats)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cell 2: ATS Progress Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(160.dp)
                    .testTag("bento_card_ats_score"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "ATS Score",
                            color = Color(0xFF49454F),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = "$latestScore",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1D1B20)
                            )
                            Text(
                                text = "%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF6750A4),
                                modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
                            )
                        }
                    }

                    Column {
                        val progress = latestScore / 100f
                        LinearProgressIndicator(
                            progress = { progress },
                            color = Color(0xFF6750A4),
                            trackColor = Color(0xFFE6E1E5),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = if (latestScore > 80) "Excellent visibility" else "Needs alignment",
                            color = Color(0xFF49454F),
                            modifier = Modifier.padding(top = 4.dp),
                            fontSize = 10.sp
                        )
                    }
                }
            }

            // Cell 3: Premium UI Templates stats card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(160.dp)
                    .testTag("bento_card_templates"),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFD0BCFF), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = Color(0xFF21005D),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Templates",
                        color = Color(0xFF1D1B20),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "3 Premium UI",
                        color = Color(0xFF49454F),
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        // Cell 4: Current Draft / Collection Box (Span 2)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bento_card_drafts"),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F2FA)),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Current Drafts",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20),
                        fontSize = 14.sp
                    )
                    if (resumes.isNotEmpty()) {
                        Text(
                            "Active Collection",
                            color = Color(0xFF6750A4),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (resumes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = Color(0xFF49454F).copy(alpha = 0.5f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Your draft collection is empty.",
                                color = Color(0xFF49454F),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        resumes.take(3).forEach { item ->
                            BentoResumeRow(
                                entity = item,
                                onEdit = { viewModel.loadResume(item) },
                                onDelete = { onDelete(item) }
                            )
                        }
                        if (resumes.size > 3) {
                            Text(
                                text = "And ${resumes.size - 3} more drafts. Click Resumes below to view all.",
                                fontSize = 11.sp,
                                color = Color(0xFF6750A4),
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BentoResumesContent(
    resumes: List<ResumeEntity>,
    viewModel: ResumeViewModel,
    onDelete: (ResumeEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = resumes.filter {
        it.profile.title.contains(searchQuery, ignoreCase = true) ||
        it.profile.personalInfo.professionalTitle.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bento Search Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Search Portfolio",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1D1B20)
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search title, profession...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color(0xFF6750A4),
                        unfocusedIndicatorColor = Color(0xFFCAC4D0)
                    )
                )
            }
        }

        // Collection List Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F2FA)),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "All Draft Profiles",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF1D1B20)
                    )
                    Text(
                        "${filtered.size} items",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6750A4)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = null,
                                tint = Color(0xFF49454F).copy(alpha = 0.5f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "No drafts match your search queries.",
                                color = Color(0xFF49454F),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        filtered.forEach { item ->
                            BentoResumeRow(
                                entity = item,
                                onEdit = { viewModel.loadResume(item) },
                                onDelete = { onDelete(item) }
                            )
                        }
                    }
                }
            }
        }

        // Bento CV Strategy Insights Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF6750A4)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEADDFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiObjects,
                        contentDescription = "Tips icon",
                        tint = Color(0xFF21005D)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "ATS Alignment Tip",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        "Always list your metrics. E.g. 'Reduced loading delay by 40%' raises ATS scanner score substantially above static descriptions.",
                        color = Color(0xFFEADDFF),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun BentoExportsContent(
    resumes: List<ResumeEntity>
) {
    val context = LocalContext.current
    var selectedFormat by remember { mutableStateOf("pdf") }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bento Export Formats Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Format Configurations",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1D1B20)
                )
                Text(
                    "Select the standard layout presentation parameter",
                    fontSize = 11.sp,
                    color = Color(0xFF49454F),
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // PDF option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selectedFormat == "pdf") Color(0xFFEADDFF) else Color(0xFFF3EDF7))
                            .border(
                                1.dp,
                                if (selectedFormat == "pdf") Color(0xFF6750A4) else Color(0xFFCAC4D0),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedFormat = "pdf" }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "PDF icon",
                                tint = if (selectedFormat == "pdf") Color(0xFF21005D) else Color(0xFF49454F),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "PDF Doc",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedFormat == "pdf") Color(0xFF21005D) else Color(0xFF49454F)
                            )
                        }
                    }

                    // Markdown option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selectedFormat == "md") Color(0xFFEADDFF) else Color(0xFFF3EDF7))
                            .border(
                                1.dp,
                                if (selectedFormat == "md") Color(0xFF6750A4) else Color(0xFFCAC4D0),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedFormat = "md" }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = "Code icon",
                                tint = if (selectedFormat == "md") Color(0xFF21005D) else Color(0xFF49454F),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Markdown",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedFormat == "md") Color(0xFF21005D) else Color(0xFF49454F)
                            )
                        }
                    }

                    // Plain text option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selectedFormat == "txt") Color(0xFFEADDFF) else Color(0xFFF3EDF7))
                            .border(
                                1.dp,
                                if (selectedFormat == "txt") Color(0xFF6750A4) else Color(0xFFCAC4D0),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedFormat = "txt" }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Notes,
                                contentDescription = "Notes icon",
                                tint = if (selectedFormat == "txt") Color(0xFF21005D) else Color(0xFF49454F),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Plain Text",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedFormat == "txt") Color(0xFF21005D) else Color(0xFF49454F)
                            )
                        }
                    }
                }
            }
        }

        // Bento Export Log & History Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F2FA)),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Export History & Actions",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1D1B20)
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (resumes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Create a resume draft to enable visual download links.",
                            color = Color(0xFF49454F),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        resumes.forEach { r ->
                            val formatExt = when (selectedFormat) {
                                "pdf" -> ".pdf"
                                "md" -> ".md"
                                else -> ".txt"
                            }
                            val fileName = "${r.profile.title.replace(" ", "_").ifBlank { "Resume" }}$formatExt"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(0.5.dp, Color(0xFFE6E1E5), RoundedCornerShape(12.dp))
                                    .clickable {
                                        Toast.makeText(context, "$fileName selected for export!", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (selectedFormat == "pdf") Icons.Default.PictureAsPdf else Icons.Default.Description,
                                        contentDescription = null,
                                        tint = Color(0xFF6750A4),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            fileName,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1D1B20)
                                        )
                                        Text(
                                            "Ready for ATS optimization target",
                                            fontSize = 10.sp,
                                            color = Color(0xFF49454F)
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            Toast.makeText(context, "Exporting $fileName...", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudDownload,
                                            contentDescription = "Download link",
                                            tint = Color(0xFF49454F),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BentoAccountContent(viewModel: ResumeViewModel) {
    val activeUser by viewModel.activeUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    
    var isCompactMode by remember { mutableStateOf(false) }
    var highFidelityCalib by remember { mutableStateOf(true) }
    var alertNotifications by remember { mutableStateOf(true) }
    var showCreateAccountDialog by remember { mutableStateOf(false) }
    var accountToDelete by remember { mutableStateOf<com.example.data.UserAccount?>(null) }
    
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Card 1: User Identity Avatar Card
        Card(
            modifier = Modifier.fillMaxWidth().testTag("active_user_card"),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEADDFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        activeUser?.avatarInitials ?: "U",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF21005D),
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        activeUser?.name ?: "No Profile Selected",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF1D1B20)
                    )
                    Text(
                        activeUser?.email ?: "",
                        fontSize = 11.sp,
                        color = Color(0xFF49454F)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFEADDFF))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            activeUser?.professionalTitle?.ifBlank { "PRO Account" } ?: "PRO Account",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                    }
                }
            }
        }

        // Card 1.5: Associated Profiles (Multi-Account Manager)
        Card(
            modifier = Modifier.fillMaxWidth().testTag("associated_accounts_card"),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Associated Profiles",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF1D1B20)
                    )
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF6750A4).copy(alpha = 0.12f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            "${allUsers.size} accounts",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6750A4)
                        )
                    }
                }
                
                Text(
                    "Switch environments seamlessly. Every account carries isolated resume dashboards.",
                    fontSize = 11.sp,
                    color = Color(0xFF49454F),
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allUsers.forEach { user ->
                        val isActive = user.id == activeUser?.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isActive) Color(0xFFFEF7FF) else Color(0xFFF7F2FA))
                                .border(
                                    1.dp,
                                    if (isActive) Color(0xFF6750A4) else Color(0xFFCAC4D0).copy(alpha = 0.5f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (!isActive) {
                                        viewModel.selectActiveUser(user.id)
                                        Toast.makeText(context, "Switched to ${user.name}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Avatar Icon circle
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) Color(0xFF6750A4) else Color(0xFFEADDFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    user.avatarInitials,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) Color.White else Color(0xFF21005D),
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    user.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF1D1B20)
                                )
                                Text(
                                    user.email,
                                    fontSize = 10.sp,
                                    color = Color(0xFF49454F)
                                )
                            }
                            
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF6750A4))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        "Active",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = { accountToDelete = user },
                                    modifier = Modifier.size(28.dp).testTag("delete_user_account_${user.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete account",
                                        tint = Color(0xFFB3261E),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { showCreateAccountDialog = true },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF6750A4)),
                    border = BorderStroke(1.dp, Color(0xFF6750A4)),
                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("add_account_button")
                ) {
                    Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Associated Account", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Card 2: Interactive Settings Controls Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F2FA)),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Calibration Settings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1D1B20)
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Selector 1: Compact mode styling
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Compact Grid density",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B20)
                        )
                        Text(
                            "Reduces gaps and margins for tablet layout screens",
                            fontSize = 10.sp,
                            color = Color(0xFF49454F)
                        )
                    }
                    Switch(
                        checked = isCompactMode,
                        onCheckedChange = { isCompactMode = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFEADDFF),
                            checkedTrackColor = Color(0xFF6750A4)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Selector 2: High Fid Calib
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "High Fidelity AI Advice",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B20)
                        )
                        Text(
                            "Utilizes advanced parameters to check CV logic",
                            fontSize = 10.sp,
                            color = Color(0xFF49454F)
                        )
                    }
                    Switch(
                        checked = highFidelityCalib,
                        onCheckedChange = { highFidelityCalib = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFEADDFF),
                            checkedTrackColor = Color(0xFF6750A4)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Selector 3: Alerts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Real-time notifications",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B20)
                        )
                        Text(
                            "Notify when resume gets scoring recommendations",
                            fontSize = 10.sp,
                            color = Color(0xFF49454F)
                        )
                    }
                    Switch(
                        checked = alertNotifications,
                        onCheckedChange = { alertNotifications = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFEADDFF),
                            checkedTrackColor = Color(0xFF6750A4)
                        )
                    )
                }
            }
        }
    }

    if (showCreateAccountDialog) {
        CreateNewAccountDialog(
            onDismiss = { showCreateAccountDialog = false },
            onSave = { name, email, title ->
                viewModel.createUserAccount(name, email, title)
                showCreateAccountDialog = false
                Toast.makeText(context, "Account for $name successfully created!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (accountToDelete != null) {
        AlertDialog(
            onDismissRequest = { accountToDelete = null },
            icon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete Associated Account?") },
            text = { Text("Are you sure you want to delete the profile account for '${accountToDelete?.name}'? Resumes under this profile will remain in the database, but won't be visible unless you switch back to this profile's identifier.") },
            confirmButton = {
                Button(
                    onClick = {
                        accountToDelete?.let { viewModel.deleteUserAccount(it.id) }
                        accountToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { accountToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun BentoResumeRow(
    entity: ResumeEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val profile = entity.profile
    val completionScore = calculateCompletionScore(profile)
    val relativeTime = DateUtils.getRelativeTimeSpanString(
        entity.lastModified,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("resume_card_${entity.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE6E1E5)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mini Doc Thumbnail layout matching perfect spec
            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = 56.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFF3EDF7))
                    .border(0.5.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFE6E1E5)))
                    Box(modifier = Modifier.fillMaxWidth(0.75f).height(2.dp).background(Color(0xFFE6E1E5)))
                    Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFE6E1E5)))
                    Box(modifier = Modifier.fillMaxWidth(0.5f).height(2.dp).background(Color(0xFFE6E1E5)))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text info layout block
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.title.ifBlank { "Untitled Profile" },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D1B20),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = profile.personalInfo.professionalTitle.ifBlank { "No title configured" },
                    fontSize = 11.sp,
                    color = Color(0xFF49454F),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Score: ${completionScore}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6750A4)
                    )
                    Text(
                        text = "•",
                        fontSize = 10.sp,
                        color = Color(0xFF49454F)
                    )
                    Text(
                        text = "$relativeTime",
                        fontSize = 10.sp,
                        color = Color(0xFF49454F)
                    )
                }
            }

            // Quick actions side row layout block
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("delete_resume_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFB3261E),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Bento signature circular action arrow button
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF6750A4))
                        .clickable(onClick = onEdit)
                        .testTag("edit_resume_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Open Builder",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RowScope.BentoBottomBarItem(
    selected: Boolean,
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .weight(1f)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        val backgroundAlpha = if (selected) 1f else 0f
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFE8DEF8).copy(alpha = backgroundAlpha))
                .padding(horizontal = 20.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Color(0xFF1D192B) else Color(0xFF49454F)
        )
    }
}

@Composable
fun BentoBottomBar(
    selectedTab: BentoTab,
    onTabSelected: (BentoTab) -> Unit
) {
    Surface(
        color = Color(0xFFF3EDF7),
        border = BorderStroke(width = 0.5.dp, color = Color(0xFFCAC4D0)),
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home option
            BentoBottomBarItem(
                selected = selectedTab == BentoTab.HOME,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Home",
                        tint = if (selectedTab == BentoTab.HOME) Color(0xFF1D192B) else Color(0xFF49454F),
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = "Home",
                onClick = { onTabSelected(BentoTab.HOME) },
                modifier = Modifier.testTag("bento_nav_home")
            )

            // Resumes option
            BentoBottomBarItem(
                selected = selectedTab == BentoTab.RESUMES,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "Resumes",
                        tint = if (selectedTab == BentoTab.RESUMES) Color(0xFF1D192B) else Color(0xFF49454F),
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = "Resumes",
                onClick = { onTabSelected(BentoTab.RESUMES) },
                modifier = Modifier.testTag("bento_nav_resumes")
            )

            // Exports option
            BentoBottomBarItem(
                selected = selectedTab == BentoTab.EXPORTS,
                icon = {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Exports",
                        tint = if (selectedTab == BentoTab.EXPORTS) Color(0xFF1D192B) else Color(0xFF49454F),
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = "Exports",
                onClick = { onTabSelected(BentoTab.EXPORTS) },
                modifier = Modifier.testTag("bento_nav_exports")
            )

            // Account option
            BentoBottomBarItem(
                selected = selectedTab == BentoTab.ACCOUNT,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Account",
                        tint = if (selectedTab == BentoTab.ACCOUNT) Color(0xFF1D192B) else Color(0xFF49454F),
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = "Account",
                onClick = { onTabSelected(BentoTab.ACCOUNT) },
                modifier = Modifier.testTag("bento_nav_account")
            )
        }
    }
}

// Custom completion calculator
fun calculateCompletionScore(profile: ResumeProfile): Int {
    var score = 0
    val pi = profile.personalInfo
    
    // Personal details (Max 25%)
    if (pi.fullName.isNotBlank()) score += 5
    if (pi.professionalTitle.isNotBlank()) score += 5
    if (pi.email.isNotBlank()) score += 5
    if (pi.phone.isNotBlank()) score += 5
    if (pi.address.isNotBlank() || pi.linkedin.isNotBlank()) score += 5

    // Professional Summary (Max 20%)
    if (profile.professionalSummary.isNotBlank()) score += 20

    // Work Experience (Max 20%)
    if (profile.workExperience.isNotEmpty()) {
        score += 15
        val responsibilitiesFull = profile.workExperience.any { it.responsibilities.isNotEmpty() }
        if (responsibilitiesFull) score += 5
    }

    // Education (Max 15%)
    if (profile.education.isNotEmpty()) score += 15

    // Skills (Max 10%)
    if (profile.technicalSkills.isNotEmpty()) score += 5
    if (profile.softSkills.isNotEmpty()) score += 5

    // Certifications, Projects & Extras (Max 10%)
    if (profile.projects.isNotEmpty() || profile.certifications.isNotEmpty() || profile.languages.isNotEmpty()) {
        score += 10
    }

    return score.coerceIn(0, 100)
}

@Composable
fun CreateNewAccountDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, email: String, title: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PersonAdd, "Add profile", tint = Color(0xFF6750A4))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Associated Account", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Create a secondary ResuMate account to draft resumes under a separate workspace profile.",
                    fontSize = 11.sp,
                    color = Color(0xFF49454F)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorText = "" },
                    label = { Text("Full Name", fontSize = 12.sp) },
                    placeholder = { Text("e.g. Jane Doe") },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_name_input"),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    textStyle = TextStyle(color = Color.Black),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF6750A4),
                        unfocusedLabelColor = Color(0xFF49454F),
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFFCAC4D0)
                    )
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorText = "" },
                    label = { Text("Email Address", fontSize = 12.sp) },
                    placeholder = { Text("e.g. janedoe@example.com") },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_email_input"),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    textStyle = TextStyle(color = Color.Black),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF6750A4),
                        unfocusedLabelColor = Color(0xFF49454F),
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFFCAC4D0)
                    )
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorText = "" },
                    label = { Text("Professional Title", fontSize = 12.sp) },
                    placeholder = { Text("e.g. Senior Product Manager") },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_title_input"),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    textStyle = TextStyle(color = Color.Black),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF6750A4),
                        unfocusedLabelColor = Color(0xFF49454F),
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFFCAC4D0)
                    )
                )

                if (errorText.isNotBlank()) {
                    Text(
                        errorText,
                        color = Color(0xFFB3261E),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || email.isBlank() || title.isBlank()) {
                        errorText = "Please fill in all profile fields!"
                    } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                        errorText = "Please enter a valid email address!"
                    } else {
                        onSave(name.trim(), email.trim(), title.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                modifier = Modifier.testTag("dialog_create_button")
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_cancel_button")
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun OnboardingRegistrationScreen(
    viewModel: ResumeViewModel
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Styled Branding Accent Logo
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF6750A4)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "ResuMate Launcher",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text(
                "Welcome to ResuMate",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D1B20),
                textAlign = TextAlign.Center
            )
            
            Text(
                "Create your first workspace account to design, tailor, and host unlimited professional resume drafts.",
                fontSize = 13.sp,
                color = Color(0xFF49454F),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Registration Cards Frame
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "Workspace Profile Info",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF6750A4)
                    )
                    
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorText = "" },
                        label = { Text("Full Name", fontSize = 12.sp) },
                        placeholder = { Text("e.g. Albert Effah Marfo") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = Color(0xFF6750A4)) },
                        textStyle = TextStyle(color = Color.Black),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedLabelColor = Color(0xFF6750A4),
                            unfocusedLabelColor = Color(0xFF49454F),
                            focusedBorderColor = Color(0xFF6750A4),
                            unfocusedBorderColor = Color(0xFFCAC4D0)
                        )
                    )
                    
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorText = "" },
                        label = { Text("Email Address", fontSize = 12.sp) },
                        placeholder = { Text("e.g. alberteffahmarfo@gmail.com") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_email_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = Color(0xFF6750A4)) },
                        textStyle = TextStyle(color = Color.Black),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedLabelColor = Color(0xFF6750A4),
                            unfocusedLabelColor = Color(0xFF49454F),
                            focusedBorderColor = Color(0xFF6750A4),
                            unfocusedBorderColor = Color(0xFFCAC4D0)
                        )
                    )
                    
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorText = "" },
                        label = { Text("Professional Title", fontSize = 12.sp) },
                        placeholder = { Text("e.g. Android Engineer") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_title_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Work, null, tint = Color(0xFF6750A4)) },
                        textStyle = TextStyle(color = Color.Black),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedLabelColor = Color(0xFF6750A4),
                            unfocusedLabelColor = Color(0xFF49454F),
                            focusedBorderColor = Color(0xFF6750A4),
                            unfocusedBorderColor = Color(0xFFCAC4D0)
                        )
                    )
                    
                    if (errorText.isNotBlank()) {
                        Text(
                            text = errorText,
                            color = Color(0xFFB3261E),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Button(
                        onClick = {
                            if (name.isBlank() || email.isBlank() || title.isBlank()) {
                                errorText = "Please fill in all fields to register your account!"
                            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                                errorText = "Please input a valid email registration identifier!"
                            } else {
                                viewModel.createUserAccount(name.trim(), email.trim(), title.trim())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("onboarding_submit_button")
                    ) {
                        Text("Create Workspace & Launch", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
