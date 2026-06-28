package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.TOEICViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: TOEICViewModel,
    modifier: Modifier = Modifier
) {
    val attempts by viewModel.examAttempts.collectAsState()
    val weaknessStats by viewModel.weaknessStats.collectAsState()

    val totalExams = attempts.size
    val avgScore = if (attempts.isNotEmpty()) attempts.map { it.score }.average().toInt() else 0
    val totalCorrect = attempts.sumOf { it.correctCount }
    val totalQuestions = attempts.sumOf { it.totalQuestions }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "สรุปสถิติการเรียนรู้",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                },
                actions = {
                    if (attempts.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearExamHistory() }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "ล้างประวัติ",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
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
        if (attempts.isEmpty()) {
            // Empty State
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Leaderboard,
                            contentDescription = "ไม่มีข้อมูล",
                            tint = SecondaryBlue.copy(alpha = 0.5f),
                            modifier = Modifier.size(72.dp)
                        )
                        Text(
                            text = "ยังไม่มีประวัติการสอบย้อนหลัง",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "กรุณาเริ่มทำข้อสอบฝึกฝนจำลองสถานการณ์จริงเพื่อเริ่มต้นสะสมคะแนนสถิติและวิเคราะห์จุดแข็งจุดอ่อนรายบุคคล",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                        Button(
                            onClick = { viewModel.startPracticeSession(10) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("เริ่มทำข้อสอบทันที", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Stats Content
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Section 1: Score Metrics Cards Row (Bento style)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "จำนวนครั้งสอบ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$totalExams",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "คะแนนเฉลี่ย",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$avgScore",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryBlue
                            )
                        }
                    }
                }

                // Section 2: Score Trend Chart drawn via custom Canvas (Modern Graphics)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "กราฟแนวโน้มสถิติคะแนนเฉลี่ย",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Compose Canvas Chart
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.background,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val scoreHistory = attempts.map { it.score }.reversed()
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val chartWidth = size.width
                                val chartHeight = size.height

                                // Draw Y axis grid lines (e.g. 200, 400, 600, 800)
                                val gridYCount = 4
                                for (i in 0..gridYCount) {
                                    val gridY = (chartHeight / gridYCount) * i
                                    drawLine(
                                        color = Color.LightGray.copy(alpha = 0.5f),
                                        start = Offset(0f, gridY),
                                        end = Offset(chartWidth, gridY),
                                        strokeWidth = 1f
                                    )
                                }

                                if (scoreHistory.size >= 2) {
                                    // Plot points and draw connecting path
                                    val maxScoreValue = 990f
                                    val minScoreValue = 10f
                                    val range = maxScoreValue - minScoreValue

                                    val xStep = chartWidth / (scoreHistory.size - 1)
                                    val points = scoreHistory.mapIndexed { idx, score ->
                                        val x = idx * xStep
                                        // Inverse Y because Canvas (0,0) is top-left
                                        val percent = (score - minScoreValue) / range
                                        val y = chartHeight - (chartHeight * percent)
                                        Offset(x, y)
                                    }

                                    val path = Path().apply {
                                        moveTo(points.first().x, points.first().y)
                                        for (i in 1 until points.size) {
                                            lineTo(points[i].x, points[i].y)
                                        }
                                    }

                                    // Draw path line
                                    drawPath(
                                        path = path,
                                        color = SecondaryBlue,
                                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                                    )

                                    // Draw node dots
                                    points.forEach { point ->
                                        drawCircle(
                                            color = PrimaryBlue,
                                            radius = 8f,
                                            center = point
                                        )
                                        drawCircle(
                                            color = Color.White,
                                            radius = 4f,
                                            center = point
                                        )
                                    }
                                } else if (scoreHistory.size == 1) {
                                    // Single data point
                                    val singleScore = scoreHistory.first()
                                    val percent = (singleScore - 10f) / 980f
                                    val y = chartHeight - (chartHeight * percent)
                                    drawCircle(
                                        color = PrimaryBlue,
                                        radius = 8f,
                                        center = Offset(chartWidth / 2f, y)
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 3: Strengths and Weaknesses breakdown
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "อัตราข้อผิดพลาดแยกตามหมวดหมู่ (%)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            weaknessStats.forEach { (category, errorRate) ->
                                val categoryTh = when (category) {
                                    "Prepositions" -> "คำบุพบท (Prepositions)"
                                    "Grammar" -> "ไวยากรณ์ (Grammar)"
                                    "Pronouns" -> "คำสรรพนาม (Pronouns)"
                                    "Conjunctions" -> "คำเชื่อม (Conjunctions)"
                                    "Vocabulary" -> "คำศัพท์ (Vocabulary)"
                                    else -> category
                                }

                                // High error rate = weakness (Red/Yellow), low error rate = strength (Green)
                                val color = when {
                                    errorRate > 50.0 -> IncorrectRed
                                    errorRate > 25.0 -> WarningYellow
                                    else -> CorrectGreen
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = categoryTh,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = String.format("%.1f%%", errorRate),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = color
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (errorRate / 100.0f).toFloat() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp),
                                        color = color,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        strokeCap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
