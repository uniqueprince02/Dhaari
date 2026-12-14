package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DhaariStrings
import com.example.firebase.GoogleSignInButton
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    strings: DhaariStrings,
    initialName: String,
    initialBoard: String,
    initialGoal: String,
    initialLang: String,
    onToggleLanguage: (String) -> Unit,
    onCompleteGuest: (name: String, board: String, goal: String) -> Unit,
    onGoogleAuthSuccess: (name: String, board: String, goal: String) -> Unit,
    onAuthError: (String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var board by remember { mutableStateOf(initialBoard) }
    var goal by remember { mutableStateOf(initialGoal) }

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DhaariBrandMark(size = 46.dp)
                    Spacer(Modifier.padding(6.dp))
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
                    onClick = { onToggleLanguage(if (initialLang == "en") "kn" else "en") },
                    modifier = Modifier.testTag("onboarding_lang_toggle")
                ) {
                    Text(if (initialLang == "en") "ಕನ್ನಡ" else "English")
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = strings.onboardingTitle,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = strings.onboardingSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.yourNameLabel) },
                        placeholder = { Text("e.g. Ananya, Kiran") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )

                    Text(
                        text = strings.selectBoardLabel,
                        style = MaterialTheme.typography.titleSmall
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SSLC" to "State SSLC", "CBSE" to "CBSE").forEach { (id, label) ->
                            FilterChip(
                                selected = board == id,
                                onClick = { board = id },
                                label = { Text(label) },
                                modifier = Modifier.testTag("board_chip_$id")
                            )
                        }
                    }

                    Text(
                        text = strings.primaryGoalLabel,
                        style = MaterialTheme.typography.titleSmall
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "HIGHER_STUDIES" to "Higher studies",
                            "EARLY_JOB" to "Early job",
                            "NOT_SURE" to "Not sure yet"
                        ).forEach { (id, label) ->
                            FilterChip(
                                selected = goal == id,
                                onClick = { goal = id },
                                label = { Text(label) },
                                modifier = Modifier.testTag("goal_chip_$id")
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onCompleteGuest(name.ifBlank { "Student" }, board, goal) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboarding_guest_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(strings.continueGuest)
            }

            GoogleSignInButton(
                label = strings.signInGoogleSync,
                outlined = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                onAuthSuccess = { onGoogleAuthSuccess(name.ifBlank { "Student" }, board, goal) },
                onAuthError = onAuthError
            )
        }
    }
}
