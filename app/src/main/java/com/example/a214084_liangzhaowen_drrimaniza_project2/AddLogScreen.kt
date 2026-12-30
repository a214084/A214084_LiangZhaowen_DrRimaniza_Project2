package com.example.a214084_liangzhaowen_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun AddLogScreen(navController: NavController, viewModel: AppViewModel) {
    // ⭐️ [Lab 5 / Project 2] 读取 Room 当前状态，用于保存前预览
    val logs by viewModel.logsState.collectAsState()
    val goal by viewModel.dailyGoal.collectAsState()

    var amountText by remember { mutableStateOf("") }
    var isSaved by remember { mutableStateOf(false) }
    var quality by remember { mutableStateOf("Good") }

    val amount = amountText.toIntOrNull() ?: 0
    val currentIntake = logs.filter { it.type == "Intake" }.sumOf { it.amount }
    val currentSaved = logs.filter { it.type == "Saved" }.sumOf { it.amount }
    val nextIntake = if (!isSaved) currentIntake + amount else currentIntake
    val nextSaved = if (isSaved) currentSaved + amount else currentSaved
    val nextProgress = if (goal > 0) (nextIntake.toFloat() / goal.toFloat()).coerceIn(0f, 1f) else 0f

    val quickAmounts = listOf(200, 300, 500, 1000)
    val qualities = listOf("Good", "Average", "Poor")

    Box(modifier = Modifier.fillMaxSize().background(PageBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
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
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text("Add New Log", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
                    Text("Record drinking or saved water", fontSize = 13.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 类型切换卡片
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TypeSelectCard(
                    title = "Drank Water",
                    subtitle = "Hydration",
                    selected = !isSaved,
                    selectedBg = SoftBlueBg,
                    selectedColor = BrandBlueDark,
                    onClick = { isSaved = false },
                    modifier = Modifier.weight(1f)
                )
                TypeSelectCard(
                    title = "Saved Water",
                    subtitle = "Eco action",
                    selected = isSaved,
                    selectedBg = SoftGreenBg,
                    selectedColor = SoftGreenText,
                    onClick = { isSaved = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 输入金额卡片
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Amount", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1F2937))
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input ->
                            // 只允许数字输入，避免 toIntOrNull 变成 0 的尴尬
                            amountText = input.filter { it.isDigit() }
                        },
                        label = { Text("Milliliters (ml)") },
                        trailingIcon = { Text("ml", color = Color.Gray, modifier = Modifier.padding(end = 12.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        quickAmounts.forEach { q ->
                            AssistChip(
                                onClick = { amountText = q.toString() },
                                label = { Text("+$q") },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (amount == q) SoftBlueBg else Color(0xFFF6F8FA)
                                )
                            )
                        }
                    }
                }
            }

            // 饮水时选择水质
            if (!isSaved) {
                Spacer(modifier = Modifier.height(16.dp))
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Water Quality", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1F2937))
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            qualities.forEach { q ->
                                FilterChip(
                                    selected = quality == q,
                                    onClick = { quality = q },
                                    label = { Text(q) },
                                    leadingIcon = if (quality == q) {
                                        { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 实时预览卡片
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Preview", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1F2937))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Record type", color = Color.Gray)
                        Text(if (isSaved) "Saved Water" else "Drank Water", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Current total", color = Color.Gray)
                        Text("${if (isSaved) currentSaved else currentIntake} ml", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("After saving", color = Color.Gray)
                        Text(
                            text = "${if (isSaved) nextSaved else nextIntake} ml",
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSaved) SoftGreenText else BrandBlueDark
                        )
                    }

                    if (!isSaved) {
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { nextProgress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            color = BrandBlue,
                            trackColor = SoftBlueBg
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Goal progress after this log: ${(nextProgress * 100).toInt()}%",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 保存按钮
            Button(
                onClick = {
                    if (amount > 0) {
                        // ⭐️ 写入 Room；同时保留 quality 字段
                        viewModel.addLog(
                            amount = amount,
                            type = if (isSaved) "Saved" else "Intake",
                            quality = if (isSaved) "Good" else quality
                        )
                        navController.popBackStack()
                    }
                },
                enabled = amount > 0,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text(
                    text = if (amount > 0) "Save Record" else "Enter an amount",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel")
            }
        }
    }
}

@Composable
private fun TypeSelectCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    selectedBg: Color,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) selectedBg else Color.White,
        shadowElevation = if (selected) 0.dp else 2.dp,
        border = if (selected) androidx.compose.foundation.BorderStroke(1.5.dp, selectedColor) else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (selected) selectedColor else Color(0xFF1F2937)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
    }
}