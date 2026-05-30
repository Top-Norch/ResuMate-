package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ResumeProfile(
    val id: Long = 0L,
    val title: String = "My Resume",
    val templateId: String = "modern", // modern, classic, creative
    val primaryColor: String = "#2196F3", // Hex color
    val personalInfo: PersonalInfo = PersonalInfo(),
    val professionalSummary: String = "",
    val education: List<Education> = emptyList(),
    val workExperience: List<WorkExperience> = emptyList(),
    val internships: List<Internship> = emptyList(),
    val projects: List<Project> = emptyList(),
    val technicalSkills: List<String> = emptyList(),
    val softSkills: List<String> = emptyList(),
    val certifications: List<Certification> = emptyList(),
    val awards: List<Award> = emptyList(),
    val volunteerExperience: List<VolunteerExperience> = emptyList(),
    val languages: List<Language> = emptyList(),
    val interests: List<String> = emptyList(),
    val references: List<Reference> = emptyList()
)

@JsonClass(generateAdapter = true)
data class PersonalInfo(
    val fullName: String = "",
    val professionalTitle: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val linkedin: String = "",
    val portfolio: String = "",
    val nationality: String = "",
    val dateOfBirth: String = ""
)

@JsonClass(generateAdapter = true)
data class Education(
    val institution: String = "",
    val degree: String = "",
    val fieldOfStudy: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val location: String = "",
    val description: String = ""
)

@JsonClass(generateAdapter = true)
data class WorkExperience(
    val jobTitle: String = "",
    val company: String = "",
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val currentlyWorking: Boolean = false,
    val responsibilities: List<String> = emptyList(),
    val achievements: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class Internship(
    val position: String = "",
    val organization: String = "",
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val duties: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class Project(
    val projectName: String = "",
    val description: String = "",
    val technologies: List<String> = emptyList(),
    val projectLink: String = ""
)

@JsonClass(generateAdapter = true)
data class Certification(
    val certificateName: String = "",
    val issuingOrganization: String = "",
    val issueDate: String = "",
    val credentialId: String = ""
)

@JsonClass(generateAdapter = true)
data class Award(
    val title: String = "",
    val organization: String = "",
    val date: String = "",
    val description: String = ""
)

@JsonClass(generateAdapter = true)
data class VolunteerExperience(
    val role: String = "",
    val organization: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val responsibilities: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class Language(
    val language: String = "",
    val proficiency: String = "" // Native, Fluent, Conversational
)

@JsonClass(generateAdapter = true)
data class Reference(
    val name: String = "",
    val position: String = "",
    val organization: String = "",
    val phone: String = "",
    val email: String = ""
)
