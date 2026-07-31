package com.example.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.TestAttemptEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class AnalyticsSummary(
    val totalTests: Int = 0,
    val averageScore: Int = 0,
    val bestSubject: String = "N/A",
    val weakestChapter: String = "N/A",
    val streakDays: Int = 0,
    val trend: TrendDirection = TrendDirection.NEUTRAL,
    val trendPercentage: Int = 0,
    val subjectAccuracyMap: Map<String, Int> = emptyMap(),
    val attempts: List<TestAttemptEntity> = emptyList()
)

enum class TrendDirection {
    GROWTH, DOWNFALL, NEUTRAL
}

class AnalyticsViewModel(application: Application) : AndroidViewModel(application) {

    private val testAttemptDao = AppDatabase.getDatabase(application).testAttemptDao()

    val analyticsSummary: StateFlow<AnalyticsSummary> = testAttemptDao.getAttemptsForUser()
        .map { attempts ->
            computeAnalytics(attempts)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AnalyticsSummary()
        )

    private fun computeAnalytics(attempts: List<TestAttemptEntity>): AnalyticsSummary {
        if (attempts.isEmpty()) return AnalyticsSummary()

        val totalTests = attempts.size
        val avgScore = attempts.map { it.score }.average().toInt()

        // Group by Subject for Accuracy Map
        val subjectScores = attempts.groupBy { it.subject }
        val subjectAvgMap = subjectScores.mapValues { entry ->
            entry.value.map { it.score }.average().toInt()
        }

        val bestSubject = subjectAvgMap.maxByOrNull { it.value }?.key ?: "N/A"

        // Weakest Chapter
        val chapterScores = attempts.groupBy { it.chapter }
        val chapterAvgMap = chapterScores.mapValues { entry ->
            entry.value.map { it.score }.average().toInt()
        }
        val weakestChapter = chapterAvgMap.minByOrNull { it.value }?.key ?: "N/A"

        // Calculate Streak Days (Consecutive days with at least 1 test)
        val streak = calculateStreak(attempts)

        // Trend calculation: compare recent 5 tests average vs previous 5 tests average
        val recent5 = attempts.take(5)
        val previous5 = attempts.drop(5).take(5)

        val recentAvg = if (recent5.isNotEmpty()) recent5.map { it.score }.average() else 0.0
        val prevAvg = if (previous5.isNotEmpty()) previous5.map { it.score }.average() else recentAvg

        val diff = (recentAvg - prevAvg).toInt()
        val trend = when {
            diff > 3 -> TrendDirection.GROWTH
            diff < -3 -> TrendDirection.DOWNFALL
            else -> TrendDirection.NEUTRAL
        }

        return AnalyticsSummary(
            totalTests = totalTests,
            averageScore = avgScore,
            bestSubject = bestSubject,
            weakestChapter = weakestChapter,
            streakDays = streak,
            trend = trend,
            trendPercentage = kotlin.math.abs(diff),
            subjectAccuracyMap = subjectAvgMap,
            attempts = attempts
        )
    }

    private fun calculateStreak(attempts: List<TestAttemptEntity>): Int {
        if (attempts.isEmpty()) return 0

        val days = attempts.map { attempt ->
            val cal = Calendar.getInstance().apply { timeInMillis = attempt.timestamp }
            "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
        }.distinct().sortedDescending()

        var streak = 0
        var expectedCal = Calendar.getInstance()

        for (day in days) {
            val currentDayStr = "${expectedCal.get(Calendar.YEAR)}-${expectedCal.get(Calendar.DAY_OF_YEAR)}"
            if (day == currentDayStr) {
                streak++
                expectedCal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                // If today didn't have a test yet, check if yesterday starts the streak
                if (streak == 0) {
                    expectedCal.add(Calendar.DAY_OF_YEAR, -1)
                    val yesterdayStr = "${expectedCal.get(Calendar.YEAR)}-${expectedCal.get(Calendar.DAY_OF_YEAR)}"
                    if (day == yesterdayStr) {
                        streak++
                        expectedCal.add(Calendar.DAY_OF_YEAR, -1)
                    } else break
                } else break
            }
        }
        return streak
    }
}
