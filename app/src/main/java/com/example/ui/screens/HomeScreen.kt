package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.CareersData
import com.example.data.DhaariStrings
import com.example.data.Institution
import com.example.data.JobSector
import com.example.data.LocalGoalItem
import com.example.data.LocalStudentState
import com.example.ui.components.FooterDisclaimerCard
import com.example.util.LocationHelper
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    strings: DhaariStrings,
    studentState: LocalStudentState,
    goals: List<LocalGoalItem>,
    institutions: List<Institution>,
    userLatLng: Pair<Double, Double>,
    locationLabel: String,
    onToggleSkill: (String) -> Unit,
    onToggleExam: (String) -> Unit,
    onToggleGoal: (LocalGoalItem) -> Unit,
    onSaveGoal: (id: String?, title: String, category: String, dueDate: String, reminder: Boolean) -> Unit,
    onOpenPassionPath: (String) -> Unit,
    onOpenDiscoverNearby: () -> Unit,
    onNavigateToTarget: (String) -> Unit
) {
    var showQuickGoalDialog by remember { mutableStateOf(false) }

    val nextSteps = remember(studentState.currentStage, studentState.courseOrStream, studentState.targetJobId, studentState.passionChoices) {
        CareersData.matchingNextSteps(studentState)
    }
    val topExams = remember(studentState.currentStage, studentState.courseOrStream, studentState.careerGoal, studentState.targetJobId, studentState.preparingExamIds, studentState.passionChoices) {
        CareersData.matchingExamsForStudent(studentState).take(5)
    }
    val topSkills = remember(studentState.interests, studentState.courseOrStream, studentState.targetJobId, studentState.completedSkillIds, studentState.passionChoices) {
        CareersData.matchingSkillsForStudent(studentState).take(5)
    }
    val topJobs = remember(studentState.interests, studentState.courseOrStream, studentState.careerGoal, studentState.passionChoices) {
        CareersData.matchingJobsForStudent(studentState).take(4)
    }
    val orderedPassions = remember(studentState.passionChoices) {
        CareersData.passions.sortedByDescending { it.id in studentState.passionChoices }
    }
    val targetJob = remember(studentState.targetJobId) {
        CareersData.jobById(studentState.targetJobId)
    }
    val nearbyTopInstitutions = remember(institutions, userLatLng) {
        institutions
            .map { inst ->
                inst to LocationHelper.haversineKm(userLatLng.first, userLatLng.second, inst.latitude, inst.longitude)
            }
            .sortedBy { it.second }
            .take(3)
    }

    // Overall readiness score (skills + goals + exams)
    val skillsRatio = (studentState.completedSkillIds.size.coerceAtMost(10) / 10f)
    val goalsRatio = if (goals.isEmpty()) 0f else goals.count { it.completed }.toFloat() / goals.size
    val examsRatio = (studentState.preparingExamIds.size.coerceAtMost(3) / 3f)
    val overallProgress = ((skillsRatio + goalsRatio + examsRatio) / 3f).coerceIn(0.05f, 1f)
    val progressPercent = (overallProgress * 100).toInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Greeting + Progress Ring + Quick Actions
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Namaskara, ${studentState.name.ifBlank { "Student" }}!",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            val stageLine = buildString {
                                append(studentState.currentStage.ifBlank { "10th" })
                                if (studentState.courseOrStream.isNotBlank()) {
                                    append(" • ${studentState.courseOrStream}")
                                }
                                studentState.computedAgeYears?.let { append(" • $it yrs") }
                            }
                            Text(
                                text = stageLine,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "${studentState.city}, ${studentState.state} • On-Device Plan",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        ProgressRing(
                            progress = overallProgress,
                            percentText = "$progressPercent%"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showQuickGoalDialog = true },
                            modifier = Modifier.weight(1f).testTag("home_add_goal_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AddTask, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add goal")
                        }
                        OutlinedButton(
                            onClick = { onNavigateToTarget("CAREERS") },
                            modifier = Modifier.weight(1f).testTag("home_set_target_job_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (targetJob == null) "Set target job" else "Target roadmap")
                        }
                    }

                    if (targetJob != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToTarget("CAREERS") }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Target Job: ${targetJob.role}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(targetJob.salaryRangeLabel, style = MaterialTheme.typography.bodySmall)
                                }
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open target job")
                            }
                        }
                    }
                }
            }
        }

        // 1b. Student Passion Choices (Police/IPS, IAS, Forest Officer, Engineer, Doctor, Fashion Designer, Business, Teacher/Prof)
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Passion-Based Education", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tap your dream role to see stream, degree & skills",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onNavigateToTarget("PASSIONS") }) {
                            Text("All →")
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(orderedPassions, key = { it.id }) { passion ->
                            val isChosen = passion.id in studentState.passionChoices
                            Surface(
                                color = if (isChosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .width(172.dp)
                                    .clickable { onOpenPassionPath(passion.id) }
                                    .testTag("home_passion_card_${passion.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = passionIcon(passion.id),
                                            contentDescription = passion.title,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        if (isChosen) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    "My Dream",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = passion.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2
                                    )
                                    Text(
                                        text = "${passion.skillsNeeded.size} key skills • Tap roadmap",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1c. Nearby Schools & Colleges (Location-based)
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Nearby Schools & Colleges", style = MaterialTheme.typography.titleMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "$locationLabel • Closest ${nearbyTopInstitutions.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        TextButton(
                            onClick = onOpenDiscoverNearby,
                            modifier = Modifier.testTag("home_nearby_see_all")
                        ) {
                            Text("All nearby →")
                        }
                    }

                    nearbyTopInstitutions.forEach { (inst, distKm) ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDiscoverNearby() }
                                .testTag("home_nearby_${inst.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(
                                    Icons.Default.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(inst.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text(
                                        text = "${inst.city} • ${inst.levels.joinToString { it.label }} • ${inst.type.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "${distKm.roundToInt()} km",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Today's planner goals & streak
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Today's Planner Goals", style = MaterialTheme.typography.titleMedium)
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = "Streak", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${studentState.streakDays}d streak", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    if (goals.isEmpty()) {
                        Text(
                            "No planner tasks yet. Tap \"Add goal\" above to set a study, skill, or exam target.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val todayList = goals.sortedBy { it.completed }.take(3)
                        todayList.forEach { goal ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleGoal(goal) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onToggleGoal(goal) }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        if (goal.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = "Toggle goal",
                                        tint = if (goal.completed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = goal.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textDecoration = if (goal.completed) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = "${goal.category} • Due ${goal.dueDate.ifBlank { "Flexible" }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        TextButton(
                            onClick = { onNavigateToTarget("PLANNER") },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Open full Planner (${goals.size}) →")
                        }
                    }
                }
            }
        }

        // 3. Next steps for you
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Next steps for you", style = MaterialTheme.typography.titleMedium)
                    nextSteps.forEach { step ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToTarget(step.actionTarget) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(step.title, style = MaterialTheme.typography.titleSmall)
                                    Text(step.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = step.title)
                            }
                        }
                    }
                }
            }
        }

        // 4. Skills to build now (top 5)
        item {
            val doneTop = topSkills.count { it.id in studentState.completedSkillIds }
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Skills to build now (Top 5)", style = MaterialTheme.typography.titleMedium)
                        Text("$doneTop / ${topSkills.size} done", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    LinearProgressIndicator(
                        progress = { if (topSkills.isEmpty()) 0f else doneTop.toFloat() / topSkills.size },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    topSkills.forEach { skill ->
                        val checked = skill.id in studentState.completedSkillIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleSkill(skill.id) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = "Toggle skill",
                                tint = if (checked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(skill.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text("${skill.field} • ${skill.level.label}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    TextButton(
                        onClick = { onNavigateToTarget("CAREERS") },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Explore all skills & courses →")
                    }
                }
            }
        }

        // 5. Exams for you (top 5)
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Exams for you (Top 5)", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { onNavigateToTarget("EXAMS") }) {
                            Text("All exams →")
                        }
                    }
                    topExams.forEach { exam ->
                        val isPrep = exam.id in studentState.preparingExamIds
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigateToTarget("EXAMS") }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exam.name, style = MaterialTheme.typography.titleSmall)
                                    Text(exam.timing, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                AssistChip(
                                    onClick = { onToggleExam(exam.id) },
                                    label = { Text(if (isPrep) "Preparing ✓" else "Track") }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Jobs matching you (Govt & Private)
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Jobs matching you", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { onNavigateToTarget("CAREERS") }) {
                            Text("Careers →")
                        }
                    }
                    Text(CareersData.SALARY_DISCLAIMER, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    topJobs.forEach { job ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToTarget("CAREERS") }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.WorkOutline, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(6.dp))
                                        Text(job.role, style = MaterialTheme.typography.titleSmall)
                                    }
                                    Surface(
                                        color = if (job.sector == JobSector.GOVERNMENT) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            job.sector.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(job.salaryRangeLabel, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                Text(job.recruitmentRoute, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        item { FooterDisclaimerCard(strings.footerDisclaimer) }
    }

    if (showQuickGoalDialog) {
        GoalEditorDialog(
            initial = null,
            onDismiss = { showQuickGoalDialog = false },
            onSave = { title, cat, due, rem ->
                onSaveGoal(null, title, cat, due, rem)
                showQuickGoalDialog = false
            }
        )
    }
}

@Composable
private fun ProgressRing(
    progress: Float,
    percentText: String,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f)
    val arcColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier.size(72.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(72.dp)) {
            val strokeWidth = 8.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(percentText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("Plan", style = MaterialTheme.typography.labelSmall)
        }
    }
}
