package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.TOEICViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: TOEICViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()
                val isLoggedIn by viewModel.isLoggedIn.collectAsState()

                // State to control Start Exam Dialog
                var showStartExamDialog by remember { mutableStateOf(false) }

                if (!isLoggedIn) {
                    LoginScreen(viewModel = viewModel)
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            // Render Bottom Nav only for top-level tabs
                            if (currentScreen in listOf(Screen.HOME, Screen.EXAMS, Screen.STATS, Screen.PROFILE)) {
                                Column {
                                    HorizontalDivider(
                                        modifier = Modifier.fillMaxWidth(),
                                        thickness = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                    NavigationBar(
                                        modifier = Modifier.testTag("bottom_nav_bar"),
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        tonalElevation = 0.dp
                                    ) {
                                    NavigationBarItem(
                                        selected = currentScreen == Screen.HOME,
                                        onClick = { viewModel.navigateTo(Screen.HOME) },
                                        icon = { Icon(Icons.Default.Home, contentDescription = "หน้าแรก") },
                                        label = { Text("หน้าแรก") },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = PrimaryBlue,
                                            selectedTextColor = PrimaryBlue,
                                            indicatorColor = com.example.ui.theme.SurfaceContainer,
                                            unselectedIconColor = com.example.ui.theme.OnSurfaceVariantText,
                                            unselectedTextColor = com.example.ui.theme.OnSurfaceVariantText
                                        ),
                                        modifier = Modifier.testTag("nav_home")
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen == Screen.EXAMS,
                                        onClick = { showStartExamDialog = true },
                                        icon = { Icon(Icons.Default.Description, contentDescription = "สอบจำลอง") },
                                        label = { Text("สอบจำลอง") },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = PrimaryBlue,
                                            selectedTextColor = PrimaryBlue,
                                            indicatorColor = com.example.ui.theme.SurfaceContainer,
                                            unselectedIconColor = com.example.ui.theme.OnSurfaceVariantText,
                                            unselectedTextColor = com.example.ui.theme.OnSurfaceVariantText
                                        ),
                                        modifier = Modifier.testTag("nav_exams")
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen == Screen.STATS,
                                        onClick = { viewModel.navigateTo(Screen.STATS) },
                                        icon = { Icon(Icons.Default.Leaderboard, contentDescription = "วิเคราะห์") },
                                        label = { Text("วิเคราะห์") },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = PrimaryBlue,
                                            selectedTextColor = PrimaryBlue,
                                            indicatorColor = com.example.ui.theme.SurfaceContainer,
                                            unselectedIconColor = com.example.ui.theme.OnSurfaceVariantText,
                                            unselectedTextColor = com.example.ui.theme.OnSurfaceVariantText
                                        ),
                                        modifier = Modifier.testTag("nav_stats")
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen == Screen.PROFILE,
                                        onClick = { viewModel.navigateTo(Screen.PROFILE) },
                                        icon = { Icon(Icons.Default.Person, contentDescription = "โปรไฟล์") },
                                        label = { Text("โปรไฟล์") },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = PrimaryBlue,
                                            selectedTextColor = PrimaryBlue,
                                            indicatorColor = com.example.ui.theme.SurfaceContainer,
                                            unselectedIconColor = com.example.ui.theme.OnSurfaceVariantText,
                                            unselectedTextColor = com.example.ui.theme.OnSurfaceVariantText
                                        ),
                                        modifier = Modifier.testTag("nav_profile")
                                    )
                                }
                            }
                        }
                    }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            when (currentScreen) {
                                Screen.HOME -> HomeScreen(viewModel = viewModel)
                                Screen.EXAMS -> HomeScreen(viewModel = viewModel) // fallback tab rendering
                                Screen.STATS -> StatsScreen(viewModel = viewModel)
                                Screen.PROFILE -> ProfileScreen(viewModel = viewModel)
                                Screen.GOALS -> GoalScreen(viewModel = viewModel)
                                Screen.PRACTICE -> PracticeScreen(viewModel = viewModel)
                            }

                            // Start Exam Custom Dialog Flow
                            if (showStartExamDialog) {
                                AlertDialog(
                                    onDismissRequest = { showStartExamDialog = false },
                                    title = { Text("ฝึกซ้อมสอบ TOEIC ชุดใหม่", fontWeight = FontWeight.Bold, color = PrimaryBlue) },
                                    text = {
                                        Text(
                                            "ระบบอัจฉริยะจะทำการสุ่มเลือกข้อสอบ 10 ข้อ โดยระบบจะเริ่มที่ความยากระดับปานกลาง (Medium) " +
                                            "และปรับลดหรือเพิ่มความยากให้เหมาะสมกับทักษะของคุณโดยอัตโนมัติแบบเรียลไทม์ " +
                                            "พร้อมรายงานผลการสอบและคำอธิบายภาษาไทยอย่างละเอียดเมื่อทำเสร็จ",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    confirmButton = {
                                        Button(
                                            onClick = {
                                                showStartExamDialog = false
                                                viewModel.startPracticeSession(10)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                                        ) {
                                            Text("เริ่มทำข้อสอบ")
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showStartExamDialog = false }) {
                                            Text("ยกเลิก")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
