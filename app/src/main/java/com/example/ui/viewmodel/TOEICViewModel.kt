package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.example.data.database.AppDatabase
import com.example.data.model.ExamAttempt
import com.example.data.model.Question
import com.example.data.repository.TOEICRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Screen {
    HOME,
    EXAMS, // List of historical exams & summaries
    STATS, // Statistical dashboard
    PROFILE,
    GOALS,
    PRACTICE
}

class TOEICViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("toeic_mentor_prefs", Context.MODE_PRIVATE)
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = TOEICRepository(database.toeicDao())

    // App Navigation State
    private val _currentScreen = MutableStateFlow(Screen.HOME)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Database state
    val examAttempts: StateFlow<List<ExamAttempt>> = repository.allExamAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allQuestions: StateFlow<List<Question>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Goal & Profile State
    private val _isLoggedIn = MutableStateFlow(sharedPrefs.getBoolean("is_logged_in", false))
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _profilePicUrl = MutableStateFlow(sharedPrefs.getString("profile_pic_url", null))
    val profilePicUrl: StateFlow<String?> = _profilePicUrl.asStateFlow()

    private val _userName = MutableStateFlow(sharedPrefs.getString("user_name", "คุณสมชาย") ?: "คุณสมชาย")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userEmail = MutableStateFlow(sharedPrefs.getString("user_email", "somchai.study@example.com") ?: "somchai.study@example.com")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    fun login(name: String, email: String, picUrl: String? = null) {
        _userName.value = name
        _userEmail.value = email
        _profilePicUrl.value = picUrl
        _isLoggedIn.value = true

        sharedPrefs.edit()
            .putString("user_name", name)
            .putString("user_email", email)
            .putString("profile_pic_url", picUrl)
            .putBoolean("is_logged_in", true)
            .apply()
    }

    fun logout() {
        _isLoggedIn.value = false
        _userName.value = "คุณสมชาย"
        _userEmail.value = "somchai.study@example.com"
        _profilePicUrl.value = null
        
        sharedPrefs.edit()
            .remove("user_name")
            .remove("user_email")
            .remove("profile_pic_url")
            .putBoolean("is_logged_in", false)
            .apply()
        _currentScreen.value = Screen.HOME
    }

    fun signInWithGoogle(context: Context, onError: (String) -> Unit) {
        val credentialManager = CredentialManager.create(context)
        val serverClientId = "72433664798-example.apps.googleusercontent.com"
        
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(true)
            .build()
            
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
            
        viewModelScope.launch {
            try {
                val result = credentialManager.getCredential(context, request)
                val credential = result.credential
                
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val email = googleIdTokenCredential.id
                val displayName = googleIdTokenCredential.displayName ?: email.substringBefore("@")
                val pictureUri = googleIdTokenCredential.profilePictureUri?.toString()
                
                login(displayName, email, pictureUri)
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Google Sign-In failed")
            }
        }
    }

    private val _targetScore = MutableStateFlow(sharedPrefs.getInt("target_score", 750))
    val targetScore: StateFlow<Int> = _targetScore.asStateFlow()

    private val _dailyPracticeGoal = MutableStateFlow(sharedPrefs.getInt("daily_practice_goal", 40))
    val dailyPracticeGoal: StateFlow<Int> = _dailyPracticeGoal.asStateFlow()

    private val _dailyStudyTimeMinutes = MutableStateFlow(sharedPrefs.getInt("daily_study_time_minutes", 60))
    val dailyStudyTimeMinutes: StateFlow<Int> = _dailyStudyTimeMinutes.asStateFlow()

    private val _isDailyReminderEnabled = MutableStateFlow(sharedPrefs.getBoolean("daily_reminder_enabled", true))
    val isDailyReminderEnabled: StateFlow<Int> = _dailyPracticeGoal.asStateFlow() // wait, make it flow below:
    val dailyReminderFlow: StateFlow<Boolean> = _isDailyReminderEnabled.asStateFlow()

    // Practice Session State
    private val _activeQuestions = MutableStateFlow<List<Question>>(emptyList())
    val activeQuestions: StateFlow<List<Question>> = _activeQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    // Map of question index -> chosen option ("A", "B", "C", "D")
    private val _userAnswers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val userAnswers: StateFlow<Map<Int, String>> = _userAnswers.asStateFlow()

    // Set of question indices marked/flagged for review
    private val _markedForReview = MutableStateFlow<Set<Int>>(emptySet())
    val markedForReview: StateFlow<Set<Int>> = _markedForReview.asStateFlow()

    private val _isPracticeSubmitted = MutableStateFlow(false)
    val isPracticeSubmitted: StateFlow<Boolean> = _isPracticeSubmitted.asStateFlow()

    private val _elapsedTimeSeconds = MutableStateFlow(0)
    val elapsedTimeSeconds: StateFlow<Int> = _elapsedTimeSeconds.asStateFlow()

    private val _difficultyHistory = MutableStateFlow<Map<Int, String>>(emptyMap()) // index -> difficulty
    val difficultyHistory: StateFlow<Map<Int, String>> = _difficultyHistory.asStateFlow()

    private val _selectedAnswerDetail = MutableStateFlow<Question?>(null)
    val selectedAnswerDetail: StateFlow<Question?> = _selectedAnswerDetail.asStateFlow()

    // Real dynamic flows powered by Room Database
    val todayStudyTimeMinutes: StateFlow<Int> = examAttempts.map { attempts ->
        val todayStart = getTodayStartMillis()
        val secondsSpent = attempts.filter { it.date >= todayStart }.sumOf { it.timeSpentSeconds }
        (secondsSpent / 60).coerceAtLeast(0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todayQuestionsAnsweredCount: StateFlow<Int> = examAttempts.map { attempts ->
        val todayStart = getTodayStartMillis()
        attempts.filter { it.date >= todayStart }.sumOf { it.totalQuestions }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val weeklyDataFlow: StateFlow<List<Float>> = examAttempts.map { attempts ->
        val dayStartTimes = (0..6).map { daysAgo ->
            val cal = java.util.Calendar.getInstance()
            cal.add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            val startTime = cal.timeInMillis
            cal.set(java.util.Calendar.HOUR_OF_DAY, 23)
            cal.set(java.util.Calendar.MINUTE, 59)
            cal.set(java.util.Calendar.SECOND, 59)
            val endTime = cal.timeInMillis
            startTime to endTime
        }.reversed()

        val questionsPerDay = dayStartTimes.map { (start, end) ->
            attempts.filter { it.date in start..end }.sumOf { it.totalQuestions }
        }

        val maxQuestions = questionsPerDay.maxOrNull() ?: 1
        val maxVal = if (maxQuestions > 0) maxQuestions.toFloat() else 1f
        
        questionsPerDay.map { qCount ->
            if (qCount == 0) 0.05f else (qCount.toFloat() / maxVal).coerceIn(0.05f, 1f)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), List(7) { 0.05f })

    val weeklyDaysFlow: StateFlow<List<String>> = flow {
        val days = listOf("อา", "จ", "อ", "พ", "พฤ", "ศ", "ส")
        val result = mutableListOf<String>()
        for (i in 6 downTo 0) {
            val cal = java.util.Calendar.getInstance()
            cal.add(java.util.Calendar.DAY_OF_YEAR, -i)
            val dayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK)
            result.add(days[dayOfWeek - 1])
        }
        emit(result)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("จ", "อ", "พ", "พฤ", "ศ", "ส", "อา"))

    private fun getTodayStartMillis(): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private var timerJob: Job? = null
    private var examDurationSeconds = 0

    // Analytical state computed dynamically
    val weaknessStats: StateFlow<Map<String, Double>> = examAttempts.map { attempts ->
        val categoryFails = mutableMapOf<String, Int>()
        val categoryTotal = mutableMapOf<String, Int>()

        attempts.forEach { attempt ->
            val incorrect = attempt.incorrectCategories.split(",").filter { it.isNotEmpty() }
            incorrect.forEach { cat ->
                categoryFails[cat] = (categoryFails[cat] ?: 0) + 1
            }
            // we assume a flat weight to reconstruct relative weakness ratio
            // categories represented in attempts: Prepositions, Grammar, Pronouns, Conjunctions, Vocabulary
            listOf("Prepositions", "Grammar", "Pronouns", "Conjunctions", "Vocabulary").forEach { cat ->
                categoryTotal[cat] = (categoryTotal[cat] ?: 0) + attempt.totalQuestions / 5
            }
        }

        val strengthsAndWeaknesses = mutableMapOf<String, Double>()
        listOf("Prepositions", "Grammar", "Pronouns", "Conjunctions", "Vocabulary").forEach { cat ->
            val fails = categoryFails[cat] ?: 0
            val total = categoryTotal[cat] ?: 1
            // calculate error rate percentage
            strengthsAndWeaknesses[cat] = if (total > 0) (fails.toDouble() / total.toDouble() * 100.0).coerceIn(0.0, 100.0) else 0.0
        }
        strengthsAndWeaknesses
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        // Stop timer if leaving practice without submit
        if (screen != Screen.PRACTICE && !_isPracticeSubmitted.value) {
            stopTimer()
        }
    }

    // Goal manipulation
    fun saveGoals(score: Int, practiceGoal: Int, studyTime: Int) {
        _targetScore.value = score
        _dailyPracticeGoal.value = practiceGoal
        _dailyStudyTimeMinutes.value = studyTime
        
        sharedPrefs.edit()
            .putInt("target_score", score)
            .putInt("daily_practice_goal", practiceGoal)
            .putInt("daily_study_time_minutes", studyTime)
            .apply()

        navigateTo(Screen.HOME)
    }

    fun toggleReminder(enabled: Boolean) {
        _isDailyReminderEnabled.value = enabled
        sharedPrefs.edit().putBoolean("daily_reminder_enabled", enabled).apply()
    }

    // Adaptive exam flow
    fun startPracticeSession(totalQuestionsCount: Int = 10, selectedPart: String? = null) {
        viewModelScope.launch {
            _isPracticeSubmitted.value = false
            _currentQuestionIndex.value = 0
            _userAnswers.value = emptyMap()
            _markedForReview.value = emptySet()
            _difficultyHistory.value = emptyMap()
            _selectedAnswerDetail.value = null

            val questionList = mutableListOf<Question>()
            val answeredIds = mutableSetOf<Int>()
            var currentDiff = "MEDIUM" // Starting neutral level
            
            // Build the sequence of adaptive questions
            for (i in 0 until totalQuestionsCount) {
                // For the first question, lastAnswerWasCorrect is null
                val lastAnswerWasCorrect = if (i == 0) null else {
                    val prevIndex = i - 1
                    val prevQ = questionList[prevIndex]
                    val prevUserAns = _userAnswers.value[prevIndex]
                    prevUserAns == prevQ.correctAnswer
                }

                val (nextQ, resolvedDiff) = repository.getNextAdaptiveQuestion(
                    answeredIds = answeredIds,
                    lastAnswerWasCorrect = lastAnswerWasCorrect,
                    currentDifficulty = currentDiff,
                    selectedPart = selectedPart
                )

                if (nextQ != null) {
                    questionList.add(nextQ)
                    answeredIds.add(nextQ.id)
                    _difficultyHistory.value = _difficultyHistory.value + (i to resolvedDiff)
                    currentDiff = resolvedDiff
                } else {
                    // Fallback to all questions matching the selectedPart if seed pool runs dry in current runtime
                    val remaining = allQuestions.value.filter { 
                        it.id !in answeredIds && (selectedPart == null || it.part.contains(selectedPart, ignoreCase = true))
                    }
                    if (remaining.isNotEmpty()) {
                        val fallbackQ = remaining.shuffled().first()
                        questionList.add(fallbackQ)
                        answeredIds.add(fallbackQ.id)
                        _difficultyHistory.value = _difficultyHistory.value + (i to fallbackQ.difficulty)
                    } else if (allQuestions.value.isNotEmpty()) {
                        // absolute fallback to any remaining question if narrow filters return zero results
                        val absRemaining = allQuestions.value.filter { it.id !in answeredIds }
                        if (absRemaining.isNotEmpty()) {
                            val fallbackQ = absRemaining.shuffled().first()
                            questionList.add(fallbackQ)
                            answeredIds.add(fallbackQ.id)
                            _difficultyHistory.value = _difficultyHistory.value + (i to fallbackQ.difficulty)
                        }
                    }
                }
            }

            // If we ended up with fewer questions because pool is completely empty, it's fine, but if we have questions, run!
            if (questionList.isNotEmpty()) {
                _activeQuestions.value = questionList
                examDurationSeconds = questionList.size * 120 // 2 minutes per question
                _elapsedTimeSeconds.value = examDurationSeconds
                
                startTimer()
                navigateTo(Screen.PRACTICE)
            }
        }
    }

    fun selectAnswer(questionIndex: Int, answer: String) {
        if (_isPracticeSubmitted.value) return // Block edits after submit
        val currentAnswers = _userAnswers.value.toMutableMap()
        currentAnswers[questionIndex] = answer
        _userAnswers.value = currentAnswers
    }

    fun toggleFlagForReview(questionIndex: Int) {
        val currentFlags = _markedForReview.value.toMutableSet()
        if (questionIndex in currentFlags) {
            currentFlags.remove(questionIndex)
        } else {
            currentFlags.add(questionIndex)
        }
        _markedForReview.value = currentFlags
    }

    fun nextQuestion() {
        if (_currentQuestionIndex.value < _activeQuestions.value.size - 1) {
            _currentQuestionIndex.value += 1
        }
    }

    fun prevQuestion() {
        if (_currentQuestionIndex.value > 0) {
            _currentQuestionIndex.value -= 1
        }
    }

    fun setQuestionIndex(index: Int) {
        if (index in 0 until _activeQuestions.value.size) {
            _currentQuestionIndex.value = index
        }
    }

    fun submitPracticeSession() {
        if (_isPracticeSubmitted.value) return
        stopTimer()
        _isPracticeSubmitted.value = true

        val questions = _activeQuestions.value
        val answers = _userAnswers.value
        var correct = 0
        val incorrectCats = mutableListOf<String>()

        questions.forEachIndexed { index, question ->
            val userAns = answers[index]
            if (userAns == question.correctAnswer) {
                correct++
            } else {
                incorrectCats.add(question.category)
            }
        }

        // TOEIC score scales from 10 to 990.
        // Let's map correct count to a linear/scaled representation
        val percent = correct.toFloat() / questions.size.toFloat()
        val calculatedScore = 10 + (980 * percent).toInt()
        val timeSpent = examDurationSeconds - _elapsedTimeSeconds.value

        viewModelScope.launch {
            val attempt = ExamAttempt(
                score = calculatedScore,
                correctCount = correct,
                totalQuestions = questions.size,
                incorrectCategories = incorrectCats.joinToString(","),
                timeSpentSeconds = if (timeSpent > 0) timeSpent else 1
            )
            repository.insertExamAttempt(attempt)
        }
    }

    fun clearExamHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_elapsedTimeSeconds.value > 0) {
                delay(1000)
                _elapsedTimeSeconds.value -= 1
            }
            // Auto submit when time runs out
            submitPracticeSession()
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun formatTime(seconds: Int): String {
        val min = seconds / 60
        val sec = seconds % 60
        return String.format(Locale.US, "%02d:%02d", min, sec)
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("th", "TH"))
        return sdf.format(Date(timestamp))
    }
}
