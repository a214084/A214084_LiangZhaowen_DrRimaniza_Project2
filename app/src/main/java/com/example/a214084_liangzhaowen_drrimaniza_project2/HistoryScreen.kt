package com.example.a214084_liangzhaowen_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

private val BrandBlueDark = Color(0xFF1565C0)
private val SoftBlueBg = Color(0xFFEAF4FE)
private val SoftGreenBg = Color(0xFFE8F5E9)
private val SoftGreenText = Color(0xFF2E7D32)
private val PageBg = Color(0xFFF4F8FC)

@Composable
fun HistoryScreen(navController: NavController, viewModel: AppViewModel) {
    // ⭐️ [Project 2 - Room] 收集 Room Flow，数据库变化自动刷新
    val logs by viewModel.logsState.collectAsState()
    var filter by remember { mutableStateOf("All") }

    val filtered = when (filter) {
        "Intake" -> logs.filter { it.type == "Intake" }
        "Saved" -> logs.filter { it.type == "Saved" }
        else -> logs
    }

    val totalIntake = logs.filter { it.type == "Intake" }.sumOf { it.amount }
    val totalSaved = logs.filter { it.type == "Saved" }.sumOf { it.amount }

    Box(modifier = Modifier.fillMaxSize().background(PageBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(20.dp)
        ) {
            // 顶部栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = BrandBlueDark)
                }
                Column {
                    Text("History Logs", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
                    Text("Stored locally with Room Database", fontSize = 13.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 汇总卡片
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMiniCard("Logs", "${logs.size}", SoftBlueBg, BrandBlueDark, Modifier.weight(1f))
                SummaryMiniCard("Intake", "$totalIntake ml", Color.White, BrandBlueDark, Modifier.weight(1f))
                SummaryMiniCard("Saved", "$totalSaved ml", SoftGreenBg, SoftGreenText, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 筛选芯片
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Intake", "Saved").forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filtered.isEmpty()) {
                // 空状态
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("No records found", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Add your first water log to see it here.", fontSize = 14.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = { navController.navigate("add_log") },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add New Log")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // ⭐️ key 用 Room 自增 id，删除时列表不会错位
                    items(filtered, key = { it.id }) { log ->
                        val isIntake = log.type == "Intake"
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(if (isIntake) SoftBlueBg else SoftGreenBg, RoundedCornerShape(13.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(if (isIntake) "D" else "S", fontWeight = FontWeight.ExtraBold, color = if (isIntake) BrandBlueDark else SoftGreenText)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (isIntake) "Drank Water" else "Saved Water",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color(0xFF1F2937)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        if (isIntake) "Quality: ${log.quality}" else "Eco contribution",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "${log.amount} ml",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = if (isIntake) BrandBlueDark else SoftGreenText
                                    )
                                    // ⭐️ 单条删除：调用 Room deleteById
                                    IconButton(
                                        onClick = { viewModel.deleteLog(log.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFE53935), modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMiniCard(
    label: String,
    value: String,
    bg: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = bg) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
        }
    }
}