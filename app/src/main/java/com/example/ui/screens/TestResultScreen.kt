package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.data.remote.UserAnswer
import com.example.ui.components.GlassBackground
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.TealGlow
import com.example.ui.viewmodels.TestViewModel

@Composable
fun TestResultScreen(
    user: UserEntity,
    testViewModel: TestViewModel,
    onHomeClick: () -> Unit,
    onAnalyticsClick: () -> Unit
) {
    val result by testViewModel.testResult.collectAsState()

    if (result == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No result available", color = Color.White)
        }
        return
    }

    val res = result!!
    val isHindi = user.language == "hi" || user.board == "BSEB"

    val headerTitle = if (isHindi) {
        "बढ़िया! आपका स्कोर: ${res.scorePercentage}%"
    } else {
        "Great! Your score: ${res.scorePercentage}%"
    }

    GlassBackground(
        modifier = Modifier.testTag("result_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Score Summary Header Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderGlow = true,
                glowColor = if (res.scorePercentage >= 60) EmeraldGreen else CoralRed
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ResultStatItem(
                            label = if (isHindi) "कुल प्रश्न" else "Total Qs",
                            value = "${res.totalQuestions}",
                            color = Color.White
                        )
                        ResultStatItem(
                            label = if (isHindi) "सही उत्तर" else "Correct",
                            value = "${res.correctCount}",
                            color = EmeraldGreen
                        )
                        ResultStatItem(
                            label = if (isHindi) "गलत उत्तर" else "Incorrect",
                            value = "${res.incorrectCount}",
                            color = CoralRed
                        )
                    }
                }
            }

            // Section: Detailed Answer Review
            Text(
                text = if (isHindi) "उत्तर समीक्षा एवं व्याख्या" else "Answer Review & Explanations",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            res.userAnswers.forEachIndexed { index, ua ->
                UserAnswerReviewCard(
                    index = index + 1,
                    userAnswer = ua,
                    isHindi = isHindi
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassButton(
                    text = if (isHindi) "नया टेस्ट लें" else "New Test",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        testViewModel.resetTestState()
                        onHomeClick()
                    }
                )

                GlassButton(
                    text = if (isHindi) "एनालिटिक्स देखें" else "View Analytics",
                    modifier = Modifier.weight(1f),
                    isSecondary = true,
                    onClick = onAnalyticsClick
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ResultStatItem(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun UserAnswerReviewCard(
    index: Int,
    userAnswer: UserAnswer,
    isHindi: Boolean
) {
    val q = userAnswer.question
    val isCorrect = userAnswer.isCorrect
    val selectedIdx = userAnswer.selectedOptionIndex
    val optionLabels = listOf("A", "B", "C", "D")

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderGlow = isCorrect,
        glowColor = if (isCorrect) EmeraldGreen else CoralRed
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Q$index.",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TealGlow
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                        contentDescription = if (isCorrect) "Correct" else "Incorrect",
                        tint = if (isCorrect) EmeraldGreen else CoralRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isCorrect) (if (isHindi) "सही" else "Correct")
                        else (if (isHindi) "गलत" else "Incorrect"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isCorrect) EmeraldGreen else CoralRed
                    )
                }
            }

            Text(
                text = q.question,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )

            // Options list
            q.options.forEachIndexed { idx, optText ->
                val isUserSelection = (selectedIdx == idx)
                val isCorrectAnswer = (q.correctAnswerIndex == idx)

                val cardBg = when {
                    isCorrectAnswer -> EmeraldGreen.copy(alpha = 0.25f)
                    isUserSelection && !isCorrect -> CoralRed.copy(alpha = 0.25f)
                    else -> Color.White.copy(alpha = 0.05f)
                }

                val borderStroke = when {
                    isCorrectAnswer -> EmeraldGreen
                    isUserSelection && !isCorrect -> CoralRed
                    else -> Color.Transparent
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(cardBg)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${optionLabels.getOrElse(idx) { "" }}.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        if (isCorrectAnswer) {
                            Text(
                                text = if (isHindi) "सही उत्तर" else "Correct Answer",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldGreen,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (isUserSelection) {
                            Text(
                                text = if (isHindi) "आपका उत्तर" else "Your Choice",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Explanation Box
            if (q.explanation.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(TealGlow.copy(alpha = 0.1f))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Explanation",
                            tint = TealGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isHindi) "व्याख्या (Explanation):" else "Explanation:",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TealGlow
                            )
                            Text(
                                text = q.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }
    }
}
