package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
fun HomeScreen(
    viewModel: TOEICViewModel,
    modifier: Modifier = Modifier
) {
    val userName by viewModel.userName.collectAsState()
    val targetScore by viewModel.targetScore.collectAsState()
    val attempts by viewModel.examAttempts.collectAsState()

    var showSetupDialog by remember { mutableStateOf(false) }
    var setupDialogIsAdaptive by remember { mutableStateOf(false) }

    // Calculate actual avg score or default to 0 if no attempts yet
    val avgScore = if (attempts.isNotEmpty()) {
        attempts.map { it.score }.average().toInt()
    } else {
        0
    }

    Scaffold(
        topBar = {
            // Elegant header matching the Vibrant Palette theme
            Surface(
                modifier = Modifier.statusBarsPadding(),
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Circular avatar in Purple accent
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(PrimaryBlue, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (userName.isNotEmpty()) userName.take(2).uppercase() else "TK",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Column {
                            Text(
                                text = "สวัสดี, $userName",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurfaceText
                            )
                            Text(
                                text = "เป้าหมาย: $targetScore คะแนน",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariantText
                            )
                        }
                    }
                    IconButton(
                        onClick = { viewModel.navigateTo(Screen.PROFILE) },
                        modifier = Modifier
                            .size(40.dp)
                            .background(SurfaceLow, shape = CircleShape)
                            .testTag("notification_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "แจ้งเตือน",
                            tint = OnSurfaceVariantText
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Daily Estimate Score Card (Vibrant Light Purple Container)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("greeting_card"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = CardPurpleBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "คะแนนประเมินรายวัน",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = SecondaryBlue
                        )
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.5f), shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "+15 วันนี้",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryBlue
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "$avgScore",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 56.sp,
                                fontWeight = FontWeight.Black
                            ),
                            color = SecondaryBlue
                        )
                        Text(
                            text = "/ 990",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = SecondaryBlue.copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    // Progress bar inside Daily Score Card
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val progress = (avgScore.toFloat() / 990f).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = PrimaryBlue,
                            trackColor = SecondaryBlue.copy(alpha = 0.1f),
                            strokeCap = StrokeCap.Round
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "เป้าหมาย: $targetScore คะแนน",
                                style = MaterialTheme.typography.labelMedium,
                                color = SecondaryBlue.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "${(progress * 100).toInt()}% สำเร็จ",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryBlue
                            )
                        }
                    }
                }
            }

            // Section 2: Grid Menu (Simulation Mode & Adaptive Learning)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Blue Card: Simulation Mode
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(128.dp)
                        .testTag("start_practice_button")
                        .clickable {
                            setupDialogIsAdaptive = false
                            showSetupDialog = true
                        },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBlueBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.White, shape = RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Timer,
                                contentDescription = "จำลองสอบ",
                                tint = CardBlueIcon,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "จำลองสอบจริง",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CardBlueText
                            )
                            Text(
                                text = "Simulation Mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = CardBlueText.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // Green Card: Adaptive Learning
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(128.dp)
                        .clickable {
                            setupDialogIsAdaptive = true
                            showSetupDialog = true
                        },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CardGreenBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.White, shape = RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "วิเคราะห์จุดอ่อน",
                                tint = CardGreenIcon,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "ฝึกตามจุดอ่อน",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CardGreenText
                            )
                            Text(
                                text = "Adaptive Learning",
                                style = MaterialTheme.typography.labelSmall,
                                color = CardGreenText.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Section 3: 7-Day Stats Dashboard with visual bar chart
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, OutlineVariantColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "สรุปสถิติ 7 วันที่ผ่านมา",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfaceText
                        )
                        Text(
                            text = "ดูทั้งหมด",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue,
                            modifier = Modifier.clickable { viewModel.navigateTo(Screen.STATS) }
                        )
                    }

                    // Elegant Bar Chart
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val weeklyData by viewModel.weeklyDataFlow.collectAsState()
                        val weeklyDays by viewModel.weeklyDaysFlow.collectAsState()

                        weeklyData.forEachIndexed { idx, value ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(16.dp)
                                        .height((80.dp * value).coerceAtLeast(4.dp))
                                        .background(
                                            color = if (idx == 6) PrimaryBlue else PrimaryBlue.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                        )
                                )
                                Text(
                                    text = weeklyDays.getOrElse(idx) { "" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariantText,
                                    fontWeight = if (idx == 6) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // Section 4: Daily Target Goals (Time and Progress)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, OutlineVariantColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "เป้าหมายประจำวัน",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnSurfaceText
                    )

                    val todayQuestions by viewModel.todayQuestionsAnsweredCount.collectAsState()
                    val targetQuestions by viewModel.dailyPracticeGoal.collectAsState()
                    val todayMinutes by viewModel.todayStudyTimeMinutes.collectAsState()
                    val targetMinutes by viewModel.dailyStudyTimeMinutes.collectAsState()

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Daily Questions
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "ทำข้อสอบสะสมประจำวัน",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceText
                                )
                                Text(
                                    text = "$todayQuestions/$targetQuestions ข้อ",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurfaceVariantText
                                )
                            }
                            LinearProgressIndicator(
                                progress = { if (targetQuestions > 0) (todayQuestions.toFloat() / targetQuestions.toFloat()).coerceIn(0f, 1f) else 0f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = PrimaryBlue,
                                trackColor = SurfaceLow,
                                strokeCap = StrokeCap.Round
                            )
                        }

                        // Daily Time
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "เวลาเรียนสะสมประจำวัน",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceText
                                )
                                Text(
                                    text = "$todayMinutes/$targetMinutes นาที",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurfaceVariantText
                                )
                            }
                            LinearProgressIndicator(
                                progress = { if (targetMinutes > 0) (todayMinutes.toFloat() / targetMinutes.toFloat()).coerceIn(0f, 1f) else 0f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = CorrectGreen,
                                trackColor = SurfaceLow,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            // Section 5: Offline Storage Security Capsule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceLow, shape = RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(PrimaryBlue.copy(alpha = 0.15f), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "ความปลอดภัย",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "ระบบฐานข้อมูลในเครื่องสมบูรณ์แบบ บันทึกข้อมูลปลอดภัยแบบออฟไลน์ 100%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = OnSurfaceVariantText
                )
            }
        }
    }

    if (showSetupDialog) {
        PracticeSetupDialog(
            isAdaptive = setupDialogIsAdaptive,
            onDismiss = { showSetupDialog = false },
            onStart = { count, part ->
                showSetupDialog = false
                viewModel.startPracticeSession(count, part)
            }
        )
    }
}

