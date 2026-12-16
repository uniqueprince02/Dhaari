package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DhaariStrings
import com.example.data.Institution
import com.example.data.LocalStudentState
import com.example.ui.components.DhaariBrandMark
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoPrimary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    strings: DhaariStrings,
    onFinished: () -> Unit
) {
    val scale = remember { Animatable(0.82f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = tween(480))
        alpha.animateTo(1f, animationSpec = tween(350))
        delay(650)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(IndigoPrimary, IndigoDeep)
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value.coerceAtLeast(0.4f))
                .padding(24.dp)
        ) {
            DhaariBrandMark(size = 88.dp)
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Dhaari • ದಾರಿ",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.titleMedium,
                color = AmberAccent,
                textAlign = TextAlign.Center
            )
        }
    }
}

val STAGE_OPTIONS = listOf(
    "8th", "9th", "10th", "1st PUC", "2nd PUC",
    "Diploma Year 1", "Diploma Year 2", "Diploma Year 3",
    "ITI Year 1", "ITI Year 2",
    "Degree Year 1–4", "Post-graduation", "Working", "Other"
)

val BOARD_UNI_OPTIONS = listOf("State", "CBSE", "ICSE", "VTU", "Other")

val COURSE_SUGGESTIONS = listOf(
    "10th General", "PCMB", "PCMC", "PCME", "Commerce", "Arts",
    "Diploma EEE", "Diploma CSE", "Diploma Mechanical", "Diploma ECE",
    "ITI Electrician", "ITI Fitter", "BE CSE", "BE EEE", "B.Com", "BCA"
)

val INTEREST_OPTIONS = listOf(
    "tech" to "Tech & Software",
    "electrical" to "Electrical / EV",
    "mechanical" to "Mechanical",
    "medical" to "Medical & Bio",
    "finance" to "Finance & CA",
    "teaching" to "Teaching",
    "defence" to "Defence",
    "design" to "Design",
    "business" to "Business",
    "others" to "Others"
)

val CAREER_GOAL_OPTIONS = listOf(
    "GOVERNMENT_JOB" to "Government Job",
    "PRIVATE_JOB" to "Private Job",
    "HIGHER_STUDIES" to "Higher Studies",
    "BUSINESS" to "Business",
    "NOT_SURE" to "Not Sure"
)

