package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val part: String,
    val difficulty: String, // "EASY", "MEDIUM", "HARD"
    val category: String, // "Grammar", "Vocabulary", "Prepositions", "Pronouns", "Conjunctions"
    val text: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String, // "A", "B", "C", "D"
    val explanation: String // Detailed explanation in Thai
)
