package com.example.data.repository

import com.example.data.dao.TOEICDao
import com.example.data.model.Question
import com.example.data.model.ExamAttempt
import kotlinx.coroutines.flow.Flow

class TOEICRepository(private val toeicDao: TOEICDao) {

    val allExamAttempts: Flow<List<ExamAttempt>> = toeicDao.getAllExamAttempts()
    val allQuestions: Flow<List<Question>> = toeicDao.getAllQuestions()

    suspend fun insertExamAttempt(attempt: ExamAttempt) {
        toeicDao.insertExamAttempt(attempt)
    }

    suspend fun clearHistory() {
        toeicDao.clearHistory()
    }

    suspend fun insertQuestion(question: Question) {
        toeicDao.insertQuestion(question)
    }

    suspend fun getQuestionsByDifficulty(difficulty: String): List<Question> {
        return toeicDao.getQuestionsByDifficulty(difficulty)
    }

    /**
     * Adaptive Difficulty Question Selector:
     * Based on the user's previous answer correctness, determines the next difficulty level.
     * Returns a suitable question that hasn't been answered yet in the current session.
     */
    suspend fun getNextAdaptiveQuestion(
        answeredIds: Set<Int>,
        lastAnswerWasCorrect: Boolean?,
        currentDifficulty: String,
        selectedPart: String? = null
    ): Pair<Question?, String> {
        // 1. Adjust difficulty level
        val nextDifficulty = when (lastAnswerWasCorrect) {
            true -> {
                when (currentDifficulty) {
                    "EASY" -> "MEDIUM"
                    "MEDIUM" -> "HARD"
                    else -> "HARD"
                }
            }
            false -> {
                when (currentDifficulty) {
                    "HARD" -> "MEDIUM"
                    "MEDIUM" -> "EASY"
                    else -> "EASY"
                }
            }
            null -> currentDifficulty // Start of session, keep initial
        }

        // 2. Fetch questions of target difficulty
        var pool = getQuestionsByDifficulty(nextDifficulty).filter { it.id !in answeredIds }
        if (selectedPart != null) {
            pool = pool.filter { it.part.contains(selectedPart, ignoreCase = true) }
        }

        // 3. Fallback logic: if target difficulty pool is empty, look elsewhere
        var activeDifficulty = nextDifficulty
        if (pool.isEmpty()) {
            val fallbackOrder = when (nextDifficulty) {
                "HARD" -> listOf("MEDIUM", "EASY")
                "EASY" -> listOf("MEDIUM", "HARD")
                else -> listOf("HARD", "EASY")
            }

            for (diff in fallbackOrder) {
                var candidatePool = getQuestionsByDifficulty(diff).filter { it.id !in answeredIds }
                if (selectedPart != null) {
                    candidatePool = candidatePool.filter { it.part.contains(selectedPart, ignoreCase = true) }
                }
                if (candidatePool.isNotEmpty()) {
                    pool = candidatePool
                    activeDifficulty = diff
                    break
                }
            }
        }

        // If still empty, grab any unanswered question from all questions that match the selectedPart
        if (pool.isEmpty() && selectedPart != null) {
            val remainingFiltered = toeicDao.getQuestionsByDifficulty("EASY").filter { it.id !in answeredIds && it.part.contains(selectedPart, ignoreCase = true) } +
                    toeicDao.getQuestionsByDifficulty("MEDIUM").filter { it.id !in answeredIds && it.part.contains(selectedPart, ignoreCase = true) } +
                    toeicDao.getQuestionsByDifficulty("HARD").filter { it.id !in answeredIds && it.part.contains(selectedPart, ignoreCase = true) }
            if (remainingFiltered.isNotEmpty()) {
                return Pair(remainingFiltered.shuffled().first(), activeDifficulty)
            }
        }

        // If still empty, grab any unanswered question from all questions
        if (pool.isEmpty()) {
            return Pair(null, activeDifficulty)
        }

        // Return a random question from the filtered pool
        return Pair(pool.shuffled().firstOrNull(), activeDifficulty)
    }
}
