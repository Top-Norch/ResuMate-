package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.*
import com.example.ui.AiOperationState
import com.example.ui.ResumeViewModel
import com.example.ui.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: ResumeViewModel,
    modifier: Modifier = Modifier
) {
    val resume by viewModel.currentResume.collectAsState()
    val activeTab by viewModel.editorTab.collectAsState()
    val aiState by viewModel.aiState.collectAsState()

    val tabs = listOf(
        "Personal" to Icons.Default.Person,
        "Summary" to Icons.Default.Notes,
        "Work History" to Icons.Default.BusinessCenter,
        "Education" to Icons.Default.School,
        "Skills & Tech" to Icons.Default.Bolt,
        "Extras" to Icons.Default.Star
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = resume.title,
                            onValueChange = { viewModel.updateCurrentResume(resume.copy(title = it)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("resume_title_editor_input"),
                            trailingIcon = { Icon(Icons.Default.Edit, "Edit title", modifier = Modifier.size(16.dp)) }
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.Home) }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.navigateTo(Screen.AIPanel) },
                        modifier = Modifier.testTag("action_tailor_trigger")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Tailor for Job",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    TextButton(
                        onClick = {
                            viewModel.saveResume()
                            viewModel.navigateTo(Screen.Preview)
                        },
                        modifier = Modifier.testTag("action_go_preview")
                    ) {
                        Text("Preview", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                )
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp))
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                // Persistent saving indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {
                        viewModel.saveResume()
                        viewModel.navigateTo(Screen.Home)
                    }) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save & Exit")
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (activeTab > 0) {
                            OutlinedButton(
                                onClick = { viewModel.setEditorTab(activeTab - 1) },
                                modifier = Modifier.height(40.dp)
                            ) {
                                Text("Prev")
                            }
                        }
                        if (activeTab < tabs.size - 1) {
                            Button(
                                onClick = {
                                    viewModel.saveResume()
                                    viewModel.setEditorTab(activeTab + 1)
                                },
                                modifier = Modifier.height(40.dp)
                            ) {
                                Text("Next")
                            }
                        } else {
                            Button(
                                onClick = {
                                    viewModel.saveResume()
                                    viewModel.navigateTo(Screen.Preview)
                                },
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("editor_save_preview_btn")
                            ) {
                                Text("Preview & Export")
                            }
                        }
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
            // Interactive floating AI running indicator status sheet
            AnimatedVisibility(
                visible = aiState is AiOperationState.Loading || aiState is AiOperationState.Success || aiState is AiOperationState.Error,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier.fillMaxWidth()
            ) {
                AiStateBanner(
                    state = aiState,
                    onDismiss = { viewModel.clearAiState() }
                )
            }

            // Horizontal Tab scroll selector
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                edgePadding = 0.dp,
                containerColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, (label, icon) ->
                    Tab(
                        selected = activeTab == index,
                        onClick = { viewModel.setEditorTab(index) },
                        text = { Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold) },
                        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }

            // Central content section box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Crossfade(targetState = activeTab, label = "tabs") { index ->
                    when (index) {
                        0 -> PersonalInfoPanel(resume, viewModel)
                        1 -> SummaryPanel(resume, viewModel)
                        2 -> WorkHistoryPanel(resume, viewModel)
                        3 -> EducationPanel(resume, viewModel)
                        4 -> SkillsAndProjectsPanel(resume, viewModel)
                        5 -> ExtrasPanel(resume, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun AiStateBanner(
    state: AiOperationState,
    onDismiss: () -> Unit
) {
    Surface(
        color = when (state) {
            is AiOperationState.Loading -> MaterialTheme.colorScheme.primaryContainer
            is AiOperationState.Success -> Color(0xFFD1FAE5) // light green
            is AiOperationState.Error -> MaterialTheme.colorScheme.errorContainer
            else -> MaterialTheme.colorScheme.surface
        },
        tonalElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = when (state) {
                    is AiOperationState.Loading -> Icons.Default.AutoAwesome
                    is AiOperationState.Success -> Icons.Default.CheckCircle
                    else -> Icons.Default.Warning
                },
                contentDescription = null,
                tint = when (state) {
                    is AiOperationState.Loading -> MaterialTheme.colorScheme.primary
                    is AiOperationState.Success -> Color(0xFF059669) // green
                    else -> MaterialTheme.colorScheme.error
                },
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = when (state) {
                    is AiOperationState.Loading -> "Gemini AI is crafting suggestions..."
                    is AiOperationState.Success -> state.message
                    is AiOperationState.Error -> state.error
                    else -> ""
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = when (state) {
                    is AiOperationState.Success -> Color(0xFF065F46) // dark green
                    is AiOperationState.Error -> MaterialTheme.colorScheme.onErrorContainer
                    else -> MaterialTheme.colorScheme.onPrimaryContainer
                },
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Close, "Dismiss", modifier = Modifier.size(16.dp))
            }
        }
    }
}

