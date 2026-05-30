package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

import android.content.Context

sealed interface AiOperationState {
    object Idle : AiOperationState
    object Loading : AiOperationState
    data class Success(val message: String) : AiOperationState
    data class Error(val error: String) : AiOperationState
}

enum class Screen {
    Home,
    Editor,
    Preview,
    AIPanel
}

class ResumeViewModel(
    application: Application,
    private val repository: ResumeRepository
) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("resumate_user_prefs", Context.MODE_PRIVATE)

    // --- State Streams ---

    val allUsers: StateFlow<List<UserAccount>> = repository.allUserAccounts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _activeUserId = MutableStateFlow<Long?>(
        if (sharedPrefs.contains("active_user_id")) {
            sharedPrefs.getLong("active_user_id", -1L).takeIf { it != -1L }
        } else {
            null
        }
    )
    val activeUserId: StateFlow<Long?> = _activeUserId.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeUser: StateFlow<UserAccount?> = _activeUserId
        .flatMapLatest { id ->
            if (id == null) flowOf(null)
            else repository.getUserAccountByIdFlow(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val allResumes: StateFlow<List<ResumeEntity>> = _activeUserId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.getResumesForUser(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            allUsers.collect { users ->
                if (_activeUserId.value == null && users.isNotEmpty()) {
                    selectActiveUser(users.first().id)
                }
            }
        }
    }

    fun selectActiveUser(userId: Long) {
        _activeUserId.value = userId
        sharedPrefs.edit().putLong("active_user_id", userId).apply()
    }

    fun createUserAccount(name: String, email: String, professionalTitle: String, onCompleted: (Long) -> Unit = {}) {
        val words = name.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
        val initials = when {
            words.isEmpty() -> "U"
            words.size == 1 -> words[0].take(2).uppercase()
            else -> (words[0].take(1) + words[1].take(1)).uppercase()
        }
        viewModelScope.launch {
            val account = UserAccount(
                name = name,
                email = email,
                professionalTitle = professionalTitle,
                avatarInitials = initials
            )
            val generatedId = repository.saveUserAccount(account)
            selectActiveUser(generatedId)
            onCompleted(generatedId)
        }
    }

    fun deleteUserAccount(userId: Long) {
        viewModelScope.launch {
            repository.deleteUserAccount(userId)
            if (_activeUserId.value == userId) {
                _activeUserId.value = null
                sharedPrefs.edit().remove("active_user_id").apply()
            }
        }
    }

    private val _currentScreen = MutableStateFlow(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _currentResume = MutableStateFlow(ResumeProfile())
    val currentResume: StateFlow<ResumeProfile> = _currentResume.asStateFlow()

    private val _currentResumeId = MutableStateFlow<Long?>(null)
    val currentResumeId: StateFlow<Long?> = _currentResumeId.asStateFlow()

    private val _aiState = MutableStateFlow<AiOperationState>(AiOperationState.Idle)
    val aiState: StateFlow<AiOperationState> = _aiState.asStateFlow()

    // Editor subsection tab management
    private val _editorTab = MutableStateFlow(0)
    val editorTab: StateFlow<Int> = _editorTab.asStateFlow()

    // Temporary AI results list
    private val _suggestedSkills = MutableStateFlow<List<String>>(emptyList())
    val suggestedSkills: StateFlow<List<String>> = _suggestedSkills.asStateFlow()

    private val _suggestedSoftSkills = MutableStateFlow<List<String>>(emptyList())
    val suggestedSoftSkills: StateFlow<List<String>> = _suggestedSoftSkills.asStateFlow()

    // --- Actions ---

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        _aiState.value = AiOperationState.Idle
    }

    fun setEditorTab(tabIndex: Int) {
        _editorTab.value = tabIndex
    }

    fun createNewResume() {
        _currentResume.value = ResumeProfile(id = 0, title = "New Resume Profile")
        _currentResumeId.value = null
        _editorTab.value = 0
        _suggestedSkills.value = emptyList()
        _suggestedSoftSkills.value = emptyList()
        navigateTo(Screen.Editor)
    }

    fun loadResume(resumeEntity: ResumeEntity) {
        _currentResume.value = resumeEntity.profile.copy(id = resumeEntity.id)
        _currentResumeId.value = resumeEntity.id
        _editorTab.value = 0
        _suggestedSkills.value = emptyList()
        _suggestedSoftSkills.value = emptyList()
        navigateTo(Screen.Editor)
    }

    fun updateCurrentResume(updated: ResumeProfile) {
        _currentResume.value = updated
    }

    fun saveResume() {
        val current = _currentResume.value
        val id = _currentResumeId.value ?: 0L
        val userId = _activeUserId.value ?: 0L
        viewModelScope.launch {
            val entity = ResumeEntity(
                id = id,
                userId = userId,
                title = current.title.ifBlank { "Untitled Resume" },
                lastModified = System.currentTimeMillis(),
                profile = current
            )
            val newId = repository.saveResume(entity)
            _currentResumeId.value = newId
            _currentResume.value = current.copy(id = newId)
        }
    }

    fun deleteResume(id: Long) {
        viewModelScope.launch {
            repository.deleteResume(id)
            if (_currentResumeId.value == id) {
                _currentResumeId.value = null
                _currentResume.value = ResumeProfile()
                _currentScreen.value = Screen.Home
            }
        }
    }

    // --- AI Features ---

    fun clearAiState() {
        _aiState.value = AiOperationState.Idle
    }

    fun generateAiSummary() {
        val current = _currentResume.value
        val personal = current.personalInfo
        
        if (personal.fullName.isBlank() && personal.professionalTitle.isBlank()) {
            _aiState.value = AiOperationState.Error("Please enter at least your Full Name or Professional Title under 'Personal Info' so the AI knows who you are!")
            return
        }

        _aiState.value = AiOperationState.Loading
        viewModelScope.launch {
            val systemPrompt = "You are an expert executive resume writer and career coach. Draft a compelling, high-impact professional summary."
            val prompt = """
                Generate a professional summary for a resume/CV with the following details:
                Full Name: ${personal.fullName}
                Professional Title: ${personal.professionalTitle}
                
                Experience highlights:
                ${current.workExperience.joinToString("\n") { "- Job: ${it.jobTitle} at ${it.company}, responsibilities include ${it.responsibilities.joinToString("; ")}" }}
                
                Education highlights:
                ${current.education.joinToString("\n") { "- Degree: ${it.degree} in ${it.fieldOfStudy} from ${it.institution}" }}
                
                Keep the length to about 3 to 4 professional, business-fluent sentences. Focus on achievements, core skills, and value additions. Do not use generic corporate language; write concrete, specific summary text. Output ONLY the summary paragraph text - do not include introductory headers or quotes.
            """.trimIndent()

            val result = GeminiService.generateText(prompt, systemPrompt)
            if (result == "API_KEY_ERROR_MISSING") {
                _aiState.value = AiOperationState.Error("Gemini API Key missing! Please enter your key in the AI Studio secrets panel.")
            } else if (result.startsWith("Error")) {
                _aiState.value = AiOperationState.Error(result)
            } else {
                val cleanedResult = result.removeSurrounding("\"").trim()
                _currentResume.value = _currentResume.value.copy(professionalSummary = cleanedResult)
                _aiState.value = AiOperationState.Success("AI Summary generated successfully!")
                saveResume()
            }
        }
    }

    fun convertResponsibilitiesToAchievements(jobIndex: Int) {
        val current = _currentResume.value
        val jobs = current.workExperience
        if (jobIndex !in jobs.indices) return

        val job = jobs[jobIndex]
        if (job.responsibilities.isEmpty() || job.responsibilities.all { it.isBlank() }) {
            _aiState.value = AiOperationState.Error("Please list some basic responsibilities first under this work experience!")
            return
        }

        _aiState.value = AiOperationState.Loading
        viewModelScope.launch {
            val systemPrompt = "You are a professional CV editor specializing in quantifying metrics and using powerful active verbs for ATS compatibility."
            val prompt = """
                Convert the following basic job responsibilities into 2 to 3 measurable, high-impact career achievements. Use action verbs and realistic mock metrics (sales % growth, hour savings, lead generation) where applicable.
                
                Job Title: ${job.jobTitle}
                Company: ${job.company}
                Responsibilities listed:
                ${job.responsibilities.joinToString("\n") { "- $it" }}
                
                Output the response as a simple list of achievements, each on a new line starting with dynamic bullets. Do not write introductory words or notes. Format each item directly.
            """.trimIndent()

            val result = GeminiService.generateText(prompt, systemPrompt)
            if (result == "API_KEY_ERROR_MISSING") {
                _aiState.value = AiOperationState.Error("Gemini API Key missing! Please configure your key in the secrets panel.")
            } else if (result.startsWith("Error")) {
                _aiState.value = AiOperationState.Error(result)
            } else {
                val list = result.lines().map { it.trim().removePrefix("-").removePrefix("•").trim() }.filter { it.isNotBlank() }
                
                val updatedJobs = jobs.toMutableList()
                updatedJobs[jobIndex] = job.copy(achievements = list)
                _currentResume.value = _currentResume.value.copy(workExperience = updatedJobs)
                _aiState.value = AiOperationState.Success("AI Achievements generated from your duties!")
                saveResume()
            }
        }
    }

    fun suggestSkills() {
        val current = _currentResume.value
        val title = current.personalInfo.professionalTitle
        if (title.isBlank()) {
            _aiState.value = AiOperationState.Error("Please input a 'Professional Title' under Personal Info so the AI can suggest matching skills (e.g., 'Android Engineer', 'Full Stack Developer', 'UX Designer')!")
            return
        }

        _aiState.value = AiOperationState.Loading
        viewModelScope.launch {
            val systemPrompt = "You are an ATS optimization system. Respond strictly with JSON format: { 'technical': ['skill_1', 'skill_2', ...], 'soft': ['skill_1', 'skill_2', ...] }"
            val prompt = """
                Suggest 8 critical technical skills and 5 core soft skills for a professional with the title: "$title".
                Return must be a valid JSON matching this schema:
                {
                  "technical": ["SkillNameA", "SkillNameB"],
                  "soft": ["SkillNameX", "SkillNameY"]
                }
            """.trimIndent()

            val result = GeminiService.generateText(prompt, systemPrompt, isJson = true)
            if (result == "API_KEY_ERROR_MISSING") {
                _aiState.value = AiOperationState.Error("Gemini API Key missing! Configuration required in secrets panel.")
            } else if (result.startsWith("Error")) {
                _aiState.value = AiOperationState.Error(result)
            } else {
                try {
                    val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
                    val mapType = Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
                    val adapter = moshi.adapter<Map<String, Any>>(mapType)
                    val map = adapter.fromJson(result)
                    
                    val technical = (map?.get("technical") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                    val soft = (map?.get("soft") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()

                    _suggestedSkills.value = technical
                    _suggestedSoftSkills.value = soft
                    _aiState.value = AiOperationState.Success("Suggested relevant skills for '$title'!")
                } catch (e: Exception) {
                    _aiState.value = AiOperationState.Error("Failed to parse skills JSON: ${e.localizedMessage}")
                }
            }
        }
    }

    fun applyTailorResume(jobDescription: String) {
        if (jobDescription.isBlank()) {
            _aiState.value = AiOperationState.Error("Please paste a target Job Description to optimize against!")
            return
        }

        _aiState.value = AiOperationState.Loading
        viewModelScope.launch {
            val current = _currentResume.value
            val systemPrompt = "You are an ATS compliance auditor and professional CV system. Update the resume summary to fit the job details perfectly."
            val prompt = """
                Optimize this professional resume summary to tailor against the provided target job description. Ensure key keywords from the job description are organically woven in while remaining honest to the background:
                
                Current Resume Title: ${current.personalInfo.professionalTitle}
                Current Summary: ${current.professionalSummary}
                
                Target Job Description:
                $jobDescription
                
                Output ONLY the newly optimized summary paragraph text. Maintain professional business language suitable for ATS.
            """.trimIndent()

            val result = GeminiService.generateText(prompt, systemPrompt)
            if (result == "API_KEY_ERROR_MISSING") {
                _aiState.value = AiOperationState.Error("Gemini API Key missing! Paste in secrets panel.")
            } else if (result.startsWith("Error")) {
                _aiState.value = AiOperationState.Error(result)
            } else {
                val cleanedResult = result.removeSurrounding("\"").trim()
                _currentResume.value = _currentResume.value.copy(
                    professionalSummary = cleanedResult,
                    title = "Tailored: " + _currentResume.value.title.removePrefix("Tailored: ")
                )
                _aiState.value = AiOperationState.Success("CV summary tailored to match the job qualifications!")
                saveResume()
            }
        }
    }

    fun addSuggestedSkill(skill: String, isTechnical: Boolean) {
        val current = _currentResume.value
        if (isTechnical) {
            if (skill !in current.technicalSkills) {
                val updatedList = current.technicalSkills + skill
                _currentResume.value = current.copy(technicalSkills = updatedList)
                _suggestedSkills.value = _suggestedSkills.value - skill
            }
        } else {
            if (skill !in current.softSkills) {
                val updatedList = current.softSkills + skill
                _currentResume.value = current.copy(softSkills = updatedList)
                _suggestedSoftSkills.value = _suggestedSoftSkills.value - skill
            }
        }
        saveResume()
    }
}

// --- ViewModel Factory ---

class ResumeViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ResumeViewModel::class.java)) {
            val database = AppDatabase.getDatabase(application)
            val repository = ResumeRepository(database.resumeDao())
            @Suppress("UNCHECKED_CAST")
            return ResumeViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
