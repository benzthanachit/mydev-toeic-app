package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.TOEICViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    viewModel: TOEICViewModel,
    modifier: Modifier = Modifier
) {
    val activeQuestions by viewModel.activeQuestions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val userAnswers by viewModel.userAnswers.collectAsState()
    val markedFlags by viewModel.markedForReview.collectAsState()
    val isSubmitted by viewModel.isPracticeSubmitted.collectAsState()
    val elapsedTime by viewModel.elapsedTimeSeconds.collectAsState()
    val diffHistory by viewModel.difficultyHistory.collectAsState()

    if (activeQuestions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryBlue)
        }
        return
    }

    val currentQuestion = activeQuestions[currentIndex]
    val selectedOption = userAnswers[currentIndex]
    val isFlagged = currentIndex in markedFlags
    val activeDiff = diffHistory[currentIndex] ?: "MEDIUM"

    // Timer state warning colors
    val timerBg = if (elapsedTime <= 60) IncorrectRedContainer else MaterialTheme.colorScheme.surfaceVariant
    val timerText = if (elapsedTime <= 60) IncorrectRed else MaterialTheme.colorScheme.onSurface

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isSubmitted) "Review Mode" else "Practice Mode",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.HOME) }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "กลับ",
                            tint = PrimaryBlue
                        )
                    }
                },
                actions = {
                    if (!isSubmitted) {
                        // Timer component exactly as shown in screenshot
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .background(color = timerBg, shape = CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Timer,
                                contentDescription = "เวลา",
                                tint = timerText,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = viewModel.formatTime(elapsedTime),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = timerText
                            )
                        }
                    }
                    IconButton(onClick = { /* Action Settings */ }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "ตั้งค่า",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Horizontal Progress Bar exactly as shown under TopBar
            val progressPercent = (currentIndex + 1).toFloat() / activeQuestions.size.toFloat()
            LinearProgressIndicator(
                progress = { progressPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = SecondaryBlue,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            if (isSubmitted && currentIndex == 0 && selectedOption == null && !userAnswers.containsKey(0)) {
                // Let's show overall scorecard first if they just completed, or support standard question review
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (isSubmitted) {
                    // Score breakdown card at the top of Review Mode
                    val score = activeQuestions.filterIndexed { idx, q -> userAnswers[idx] == q.correctAnswer }.size
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryBlue)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "สรุปผลการทดสอบ",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "$score / ${activeQuestions.size} คะแนน",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "ระดับทักษะที่คำนวณได้: $activeDiff",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // Question Meta Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = currentQuestion.part.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "คำถาม ${currentIndex + 1}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "/ ${activeQuestions.size}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            // Display dynamic difficulty tag (Adaptive support!)
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = when (activeDiff) {
                                            "HARD" -> IncorrectRed.copy(alpha = 0.15f)
                                            "EASY" -> CorrectGreen.copy(alpha = 0.15f)
                                            else -> SecondaryBlue.copy(alpha = 0.15f)
                                        },
                                        shape = CircleShape
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = activeDiff,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (activeDiff) {
                                        "HARD" -> IncorrectRed
                                        "EASY" -> CorrectGreen
                                        else -> SecondaryBlue
                                    }
                                )
                            }
                        }
                    }

                    // Flag button
                    OutlinedButton(
                        onClick = { viewModel.toggleFlagForReview(currentIndex) },
                        shape = CircleShape,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (isFlagged) IncorrectRed else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("flag_button"),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                            width = if (isFlagged) 2.dp else 1.dp
                        )
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
                                contentDescription = "ทบทวน",
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "ทำเครื่องหมายไว้ทบทวน",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                // Central Question Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = borderVariant(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        val rawText = currentQuestion.text
                        if (rawText.contains("[PASSAGE]") && rawText.contains("[QUESTION]")) {
                            val passageStartIndex = rawText.indexOf("[PASSAGE]") + "[PASSAGE]".length
                            val passageEndIndex = rawText.indexOf("[QUESTION]")
                            val passage = rawText.substring(passageStartIndex, passageEndIndex).trim()
                            val question = rawText.substring(passageEndIndex + "[QUESTION]".length).trim()

                            // Render beautiful passage card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Description,
                                            contentDescription = "Passage",
                                            tint = PrimaryBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Reading Passage",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp
                                            ),
                                            color = PrimaryBlue
                                        )
                                    }
                                    Text(
                                        text = passage,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 15.sp,
                                            lineHeight = 22.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Render question prompt
                            Text(
                                text = question,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 17.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else {
                            Text(
                                text = rawText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 18.sp,
                                    lineHeight = 28.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Option items A, B, C, D
                        val options = listOf(
                            "A" to currentQuestion.optionA,
                            "B" to currentQuestion.optionB,
                            "C" to currentQuestion.optionC,
                            "D" to currentQuestion.optionD
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            options.forEach { (letter, optionText) ->
                                val isSelected = selectedOption == letter
                                val isCorrect = currentQuestion.correctAnswer == letter

                                // Determine colors based on selection and exam submission state
                                val cardColor = when {
                                    isSubmitted && isCorrect -> CorrectGreenContainer
                                    isSubmitted && isSelected && !isCorrect -> IncorrectRedContainer
                                    isSelected -> SecondaryBlue.copy(alpha = 0.08f)
                                    else -> MaterialTheme.colorScheme.surface
                                }

                                val strokeColor = when {
                                    isSubmitted && isCorrect -> CorrectGreen
                                    isSubmitted && isSelected && !isCorrect -> IncorrectRed
                                    isSelected -> SecondaryBlue
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }

                                val strokeWidth = if (isSelected || (isSubmitted && isCorrect)) 2.dp else 1.dp

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(color = cardColor, shape = RoundedCornerShape(8.dp))
                                        .border(
                                            width = strokeWidth,
                                            color = strokeColor,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            if (!isSubmitted) {
                                                viewModel.selectAnswer(currentIndex, letter)
                                            }
                                        }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        // Letter Circle
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(
                                                    color = when {
                                                        isSubmitted && isCorrect -> CorrectGreen
                                                        isSubmitted && isSelected && !isCorrect -> IncorrectRed
                                                        isSelected -> SecondaryBlue
                                                        else -> Color.Transparent
                                                    },
                                                    shape = CircleShape
                                                )
                                                .border(
                                                    width = 1.5.dp,
                                                    color = when {
                                                        isSubmitted && isCorrect -> CorrectGreen
                                                        isSubmitted && isSelected && !isCorrect -> IncorrectRed
                                                        isSelected -> SecondaryBlue
                                                        else -> MaterialTheme.colorScheme.outline
                                                    },
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = letter,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected || (isSubmitted && isCorrect)) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Text(
                                            text = optionText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    // Status Icon in Review Mode
                                    if (isSubmitted) {
                                        if (isCorrect) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "ถูกต้อง",
                                                tint = CorrectGreen,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "ผิด",
                                                tint = IncorrectRed,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Detailed Thai Explanation Section in Review Mode (Mandatory focus!)
                AnimatedVisibility(
                    visible = isSubmitted,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CorrectGreenContainer.copy(alpha = 0.5f)),
                        border = borderVariant(color = CorrectGreen.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "คำอธิบายอย่างละเอียด (Explanation)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CorrectGreen
                            )
                            Divider(color = CorrectGreen.copy(alpha = 0.2f))
                            Text(
                                text = currentQuestion.explanation,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Bottom Navigation Controls
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 4.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // "ก่อนหน้า" (Previous) Button
                    OutlinedButton(
                        onClick = { viewModel.prevQuestion() },
                        enabled = currentIndex > 0,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .width(120.dp)
                            .height(44.dp)
                            .testTag("prev_button"),
                        border = borderVariant(color = if (currentIndex > 0) SecondaryBlue else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "ก่อนหน้า",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (currentIndex > 0) SecondaryBlue else MaterialTheme.colorScheme.outline
                        )
                    }

                    // "ถัดไป" (Next) or "ส่งข้อสอบ" (Submit) Button
                    val isLast = currentIndex == activeQuestions.size - 1
                    Button(
                        onClick = {
                            if (isLast && !isSubmitted) {
                                viewModel.submitPracticeSession()
                            } else if (isLast && isSubmitted) {
                                viewModel.navigateTo(Screen.HOME)
                            } else {
                                viewModel.nextQuestion()
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .width(140.dp)
                            .height(44.dp)
                            .testTag("next_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLast && !isSubmitted) PrimaryBlue else SecondaryBlue
                        )
                    ) {
                        Text(
                            text = if (isLast && !isSubmitted) "ส่งข้อสอบ" else if (isLast && isSubmitted) "เสร็จสิ้น" else "ถัดไป",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun borderVariant(color: Color = MaterialTheme.colorScheme.outlineVariant) =
    androidx.compose.foundation.BorderStroke(1.dp, color)