// --- Dynamic Subsection Panels ---

@Composable
fun PersonalInfoPanel(resume: ResumeProfile, viewModel: ResumeViewModel) {
    val pi = resume.personalInfo
    val focus = LocalFocusManager.current

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                "Personal Information",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Provide accurate, verified contact details so recruiters can reach you easily.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            StyledInputField(
                label = "Full Name",
                value = pi.fullName,
                onValueChange = { viewModel.updateCurrentResume(resume.copy(personalInfo = pi.copy(fullName = it))) },
                icon = Icons.Default.Person,
                testTag = "pi_full_name_input_field"
            )
        }

        item {
            StyledInputField(
                label = "Professional Title",
                value = pi.professionalTitle,
                placeholder = "e.g., Lead Android Developer",
                onValueChange = { viewModel.updateCurrentResume(resume.copy(personalInfo = pi.copy(professionalTitle = it))) },
                icon = Icons.Default.Badge,
                testTag = "pi_professional_title_input_field"
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    StyledInputField(
                        label = "Email Address",
                        value = pi.email,
                        keyboardType = KeyboardType.Email,
                        onValueChange = { viewModel.updateCurrentResume(resume.copy(personalInfo = pi.copy(email = it))) },
                        icon = Icons.Default.Email
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    StyledInputField(
                        label = "Phone Number",
                        value = pi.phone,
                        keyboardType = KeyboardType.Phone,
                        onValueChange = { viewModel.updateCurrentResume(resume.copy(personalInfo = pi.copy(phone = it))) },
                        icon = Icons.Default.Phone
                    )
                }
            }
        }

        item {
            StyledInputField(
                label = "Address/Location",
                value = pi.address,
                placeholder = "e.g., Chicago, IL",
                onValueChange = { viewModel.updateCurrentResume(resume.copy(personalInfo = pi.copy(address = it))) },
                icon = Icons.Default.LocationOn
            )
        }

        item {
            StyledInputField(
                label = "LinkedIn Profile URL",
                value = pi.linkedin,
                placeholder = "e.g., linkedin.com/in/username",
                onValueChange = { viewModel.updateCurrentResume(resume.copy(personalInfo = pi.copy(linkedin = it))) },
                icon = Icons.Default.Link
            )
        }

        item {
            StyledInputField(
                label = "Portfolio/Website URL",
                value = pi.portfolio,
                placeholder = "e.g., github.com/username",
                onValueChange = { viewModel.updateCurrentResume(resume.copy(personalInfo = pi.copy(portfolio = it))) },
                icon = Icons.Default.Language
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    StyledInputField(
                        label = "Nationality",
                        value = pi.nationality,
                        onValueChange = { viewModel.updateCurrentResume(resume.copy(personalInfo = pi.copy(nationality = it))) },
                        icon = Icons.Default.Public
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    StyledInputField(
                        label = "Date of Birth",
                        value = pi.dateOfBirth,
                        placeholder = "e.g., May 15, 1996",
                        onValueChange = { viewModel.updateCurrentResume(resume.copy(personalInfo = pi.copy(dateOfBirth = it))) },
                        icon = Icons.Default.Event,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(onDone = { focus.clearFocus() })
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryPanel(resume: ResumeProfile, viewModel: ResumeViewModel) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                "Professional Summary",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "A highly-optimized paragraph highlighting credentials, experience accomplishments, and career drive.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            OutlinedTextField(
                value = resume.professionalSummary,
                onValueChange = { viewModel.updateCurrentResume(resume.copy(professionalSummary = it)) },
                label = { Text("Profile Summary text") },
                placeholder = { Text("Write about your experience, or let Gemini AI draft a strong, optimized proposal for you below!") },
                minLines = 8,
                maxLines = 15,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("summary_text_input_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }

        item {
            Button(
                onClick = { viewModel.generateAiSummary() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("generate_ai_summary_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary
                )
            ) {
                Icon(Icons.Default.AutoAwesome, "AI icon")
                Spacer(modifier = Modifier.width(10.dp))
                Text("Generate AI Professional Pitch", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun WorkHistoryPanel(resume: ResumeProfile, viewModel: ResumeViewModel) {
    var expandedJobIndex by remember { mutableStateOf(-1) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Work Experience",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "List recent employments. Click the card to open inputs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        val updatedList = resume.workExperience + WorkExperience(
                            jobTitle = "Software Developer",
                            company = "Acme Inc.",
                            startDate = "Jan 2024",
                            endDate = "Present"
                        )
                        viewModel.updateCurrentResume(resume.copy(workExperience = updatedList))
                        expandedJobIndex = updatedList.size - 1
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.testTag("add_job_experience_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", fontSize = 12.sp)
                }
            }
        }

        if (resume.workExperience.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Outlined.BusinessCenter, null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No Professional History Listed Yet", fontWeight = FontWeight.Bold)
                        Text("Include current and key previous jobs.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            itemsIndexed(resume.workExperience) { index, job ->
                val expanded = expandedJobIndex == index
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedJobIndex = if (expanded) -1 else index }
                        .testTag("job_item_card_$index"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (expanded) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                    ),
                    border = if (expanded) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = job.jobTitle.ifBlank { "Unassigned Role" },
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${job.company} • ${job.location}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                val updated = resume.workExperience.toMutableList()
                                updated.removeAt(index)
                                viewModel.updateCurrentResume(resume.copy(workExperience = updated))
                                expandedJobIndex = -1
                            }) {
                                Icon(Icons.Default.Delete, "Remove Job", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        // Collapsible detailed inputs panel
                        if (expanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(modifier = Modifier.padding(bottom = 12.dp))

                            StyledInputField(
                                label = "Job Title",
                                value = job.jobTitle,
                                onValueChange = { v ->
                                    val updated = resume.workExperience.toMutableList()
                                    updated[index] = job.copy(jobTitle = v)
                                    viewModel.updateCurrentResume(resume.copy(workExperience = updated))
                                },
                                icon = Icons.Default.Badge
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            StyledInputField(
                                label = "Company/Employer",
                                value = job.company,
                                onValueChange = { v ->
                                    val updated = resume.workExperience.toMutableList()
                                    updated[index] = job.copy(company = v)
                                    viewModel.updateCurrentResume(resume.copy(workExperience = updated))
                                },
                                icon = Icons.Default.Business
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Box(modifier = Modifier.weight(1f)) {
                                    StyledInputField(
                                        label = "Start Date",
                                        value = job.startDate,
                                        placeholder = "e.g., Oct 2021",
                                        onValueChange = { v ->
                                            val updated = resume.workExperience.toMutableList()
                                            updated[index] = job.copy(startDate = v)
                                            viewModel.updateCurrentResume(resume.copy(workExperience = updated))
                                        },
                                        icon = Icons.Default.Event
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    StyledInputField(
                                        label = "End Date",
                                        value = if (job.currentlyWorking) "Present" else job.endDate,
                                        enabled = !job.currentlyWorking,
                                        placeholder = "e.g., Present",
                                        onValueChange = { v ->
                                            val updated = resume.workExperience.toMutableList()
                                            updated[index] = job.copy(endDate = v)
                                            viewModel.updateCurrentResume(resume.copy(workExperience = updated))
                                        },
                                        icon = Icons.Default.Event
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val updated = resume.workExperience.toMutableList()
                                        updated[index] = job.copy(currentlyWorking = !job.currentlyWorking)
                                        viewModel.updateCurrentResume(resume.copy(workExperience = updated))
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Checkbox(
                                    checked = job.currentlyWorking,
                                    onCheckedChange = { v ->
                                        val updated = resume.workExperience.toMutableList()
                                        updated[index] = job.copy(currentlyWorking = v)
                                        viewModel.updateCurrentResume(resume.copy(workExperience = updated))
                                    }
                                )
                                Text("I currently work here", style = MaterialTheme.typography.bodyMedium)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            StyledInputField(
                                label = "Location (e.g. Hartford, CT)",
                                value = job.location,
                                onValueChange = { v ->
                                    val updated = resume.workExperience.toMutableList()
                                    updated[index] = job.copy(location = v)
                                    viewModel.updateCurrentResume(resume.copy(workExperience = updated))
                                },
                                icon = Icons.Default.LocationOn
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Responsibilities manager
                            Text("Job Responsibilities (Enter one per line)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            var respText by remember(job.responsibilities) {
                                mutableStateOf(job.responsibilities.joinToString("\n"))
                            }

                            OutlinedTextField(
                                value = respText,
                                onValueChange = {
                                    respText = it
                                    val updated = resume.workExperience.toMutableList()
                                    updated[index] = job.copy(responsibilities = it.lines().filter { r -> r.isNotBlank() })
                                    viewModel.updateCurrentResume(resume.copy(workExperience = updated))
                                },
                                placeholder = { Text("e.g. Built Android applications in Kotlin.\nManaged QA unit testing pipelines.") },
                                minLines = 4,
                                textStyle = MaterialTheme.typography.bodyMedium,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("resp_input_$index")
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Achievements Section
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Achievements & Metrics", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                
                                TextButton(
                                    onClick = { viewModel.convertResponsibilitiesToAchievements(index) },
                                    modifier = Modifier.testTag("ai_achievements_button_$index")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.tertiary)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("AI Achievement Booster", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            var achsText by remember(job.achievements) {
                                mutableStateOf(job.achievements.joinToString("\n"))
                            }

                            OutlinedTextField(
                                value = achsText,
                                onValueChange = {
                                    achsText = it
                                    val updated = resume.workExperience.toMutableList()
                                    updated[index] = job.copy(achievements = it.lines().filter { a -> a.isNotBlank() })
                                    viewModel.updateCurrentResume(resume.copy(workExperience = updated))
                                },
                                placeholder = { Text("e.g. Achieved 25% increase in user retention through performance UI refactoring.") },
                                minLines = 3,
                                textStyle = MaterialTheme.typography.bodyMedium,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EducationPanel(resume: ResumeProfile, viewModel: ResumeViewModel) {
    var expandedEduIndex by remember { mutableStateOf(-1) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Education & Degrees",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "List colleges, universities, and certificates. Expand cards to edit details.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        val updatedList = resume.education + Education(
                            institution = "University Name",
                            degree = "B.S.",
                            fieldOfStudy = "Computer Science",
                            startDate = "Sept 2018",
                            endDate = "June 2022"
                        )
                        viewModel.updateCurrentResume(resume.copy(education = updatedList))
                        expandedEduIndex = updatedList.size - 1
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.testTag("add_education_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", fontSize = 12.sp)
                }
            }
        }

        if (resume.education.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Outlined.School, null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No educational entries saved yet", fontWeight = FontWeight.Bold)
                        Text("Add degrees or diploma systems.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            itemsIndexed(resume.education) { index, edu ->
                val expanded = expandedEduIndex == index

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedEduIndex = if (expanded) -1 else index }
                        .testTag("edu_item_card_$index"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (expanded) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                    ),
                    border = if (expanded) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${edu.degree} in ${edu.fieldOfStudy}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${edu.institution} • ${edu.location}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                val updated = resume.education.toMutableList()
                                updated.removeAt(index)
                                viewModel.updateCurrentResume(resume.copy(education = updated))
                                expandedEduIndex = -1
                            }) {
                                Icon(Icons.Default.Delete, "Remove Education", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        if (expanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(modifier = Modifier.padding(bottom = 12.dp))

                            StyledInputField(
                                label = "School/Institution",
                                value = edu.institution,
                                onValueChange = { v ->
                                    val updated = resume.education.toMutableList()
                                    updated[index] = edu.copy(institution = v)
                                    viewModel.updateCurrentResume(resume.copy(education = updated))
                                },
                                icon = Icons.Default.School
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Box(modifier = Modifier.weight(1f)) {
                                    StyledInputField(
                                        label = "Degree (e.g. B.S., M.A.)",
                                        value = edu.degree,
                                        onValueChange = { v ->
                                            val updated = resume.education.toMutableList()
                                            updated[index] = edu.copy(degree = v)
                                            viewModel.updateCurrentResume(resume.copy(education = updated))
                                        },
                                        icon = Icons.Default.Badge
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    StyledInputField(
                                        label = "Field of Study/Major",
                                        value = edu.fieldOfStudy,
                                        onValueChange = { v ->
                                            val updated = resume.education.toMutableList()
                                            updated[index] = edu.copy(fieldOfStudy = v)
                                            viewModel.updateCurrentResume(resume.copy(education = updated))
                                        },
                                        icon = Icons.Default.MenuBook
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Box(modifier = Modifier.weight(1f)) {
                                    StyledInputField(
                                        label = "Start Date",
                                        value = edu.startDate,
                                        placeholder = "e.g. Sept 2018",
                                        onValueChange = { v ->
                                            val updated = resume.education.toMutableList()
                                            updated[index] = edu.copy(startDate = v)
                                            viewModel.updateCurrentResume(resume.copy(education = updated))
                                        },
                                        icon = Icons.Default.Event
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    StyledInputField(
                                        label = "End Date",
                                        value = edu.endDate,
                                        placeholder = "e.g. June 2022",
                                        onValueChange = { v ->
                                            val updated = resume.education.toMutableList()
                                            updated[index] = edu.copy(endDate = v)
                                            viewModel.updateCurrentResume(resume.copy(education = updated))
                                        },
                                        icon = Icons.Default.Event
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            StyledInputField(
                                label = "Location (e.g. Boston, MA)",
                                value = edu.location,
                                onValueChange = { v ->
                                    val updated = resume.education.toMutableList()
                                    updated[index] = edu.copy(location = v)
                                    viewModel.updateCurrentResume(resume.copy(education = updated))
                                },
                                icon = Icons.Default.LocationOn
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            StyledInputField(
                                label = "GPA/Details (Optional)",
                                value = edu.description,
                                placeholder = "e.g. Cumulative GPA 3.9/4.0. Dean's List.",
                                onValueChange = { v ->
                                    val updated = resume.education.toMutableList()
                                    updated[index] = edu.copy(description = v)
                                    viewModel.updateCurrentResume(resume.copy(education = updated))
                                },
                                icon = Icons.Default.Description
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsAndProjectsPanel(resume: ResumeProfile, viewModel: ResumeViewModel) {
    val suggestedSkills by viewModel.suggestedSkills.collectAsState()
    val suggestedSoftByViewModel by viewModel.suggestedSoftSkills.collectAsState()
    var projectExpansionIndex by remember { mutableStateOf(-1) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // --- Technical & Soft Skills ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Skills Profiler",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Add items or request smart skill suggestions aligned with your role title.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { viewModel.suggestSkills() },
                    modifier = Modifier.testTag("ai_skills_suggester_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Suggest",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Technical Skills (Comma separated)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    var techField by remember(resume.technicalSkills) {
                        mutableStateOf(resume.technicalSkills.joinToString(", "))
                    }
                    
                    OutlinedTextField(
                        value = techField,
                        onValueChange = {
                            techField = it
                            val parsed = it.split(",").map { s -> s.trim() }.filter { s -> s.isNotBlank() }
                            viewModel.updateCurrentResume(resume.copy(technicalSkills = parsed))
                        },
                        placeholder = { Text("Kotlin, Java, Jetpack Compose, Retrofit, Room") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Suggested technical badges
                    if (suggestedSkills.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Suggested matching Technical Skills:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            suggestedSkills.forEach { item ->
                                AssistChip(
                                    onClick = { viewModel.addSuggestedSkill(item, true) },
                                    label = { Text(item, fontSize = 11.sp) },
                                    leadingIcon = { Icon(Icons.Default.Add, null, modifier = Modifier.size(12.dp)) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Soft Skills (Comma separated)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))

                    var softField by remember(resume.softSkills) {
                        mutableStateOf(resume.softSkills.joinToString(", "))
                    }

                    OutlinedTextField(
                        value = softField,
                        onValueChange = {
                            softField = it
                            val parsed = it.split(",").map { s -> s.trim() }.filter { s -> s.isNotBlank() }
                            viewModel.updateCurrentResume(resume.copy(softSkills = parsed))
                        },
                        placeholder = { Text("Leadership, Communication, Critical Thinking") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Suggested soft badges
                    if (suggestedSoftByViewModel.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Suggested matching Soft Skills:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            suggestedSoftByViewModel.forEach { item ->
                                AssistChip(
                                    onClick = { viewModel.addSuggestedSkill(item, false) },
                                    label = { Text(item, fontSize = 11.sp) },
                                    leadingIcon = { Icon(Icons.Default.Add, null, modifier = Modifier.size(12.dp)) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Projects Section ---
        item {
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Featured Projects",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Present coding work, startup projects, or open-source credentials.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        val updated = resume.projects + Project(
                            projectName = "Project Title",
                            description = "Briefly describe your project achievements and scope.",
                            technologies = listOf("Kotlin", "Compose")
                        )
                        viewModel.updateCurrentResume(resume.copy(projects = updated))
                        projectExpansionIndex = updated.size - 1
                    },
                    modifier = Modifier.testTag("add_project_btn")
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        if (resume.projects.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No Projects Saved Yet", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            itemsIndexed(resume.projects) { index, project ->
                val expanded = projectExpansionIndex == index

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { projectExpansionIndex = if (expanded) -1 else index },
                    border = if (expanded) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(project.projectName, fontWeight = FontWeight.Bold)
                                if (project.technologies.isNotEmpty()) {
                                    Text(project.technologies.joinToString(", "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                            IconButton(onClick = {
                                val updated = resume.projects.toMutableList()
                                updated.removeAt(index)
                                viewModel.updateCurrentResume(resume.copy(projects = updated))
                                projectExpansionIndex = -1
                            }) {
                                Icon(Icons.Default.Delete, "Remove", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        if (expanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))

                            StyledInputField(
                                label = "Project Name",
                                value = project.projectName,
                                onValueChange = { v ->
                                    val updated = resume.projects.toMutableList()
                                    updated[index] = project.copy(projectName = v)
                                    viewModel.updateCurrentResume(resume.copy(projects = updated))
                                },
                                icon = Icons.Default.FolderOpen
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            StyledInputField(
                                label = "Project Link/URL (Optional)",
                                value = project.projectLink,
                                placeholder = "github.com/username/project",
                                onValueChange = { v ->
                                    val updated = resume.projects.toMutableList()
                                    updated[index] = project.copy(projectLink = v)
                                    viewModel.updateCurrentResume(resume.copy(projects = updated))
                                },
                                icon = Icons.Default.Link
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text("Technologies Used (Comma separated)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            var techString by remember(project.technologies) {
                                mutableStateOf(project.technologies.joinToString(", "))
                            }
                            OutlinedTextField(
                                value = techString,
                                onValueChange = {
                                    techString = it
                                    val list = it.split(",").map { s -> s.trim() }.filter { s -> s.isNotBlank() }
                                    val updated = resume.projects.toMutableList()
                                    updated[index] = project.copy(technologies = list)
                                    viewModel.updateCurrentResume(resume.copy(projects = updated))
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = project.description,
                                onValueChange = { v ->
                                    val updated = resume.projects.toMutableList()
                                    updated[index] = project.copy(description = v)
                                    viewModel.updateCurrentResume(resume.copy(projects = updated))
                                },
                                label = { Text("Project Description") },
                                minLines = 3,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExtrasPanel(resume: ResumeProfile, viewModel: ResumeViewModel) {
    var certificationExpandIndex by remember { mutableStateOf(-1) }
    var languageExpandIndex by remember { mutableStateOf(-1) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                "Certifications & Languages",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Provide critical extras that enhance your cultural alignment and compliance.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // --- Certifications ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Certifications", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Button(
                    onClick = {
                        val updated = resume.certifications + Certification(
                            certificateName = "Associate Cloud Engineer",
                            issuingOrganization = "Google Cloud",
                            issueDate = "Feb 2024"
                        )
                        viewModel.updateCurrentResume(resume.copy(certifications = updated))
                        certificationExpandIndex = updated.size - 1
                    },
                    modifier = Modifier.testTag("add_certification_btn")
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        if (resume.certifications.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("No certifications listed.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
                }
            }
        } else {
            itemsIndexed(resume.certifications) { index, cert ->
                val expanded = certificationExpandIndex == index

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { certificationExpandIndex = if (expanded) -1 else index }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cert.certificateName, fontWeight = FontWeight.Bold)
                                Text("${cert.issuingOrganization} • ${cert.issueDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = {
                                val updated = resume.certifications.toMutableList()
                                updated.removeAt(index)
                                viewModel.updateCurrentResume(resume.copy(certifications = updated))
                                certificationExpandIndex = -1
                            }) {
                                Icon(Icons.Default.Delete, "Remove", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        if (expanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))

                            StyledInputField(
                                label = "Certificate Name",
                                value = cert.certificateName,
                                onValueChange = { v ->
                                    val updated = resume.certifications.toMutableList()
                                    updated[index] = cert.copy(certificateName = v)
                                    viewModel.updateCurrentResume(resume.copy(certifications = updated))
                                },
                                icon = Icons.Default.Verified
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            StyledInputField(
                                label = "Issuing Organization",
                                value = cert.issuingOrganization,
                                onValueChange = { v ->
                                    val updated = resume.certifications.toMutableList()
                                    updated[index] = cert.copy(issuingOrganization = v)
                                    viewModel.updateCurrentResume(resume.copy(certifications = updated))
                                },
                                icon = Icons.Default.Business
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Box(modifier = Modifier.weight(1f)) {
                                    StyledInputField(
                                        label = "Issue Date",
                                        value = cert.issueDate,
                                        placeholder = "e.g. Feb 2024",
                                        onValueChange = { v ->
                                            val updated = resume.certifications.toMutableList()
                                            updated[index] = cert.copy(issueDate = v)
                                            viewModel.updateCurrentResume(resume.copy(certifications = updated))
                                        },
                                        icon = Icons.Default.Event
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    StyledInputField(
                                        label = "Credential ID (Optional)",
                                        value = cert.credentialId,
                                        onValueChange = { v ->
                                            val updated = resume.certifications.toMutableList()
                                            updated[index] = cert.copy(credentialId = v)
                                            viewModel.updateCurrentResume(resume.copy(certifications = updated))
                                        },
                                        icon = Icons.Default.ConfirmationNumber
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Languages ---
        item {
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Languages", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Button(
                    onClick = {
                        val updated = resume.languages + Language(
                            language = "English",
                            proficiency = "Native"
                        )
                        viewModel.updateCurrentResume(resume.copy(languages = updated))
                        languageExpandIndex = updated.size - 1
                    },
                    modifier = Modifier.testTag("add_language_btn")
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        if (resume.languages.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("No languages declared.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
                }
            }
        } else {
            itemsIndexed(resume.languages) { index, lang ->
                val expanded = languageExpandIndex == index

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { languageExpandIndex = if (expanded) -1 else index }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lang.language, fontWeight = FontWeight.Bold)
                                Text("Proficiency: ${lang.proficiency}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = {
                                val updated = resume.languages.toMutableList()
                                updated.removeAt(index)
                                viewModel.updateCurrentResume(resume.copy(languages = updated))
                                languageExpandIndex = -1
                            }) {
                                Icon(Icons.Default.Delete, "Remove", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        if (expanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))

                            StyledInputField(
                                label = "Language",
                                value = lang.language,
                                onValueChange = { v ->
                                    val updated = resume.languages.toMutableList()
                                    updated[index] = lang.copy(language = v)
                                    viewModel.updateCurrentResume(resume.copy(languages = updated))
                                },
                                icon = Icons.Default.Translate
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            StyledInputField(
                                label = "Proficiency (e.g. Native, Fluent, Conversational)",
                                value = lang.proficiency,
                                onValueChange = { v ->
                                    val updated = resume.languages.toMutableList()
                                    updated[index] = lang.copy(proficiency = v)
                                    viewModel.updateCurrentResume(resume.copy(languages = updated))
                                },
                                icon = Icons.Default.SignalCellularAlt
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- Visual Helper Components ---

@Composable
fun StyledInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    testTag: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        keyboardActions = keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    )
}
