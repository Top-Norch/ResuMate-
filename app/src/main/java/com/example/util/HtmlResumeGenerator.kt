package com.example.util

import com.example.data.ResumeProfile

object HtmlResumeGenerator {

    fun generateHtml(profile: ResumeProfile): String {
        val pi = profile.personalInfo
        val primaryHex = profile.primaryColor.ifBlank { "#1A56DB" } // Fallback to Cobalt Blue

        // Dynamic CSS based on chose templateId
        val cssStyles = when (profile.templateId) {
            "classic" -> """
                body {
                    font-family: 'Georgia', 'Times New Roman', serif;
                    color: #111111;
                    line-height: 1.4;
                    background-color: #ffffff;
                    margin: 0;
                    padding: 40px;
                }
                .header {
                    text-align: center;
                    border-bottom: 2px double #111111;
                    padding-bottom: 12px;
                    margin-bottom: 20px;
                }
                .name {
                    font-size: 28px;
                    font-weight: normal;
                    text-transform: uppercase;
                    letter-spacing: 2px;
                    margin: 0 0 4px 0;
                }
                .title {
                    font-size: 15px;
                    font-style: italic;
                    color: #555555;
                    margin: 0 0 10px 0;
                    letter-spacing: 1px;
                }
                .contact-info {
                    font-size: 11px;
                    color: #444444;
                    word-spacing: 2px;
                }
                .section-title {
                    font-size: 14px;
                    text-transform: uppercase;
                    letter-spacing: 1.5px;
                    border-bottom: 1px solid #111111;
                    padding-bottom: 3px;
                    margin: 22px 0 10px 0;
                    font-weight: bold;
                }
                .item-title {
                    font-size: 13px;
                    font-weight: bold;
                }
                .item-meta {
                    font-style: italic;
                    font-size: 12px;
                    color: #555555;
                }
                .item-date {
                    float: right;
                    font-size: 12px;
                }
            """
            "creative" -> """
                body {
                    font-family: 'Helvetica Neue', Arial, sans-serif;
                    color: #2D3748;
                    line-height: 1.5;
                    background-color: #ffffff;
                    margin: 0;
                    padding: 0;
                }
                .creative-container {
                    display: flex;
                    min-height: 100vh;
                }
                .sidebar {
                    width: 33%;
                    background-color: #1F2937;
                    color: #F9FAFB;
                    padding: 40px 24px;
                    box-sizing: border-box;
                }
                .main-content {
                    width: 67%;
                    padding: 40px 32px;
                    box-sizing: border-box;
                }
                .name {
                    font-size: 30px;
                    font-weight: 800;
                    margin: 0 0 6px 0;
                    color: #F9FAFB;
                }
                .main-content .name {
                    color: $primaryHex;
                }
                .title {
                    font-size: 15px;
                    font-weight: 600;
                    text-transform: uppercase;
                    letter-spacing: 1.5px;
                    color: #A78BFA;
                    margin-bottom: 24px;
                }
                .sidebar-section-title {
                    font-size: 13px;
                    text-transform: uppercase;
                    letter-spacing: 2px;
                    color: #F3F4F6;
                    border-bottom: 2px solid #8B5CF6;
                    padding-bottom: 4px;
                    margin: 28px 0 12px 0;
                    font-weight: 700;
                }
                .section-title {
                    font-size: 16px;
                    text-transform: uppercase;
                    letter-spacing: 1.5px;
                    color: $primaryHex;
                    border-bottom: 2px solid #E5E7EB;
                    padding-bottom: 4px;
                    margin: 24px 0 14px 0;
                    font-weight: 700;
                }
                .contact-item {
                    font-size: 12px;
                    margin-bottom: 10.dp;
                    color: #D1D5DB;
                }
                .badge {
                    display: inline-block;
                    background-color: #374151;
                    color: #E5E7EB;
                    padding: 4px 10px;
                    border-radius: 99px;
                    font-size: 11px;
                    margin: 3px;
                }
                .main-badge {
                    display: inline-block;
                    background-color: #F3E8FF;
                    color: #6B21A8;
                    padding: 4px 10px;
                    border-radius: 99px;
                    font-size: 11.sp;
                    margin: 3px;
                }
                .item-title {
                    font-size: 14px;
                    font-weight: 700;
                    color: #111827;
                }
                .item-meta {
                    font-size: 12px;
                    color: #6B7280;
                    font-weight: 500;
                }
                .item-date {
                    float: right;
                    font-size: 12px;
                    color: #6B7280;
                }
            """
            else -> """
                body {
                    font-family: 'Calibri', 'Nimbus Sans L', sans-serif;
                    color: #333333;
                    line-height: 1.5;
                    background-color: #ffffff;
                    margin: 0;
                    padding: 40px;
                }
                .header {
                    margin-bottom: 24px;
                }
                .name {
                    font-size: 32px;
                    font-weight: 700;
                    color: $primaryHex;
                    margin: 0 0 4px 0;
                }
                .title {
                    font-size: 16px;
                    font-weight: 600;
                    color: #4B5563;
                    margin: 0 0 12px 0;
                    letter-spacing: 0.5px;
                }
                .contact-grid {
                    display: grid;
                    grid-template-columns: repeat(2, 1fr);
                    gap: 6px;
                    font-size: 12px;
                    color: #555555;
                    border-top: 1px solid #E5E7EB;
                    padding-top: 10px;
                }
                .section-title {
                    font-size: 14px;
                    text-transform: uppercase;
                    letter-spacing: 1px;
                    color: $primaryHex;
                    border-bottom: 2px solid $primaryHex;
                    padding-bottom: 4px;
                    margin: 24px 0 12px 0;
                    font-weight: bold;
                }
                .item-title {
                    font-size: 14px;
                    font-weight: bold;
                    color: #111827;
                }
                .item-meta {
                    font-style: italic;
                    font-size: 12px;
                    color: #4B5563;
                }
                .item-date {
                    float: right;
                    font-size: 12px;
                    font-weight: 600;
                    color: #111827;
                }
                .bullet-list {
                    margin-top: 6px;
                    margin-bottom: 6px;
                    padding-left: 20px;
                    font-size: 12.5px;
                }
                .bullet-item {
                    margin-bottom: 4px;
                }
                .tag {
                    display: inline-block;
                    background-color: #Eff6ff;
                    color: #1e40af;
                    padding: 3px 8px;
                    border-radius: 4px;
                    font-size: 11px;
                    font-weight: 500;
                    margin-right: 6px;
                    margin-bottom: 6px;
                }
            """
        }

        val htmlBuilder = StringBuilder()
        htmlBuilder.append("""
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <title>${profile.title}</title>
                <style>
                    $cssStyles
                    .clear { clear: both; }
                </style>
            </head>
            <body>
        """.trimIndent())

        if (profile.templateId == "creative") {
            // Creative Asymmetrical Split Template
            htmlBuilder.append("""
                <div class="creative-container">
                    <div class="sidebar">
                        <h1 class="name">${pi.fullName.ifBlank { "Your Full Name" }}</h1>
                        <div class="title">${pi.professionalTitle.ifBlank { "Professional Title" }}</div>
                        
                        <div class="sidebar-section-title">Contact</div>
                        ${if (pi.email.isNotBlank()) "<div class='contact-item'>✉ ${pi.email}</div>" else ""}
                        ${if (pi.phone.isNotBlank()) "<div class='contact-item'>📞 ${pi.phone}</div>" else ""}
                        ${if (pi.address.isNotBlank()) "<div class='contact-item'>📍 ${pi.address}</div>" else ""}
                        ${if (pi.linkedin.isNotBlank()) "<div class='contact-item'>🔗 ${pi.linkedin}</div>" else ""}
                        ${if (pi.portfolio.isNotBlank()) "<div class='contact-item'>🌐 ${pi.portfolio}</div>" else ""}
                        ${if (pi.nationality.isNotBlank()) "<div class='contact-item'>Nationality: ${pi.nationality}</div>" else ""}
                        ${if (pi.dateOfBirth.isNotBlank()) "<div class='contact-item'>Born: ${pi.dateOfBirth}</div>" else ""}
                        
                        ${if (profile.technicalSkills.isNotEmpty()) """
                            <div class="sidebar-section-title">Tech Skills</div>
                            <div style="margin-top: 8px;">
                                ${profile.technicalSkills.joinToString("") { "<span class='badge'>$it</span>" }}
                            </div>
                        """ else ""}

                        ${if (profile.softSkills.isNotEmpty()) """
                            <div class="sidebar-section-title">Soft Skills</div>
                            <div style="margin-top: 8px;">
                                ${profile.softSkills.joinToString("") { "<span class='badge'>$it</span>" }}
                            </div>
                        """ else ""}

                        ${if (profile.languages.isNotEmpty()) """
                            <div class="sidebar-section-title">Languages</div>
                            ${profile.languages.joinToString("") { "<div class='contact-item'><b>${it.language}</b> - ${it.proficiency}</div>" }}
                        """ else ""}
                    </div>
                    
                    <div class="main-content">
                        ${if (profile.professionalSummary.isNotBlank()) """
                            <div style="font-size: 13.5px; line-height: 1.6; color: #4B5563; margin-bottom: 24px;">
                                ${profile.professionalSummary}
                            </div>
                        """ else ""}

                        <!-- Work Experiences -->
                        ${if (profile.workExperience.isNotEmpty()) """
                            <div class="section-title">Work Experience</div>
                            ${profile.workExperience.joinToString("") { job ->
                                val endVal = if (job.currentlyWorking) "Present" else job.endDate
                                """
                                <div style="margin-bottom: 16px;">
                                    <span class="item-date">${job.startDate} - $endVal</span>
                                    <div class="item-title">${job.jobTitle}</div>
                                    <div class="item-meta">${job.company} • ${job.location}</div>
                                    ${if (job.responsibilities.isNotEmpty()) """
                                        <ul style="margin: 6px 0; padding-left: 18px; font-size: 12.5px;">
                                            ${job.responsibilities.joinToString("") { "<li style='margin-bottom:3px;'>$it</li>" }}
                                        </ul>
                                    """ else ""}
                                    ${if (job.achievements.isNotEmpty()) """
                                        <div style="font-size: 11.5px; font-weight: 600; color: #7C3AED; margin-top: 4px;">Key Achievements:</div>
                                        <ul style="margin: 4px 0; padding-left: 18px; font-size: 12px; color: #4C1D95; list-style-type: square;">
                                            ${job.achievements.joinToString("") { "<li style='margin-bottom: 2px;'>$it</li>" }}
                                        </ul>
                                    """ else ""}
                                </div>
                                """
                            }}
                        """ else ""}

                        <!-- Education -->
                        ${if (profile.education.isNotEmpty()) """
                            <div class="section-title">Education</div>
                            ${profile.education.joinToString("") { edu ->
                                """
                                <div style="margin-bottom: 12px;">
                                    <span class="item-date">${edu.startDate} - ${edu.endDate}</span>
                                    <div class="item-title">${edu.degree} in ${edu.fieldOfStudy}</div>
                                    <div class="item-meta">${edu.institution} • ${edu.location}</div>
                                    ${if (edu.description.isNotBlank()) "<div style='font-size: 11.5px; color:#555;'>${edu.description}</div>" else ""}
                                </div>
                                """
                            }}
                        """ else ""}

                        <!-- Projects -->
                        ${if (profile.projects.isNotEmpty()) """
                            <div class="section-title">Projects</div>
                            ${profile.projects.joinToString("") { proj ->
                                """
                                <div style="margin-bottom: 12px;">
                                    <div class="item-title">${proj.projectName}</div>
                                    ${if (proj.projectLink.isNotBlank()) "<div style='font-size: 11px; color:#3F83F8;'>🔗 ${proj.projectLink}</div>" else ""}
                                    <div style="font-size: 12px; margin: 4px 0;">${proj.description}</div>
                                </div>
                                """
                            }}
                        """ else ""}

                        <!-- Certifications -->
                        ${if (profile.certifications.isNotEmpty()) """
                            <div class="section-title">Certifications</div>
                            ${profile.certifications.joinToString("") { cert ->
                                """
                                <div style="margin-bottom: 8.dp; font-size: 12.5px;">
                                    <b>${cert.certificateName}</b> - ${cert.issuingOrganization} (${cert.issueDate})
                                </div>
                                """
                            }}
                        """ else ""}
                    </div>
                </div>
            """.trimIndent())
        } else {
            // Modern or Classic symmetric centered/lined resume drafts
            htmlBuilder.append("""
                <div class="header">
                    <h1 class="name">${pi.fullName.ifBlank { "Your Full Name" }}</h1>
                    <div class="title">${pi.professionalTitle.ifBlank { "Professional Title" }}</div>
                    
                    <div class="${if (profile.templateId == "classic") "contact-info" else "contact-grid"}">
                        ${if (pi.email.isNotBlank()) "<span>✉ ${pi.email}</span> &nbsp;" else ""}
                        ${if (pi.phone.isNotBlank()) "<span>📞 ${pi.phone}</span> &nbsp;" else ""}
                        ${if (pi.address.isNotBlank()) "<span>📍 ${pi.address}</span> &nbsp;" else ""}
                        ${if (pi.linkedin.isNotBlank()) "<span>🔗 ${pi.linkedin}</span> &nbsp;" else ""}
                        ${if (pi.portfolio.isNotBlank()) "<span>🌐 ${pi.portfolio}</span>" else ""}
                    </div>
                    <div class="clear"></div>
                </div>
            """.trimIndent())

            if (profile.professionalSummary.isNotBlank()) {
                htmlBuilder.append("""
                    <div class="section-title">Professional Summary</div>
                    <div style="font-size:12.5px; text-align: justify;">${profile.professionalSummary}</div>
                """.trimIndent())
            }

            if (profile.workExperience.isNotEmpty()) {
                htmlBuilder.append("<div class=\"section-title\">Professional Experience</div>")
                for (job in profile.workExperience) {
                    val endVal = if (job.currentlyWorking) "Present" else job.endDate
                    htmlBuilder.append("""
                        <div style="margin-bottom:14px;">
                            <span class="item-date">${job.startDate} - $endVal</span>
                            <span class="item-title">${job.jobTitle}</span>
                            <div class="item-meta">${job.company} &bull; ${job.location}</div>
                            
                            ${if (job.responsibilities.isNotEmpty()) """
                                <ul class="bullet-list">
                                    ${job.responsibilities.joinToString("") { "<li class='bullet-item'>$it</li>" }}
                                </ul>
                            """ else ""}
                            
                            ${if (job.achievements.isNotEmpty()) """
                                <div style="font-size:11px; font-weight:bold; color:$primaryHex; margin-top:4px; padding-left:4px;">Key Achievements:</div>
                                <ul class="bullet-list" style="list-style-type:square; color:#444;">
                                    ${job.achievements.joinToString("") { "<li class='bullet-item' style='font-style: italic;'>$it</li>" }}
                                </ul>
                            """ else ""}
                        </div>
                    """.trimIndent())
                }
            }

            if (profile.education.isNotEmpty()) {
                htmlBuilder.append("<div class=\"section-title\">Education</div>")
                for (edu in profile.education) {
                    htmlBuilder.append("""
                        <div style="margin-bottom:12px;">
                            <span class="item-date">${edu.startDate} - ${edu.endDate}</span>
                            <span class="item-title">${edu.degree} in ${edu.fieldOfStudy}</span>
                            <div class="item-meta">${edu.institution} &bull; ${edu.location}</div>
                            ${if (edu.description.isNotBlank()) "<div style='font-size: 11.5px; color:#555;'>${edu.description}</div>" else ""}
                        </div>
                    """.trimIndent())
                }
            }

            if (profile.projects.isNotEmpty()) {
                htmlBuilder.append("<div class=\"section-title\">Featured Projects</div>")
                for (proj in profile.projects) {
                    htmlBuilder.append("""
                        <div style="margin-bottom:12px;">
                            <span class="item-title">${proj.projectName}</span>
                            ${if (proj.projectLink.isNotBlank()) "<span class='item-meta'> &bull; <a href='#' style='color:$primaryHex; text-decoration:none;'>${proj.projectLink}</a></span>" else ""}
                            <div style="font-size:12px; margin-top:3px;">${proj.description}</div>
                            ${if (proj.technologies.isNotEmpty()) """
                                <div style="margin-top: 4px;">
                                    ${proj.technologies.joinToString("") { "<span class='tag'>$it</span>" }}
                                </div>
                            """ else ""}
                        </div>
                    """.trimIndent())
                }
            }

            if (profile.technicalSkills.isNotEmpty() || profile.softSkills.isNotEmpty()) {
                htmlBuilder.append("<div class=\"section-title\">Skills</div>")
                if (profile.technicalSkills.isNotEmpty()) {
                    htmlBuilder.append("""
                        <div style="font-size:12px; margin-bottom: 6px;">
                            <b>Technical:</b> ${profile.technicalSkills.joinToString(", ")}
                        </div>
                    """.trimIndent())
                }
                if (profile.softSkills.isNotEmpty()) {
                    htmlBuilder.append("""
                        <div style="font-size:12px; margin-bottom: 6px;">
                            <b>Soft Skills:</b> ${profile.softSkills.joinToString(", ")}
                        </div>
                    """.trimIndent())
                }
            }

            if (profile.certifications.isNotEmpty() || profile.languages.isNotEmpty()) {
                htmlBuilder.append("<div class=\"section-title\">Certifications & Languages</div>")
                if (profile.certifications.isNotEmpty()) {
                    htmlBuilder.append("<div style='font-size:12px; margin-bottom:4px;'><b>Certifications:</b> ")
                    val listStr = profile.certifications.joinToString(", ") { "${it.certificateName} (${it.issuingOrganization})" }
                    htmlBuilder.append(listStr)
                    htmlBuilder.append("</div>")
                }
                if (profile.languages.isNotEmpty()) {
                    htmlBuilder.append("<div style='font-size:12px; margin-bottom:4px;'><b>Languages:</b> ")
                    val listStr = profile.languages.joinToString(", ") { "${it.language} (${it.proficiency})" }
                    htmlBuilder.append(listStr)
                    htmlBuilder.append("</div>")
                }
            }
        }

        htmlBuilder.append("""
            </body>
            </html>
        """.trimIndent())

        return htmlBuilder.toString()
    }

