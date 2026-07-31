package com.example.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Subject
import com.example.data.Chapter
import com.example.data.local.AppDatabase
import com.example.data.local.TestAttemptEntity
import com.example.data.remote.GeminiMcqRepository
import com.example.data.remote.Question
import com.example.data.remote.TestResult
import com.example.data.remote.UserAnswer
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class TestGenerationState {
    object Idle : TestGenerationState()
    data class Loading(val message: String) : TestGenerationState()
    data class Success(val questions: List<Question>) : TestGenerationState()
    data class Error(val message: String) : TestGenerationState()
}

class TestViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GeminiMcqRepository(application)
    private val testAttemptDao = AppDatabase.getDatabase(application).testAttemptDao()

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    // Configuration Selection
    val selectedSubject = MutableStateFlow<Subject?>(null)
    val selectedChapter = MutableStateFlow<Chapter?>(null)
    val selectedQuestionCount = MutableStateFlow(10)

    // Generation State
    private val _generationState = MutableStateFlow<TestGenerationState>(TestGenerationState.Idle)
    val generationState: StateFlow<TestGenerationState> = _generationState.asStateFlow()

    // Test Execution State
    val questions = MutableStateFlow<List<Question>>(emptyList())
    val currentQuestionIndex = MutableStateFlow(0)
    val selectedAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap()) // Question ID -> Chosen Option Index
    
    // Timer State
    val isTimerEnabled = MutableStateFlow(false)
    val timerSeconds = MutableStateFlow(0)
    private var timerJob: Job? = null

    // Submission State
    val testResult = MutableStateFlow<TestResult?>(null)

    fun startGeneratingTest(
        studentClass: String,
        board: String,
        language: String
    ) {
        val subject = selectedSubject.value ?: return
        val chapter = selectedChapter.value ?: return
        val count = selectedQuestionCount.value

        viewModelScope.launch {
            val loadingMsg = if (language == "hi" || board == "BSEB") {
                "Test taiyaar ho raha hai… ($board ${subject.nameHi})"
            } else {
                "Preparing your AI test… ($board ${subject.nameEn})"
            }
            _generationState.value = TestGenerationState.Loading(loadingMsg)

            try {
                val result = repository.generateOrGetMcqs(
                    studentClass = studentClass,
                    board = board,
                    subject = subject.nameEn,
                    chapter = chapter.titleEn,
                    questionCount = count,
                    language = language
                )
                questions.value = result
                currentQuestionIndex.value = 0
                selectedAnswers.value = emptyMap()
                testResult.value = null
                _generationState.value = TestGenerationState.Success(result)

                if (isTimerEnabled.value) {
                    startTimer()
                }
            } catch (e: Exception) {
                _generationState.value = TestGenerationState.Error(
                    e.message ?: "Failed to generate test. Please try again."
                )
            }
        }
    }

    fun selectOption(questionId: Int, optionIndex: Int) {
        val current = selectedAnswers.value.toMutableMap()
        current[questionId] = optionIndex
        selectedAnswers.value = current
    }

    fun toggleTimer(enabled: Boolean) {
        isTimerEnabled.value = enabled
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerSeconds.value = 0
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                timerSeconds.value += 1
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
    }

    fun submitTest(
        userId: String,
        studentClass: String,
        board: String
    ) {
        stopTimer()
        val qList = questions.value
        val answersMap = selectedAnswers.value

        var correctCount = 0
        val userAnswers = mutableListOf<UserAnswer>()

        for (q in qList) {
            val selected = answersMap[q.id] ?: -1
            val isCorrect = (selected == q.correctAnswerIndex)
            if (isCorrect) correctCount++

            userAnswers.add(
                UserAnswer(
                    question = q,
                    selectedOptionIndex = selected,
                    isCorrect = isCorrect
                )
            )
        }

        val total = qList.size
        val scorePct = if (total > 0) ((correctCount.toFloat() / total) * 100).toInt() else 0

        val result = TestResult(
            scorePercentage = scorePct,
            totalQuestions = total,
            correctCount = correctCount,
            incorrectCount = total - correctCount,
            userAnswers = userAnswers
        )

        testResult.value = result

        // Save attempt locally in Room
        viewModelScope.launch {
            val subjectName = selectedSubject.value?.nameEn ?: "Subject"
            val chapterName = selectedChapter.value?.titleEn ?: "Chapter"

            val listType = Types.newParameterizedType(List::class.java, UserAnswer::class.java)
            val jsonAdapter = moshi.adapter<List<UserAnswer>>(listType)
            val jsonAnswers = jsonAdapter.toJson(userAnswers)

            val attempt = TestAttemptEntity(
                userId = userId,
                studentClass = studentClass,
                board = board,
                subject = subjectName,
                chapter = chapterName,
                questionCount = total,
                score = scorePct,
                correctCount = correctCount,
                timestamp = System.currentTimeMillis(),
                answersJson = jsonAnswers
            )
            testAttemptDao.insertAttempt(attempt)
        }
    }

    fun resetTestState() {
        _generationState.value = TestGenerationState.Idle
        questions.value = emptyList()
        currentQuestionIndex.value = 0
        selectedAnswers.value = emptyMap()
        testResult.value = null
        stopTimer()
    }
}
