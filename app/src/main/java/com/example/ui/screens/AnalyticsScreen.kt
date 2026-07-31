package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.ui.components.GlassBackground
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.TealGlow
import com.example.ui.viewmodels.AnalyticsSummary
import com.example.ui.viewmodels.AnalyticsViewModel
import com.example.ui.viewmodels.TrendDirection
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnalyticsScreen(
    user: UserEntity,
    analyticsViewModel: AnalyticsViewModel
) {
    val summary by analyticsViewModel.analyticsSummary.collectAsState()
    val isHindi = user.language == "hi" || user.board == "BSEB"

    GlassBackground(
        modifier = Modifier.testTag("analytics_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isHindi) "प्रदर्शन एवं एनालिटिक्स" else "Performance & Analytics",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            // Trend Indicator Banner
            TrendIndicatorCard(summary = summary, isHindi = isHindi)

            // Key Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatBox(
                    title = if (isHindi) "कुल टेस्ट" else "Total Tests",
                    value = "${summary.totalTests}",
                    color = TealGlow,
                    modifier = Modifier.weight(1f)
                )

                StatBox(
                    title = if (isHindi) "औसत स्कोर" else "Avg Accuracy",
                    value = "${summary.averageScore}%",
                    color = if (summary.averageScore >= 60) EmeraldGreen else AmberGold,
                    modifier = Modifier.weight(1f)
                )

                StatBox(
                    title = if (isHindi) "स्ट्रीक" else "Streak",
                    value = "${summary.streakDays} ${if (isHindi) "दिन" else "Days"}",
                    color = AmberGold,
                    modifier = Modifier.weight(1f)
                )
            }

            // Subject Breakdown Cards
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isHindi) "विषयवार सटीकता (Subject Accuracy)" else "Accuracy by Subject",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    if (summary.subjectAccuracyMap.isEmpty()) {
                        Text(
                            text = if (isHindi) "अभी तक कोई टेस्ट रिकॉर्ड नहीं है।" else "No tests attempted yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    } else {
                        SubjectAccuracyBarChart(
                            accuracyMap = summary.subjectAccuracyMap
                        )
                    }
                }
            }

            // Insights Card: Best Subject & Weakest Chapter
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isHindi) "मुख्य बिंदु (Key Insights)" else "Key Insights",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isHindi) "सबसे मजबूत विषय" else "Best Subject",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Text(
                                text = summary.bestSubject,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldGreen
                            )
                        }

                        Column {
                            Text(
                                text = if (isHindi) "सुधार हेतु अध्याय" else "Needs Improvement",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Text(
                                text = summary.weakestChapter,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CoralRed
                            )
                        }
                    }
                }
            }

            // Recent Test Attempts History
            Text(
                text = if (isHindi) "हाल ही के टेस्ट इतिहास" else "Recent Test Attempts",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            if (summary.attempts.isEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isHindi) "आपने अभी तक कोई टेस्ट नहीं दिया है। होम स्क्रीन से टेस्ट शुरू करें!" else "No test attempts recorded. Start practicing from Home!",
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                summary.attempts.take(10).forEach { attempt ->
                    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                    val dateStr = dateFormat.format(Date(attempt.timestamp))

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attempt.subject,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = attempt.chapter,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TealGlow,
                                    maxLines = 1
                                )
                                Text(
                                    text = dateStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (attempt.score >= 60) EmeraldGreen.copy(alpha = 0.2f)
                                        else CoralRed.copy(alpha = 0.2f)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${attempt.score}%",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (attempt.score >= 60) EmeraldGreen else CoralRed
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun TrendIndicatorCard(
    summary: AnalyticsSummary,
    isHindi: Boolean
) {
    val (icon, color, text) = when (summary.trend) {
        TrendDirection.GROWTH -> Triple(
            Icons.Default.TrendingUp,
            EmeraldGreen,
            if (isHindi) "ग्रोथ/प्रगति! (+${summary.trendPercentage}% सुधार)" else "Growth Trend! (+${summary.trendPercentage}% recent increase)"
        )
        TrendDirection.DOWNFALL -> Triple(
            Icons.Default.TrendingDown,
            CoralRed,
            if (isHindi) "गिरावट का रुझान (-${summary.trendPercentage}%)" else "Downfall Trend (-${summary.trendPercentage}% recent change)"
        )
        TrendDirection.NEUTRAL -> Triple(
            Icons.Default.ShowChart,
            TealGlow,
            if (isHindi) "स्थिर प्रदर्शन" else "Steady Performance"
        )
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderGlow = true,
        glowColor = color
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Trend",
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = if (isHindi) "प्रदर्शन का रुझान (Moving Average)" else "Moving Average Trend",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = color
                )
            }
        }
    }
}

@Composable
fun StatBox(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun SubjectAccuracyBarChart(
    accuracyMap: Map<String, Int>
) {
    val items = accuracyMap.toList().take(6)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (subject, acc) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subject,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    modifier = Modifier.width(100.dp),
                    maxLines = 1
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(fraction = (acc.toFloat() / 100f).coerceIn(0.05f, 1f))
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (acc >= 60) EmeraldGreen else TealGlow)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "$acc%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}
