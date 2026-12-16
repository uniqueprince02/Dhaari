package com.example.ui.screens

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
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DhaariStrings
import com.example.data.Institution
import com.example.data.ReviewDoc
import com.example.ui.components.FooterDisclaimerCard
import com.example.util.dialPhone
import com.example.util.openExternalUrl

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InstitutionDetailScreen(
    strings: DhaariStrings,
    institution: Institution,
    isShortlisted: Boolean,
    isSignedIn: Boolean,
    reviews: List<ReviewDoc>,
    onBack: () -> Unit,
    onToggleShortlist: () -> Unit,
    onAddToPlanner: () -> Unit,
    onAddToExams: (String) -> Unit,
    onSubmitReview: (rating: Int, course: String, year: Int, text: String, pros: String, cons: String) -> Unit,
    onReportReview: (reviewId: String, reason: String) -> Unit
) {
    val context = LocalContext.current
    var sortReviewsNewest by remember { mutableStateOf(true) }
    var showWriteReview by remember { mutableStateOf(false) }
    var reportingReview by remember { mutableStateOf<ReviewDoc?>(null) }

    val sortedReviews = remember(reviews, sortReviewsNewest) {
        if (sortReviewsNewest) reviews.sortedByDescending { it.createdAt?.seconds ?: 0L }
        else reviews.sortedByDescending { it.helpfulCount }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("inst_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = institution.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleShortlist, modifier = Modifier.testTag("inst_detail_shortlist")) {
                    Icon(
                        if (isShortlisted) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Shortlist",
                        tint = if (isShortlisted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Overview Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(50)) {
                                Text(
                                    institution.type.label,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (institution.nirfRank > 0) {
                                Surface(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(50)) {
                                    Text(
                                        "NIRF #${institution.nirfRank}",
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Text(institution.name, style = MaterialTheme.typography.headlineSmall)
                        Text("${institution.boardOrAffiliation} • Est. ${institution.establishedYear}", style = MaterialTheme.typography.bodyMedium)
                        Text("${institution.address}", style = MaterialTheme.typography.bodySmall)
                        Text("Accreditation: ${institution.accreditation}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Source: ${institution.source} • Last updated: ${institution.lastUpdated}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        institution.googleRefRating?.let { gRating ->
                            Text(
                                "Reference rating: $gRating/5 (from Google — verify live)",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(onClick = { openExternalUrl(context, institution.website) }) {
                                Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Website")
                            }
                            OutlinedButton(onClick = { dialPhone(context, institution.phone) }) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Call")
                            }
                            OutlinedButton(
                                onClick = {
                                    val uri = Uri.parse(
                                        "geo:${institution.latitude},${institution.longitude}?q=${institution.latitude},${institution.longitude}(${Uri.encode(institution.name)})"
                                    )
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                    }
                                },
                                modifier = Modifier.testTag("inst_directions_button")
                            ) {
                                Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Directions")
                            }
                        }
                    }
                }
            }

            // Action Buttons: Add to Planner & Add to Exams
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onAddToPlanner,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_to_planner_button")
                    ) {
                        Icon(Icons.Default.AddTask, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.addToPlanner)
                    }
                    OutlinedButton(
                        onClick = {
                            val firstExam = institution.courses.firstOrNull()?.entranceExam ?: "KCET"
                            onAddToExams(firstExam)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_to_exams_button")
                    ) {
                        Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.addToExams)
                    }
                }
            }

            // Courses & Cutoffs
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Courses, Intake & Cut-offs", style = MaterialTheme.typography.titleMedium)
                        institution.courses.forEach { c ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(c.name, style = MaterialTheme.typography.titleSmall)
                                    Text("Duration: ${c.duration} • Intake: ${c.intake}", style = MaterialTheme.typography.bodySmall)
                                    Text("Eligibility: ${c.eligibility}", style = MaterialTheme.typography.bodySmall)
                                    Text("Entrance: ${c.entranceExam} • Trend: ${c.cutoffTrend}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            // Syllabus & Subjects
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Syllabus & Subjects", style = MaterialTheme.typography.titleMedium)
                        institution.syllabusSections.forEach { sec ->
                            Text(sec.groupTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                sec.subjects.forEach { sub ->
                                    AssistChip(onClick = {}, label = { Text(sub) })
                                }
                            }
                        }
                    }
                }
            }

            // Fee Structure
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Fee Structure (Annual)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            strings.feesDisclaimer,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        val fb = institution.feeBreakdown
                        FeeRow("Tuition Fee", "₹${fb.tuitionPerYearInr}")
                        FeeRow("Hostel Fee", if (fb.hostelPerYearInr > 0) "₹${fb.hostelPerYearInr}" else "Not offered / Day scholar")
                        FeeRow("Exam Fee", "₹${fb.examFeePerYearInr}")
                        FeeRow("Other / Lab Fee", "₹${fb.otherFeePerYearInr}")
                        Spacer(Modifier.height(4.dp))
                        Text("Scholarships: ${fb.scholarshipsNote}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Placements, Facilities, Admission Steps
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Outcomes & Placements", style = MaterialTheme.typography.titleMedium)
                        Text(institution.placementsSummary, style = MaterialTheme.typography.bodyMedium)

                        Text("Facilities", style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            institution.facilities.forEach { fac ->
                                AssistChip(onClick = {}, label = { Text(fac) })
                            }
                        }

                        Text("Admission Steps", style = MaterialTheme.typography.titleMedium)
                        institution.admissionSteps.forEachIndexed { idx, step ->
                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Student Reviews Section
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Student Reviews (${sortedReviews.size})", style = MaterialTheme.typography.titleMedium)
                            if (isSignedIn) {
                                OutlinedButton(
                                    onClick = { showWriteReview = true },
                                    modifier = Modifier.testTag("write_review_button")
                                ) {
                                    Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Write Review")
                                }
                            }
                        }

                        if (!isSignedIn) {
                            Text(
                                "Sign in with Google (in More → Settings) to read live student reviews and post your own.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = sortReviewsNewest,
                                    onClick = { sortReviewsNewest = true },
                                    label = { Text("Newest") }
                                )
                                FilterChip(
                                    selected = !sortReviewsNewest,
                                    onClick = { sortReviewsNewest = false },
                                    label = { Text("Most Helpful") }
                                )
                            }
                            if (sortedReviews.isEmpty()) {
                                Text(
                                    "No reviews yet for this campus. Be the first student to share an honest review!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            items(sortedReviews, key = { it.id }) { rev ->
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${rev.authorName} • ${rev.course} (${rev.year})", style = MaterialTheme.typography.titleSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                Text(" ${rev.rating}/5", style = MaterialTheme.typography.labelLarge)
                                IconButton(onClick = { reportingReview = rev }) {
                                    Icon(Icons.Default.Flag, contentDescription = "Report review", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Text(rev.text, style = MaterialTheme.typography.bodyMedium)
                        rev.pros?.takeIf { it.isNotBlank() }?.let {
                            Text("Pros: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                        rev.cons?.takeIf { it.isNotBlank() }?.let {
                            Text("Cons: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            item { FooterDisclaimerCard(strings.footerDisclaimer) }
        }
    }

    if (showWriteReview) {
        WriteReviewDialog(
            onDismiss = { showWriteReview = false },
            onSubmit = { r, c, y, t, p, co ->
                onSubmitReview(r, c, y, t, p, co)
                showWriteReview = false
            }
        )
    }

    reportingReview?.let { target ->
        ReportReviewDialog(
            onDismiss = { reportingReview = null },
            onSubmit = { reason ->
                onReportReview(target.id, reason)
                reportingReview = null
            }
        )
    }
}

@Composable
private fun FeeRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun WriteReviewDialog(
    onDismiss: () -> Unit,
    onSubmit: (rating: Int, course: String, year: Int, text: String, pros: String, cons: String) -> Unit
) {
    var rating by remember { mutableIntStateOf(5) }
    var course by remember { mutableStateOf("") }
    var yearStr by remember { mutableStateOf("2026") }
    var text by remember { mutableStateOf("") }
    var pros by remember { mutableStateOf("") }
    var cons by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Write Student Review") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { s ->
                        FilterChip(
                            selected = rating == s,
                            onClick = { rating = s },
                            label = { Text("$s★") }
                        )
                    }
                }
                OutlinedTextField(value = course, onValueChange = { course = it }, label = { Text("Course / Combination") }, singleLine = true)
                OutlinedTextField(value = yearStr, onValueChange = { yearStr = it }, label = { Text("Year") }, singleLine = true)
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Your experience (min 5 chars)") })
                OutlinedTextField(value = pros, onValueChange = { pros = it }, label = { Text("Pros (optional)") }, singleLine = true)
                OutlinedTextField(value = cons, onValueChange = { cons = it }, label = { Text("Cons (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val y = yearStr.toIntOrNull()?.coerceIn(1990, 2035) ?: 2026
                    onSubmit(rating, course.ifBlank { "General" }, y, text, pros, cons)
                },
                enabled = text.trim().length >= 5
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ReportReviewDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report Review") },
        text = {
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Reason (e.g., spam, fake, abusive)") }
            )
        },
        confirmButton = {
            Button(onClick = { onSubmit(reason.ifBlank { "Suspicious / fake review" }) }) {
                Text("Submit Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CompareInstitutionsScreen(
    strings: DhaariStrings,
    shortlisted: List<Institution>,
    onBack: () -> Unit,
    onRemove: (String) -> Unit,
    onOpenDetail: (Institution) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("compare_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    "Shortlist & Side-by-Side Compare (${shortlisted.size}/10)",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        if (shortlisted.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No colleges shortlisted yet", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Tap the bookmark icon on up to 10 institutions in Discover to compare fees, ratings, NIRF rank, and hostel facilities side by side.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        strings.feesDisclaimer,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        shortlisted.forEach { inst ->
                            Card(
                                modifier = Modifier.width(240.dp),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(inst.name, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                    Text("${inst.city}, ${inst.state}", style = MaterialTheme.typography.bodySmall)
                                    CompareRowLine("Type", inst.type.label)
                                    CompareRowLine("Level", inst.levels.joinToString { it.label })
                                    CompareRowLine("Approx. Fee", "₹${inst.minFeeInr}–₹${inst.maxFeeInr}")
                                    CompareRowLine("Rating", "${inst.rating}/5")
                                    CompareRowLine("NIRF", if (inst.nirfRank > 0) "#${inst.nirfRank}" else "—")
                                    CompareRowLine("Hostel", if (inst.hostelAvailable) "Yes" else "No")
                                    CompareRowLine("Medium", inst.medium)
                                    CompareRowLine("Top", inst.topCourses.take(2).joinToString())
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = { onOpenDetail(inst) }, modifier = Modifier.weight(1f)) {
                                            Text("Open")
                                        }
                                        TextButton(onClick = { onRemove(inst.id) }) {
                                            Text("Remove")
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
    }
}

@Composable
private fun CompareRowLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}
