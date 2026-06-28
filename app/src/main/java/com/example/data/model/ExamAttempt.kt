package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exam_attempts")
data class ExamAttempt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val score: Int, // Calculated score (e.g., scale of 10 to 990 or percentage)
    val correctCount: Int,
    val totalQuestions: Int,
    val incorrectCategories: String, // Comma-separated list of categories with wrong answers (e.g., "Grammar,Vocabulary")
    val timeSpentSeconds: Int
)