    // Markdown text copy generator
    fun generateMarkdown(profile: ResumeProfile): String {
        val pi = profile.personalInfo
        val md = StringBuilder()

        md.append("# ${pi.fullName.ifBlank { "Your Name" }}\n")
        md.append("## ${pi.professionalTitle.ifBlank { "Professional Title" }}\n\n")

        val contactDetails = mutableListOf<String>()
        if (pi.email.isNotBlank()) contactDetails.add("Email: ${pi.email}")
        if (pi.phone.isNotBlank()) contactDetails.add("Phone: ${pi.phone}")
        if (pi.address.isNotBlank()) contactDetails.add("Location: ${pi.address}")
        if (pi.linkedin.isNotBlank()) contactDetails.add("LinkedIn: ${pi.linkedin}")
        if (pi.portfolio.isNotBlank()) contactDetails.add("Portfolio: ${pi.portfolio}")
        
        md.append(contactDetails.joinToString(" | ") + "\n")
        md.append("---\n\n")

        if (profile.professionalSummary.isNotBlank()) {
            md.append("### Professional Summary\n")
            md.append("${profile.professionalSummary}\n\n")
        }

        if (profile.workExperience.isNotEmpty()) {
            md.append("### Professional Experience\n\n")
            for (job in profile.workExperience) {
                val end = if (job.currentlyWorking) "Present" else job.endDate
                md.append("#### ${job.jobTitle} \n")
                md.append("**${job.company}** | *${job.location}* | *${job.startDate} - $end*\n\n")
                
                for (resp in job.responsibilities) {
                    md.append("- $resp\n")
                }
                if (job.achievements.isNotEmpty()) {
                    md.append("\n*Key Achievements:*\n")
                    for (ach in job.achievements) {
                        md.append("- *${ach}*\n")
                    }
                }
                md.append("\n")
            }
        }

        if (profile.education.isNotEmpty()) {
            md.append("### Education\n\n")
            for (edu in profile.education) {
                md.append("#### ${edu.degree} in ${edu.fieldOfStudy}\n")
                md.append("**${edu.institution}** | *${edu.location}* | *${edu.startDate} - ${edu.endDate}*\n")
                if (edu.description.isNotBlank()) md.append("${edu.description}\n")
                md.append("\n")
            }
        }

        if (profile.projects.isNotEmpty()) {
            md.append("### Projects\n\n")
            for (p in profile.projects) {
                md.append("#### ${p.projectName}\n")
                if (p.projectLink.isNotBlank()) md.append("*Link: ${p.projectLink}*\n")
                md.append("${p.description}\n")
                if (p.technologies.isNotEmpty()) md.append("*Technologies: ${p.technologies.joinToString(", ")}*\n")
                md.append("\n")
            }
        }

        if (profile.technicalSkills.isNotEmpty() || profile.softSkills.isNotEmpty()) {
            md.append("### Skills\n\n")
            if (profile.technicalSkills.isNotEmpty()) {
                md.append("- **Technical Skills**: ${profile.technicalSkills.joinToString(", ")}\n")
            }
            if (profile.softSkills.isNotEmpty()) {
                md.append("- **Soft Skills**: ${profile.softSkills.joinToString(", ")}\n")
            }
            md.append("\n")
        }

        if (profile.certifications.isNotEmpty()) {
            md.append("### Certifications\n\n")
            for (c in profile.certifications) {
                md.append("- **${c.certificateName}** - ${c.issuingOrganization} (${c.issueDate})\n")
            }
            md.append("\n")
        }

        if (profile.languages.isNotEmpty()) {
            md.append("### Languages\n\n")
            for (l in profile.languages) {
                md.append("- **${l.language}**: ${l.proficiency}\n")
            }
            md.append("\n")
        }

        return md.toString()
    }
}
