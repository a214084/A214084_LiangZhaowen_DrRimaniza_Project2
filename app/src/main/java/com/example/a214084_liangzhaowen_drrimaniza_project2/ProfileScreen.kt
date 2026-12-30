package com.example.a214084_liangzhaowen_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

private val BrandBlue = Color(0xFF1E88E5)
private val BrandBlueDark = Color(0xFF1565C0)
private val SoftBlueBg = Color(0xFFEAF4FE)
private val SoftGreenBg = Color(0xFFE8F5E9)
private val SoftGreenText = Color(0xFF2E7D32)
private val PageBg = Color(0xFFF4F8FC)

@Composable
fun ProfileScreen(navController: NavController, viewModel: AppViewModel) {
    val logs by viewModel.logsState.collectAsState()
    val goal by viewModel.dailyGoal.collectAsState()

    val intake = logs.filter { it.type == "Intake" }.sumOf { it.amount }
    val saved = logs.filter { it.type == "Saved" }.sumOf { it.amount }

    val hydrationUnlocked = intake >= goal
    val ecoUnlocked = saved >= 5000
    val activeUnlocked = logs.size >= 5

    var showResetDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(PageBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = BrandBlueDark)
                }
                Text("Profile & Achievements", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 资料卡
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(72.dp).background(BrandBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("LZ", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Liang Zhaowen", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1F2937))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Matric No: A214084", fontSize = 13.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(color = SoftBlueBg, shape = RoundedCornerShape(50)) {
                            Text(
                                "SDG 3 • Project 2",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandBlueDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 数据统计
            Text("Your Stats", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard("Intake", "$intake ml", SoftBlueBg, BrandBlueDark, Modifier.weight(1f))
                ProfileStatCard("Saved", "$saved ml", SoftGreenBg, SoftGreenText, Modifier.weight(1f))
                ProfileStatCard("Logs", "${logs.size}", Color.White, BrandBlueDark, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 成就墙
            Text("Achievements", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AchievementBadge("Hydration", "Reach goal", hydrationUnlocked, Modifier.weight(1f))
                AchievementBadge("Eco", "Save 5L", ecoUnlocked, Modifier.weight(1f))
                AchievementBadge("Active", "5 logs", activeUnlocked, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 目标信息
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Current Daily Goal", color = Color.Gray)
                        Text("$goal ml", fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Data stored offline in Room. Community data syncs via Firebase Firestore.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 危险操作
            Button(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Reset All Room Data", fontWeight = FontWeight.Bold)
            }
        }
    }

    // 确认弹窗
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset all local data?") },
            text = { Text("This will delete all water logs from Room Database and reset your daily goal to 2400 ml. This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetData()
                    showResetDialog = false
                }) { Text("Reset", color = Color(0xFFE53935)) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileStatCard(
    label: String,
    value: String,
    bg: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = bg) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
        }
    }
}

@Composable
private fun AchievementBadge(
    title: String,
    subtitle: String,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (unlocked) SoftGreenBg else Color(0xFFEFF3F8)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (unlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                contentDescription = null,
                tint = if (unlocked) SoftGreenText else Color.Gray,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (unlocked) SoftGreenText else Color.Gray
            )
            Text(subtitle, fontSize = 11.sp, color = Color.Gray)
        }
    }
}