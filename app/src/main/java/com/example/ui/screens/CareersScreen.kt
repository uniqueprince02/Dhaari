package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CareerJobProfile
import com.example.data.CareerSkillDetail
import com.example.data.CareerSortOption
import com.example.data.CareersData
import com.example.data.DhaariStrings
import com.example.data.ExamsAndResourcesData
import com.example.data.JobSector
import com.example.data.LiveJobAlert
import com.example.data.LocalStudentState
import com.example.data.PassionBlueprint
import com.example.ui.components.FooterDisclaimerCard
import com.example.ui.components.RoadmapTimelineView
import com.example.util.openExternalUrl

internal fun passionIcon(passionId: String): ImageVector = when (passionId) {
    "police_ips" -> Icons.Default.LocalPolice
    "ias_admin" -> Icons.Default.AccountBalance
    "forest_ifs" -> Icons.Default.Forest
    "engineer" -> Icons.Default.Engineering
    "doctor" -> Icons.Default.MedicalServices
    "fashion_designer" -> Icons.Default.Checkroom
    "businessman" -> Icons.Default.Storefront
    "teacher_professor" -> Icons.Default.School
    "defence" -> Icons.Default.Shield
    "lawyer" -> Icons.Default.Gavel
    "finance_ca" -> Icons.Default.Calculate
    else -> Icons.Default.Flag
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CareersScreen(
    strings: DhaariStrings,
    studentState: LocalStudentState,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    activePassionId: String,
    onSelectPassionId: (String) -> Unit,
    onTogglePassion: (String) -> Unit,
    onSyncPassionRoadmap: (PassionBlueprint) -> Unit,
    onToggleSkill: (String) -> Unit,
    onToggleExam: (String) -> Unit,
    onSetTargetJob: (String) -> Unit,
    onSyncTargetJobRoadmap: (CareerJobProfile) -> Unit,
    liveJobAlerts: List<LiveJobAlert>,
    alertsLoading: Boolean,
    alertsLastSynced: String,
    alertsError: String?,
    onRefreshAlerts: (Boolean) -> Unit,
    onSaveAlertToPlanner: (LiveJobAlert) -> Unit
) {
    val context = LocalContext.current
    var jobsSubMode by remember { mutableIntStateOf(0) } // 0 = Career Guidance, 1 = Live Alerts, 2 = Portals
    var selectedSector by remember { mutableStateOf<JobSector?>(null) }
    var showAllCourses by remember { mutableStateOf(true) }
    var jobSearchQuery by remember { mutableStateOf("") }
    var selectedQualFilter by remember { mutableStateOf("All") }
    var sortOption by remember { mutableStateOf(CareerSortOption.SALARY) }
    var selectedSkillField by remember { mutableStateOf("All") }
    var inspectingSkill by remember { mutableStateOf<CareerSkillDetail?>(null) }

    val targetJob = remember(studentState.targetJobId) {
        CareersData.jobById(studentState.targetJobId)
    }
    val selectedPassion = remember(activePassionId, studentState.passionChoices) {
        CareersData.passionById(activePassionId)
            ?: CareersData.passionById(studentState.passionChoices.firstOrNull() ?: "")
            ?: CareersData.passions.first()
    }

    val displayedJobs = remember(studentState, selectedSector, showAllCourses, jobSearchQuery, selectedQualFilter, sortOption) {
        val sectorJobs = if (selectedSector == null) CareersData.jobs else CareersData.jobs.filter { it.sector == selectedSector }
        val profileFiltered = if (showAllCourses || (studentState.courseOrStream.isBlank() && studentState.interests.isEmpty() && studentState.passionChoices.isEmpty())) {
            sectorJobs
        } else {
            val courseLower = studentState.courseOrStream.lowercase()
            val passionJobIds = studentState.passionChoices
                .flatMap { CareersData.passionById(it)?.jobIds.orEmpty() }
                .toSet()
            val matched = sectorJobs.filter { job ->
                job.id in passionJobIds ||
                    (courseLower.isNotBlank() && job.courseTags.any { tag ->
                        courseLower.contains(tag.lowercase()) || tag.lowercase().contains(courseLower)
                    }) || job.interestTags.any { it in studentState.interests } || studentState.careerGoal in job.goalTags
            }
            matched.ifEmpty { sectorJobs }
        }
        val q = jobSearchQuery.trim().lowercase()
        val queryAndQualFiltered = profileFiltered.filter { job ->
            val matchesQ = q.isEmpty() ||
                job.role.lowercase().contains(q) ||
                job.field.lowercase().contains(q) ||
                job.requiredQualification.lowercase().contains(q) ||
                job.recruitmentRoute.lowercase().contains(q) ||
                job.source.lowercase().contains(q)
            val qualText = "${job.requiredQualification} ${job.courseTags.joinToString()}".lowercase()
            val matchesQual = when (selectedQualFilter) {
                "10th" -> "10th" in qualText || "sslc" in qualText
                "PUC/12th" -> "puc" in qualText || "12th" in qualText || "10+2" in qualText
                "ITI/Dip" -> "iti" in qualText || "diploma" in qualText
                "Degree" -> "degree" in qualText || "b.e" in qualText || "b.tech" in qualText || "graduate" in qualText || "mbbs" in qualText || "ll.b" in qualText
                else -> true
            }
            matchesQ && matchesQual
        }
        when (sortOption) {
            CareerSortOption.SALARY -> queryAndQualFiltered.sortedByDescending { it.midSalaryLpa }
            CareerSortOption.DEMAND -> queryAndQualFiltered.sortedByDescending { it.demandScore }
            CareerSortOption.GROWTH -> queryAndQualFiltered.sortedByDescending { it.growthScore }
        }
    }

    val skillFields = remember {
        listOf("All") + CareersData.skills.map { it.field }.distinct()
    }
    val displayedSkills = remember(selectedSkillField) {
        if (selectedSkillField == "All") CareersData.skills
        else CareersData.skills.filter { it.field == selectedSkillField }
    }

    val safeTab = selectedSubTab.coerceIn(0, 2)

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = safeTab) {
            Tab(
                selected = safeTab == 0,
                onClick = { onSelectSubTab(0) },
                text = { Text("Passions", maxLines = 1) },
                modifier = Modifier.testTag("careers_tab_passions")
            )
            Tab(
                selected = safeTab == 1,
                onClick = { onSelectSubTab(1) },
                text = { Text("Jobs", maxLines = 1) },
                modifier = Modifier.testTag("careers_tab_jobs")
            )
            Tab(
                selected = safeTab == 2,
                onClick = { onSelectSubTab(2) },
                text = { Text("Skills", maxLines = 1) },
                modifier = Modifier.testTag("careers_tab_skills")
            )
        }

        if (safeTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Passion-Based Education & Skills", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Pick what you truly want to become — Police Officer / IPS, IAS, Forest Officer, Engineer, Doctor, Fashion Designer, Businessman, or Teacher/Professor — to unlock your custom stream, exams & skills roadmap.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CareersData.passions.forEach { p ->
                            val isActive = p.id == selectedPassion.id
                            val isSaved = p.id in studentState.passionChoices
                            FilterChip(
                                selected = isActive,
                                onClick = { onSelectPassionId(p.id) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = passionIcon(p.id),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(if (isSaved) "${p.title} ★" else p.title)
                                },
                                modifier = Modifier.testTag("careers_passion_chip_${p.id}")
                            )
                        }
                    }
                }

                item {
                    PassionBlueprintCard(
                        passion = selectedPassion,
                        studentState = studentState,
                        onToggleSave = { onTogglePassion(selectedPassion.id) },
                        onInspectSkill = { inspectingSkill = it },
                        onToggleExam = onToggleExam,
                        onSetTargetJob = { jobId ->
                            onSetTargetJob(jobId)
                            onSelectSubTab(1)
                        },
                        onSyncRoadmap = { onSyncPassionRoadmap(selectedPassion) }
                    )
                }

                item { FooterDisclaimerCard(strings.footerDisclaimer) }
            }
        } else if (safeTab == 1) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = jobsSubMode == 0,
                        onClick = { jobsSubMode = 0 },
                        label = { Text("Career Guidance (${CareersData.jobs.size})") },
                        modifier = Modifier.testTag("jobs_mode_guidance")
                    )
                    FilterChip(
                        selected = jobsSubMode == 1,
                        onClick = { jobsSubMode = 1 },
                        leadingIcon = { Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Live Alerts${if (liveJobAlerts.isNotEmpty()) " (${liveJobAlerts.size})" else ""}") },
                        modifier = Modifier.testTag("jobs_mode_live_alerts")
                    )
                    FilterChip(
                        selected = jobsSubMode == 2,
                        onClick = { jobsSubMode = 2 },
                        leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Job Portals") },
                        modifier = Modifier.testTag("jobs_mode_portals")
                    )
                }

                when (jobsSubMode) {
                    1 -> LiveJobAlertsPane(
                        strings = strings,
                        alerts = liveJobAlerts,
                        isLoading = alertsLoading,
                        lastSyncedLabel = alertsLastSynced,
                        errorMessage = alertsError,
                        onRefresh = onRefreshAlerts,
                        onSaveToPlanner = onSaveAlertToPlanner,
                        onOpenPortalsDirectory = { jobsSubMode = 2 }
                    )
                    2 -> JobPortalsDirectoryPane(strings = strings)
                    else -> LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Quick banner to live Karnataka job websites
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { jobsSubMode = 1 }
                                    .testTag("jobs_live_feed_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Live Notifications (Udyoga Deepa & Karnataka Careers)", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Tap for latest Karnataka & Central Govt job updates + direct portal links →",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        // Target Job Personal Roadmap Card
                        if (targetJob != null) {
                            item {
                                TargetJobRoadmapCard(
                                    job = targetJob,
                                    studentState = studentState,
                                    onInspectSkill = { inspectingSkill = it },
                                    onToggleExam = onToggleExam,
                                    onSyncRoadmap = { onSyncTargetJobRoadmap(targetJob) },
                                    onClearTarget = { onSetTargetJob("") }
                                )
                            }
                        } else {
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("All-Jobs Career Guidance (${CareersData.jobs.size} Roles)", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Filter by 10th, PUC, ITI, Diploma or Degree, or tap \"Set as my target job\" to generate your skill-gap meter & exam checklist.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }

                        // Search bar
                        item {
                            OutlinedTextField(
                                value = jobSearchQuery,
                                onValueChange = { jobSearchQuery = it },
                                placeholder = { Text("Search job role, qualification, exam or portal...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (jobSearchQuery.isNotEmpty()) {
                                        IconButton(onClick = { jobSearchQuery = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("jobs_search_input")
                            )
                        }

                        // Sector Tabs (All, Government, Private)
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedSector == null,
                                    onClick = { selectedSector = null },
                                    label = { Text("All (${CareersData.jobs.size})") },
                                    modifier = Modifier.testTag("sector_chip_ALL")
                                )
                                JobSector.entries.forEach { sector ->
                                    FilterChip(
                                        selected = selectedSector == sector,
                                        onClick = { selectedSector = sector },
                                        label = { Text("${sector.label} Jobs") },
                                        modifier = Modifier.testTag("sector_chip_${sector.name}")
                                    )
                                }
                            }
                        }

                        // Qualification level filter chips
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("All", "10th", "PUC/12th", "ITI/Dip", "Degree").forEach { qual ->
                                    FilterChip(
                                        selected = selectedQualFilter == qual,
                                        onClick = { selectedQualFilter = qual },
                                        label = { Text(if (qual == "All") "Any Qual" else qual) },
                                        modifier = Modifier.testTag("jobs_qual_$qual")
                                    )
                                }
                            }
                        }

                        // Auto-filter toggle + Sort chips
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = showAllCourses,
                                    onClick = { showAllCourses = true },
                                    label = { Text("All Jobs") }
                                )
                                FilterChip(
                                    selected = !showAllCourses,
                                    onClick = { showAllCourses = false },
                                    label = { Text("Matched to me") }
                                )
                                CareerSortOption.entries.forEach { opt ->
                                    FilterChip(
                                        selected = sortOption == opt,
                                        onClick = { sortOption = opt },
                                        label = { Text("Sort: ${opt.label}") }
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Showing ${displayedJobs.size} career paths • ${strings.salaryDisclaimer}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                items(displayedJobs, key = { it.id }) { job ->
                    val isTarget = job.id == studentState.targetJobId
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isTarget) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(job.role, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${job.sector.label} • ${job.field}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "Demand ${job.demandScore}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text("Qualification: ${job.requiredQualification}", style = MaterialTheme.typography.bodySmall)
                            Text("Route: ${job.recruitmentRoute}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "Salary (${CareersData.SALARY_DISCLAIMER}): ${job.salaryRangeLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text("Location: ${job.locationType}", style = MaterialTheme.typography.bodySmall)
                            Text("5–10 yr growth: ${job.growthPath}", style = MaterialTheme.typography.bodySmall)

                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                job.topSkillIds.mapNotNull { CareersData.skillById(it) }.forEach { sk ->
                                    val hasSkill = sk.id in studentState.completedSkillIds
                                    AssistChip(
                                        onClick = { inspectingSkill = sk },
                                        label = { Text(if (hasSkill) "${sk.name} ✓" else sk.name) }
                                    )
                                }
                            }

                            Text(
                                text = "Source: ${job.source} • Updated ${job.lastUpdated}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onSetTargetJob(job.id) },
                                    modifier = Modifier.weight(1f).testTag("set_target_job_${job.id}"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isTarget) "Target Job ✓" else "Set as my target job")
                                }
                                OutlinedButton(
                                    onClick = { openExternalUrl(context, job.officialUrl) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Official link", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                        item { FooterDisclaimerCard(strings.footerDisclaimer) }
                    }
                }
            }
        } else {
            // High-Paying Skills Sub-Tab
            val totalDone = CareersData.skills.count { it.id in studentState.completedSkillIds }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("High-Paying Skill Builder", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "$totalDone of ${CareersData.skills.size} industry skills completed. Tap any skill to view free NPTEL / SWAYAM / Skill India resources & project ideas.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            LinearProgressIndicator(
                                progress = { totalDone.toFloat() / CareersData.skills.size.coerceAtLeast(1) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        skillFields.forEach { field ->
                            FilterChip(
                                selected = selectedSkillField == field,
                                onClick = { selectedSkillField = field },
                                label = { Text(field) }
                            )
                        }
                    }
                }

                items(displayedSkills, key = { it.id }) { skill ->
                    val completed = skill.id in studentState.completedSkillIds
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { inspectingSkill = skill }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(skill.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${skill.field} • ${skill.level.label} • ${skill.salaryBoostLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButtonLikeToggle(
                                    checked = completed,
                                    onToggle = { onToggleSkill(skill.id) }
                                )
                            }
                            Text(skill.whyItMatters, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "Tap for ${skill.resources.size} courses, projects & certifications →",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                item { FooterDisclaimerCard(strings.footerDisclaimer) }
            }
        }
    }

    inspectingSkill?.let { skill ->
        SkillDetailDialog(
            skill = skill,
            completed = skill.id in studentState.completedSkillIds,
            onToggleComplete = { onToggleSkill(skill.id) },
            onDismiss = { inspectingSkill = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PassionBlueprintCard(
    passion: PassionBlueprint,
    studentState: LocalStudentState,
    onToggleSave: () -> Unit,
    onInspectSkill: (CareerSkillDetail) -> Unit,
    onToggleExam: (String) -> Unit,
    onSetTargetJob: (String) -> Unit,
    onSyncRoadmap: () -> Unit
) {
    val isSaved = passion.id in studentState.passionChoices
    val skillsList = passion.skillsNeeded.mapNotNull { CareersData.skillById(it) }
    val readyCount = skillsList.count { it.id in studentState.completedSkillIds }
    val skillRatio = if (skillsList.isEmpty()) 0f else readyCount.toFloat() / skillsList.size
    val matchingJobs = passion.jobIds.mapNotNull { CareersData.jobById(it) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Icon(
                            imageVector = passionIcon(passion.id),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(passion.title, style = MaterialTheme.typography.titleLarge)
                        Text(
                            passion.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                OutlinedButton(
                    onClick = onToggleSave,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("toggle_save_passion_${passion.id}")
                ) {
                    Icon(
                        if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (isSaved) "Saved" else "Save")
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Best Education & Stream After 10th", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(passion.streamGuidance, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Full Route: ${passion.educationPath}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text("Step-by-Step Roadmap", style = MaterialTheme.typography.titleSmall)
            RoadmapTimelineView(steps = passion.timeline)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Skills You Need (tap any for free courses)", style = MaterialTheme.typography.titleSmall)
                    Text("$readyCount / ${skillsList.size} done", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                LinearProgressIndicator(
                    progress = { skillRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    skillsList.forEach { sk ->
                        val ready = sk.id in studentState.completedSkillIds
                        FilterChip(
                            selected = ready,
                            onClick = { onInspectSkill(sk) },
                            label = { Text(if (ready) "${sk.name} ✓" else sk.name) }
                        )
                    }
                }
            }

            if (passion.examIds.isNotEmpty()) {
                Text("Key Entrance & Competitive Exams", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    passion.examIds.forEach { examId ->
                        val exam = ExamsAndResourcesData.exams.find { it.id == examId }
                        val tracked = examId in studentState.preparingExamIds
                        FilterChip(
                            selected = tracked,
                            onClick = { onToggleExam(examId) },
                            label = { Text((exam?.name ?: examId) + if (tracked) " ✓" else "") }
                        )
                    }
                }
            }

            if (matchingJobs.isNotEmpty()) {
                Text("Matching Career Roles", style = MaterialTheme.typography.titleSmall)
                matchingJobs.forEach { job ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSetTargetJob(job.id) }
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${job.role} (${job.sector.label})", style = MaterialTheme.typography.titleSmall)
                            Text(job.salaryRangeLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                            Text("Tap to set as Target Job & inspect full roadmap →", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Button(
                onClick = onSyncRoadmap,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sync_passion_roadmap_${passion.id}"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Sync Passion Education & Skills to Planner")
            }
        }
    }
}

@Composable
private fun IconButtonLikeToggle(
    checked: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(50),
        color = if (checked) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = "Toggle skill completion",
                modifier = Modifier.size(16.dp),
                tint = if (checked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(4.dp))
            Text(if (checked) "Done" else "Mark", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TargetJobRoadmapCard(
    job: CareerJobProfile,
    studentState: LocalStudentState,
    onInspectSkill: (CareerSkillDetail) -> Unit,
    onToggleExam: (String) -> Unit,
    onSyncRoadmap: () -> Unit,
    onClearTarget: () -> Unit
) {
    val totalSkills = job.topSkillIds.size.coerceAtLeast(1)
    val haveSkills = job.topSkillIds.count { it in studentState.completedSkillIds }
    val skillProgress = haveSkills.toFloat() / totalSkills

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("MY TARGET JOB ROADMAP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(job.role, style = MaterialTheme.typography.titleMedium)
                    Text(job.salaryRangeLabel, style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = onClearTarget) { Text("Clear") }
            }

            // Skill Gap Meter
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Skill Gap Meter", style = MaterialTheme.typography.labelMedium)
                    Text("$haveSkills / $totalSkills skills ready", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { skillProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                job.topSkillIds.mapNotNull { CareersData.skillById(it) }.forEach { skill ->
                    val ready = skill.id in studentState.completedSkillIds
                    FilterChip(
                        selected = ready,
                        onClick = { onInspectSkill(skill) },
                        label = { Text(if (ready) "${skill.name} ✓" else "Need: ${skill.name}") }
                    )
                }
            }

            if (job.requiredExamIds.isNotEmpty()) {
                Text("Required Exams:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    job.requiredExamIds.forEach { examId ->
                        val exam = ExamsAndResourcesData.exams.find { it.id == examId }
                        val tracked = examId in studentState.preparingExamIds
                        FilterChip(
                            selected = tracked,
                            onClick = { onToggleExam(examId) },
                            label = { Text((exam?.name ?: examId) + if (tracked) " ✓" else "") }
                        )
                    }
                }
            }

            RoadmapTimelineView(steps = job.roadmapTimeline)

            Button(
                onClick = onSyncRoadmap,
                modifier = Modifier.fillMaxWidth().testTag("sync_target_roadmap_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Sync Exams & Skill Checklist to Planner")
            }
        }
    }
}

@Composable
private fun SkillDetailDialog(
    skill: CareerSkillDetail,
    completed: Boolean,
    onToggleComplete: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(skill.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${skill.field} • ${skill.level.label} → Advanced", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(skill.whyItMatters, style = MaterialTheme.typography.bodySmall)
                Text("Pay Impact: ${skill.salaryBoostLabel}", style = MaterialTheme.typography.labelMedium)

                Text("Learning Resources (Free & Paid):", style = MaterialTheme.typography.titleSmall)
                skill.resources.forEach { res ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openExternalUrl(context, res.url) }
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(res.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                Text("${res.provider} • ${if (res.isFree) "Free" else "Paid Cert"}", style = MaterialTheme.typography.labelSmall)
                            }
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open course", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Text("Project Ideas:", style = MaterialTheme.typography.titleSmall)
                skill.projectIdeas.forEach { idea ->
                    Text("• $idea", style = MaterialTheme.typography.bodySmall)
                }

                Text("Certifications: ${skill.certifications.joinToString()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Button(onClick = {
                onToggleComplete()
                onDismiss()
            }) {
                Text(if (completed) "Mark Incomplete" else "Mark Skill Completed")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
