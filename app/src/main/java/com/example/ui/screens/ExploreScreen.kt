package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BoardType
import com.example.data.DhaariStrings
import com.example.data.ExploreData
import com.example.data.ExplorePath
import com.example.data.InstitutionLevel
import com.example.data.LocalStudentState
import com.example.data.RouteType
import com.example.ui.components.FooterDisclaimerCard
import com.example.ui.components.HeroRoadmapBanner
import com.example.ui.components.RoadmapTimelineView

private enum class ExploreStep { BOARD, ROUTE, STREAM, DETAIL }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    strings: DhaariStrings,
    studentState: LocalStudentState,
    onToggleBookmark: (String) -> Unit,
    onToggleSkill: (String) -> Unit,
    onFindColleges: (InstitutionLevel, String) -> Unit
) {
    var selectedBoard by remember(studentState.board) {
        mutableStateOf(
            BoardType.entries.firstOrNull { it.id == studentState.board } ?: BoardType.SSLC
        )
    }
    var selectedRoute by remember { mutableStateOf<RouteType?>(null) }
    var selectedPath by remember { mutableStateOf<ExplorePath?>(null) }
    var showBookmarksOnly by remember { mutableStateOf(false) }

    val currentStep = when {
        selectedPath != null -> ExploreStep.DETAIL
        selectedRoute != null -> ExploreStep.STREAM
        else -> ExploreStep.BOARD
    }

    BackHandler(enabled = currentStep != ExploreStep.BOARD) {
        when (currentStep) {
            ExploreStep.DETAIL -> selectedPath = null
            ExploreStep.STREAM -> selectedRoute = null
            ExploreStep.ROUTE -> selectedRoute = null
            ExploreStep.BOARD -> {}
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Breadcrumb + Back Header
        if (currentStep != ExploreStep.BOARD || showBookmarksOnly) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (showBookmarksOnly && selectedPath == null) {
                                showBookmarksOnly = false
                            } else if (selectedPath != null) {
                                selectedPath = null
                            } else if (selectedRoute != null) {
                                selectedRoute = null
                            }
                        },
                        modifier = Modifier.testTag("explore_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    val crumb = buildList {
                        add(selectedBoard.id)
                        selectedRoute?.let { add(it.id) }
                        selectedPath?.let { add(it.title.substringBefore(" (")) }
                    }.joinToString(" › ")
                    Text(
                        text = if (showBookmarksOnly && selectedPath == null) "Bookmarked Paths" else crumb,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedRoute != null || selectedPath != null) {
                        TextButton(onClick = {
                            selectedPath = null
                            selectedRoute = null
                            showBookmarksOnly = false
                        }) {
                            Text("Reset")
                        }
                    }
                }
            }
        }

        AnimatedContent(targetState = currentStep, label = "explore_transition") { step ->
            if (showBookmarksOnly && step != ExploreStep.DETAIL) {
                val bookmarked = ExploreData.paths.filter { it.id in studentState.bookmarkedPathIds }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (bookmarked.isEmpty()) {
                        item {
                            EmptyExploreCard("No bookmarked paths yet. Tap the bookmark icon on any course guide to save it here.")
                        }
                    } else {
                        items(bookmarked, key = { it.id }) { path ->
                            PathSummaryCard(
                                path = path,
                                isBookmarked = true,
                                completedCount = path.skills.count { it.id in studentState.completedSkillIds },
                                onBookmark = { onToggleBookmark(path.id) },
                                onClick = {
                                    selectedRoute = path.route
                                    selectedPath = path
                                }
                            )
                        }
                    }
                    item { FooterDisclaimerCard(strings.footerDisclaimer) }
                }
            } else {
                when (step) {
                    ExploreStep.BOARD, ExploreStep.ROUTE -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item { HeroRoadmapBanner() }

                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.chooseBoard,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    TextButton(
                                        onClick = { showBookmarksOnly = true },
                                        modifier = Modifier.testTag("explore_bookmarks_button")
                                    ) {
                                        Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Saved (${studentState.bookmarkedPathIds.size})")
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    BoardType.entries.forEach { b ->
                                        FilterChip(
                                            selected = selectedBoard == b,
                                            onClick = { selectedBoard = b },
                                            label = {
                                                Text(if (studentState.language == "kn") b.labelKn else b.labelEn)
                                            },
                                            modifier = Modifier.testTag("explore_board_${b.id}")
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = selectedBoard.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            item {
                                Text(
                                    text = strings.chooseRoute,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            items(RouteType.entries, key = { it.id }) { route ->
                                val count = ExploreData.paths.count { it.route == route }
                                RouteOptionCard(
                                    route = route,
                                    kannada = studentState.language == "kn",
                                    streamCount = count,
                                    onClick = { selectedRoute = route }
                                )
                            }

                            item { FooterDisclaimerCard(strings.footerDisclaimer) }
                        }
                    }

                    ExploreStep.STREAM -> {
                        val route = selectedRoute ?: RouteType.PUC
                        val list = ExploreData.paths.filter { it.route == route }
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Text(
                                    text = strings.chooseStream,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = "${route.titleEn} • ${route.duration}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(list, key = { it.id }) { path ->
                                PathSummaryCard(
                                    path = path,
                                    isBookmarked = path.id in studentState.bookmarkedPathIds,
                                    completedCount = path.skills.count { it.id in studentState.completedSkillIds },
                                    onBookmark = { onToggleBookmark(path.id) },
                                    onClick = { selectedPath = path }
                                )
                            }
                            item { FooterDisclaimerCard(strings.footerDisclaimer) }
                        }
                    }

                    ExploreStep.DETAIL -> {
                        val path = selectedPath ?: ExploreData.paths.first()
                        ExploreDetailContent(
                            strings = strings,
                            path = path,
                            board = selectedBoard,
                            isBookmarked = path.id in studentState.bookmarkedPathIds,
                            completedSkillIds = studentState.completedSkillIds,
                            onToggleBookmark = { onToggleBookmark(path.id) },
                            onToggleSkill = onToggleSkill,
                            onFindColleges = {
                                val level = when (path.route) {
                                    RouteType.PUC -> InstitutionLevel.PUC
                                    RouteType.DIPLOMA -> InstitutionLevel.DIPLOMA
                                    RouteType.ITI -> InstitutionLevel.ITI
                                }
                                onFindColleges(level, path.discoverStreamTag)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteOptionCard(
    route: RouteType,
    kannada: Boolean,
    streamCount: Int,
    onClick: () -> Unit
) {
    val icon = when (route) {
        RouteType.PUC -> Icons.Default.MenuBook
        RouteType.DIPLOMA -> Icons.Default.School
        RouteType.ITI -> Icons.Default.Build
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("route_card_${route.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (kannada) route.titleKn else route.titleEn,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${route.duration} • $streamCount options",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = route.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open ${route.id}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PathSummaryCard(
    path: ExplorePath,
    isBookmarked: Boolean,
    completedCount: Int,
    onBookmark: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("path_card_${path.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${path.category} • ${path.duration}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(path.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        path.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onBookmark,
                    modifier = Modifier.testTag("bookmark_path_${path.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark path",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (path.lateralEntryHighlight != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = path.lateralEntryHighlight,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Skills checklist: $completedCount/${path.skills.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "View Roadmap →",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExploreDetailContent(
    strings: DhaariStrings,
    path: ExplorePath,
    board: BoardType,
    isBookmarked: Boolean,
    completedSkillIds: Set<String>,
    onToggleBookmark: () -> Unit,
    onToggleSkill: (String) -> Unit,
    onFindColleges: () -> Unit
) {
    val doneSkills = path.skills.count { it.id in completedSkillIds }
    val progress = if (path.skills.isEmpty()) 0f else doneSkills.toFloat() / path.skills.size

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${board.id} → ${path.route.id} • ${path.duration}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = path.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = path.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(onClick = onToggleBookmark) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Eligibility: ${path.eligibility}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        if (path.lateralEntryHighlight != null) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Text(
                        text = path.lateralEntryHighlight,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        item {
            Button(
                onClick = onFindColleges,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("colleges_offering_this_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.collegesOfferingThis)
            }
        }

        // Visual Timeline
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Visual Roadmap Timeline", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    RoadmapTimelineView(steps = path.timeline)
                }
            }
        }

        // Skills Checklist with Progress Bar
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Skills Checklist", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "$doneSkills / ${path.skills.size} done",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(Modifier.height(10.dp))
                    path.skills.forEach { skill ->
                        val checked = skill.id in completedSkillIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleSkill(skill.id) }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                .testTag("skill_item_${skill.id}"),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = if (checked) "Completed" else "Mark skill completed",
                                tint = if (checked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = skill.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium
                                )
                                Text(
                                    text = skill.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Entrance Exams, Higher Education, Careers
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Entrance Exams", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        path.entranceExams.forEach { exam ->
                            AssistChip(onClick = {}, label = { Text(exam) })
                        }
                    }

                    Text("Higher Education Options", style = MaterialTheme.typography.titleMedium)
                    path.higherEducationOptions.forEach { opt ->
                        Text("• $opt", style = MaterialTheme.typography.bodyMedium)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkOutline, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text("Career Options", style = MaterialTheme.typography.titleMedium)
                    }
                    path.careerOptions.forEach { career ->
                        Text("• $career", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item { FooterDisclaimerCard(strings.footerDisclaimer) }
    }
}

@Composable
private fun EmptyExploreCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(20.dp)
        )
    }
}
