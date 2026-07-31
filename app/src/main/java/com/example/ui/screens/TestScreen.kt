package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.data.remote.Question
import com.example.ui.components.GlassBackground
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.TealGlow
import com.example.ui.viewmodels.TestViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun TestScreen(
    user: UserEntity,
    testViewModel: TestViewModel,
    onFinishTest: () -> Unit,
    onCancelTest: () -> Unit
) {
    val questions by testViewModel.questions.collectAsState()
    val currentIndex by testViewModel.currentQuestionIndex.collectAsState()
    val selectedAnswers by testViewModel.selectedAnswers.collectAsState()
    val timerSeconds by testViewModel.timerSeconds.collectAsState()
    val isTimerEnabled by testViewModel.isTimerEnabled.collectAsState()

    var showSubmitDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No test questions loaded.", color = Color.White)
        }
        return
    }

    val currentQuestion = questions[currentIndex]
    val totalCount = questions.size
    val progress = (currentIndex + 1).toFloat() / totalCount

    // Format timer (MM:SS)
    val minutes = timerSeconds / 60
    val secs = timerSeconds % 60
    val timerText = String.format("%02d:%02d", minutes, secs)

    GlassBackground(
        modifier = Modifier.testTag("test_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Top Control Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { showCancelDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Exit Test",
                        tint = Color.White
                    )
                }

                Text(
                    text = "Question ${currentIndex + 1} of $totalCount",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                if (isTimerEnabled) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Timer",
                            tint = TealGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = timerText,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TealGlow
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = TealGlow,
                trackColor = Color.White.copy(alpha = 0.2f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Question Content Area with Physics Transition
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                AnimatedContent(
                    targetState = currentQuestion,
                    transitionSpec = {
                        slideInHorizontally { width -> width } + fadeIn() with
                                slideOutHorizontally { width -> -width } + fadeOut()
                    },
                    label = "QuestionAnimation"
                ) { q ->
                    QuestionCard(
                        question = q,
                        selectedOption = selectedAnswers[q.id],
                        onOptionSelected = { optionIndex ->
                            testViewModel.selectOption(q.id, optionIndex)
                        }
                    )
                }
            }

            // Bottom Navigation Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassButton(
                    text = "Previous",
                    enabled = currentIndex > 0,
                    isSecondary = true,
                    onClick = {
                        testViewModel.currentQuestionIndex.value = currentIndex - 1
                    }
                )

                if (currentIndex < totalCount - 1) {
                    GlassButton(
                        text = "Next",
                        onClick = {
                            testViewModel.currentQuestionIndex.value = currentIndex + 1
                        }
                    )
                } else {
                    GlassButton(
                        text = "Submit Test",
                        modifier = Modifier.testTag("submit_test_button"),
                        onClick = {
                            showSubmitDialog = true
                        }
                    )
                }
            }
        }
    }

    // Submit Dialog
    if (showSubmitDialog) {
        val answeredCount = selectedAnswers.size
        val unAnsweredCount = totalCount - answeredCount

        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text("Submit Test?") },
            text = {
                Text(
                    "You have answered $answeredCount out of $totalCount questions." +
                            if (unAnsweredCount > 0) "\n\nNote: $unAnsweredCount questions are un-answered." else ""
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSubmitDialog = false
                        testViewModel.submitTest(
                            userId = user.id,
                            studentClass = user.studentClass,
                            board = user.board
                        )
                        onFinishTest()
                    }
                ) {
                    Text("Submit Now", color = TealGlow, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }

    // Cancel Dialog
    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Exit Test?") },
            text = { Text("Are you sure you want to exit? Your progress in this test will be lost.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        testViewModel.resetTestState()
                        onCancelTest()
                    }
                ) {
                    Text("Exit", color = CoralRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("Resume Test", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun QuestionCard(
    question: Question,
    selectedOption: Int?,
    onOptionSelected: (Int) -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderGlow = true,
        glowColor = TealGlow
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = question.question,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                ),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            val optionLabels = listOf("A", "B", "C", "D")
            question.options.forEachIndexed { index, optionText ->
                val isSelected = (selectedOption == index)

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderGlow = isSelected,
                    glowColor = TealGlow,
                    onClick = { onOptionSelected(index) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) TealGlow else Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionLabels.getOrElse(index) { "${index + 1}" },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) Color.Black else Color.White
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = TealGlow,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
