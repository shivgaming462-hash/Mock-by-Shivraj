package com.example.data.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Question(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

data class TestResult(
    val scorePercentage: Int,
    val totalQuestions: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val userAnswers: List<UserAnswer>
)

data class UserAnswer(
    val question: Question,
    val selectedOptionIndex: Int, // -1 if skipped
    val isCorrect: Boolean
)
