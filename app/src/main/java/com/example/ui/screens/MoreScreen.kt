package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.DhaariStrings
import com.example.data.ExamsAndResourcesData
import com.example.data.ExploreData
import com.example.data.Institution
import com.example.data.LocalGoalItem
import com.example.data.LocalStudentState
import com.example.data.ReviewDoc
import com.example.data.ReviewReportDoc
import com.example.data.RouteType
import com.example.firebase.GoogleSignInButton
import com.example.firebase.signOutGoogle
import com.example.ui.components.FooterDisclaimerCard
import com.example.util.openExternalUrl
import kotlinx.coroutines.launch

@Composable
fun MoreScreen(
    strings: DhaariStrings,
    studentState: LocalStudentState,
    goals: List<LocalGoalItem>,
    institutions: List<Institution>,
    isSignedIn: Boolean,
    userEmail: String?,
    isAdmin: Boolean,
    adminReviews: List<ReviewDoc>,
    adminReports: List<ReviewReportDoc>,
    onToggleDocChecked: (String) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetThemeMode: (String) -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onResetData: () -> Unit,
    onSeedInstitutions: () -> Unit,
    onUpdateInstitutionFees: (id: String, min: Int, max: Int, source: String) -> Unit,
    onModerateReview: (reviewId: String, status: String) -> Unit,
    onShowMessage: (String) -> Unit,
    onJumpToExplore: () -> Unit
) {
    val tabs = remember(isAdmin) {
        buildList {
            add(strings.resourcesTab)
            add(strings.progressTab)
            add(strings.settingsTab)
            if (isAdmin) add(strings.adminTab)
        }
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    val safeTab = selectedTab.coerceIn(0, tabs.lastIndex)

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = safeTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = safeTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("more_tab_$idx")
                )
            }
        }

        when (safeTab) {
            0 -> ResourcesSubTab(
                strings = strings,
                checkedDocIds = studentState.checkedDocIds,
                onToggleDoc = onToggleDocChecked,
                onJumpToExplore = onJumpToExplore
            )
            1 -> ProgressSubTab(
                strings = strings,
                studentState = studentState,
                goals = goals
            )
            2 -> SettingsSubTab(
                strings = strings,
                studentState = studentState,
                isSignedIn = isSignedIn,
                userEmail = userEmail,
                onSetLanguage = onSetLanguage,
                onSetThemeMode = onSetThemeMode,
                onExportJson = onExportJson,
                onImportJson = onImportJson,
                onResetData = onResetData,
                onShowMessage = onShowMessage
            )
            3 -> AdminSubTab(
                strings = strings,
                institutions = institutions,
                reviews = adminReviews,
                reports = adminReports,
                onSeedInstitutions = onSeedInstitutions,
                onUpdateInstitutionFees = onUpdateInstitutionFees,
                onModerateReview = onModerateReview
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResourcesSubTab(
    strings: DhaariStrings,
    checkedDocIds: Set<String>,
    onToggleDoc: (String) -> Unit,
    onJumpToExplore: () -> Unit
) {
    val context = LocalContext.current
    var careerQuery by remember { mutableStateOf("") }
    val quizAnswers = remember { mutableStateMapOf<Int, Int>() }
    var showQuizResult by remember { mutableStateOf(false) }

    val filteredCareers = remember(careerQuery) {
        val q = careerQuery.trim().lowercase()
        if (q.isEmpty()) ExamsAndResourcesData.careers
        else ExamsAndResourcesData.careers.filter {
            it.title.lowercase().contains(q) ||
                it.requiredCourse.lowercase().contains(q) ||
                it.keySkills.any { s -> s.lowercase().contains(q) }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 5-Question "How to choose" Quiz
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("5-Question \"How to Choose\" Quiz", style = MaterialTheme.typography.titleMedium)
                    Text("Not sure between PUC, Diploma & ITI? Answer 5 quick questions:", style = MaterialTheme.typography.bodySmall)

                    ExamsAndResourcesData.quizQuestions.forEach { q ->
                        Text("${q.id}. ${q.question}", style = MaterialTheme.typography.titleSmall)
                        q.options.forEachIndexed { idx, opt ->
                            val selected = quizAnswers[q.id] == idx
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { quizAnswers[q.id] = idx }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (selected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(opt.label, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Button(
                        onClick = { showQuizResult = true },
                        enabled = quizAnswers.size == ExamsAndResourcesData.quizQuestions.size,
                        modifier = Modifier.fillMaxWidth().testTag("quiz_submit_button")
                    ) {
                        Text("See Suggested Path")
                    }

                    if (showQuizResult && quizAnswers.size == ExamsAndResourcesData.quizQuestions.size) {
                        var puc = 0; var dip = 0; var iti = 0
                        ExamsAndResourcesData.quizQuestions.forEach { q ->
                            val opt = q.options[quizAnswers[q.id] ?: 0]
                            puc += opt.pucScore; dip += opt.diplomaScore; iti += opt.itiScore
                        }
                        val (recTitle, reason) = when {
                            puc >= dip && puc >= iti -> "Recommended: PUC (11th–12th)" to "Your answers align best with degree/competitive exam tracks (KCET, NEET, JEE, CA, CLAT)."
                            dip >= iti -> "Recommended: 3-Year Polytechnic Diploma" to "You prefer practical engineering with a job backup after 3 years AND direct 2nd-year B.E. entry via DCET."
                            else -> "Recommended: 1–2 Year ITI Trade + Apprenticeship" to "You thrive in hands-on workshops and want fast, low-cost earning readiness via NAPS apprenticeships."
                        }
                        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(14.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(recTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text(reason, style = MaterialTheme.typography.bodySmall)
                                OutlinedButton(onClick = onJumpToExplore) {
                                    Text("Explore Roadmaps →")
                                }
                            }
                        }
                    }
                }
            }
        }

        // PUC vs Diploma vs ITI Comparison Table
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PUC vs Diploma vs ITI Comparison", style = MaterialTheme.typography.titleMedium)
                    ExamsAndResourcesData.comparisonTable.forEach { row ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(row.criterion, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text("PUC: ${row.puc}", style = MaterialTheme.typography.bodySmall)
                                Text("Diploma: ${row.diploma}", style = MaterialTheme.typography.bodySmall)
                                Text("ITI: ${row.iti}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        // Scholarships
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Scholarships (India & Karnataka)", style = MaterialTheme.typography.titleMedium)
                    ExamsAndResourcesData.scholarships.forEach { sch ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(sch.name, style = MaterialTheme.typography.titleSmall)
                                Text(sch.provider, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text("Eligibility: ${sch.eligibility}", style = MaterialTheme.typography.bodySmall)
                                Text("Benefit: ${sch.benefit}", style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = { openExternalUrl(context, sch.officialUrl) }) {
                                    Text("Official Portal")
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Free Learning Platforms
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Free Learning Platforms", style = MaterialTheme.typography.titleMedium)
                    ExamsAndResourcesData.freeLearning.forEach { lp ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openExternalUrl(context, lp.officialUrl) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lp.name, style = MaterialTheme.typography.titleSmall)
                                Text(lp.focus, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Default.OpenInNew, contentDescription = "Open ${lp.name}", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Tickable Documents Checklist
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Admission Documents Checklist (${checkedDocIds.size}/${ExamsAndResourcesData.documentChecklist.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    ExamsAndResourcesData.documentChecklist.forEach { doc ->
                        val checked = doc.id in checkedDocIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleDoc(doc.id) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (checked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(doc.title, style = MaterialTheme.typography.titleSmall)
                                Text(doc.whyNeeded, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Searchable Career Explorer
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Career Explorer", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = careerQuery,
                        onValueChange = { careerQuery = it },
                        placeholder = { Text("Search career, course or skill...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    filteredCareers.forEach { car ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(car.title, style = MaterialTheme.typography.titleSmall)
                                Text("Required: ${car.requiredCourse}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    car.keySkills.forEach { s -> AssistChip(onClick = {}, label = { Text(s) }) }
                                }
                                Text("Growth: ${car.growthPath}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        item { FooterDisclaimerCard(strings.footerDisclaimer) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProgressSubTab(
    strings: DhaariStrings,
    studentState: LocalStudentState,
    goals: List<LocalGoalItem>
) {
    val completedGoals = goals.count { it.completed }
    val skillsDone = studentState.completedSkillIds.size
    val examsCount = studentState.preparingExamIds.size

    val startedPaths = remember(studentState.completedSkillIds, studentState.bookmarkedPathIds) {
        ExploreData.paths.filter { p ->
            p.id in studentState.bookmarkedPathIds || p.skills.any { it.id in studentState.completedSkillIds }
        }
    }

    val badges = listOf(
        "First Skill" to (skillsDone >= 1),
        "7-Day Streak" to (studentState.streakDays >= 7),
        "10 Skills Done" to (skillsDone >= 10),
        "Path Explorer" to (studentState.bookmarkedPathIds.isNotEmpty()),
        "Exam Ready" to (examsCount >= 1)
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryStatCard("Skills", "$skillsDone", Modifier.weight(1f))
                SummaryStatCard("Goals Done", "$completedGoals/${goals.size}", Modifier.weight(1f))
                SummaryStatCard("Exams", "$examsCount", Modifier.weight(1f))
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Badges", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        badges.forEach { (title, unlocked) ->
                            Surface(
                                color = if (unlocked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = if (unlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (unlocked) title else "$title (Locked)",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Paths Started", style = MaterialTheme.typography.titleMedium)
                    if (startedPaths.isEmpty()) {
                        Text(
                            "Bookmark a path or tick a skill in Explore to track your progress here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        startedPaths.forEach { path ->
                            val done = path.skills.count { it.id in studentState.completedSkillIds }
                            val prog = if (path.skills.isEmpty()) 0f else done.toFloat() / path.skills.size
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(path.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Text("$done/${path.skills.size}", style = MaterialTheme.typography.labelMedium)
                                }
                                LinearProgressIndicator(
                                    progress = { prog },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }
        }

        item { FooterDisclaimerCard(strings.footerDisclaimer) }
    }
}

@Composable
private fun SummaryStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsSubTab(
    strings: DhaariStrings,
    studentState: LocalStudentState,
    isSignedIn: Boolean,
    userEmail: String?,
    onSetLanguage: (String) -> Unit,
    onSetThemeMode: (String) -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onResetData: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onExportJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray())
                }
                onShowMessage("Backup exported to JSON")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (!content.isNullOrBlank()) onImportJson(content)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Account & Cloud Sync", style = MaterialTheme.typography.titleMedium)
                    if (isSignedIn) {
                        Text("Signed in as ${userEmail ?: "Google User"}", style = MaterialTheme.typography.bodyMedium)
                        OutlinedButton(
                            onClick = {
                                signOutGoogle(credentialManager, scope) {
                                    onShowMessage("Signed out. Switched to Guest Mode.")
                                }
                            },
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Text("Sign Out")
                        }
                    } else {
                        Text("Guest Mode active. Sign in with Google to sync progress and write college reviews.", style = MaterialTheme.typography.bodySmall)
                        GoogleSignInButton(
                            label = strings.signInGoogleSync,
                            onAuthSuccess = { onShowMessage("Signed in & synced!") },
                            onAuthError = onShowMessage
                        )
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Language / ಭಾಷೆ", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = studentState.language == "en",
                            onClick = { onSetLanguage("en") },
                            label = { Text("English") }
                        )
                        FilterChip(
                            selected = studentState.language == "kn",
                            onClick = { onSetLanguage("kn") },
                            label = { Text("ಕನ್ನಡ (Kannada)") }
                        )
                    }

                    Text("Theme", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SYSTEM" to "Auto", "LIGHT" to "Light", "DARK" to "Dark").forEach { (id, label) ->
                            FilterChip(
                                selected = studentState.themeMode == id,
                                onClick = { onSetThemeMode(id) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Backup & Reset", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { exportLauncher.launch("dhaari_backup.json") },
                            modifier = Modifier.weight(1f).testTag("export_json_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Export JSON")
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json")) },
                            modifier = Modifier.weight(1f).testTag("import_json_button")
                        ) {
                            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Import JSON")
                        }
                    }
                    Button(
                        onClick = { showResetConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().testTag("reset_data_button")
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reset Local Data")
                    }
                }
            }
        }

        item { FooterDisclaimerCard(strings.footerDisclaimer) }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Dhaari Data?") },
            text = { Text("This clears local goals, skills checklist, bookmarks, and onboarding profile on this device.") },
            confirmButton = {
                Button(onClick = {
                    onResetData()
                    showResetConfirm = false
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdminSubTab(
    strings: DhaariStrings,
    institutions: List<Institution>,
    reviews: List<ReviewDoc>,
    reports: List<ReviewReportDoc>,
    onSeedInstitutions: () -> Unit,
    onUpdateInstitutionFees: (id: String, min: Int, max: Int, source: String) -> Unit,
    onModerateReview: (reviewId: String, status: String) -> Unit
) {
    var selectedInstId by remember { mutableStateOf(institutions.firstOrNull()?.id ?: "") }
    var minFeeText by remember { mutableStateOf("4500") }
    var maxFeeText by remember { mutableStateOf("8000") }
    var sourceText by remember { mutableStateOf("KEA / DTE Karnataka") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Admin Console", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("Seed verified sample Karnataka & India records into Firestore or update institution details.", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = onSeedInstitutions, modifier = Modifier.fillMaxWidth()) {
                        Text("Seed ${institutions.size} Sample Institutions to Firestore")
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Correct Institution Fee & Source", style = MaterialTheme.typography.titleMedium)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        institutions.take(8).forEach { inst ->
                            FilterChip(
                                selected = selectedInstId == inst.id,
                                onClick = {
                                    selectedInstId = inst.id
                                    minFeeText = inst.minFeeInr.toString()
                                    maxFeeText = inst.maxFeeInr.toString()
                                    sourceText = inst.source
                                },
                                label = { Text(inst.name.take(18)) }
                            )
                        }
                    }
                    OutlinedTextField(value = minFeeText, onValueChange = { minFeeText = it }, label = { Text("Min Fee (INR)") }, singleLine = true)
                    OutlinedTextField(value = maxFeeText, onValueChange = { maxFeeText = it }, label = { Text("Max Fee (INR)") }, singleLine = true)
                    OutlinedTextField(value = sourceText, onValueChange = { sourceText = it }, label = { Text("Official Source") }, singleLine = true)
                    Button(
                        onClick = {
                            onUpdateInstitutionFees(
                                selectedInstId,
                                minFeeText.toIntOrNull() ?: 0,
                                maxFeeText.toIntOrNull() ?: 0,
                                sourceText
                            )
                        },
                        enabled = selectedInstId.isNotBlank()
                    ) {
                        Text("Update Institution")
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Moderate Reviews (${reviews.size}) • Reports (${reports.size})", style = MaterialTheme.typography.titleMedium)
                    if (reviews.isEmpty()) {
                        Text("No student reviews submitted yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        reviews.forEach { rev ->
                            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${rev.authorName} on ${rev.institutionId} • ${rev.status}", style = MaterialTheme.typography.titleSmall)
                                    Text(rev.text, style = MaterialTheme.typography.bodySmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onModerateReview(rev.id, "APPROVED") }) { Text("Approve") }
                                        OutlinedButton(onClick = { onModerateReview(rev.id, "REMOVED") }) { Text("Remove") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { FooterDisclaimerCard(strings.footerDisclaimer) }
    }
}
