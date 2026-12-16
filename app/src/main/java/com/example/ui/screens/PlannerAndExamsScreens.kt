package com.example.ui.screens

import android.Manifest
import android.os.Build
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.DhaariStrings
import com.example.data.ExamsAndResourcesData
import com.example.data.LocalGoalItem
import com.example.ui.components.FooterDisclaimerCard
import com.example.util.ReminderNotifier
import com.example.util.openExternalUrl

private val goalCategories = listOf(
    "STUDY" to "Study",
    "EXAM_PREP" to "Exam prep",
    "SKILL" to "Skill",
    "PROJECT" to "Project",
    "APPLICATION" to "Application"
)

@Composable
fun PlannerScreen(
    strings: DhaariStrings,
    goals: List<LocalGoalItem>,
    streakDays: Int,
    onSaveGoal: (id: String?, title: String, category: String, dueDate: String, reminder: Boolean) -> Unit,
    onToggleGoal: (LocalGoalItem) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("ALL") }
    var editingGoal by remember { mutableStateOf<LocalGoalItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission handled gracefully */ }

    val completedCount = goals.count { it.completed }
    val progress = if (goals.isEmpty()) 0f else completedCount.toFloat() / goals.size
    val filtered = remember(goals, selectedCategory) {
        if (selectedCategory == "ALL") goals else goals.filter { it.category == selectedCategory }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingGoal = null
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("planner_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Weekly Progress", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "$completedCount / ${goals.size} goals",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(0.75f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Streak", style = MaterialTheme.typography.labelMedium)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("$streakDays days", style = MaterialTheme.typography.titleLarge)
                            Text("Keep going!", style = MaterialTheme.typography.bodySmall)
                        }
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
                    FilterChip(
                        selected = selectedCategory == "ALL",
                        onClick = { selectedCategory = "ALL" },
                        label = { Text("All (${goals.size})") }
                    )
                    goalCategories.forEach { (id, label) ->
                        FilterChip(
                            selected = selectedCategory == id,
                            onClick = { selectedCategory = id },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("No goals in your planner yet", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Tap + to add study tasks, KCET/DCET practice targets, projects, or college applications.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { goal ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleGoal(goal) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onToggleGoal(goal) },
                                modifier = Modifier.testTag("toggle_goal_${goal.id}")
                            ) {
                                Icon(
                                    imageVector = if (goal.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = "Toggle completion",
                                    tint = if (goal.completed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = goal.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    textDecoration = if (goal.completed) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val catLabel = goalCategories.find { it.first == goal.category }?.second ?: goal.category
                                    Text(
                                        text = "$catLabel • Due: ${goal.dueDate.ifBlank { "Flexible" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (goal.reminderEnabled) {
                                        Icon(
                                            Icons.Default.NotificationsActive,
                                            contentDescription = "Reminder on",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = {
                                editingGoal = goal
                                showAddDialog = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit goal", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDeleteGoal(goal.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete goal", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            item { FooterDisclaimerCard(strings.footerDisclaimer) }
        }
    }

    if (showAddDialog) {
        GoalEditorDialog(
            initial = editingGoal,
            onDismiss = { showAddDialog = false },
            onSave = { title, cat, due, rem ->
                if (rem) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    ReminderNotifier.showGoalReminderSetNotification(context, title, due)
                }
                onSaveGoal(editingGoal?.id, title, cat, due, rem)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalEditorDialog(
    initial: LocalGoalItem?,
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, dueDate: String, reminder: Boolean) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "STUDY") }
    var dueDate by remember { mutableStateOf(initial?.dueDate ?: "2026-12-31") }
    var reminder by remember { mutableStateOf(initial?.reminderEnabled ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Planner Goal" else "Edit Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal title") },
                    placeholder = { Text("e.g. Finish NCERT Physics Ch. 1") },
                    singleLine = true,
                    modifier = Modifier.testTag("goal_title_input")
                )
                Text("Category", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    goalCategories.forEach { (id, label) ->
                        FilterChip(
                            selected = category == id,
                            onClick = { category = id },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due date (YYYY-MM-DD)") },
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Notification Reminder", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, category, dueDate, reminder) },
                enabled = title.trim().isNotEmpty(),
                modifier = Modifier.testTag("save_goal_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ExamsScreen(
    strings: DhaariStrings,
    preparingExamIds: Set<String>,
    onTogglePreparing: (String) -> Unit
) {
    val context = LocalContext.current
    val routes = listOf("All", "Govt Jobs", "PUC Science", "PUC Commerce/Arts", "Diploma", "ITI", "Graduates")
    var selectedRoute by remember { mutableStateOf("All") }

    val filteredExams = remember(selectedRoute) {
        when (selectedRoute) {
            "All" -> ExamsAndResourcesData.exams
            "Govt Jobs" -> ExamsAndResourcesData.exams.filter { "GOVERNMENT_JOB" in it.goalTags }
            else -> ExamsAndResourcesData.exams.filter { selectedRoute in it.routeTags }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "${strings.datesDisclaimer} Preparing: ${preparingExamIds.size} exams.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                routes.forEach { r ->
                    FilterChip(
                        selected = selectedRoute == r,
                        onClick = { selectedRoute = r },
                        label = { Text(r) },
                        modifier = Modifier.testTag("exam_filter_$r")
                    )
                }
            }
        }

        items(filteredExams, key = { it.id }) { exam ->
            val preparing = exam.id in preparingExamIds
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exam.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${exam.timing} • ${exam.routeTags.joinToString()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("I'm preparing", style = MaterialTheme.typography.labelSmall)
                            Switch(
                                checked = preparing,
                                onCheckedChange = { onTogglePreparing(exam.id) },
                                modifier = Modifier.testTag("exam_toggle_${exam.id}")
                            )
                        }
                    }

                    Text("Who it is for: ${exam.whoIsItFor}", style = MaterialTheme.typography.bodySmall)
                    Text("Eligibility: ${exam.eligibility}", style = MaterialTheme.typography.bodySmall)
                    Text("Syllabus: ${exam.syllabusOverview}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        exam.highlights,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { openExternalUrl(context, exam.officialUrl) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Official Portal")
                    }
                }
            }
        }

        item { FooterDisclaimerCard(strings.footerDisclaimer) }
    }
}