val PASSION_CHOICE_OPTIONS = listOf(
    "police_ips" to "Police / IPS / PSI",
    "ias_admin" to "IAS / KAS Officer",
    "forest_ifs" to "Forest Officer (IFS)",
    "engineer" to "Engineer",
    "doctor" to "Doctor",
    "fashion_designer" to "Fashion Designer",
    "businessman" to "Businessman",
    "teacher_professor" to "Teacher / Professor",
    "defence" to "Army / Navy / Air Force",
    "lawyer" to "Advocate / Judge",
    "finance_ca" to "CA / Banking"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    strings: DhaariStrings,
    initialState: LocalStudentState,
    institutions: List<Institution>,
    onToggleLanguage: (String) -> Unit,
    onCompleteOnboarding: (LocalStudentState) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }

    // Step 1: About you
    var name by remember { mutableStateOf(initialState.name) }
    var dob by remember { mutableStateOf(initialState.dob) }
    var gender by remember { mutableStateOf(initialState.gender) }
    var state by remember { mutableStateOf(initialState.state.ifBlank { "Karnataka" }) }
    var city by remember { mutableStateOf(initialState.city.ifBlank { "Bengaluru" }) }

    // Step 2: Current education
    var currentStage by remember { mutableStateOf(initialState.currentStage.ifBlank { "10th" }) }
    var boardOrUni by remember { mutableStateOf(initialState.boardOrUniversity.ifBlank { "State" }) }
    var courseOrStream by remember { mutableStateOf(initialState.courseOrStream) }
    var institutionName by remember { mutableStateOf(initialState.institutionName) }
    var passingYear by remember { mutableStateOf(initialState.passingYear.ifBlank { "2027" }) }
    var marksOrCgpa by remember { mutableStateOf(initialState.marksOrCgpa) }

    // Step 3: Goals & DPDP Privacy
    var interests by remember { mutableStateOf(initialState.interests) }
    var passionChoices by remember { mutableStateOf(initialState.passionChoices) }
    var careerGoal by remember { mutableStateOf(initialState.careerGoal.ifBlank { "HIGHER_STUDIES" }) }
    var salaryExpectation by remember { mutableStateOf(initialState.salaryExpectation) }
    var willingToRelocate by remember { mutableStateOf(initialState.willingToRelocate) }
    var privacyConsent by remember { mutableStateOf(initialState.privacyConsentAccepted) }

    val computedAge = remember(dob) { LocalStudentState.calculateAgeFromDob(dob) }
    val matchingInstitutions = remember(institutionName, institutions) {
        val q = institutionName.trim().lowercase()
        if (q.length < 2) emptyList()
        else institutions.filter { it.name.lowercase().contains(q) || it.city.lowercase().contains(q) }.take(4)
    }

    BackHandler(enabled = step > 1) {
        step -= 1
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DhaariBrandMark(size = 44.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${strings.appName} • ${strings.appKannada}",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = strings.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(
                    onClick = { onToggleLanguage(if (initialState.language == "en") "kn" else "en") },
                    modifier = Modifier.testTag("onboarding_lang_toggle")
                ) {
                    Text(if (initialState.language == "en") "ಕನ್ನಡ" else "English")
                }
            }

            // Progress bar for 3 steps
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Step $step of 3 • " + when (step) {
                        1 -> "About you"
                        2 -> "Current education"
                        else -> "Goals & On-Device Privacy"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                LinearProgressIndicator(
                    progress = { step / 3f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                )
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (step) {
                        1 -> {
                            Text(strings.onboardingTitle, style = MaterialTheme.typography.titleLarge)
                            Text(strings.onboardingSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("${strings.yourNameLabel} *") },
                                placeholder = { Text("e.g. Ananya Rao, Kiran Gowda") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                            )

                            OutlinedTextField(
                                value = dob,
                                onValueChange = { dob = it },
                                label = { Text("Date of birth (YYYY-MM-DD)") },
                                placeholder = { Text("e.g. 2009-06-15") },
                                singleLine = true,
                                supportingText = {
                                    Text(
                                        if (computedAge != null) "Calculated age: $computedAge years"
                                        else "Optional — used only to show age-eligible exams (e.g. NDA/NEET)"
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_dob_input")
                            )

                            Text("Gender (optional)", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("" to "Skip", "Female" to "Female", "Male" to "Male", "Other" to "Other").forEach { (id, label) ->
                                    FilterChip(
                                        selected = gender == id,
                                        onClick = { gender = id },
                                        label = { Text(label) }
                                    )
                                }
                            }

                            Text("State", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Karnataka", "Maharashtra", "Tamil Nadu", "Andhra Pradesh", "Telangana", "Kerala", "Other").forEach { st ->
                                    FilterChip(
                                        selected = state == st,
                                        onClick = { state = st },
                                        label = { Text(st) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("City / Town") },
                                placeholder = { Text("e.g. Bengaluru, Mysuru, Hubballi") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        2 -> {
                            Text("Current Education", style = MaterialTheme.typography.titleLarge)
                            Text("Select your current class, course or branch so Dhaari tailors exams and jobs.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Text("Current stage", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                STAGE_OPTIONS.forEach { st ->
                                    FilterChip(
                                        selected = currentStage == st,
                                        onClick = { currentStage = st },
                                        label = { Text(st) },
                                        modifier = Modifier.testTag("stage_chip_$st")
                                    )
                                }
                            }

                            Text(strings.selectBoardLabel, style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                BOARD_UNI_OPTIONS.forEach { b ->
                                    FilterChip(
                                        selected = boardOrUni == b,
                                        onClick = { boardOrUni = b },
                                        label = { Text(b) },
                                        modifier = Modifier.testTag("board_chip_$b")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = courseOrStream,
                                onValueChange = { courseOrStream = it },
                                label = { Text("Course / Stream / Branch") },
                                placeholder = { Text("e.g. PCMB, Commerce, Diploma EEE, BE CSE") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_course_input")
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                COURSE_SUGGESTIONS.take(8).forEach { suggestion ->
                                    FilterChip(
                                        selected = courseOrStream.equals(suggestion, ignoreCase = true),
                                        onClick = { courseOrStream = suggestion },
                                        label = { Text(suggestion) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = institutionName,
                                onValueChange = { institutionName = it },
                                label = { Text("School / College name (search or type)") },
                                placeholder = { Text("Type to search Karnataka/India database...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (matchingInstitutions.isNotEmpty()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Matching institutions:", style = MaterialTheme.typography.labelSmall)
                                        matchingInstitutions.forEach { inst ->
                                            Text(
                                                text = "${inst.name} (${inst.city})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { institutionName = inst.name }
                                                    .padding(vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = passingYear,
                                    onValueChange = { passingYear = it },
                                    label = { Text("Passing year") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = marksOrCgpa,
                                    onValueChange = { marksOrCgpa = it },
                                    label = { Text("% / CGPA (opt)") },
                                    placeholder = { Text("e.g. 84%") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        else -> {
                            Text("Your Dream & Passion Path", style = MaterialTheme.typography.titleLarge)

                            Text("What do you dream of becoming? (pick 1 or more)", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PASSION_CHOICE_OPTIONS.forEach { (id, label) ->
                                    val selected = id in passionChoices
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            passionChoices = if (selected) passionChoices - id else passionChoices + id
                                        },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("passion_chip_$id")
                                    )
                                }
                            }

                            Text("Subject & skill interests", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                INTEREST_OPTIONS.forEach { (id, label) ->
                                    val selected = id in interests
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            interests = if (selected) interests - id else interests + id
                                        },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("interest_chip_$id")
                                    )
                                }
                            }

                            Text(strings.primaryGoalLabel, style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CAREER_GOAL_OPTIONS.forEach { (id, label) ->
                                    FilterChip(
                                        selected = careerGoal == id,
                                        onClick = { careerGoal = id },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("goal_chip_$id")
                                    )
                                }
                            }

                            Text("Preferred starting salary expectation (optional)", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("", "3–5 LPA", "6–10 LPA", "10–18 LPA", "18+ LPA").forEach { sal ->
                                    FilterChip(
                                        selected = salaryExpectation == sal,
                                        onClick = { salaryExpectation = sal },
                                        label = { Text(sal.ifBlank { "Any" }) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Willing to relocate for college / job", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = willingToRelocate, onCheckedChange = { willingToRelocate = it })
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                                        Text("DPDP Privacy & On-Device Storage", style = MaterialTheme.typography.titleSmall)
                                    }
                                    Text(
                                        "No account or login required. Your profile, skills, and planner stay privately on this device. Dhaari never collects Aadhaar, phone number, or email, and you can delete all data anytime in Settings.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { privacyConsent = !privacyConsent },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = privacyConsent,
                                            onCheckedChange = { privacyConsent = it },
                                            modifier = Modifier.testTag("dpdp_consent_checkbox")
                                        )
                                        Text(
                                            "I consent to save my study plan locally on this device.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Back")
                    }
                }
                if (step < 3) {
                    Button(
                        onClick = { step += 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("onboarding_next_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Next")
                    }
                } else {
                    Button(
                        onClick = {
                            onCompleteOnboarding(
                                initialState.copy(
                                    onboardingCompleted = true,
                                    name = name.ifBlank { "Student" },
                                    dob = dob,
                                    gender = gender,
                                    state = state,
                                    city = city,
                                    currentStage = currentStage,
                                    boardOrUniversity = boardOrUni,
                                    courseOrStream = courseOrStream,
                                    institutionName = institutionName,
                                    passingYear = passingYear,
                                    marksOrCgpa = marksOrCgpa,
                                    interests = interests,
                                    passionChoices = passionChoices,
                                    careerGoal = careerGoal,
                                    salaryExpectation = salaryExpectation,
                                    willingToRelocate = willingToRelocate,
                                    privacyConsentAccepted = true
                                )
                            )
                        },
                        enabled = privacyConsent,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("onboarding_finish_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.continueGuest)
                    }
                }
            }
        }
    }
}