@Composable
fun PracticeSetupDialog(
    isAdaptive: Boolean,
    onDismiss: () -> Unit,
    onStart: (count: Int, part: String?) -> Unit
) {
    var selectedCount by remember { mutableStateOf(10) }
    var selectedPart by remember { mutableStateOf<String?>(null) } // null means all parts

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isAdaptive) "ฝึกฝนแบบอัจฉริยะ (Adaptive)" else "จำลองสอบจริง (Simulation)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isAdaptive) {
                        "ระบบจะวิเคราะห์และเลือกข้อสอบที่เหมาะสมกับระดับทักษะปัจจุบันของคุณโดยอัตโนมัติ"
                    } else {
                        "ทดสอบทักษะของคุณด้วยระบบจับเวลาและชุดคำถามจำลองที่อิงจากแนวข้อสอบจริง"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariantText
                )

                // 1. Select Exam Part
                Text(
                    text = "เลือกพาร์ทข้อสอบ",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnSurfaceText
                )
                
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val parts = listOf(
                        null to "ทุกส่วน (All Reading Parts)",
                        "Part 5" to "Part 5: Incomplete Sentences",
                        "Part 6" to "Part 6: Text Completion",
                        "Part 7" to "Part 7: Reading Comprehension"
                    )
                    parts.forEach { (partKey, partName) ->
                        val isSelected = selectedPart == partKey
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (isSelected) PrimaryBlue.copy(alpha = 0.08f) else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) PrimaryBlue else OutlineVariantColor,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedPart = partKey }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedPart = partKey },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryBlue)
                            )
                            Text(
                                text = partName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) PrimaryBlue else OnSurfaceText
                            )
                        }
                    }
                }

                // 2. Select Question Count
                Text(
                    text = "จำนวนข้อสอบ",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnSurfaceText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val counts = listOf(5, 10, 15)
                    counts.forEach { count ->
                        val isSelected = selectedCount == count
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSelected) PrimaryBlue else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) PrimaryBlue else OutlineVariantColor,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedCount = count }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$count ข้อ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else OnSurfaceVariantText
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onStart(selectedCount, selectedPart) },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("เริ่มทำข้อสอบ", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก", color = OnSurfaceVariantText)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp)
    )
}
