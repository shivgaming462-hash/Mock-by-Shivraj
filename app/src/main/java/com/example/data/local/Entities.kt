package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = "current_user",
    val name: String,
    val studentClass: String, // "10", "11", "12"
    val board: String,        // "CBSE", "BSEB"
    val language: String,     // "en", "hi"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "test_attempts")
data class TestAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val studentClass: String,
    val board: String,
    val subject: String,
    val chapter: String,
    val questionCount: Int,
    val score: Int,            // Percentage or total score
    val correctCount: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val answersJson: String    // JSON representation of question and chosen answers
)

@Entity(tableName = "cached_tests")
data class CachedTestEntity(
    @PrimaryKey val cacheKey: String, // format: class_board_subject_chapter_count_lang
    val questionsJson: String,
    val timestamp: Long = System.currentTimeMillis()
)
