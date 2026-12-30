package com.example.a214084_liangzhaowen_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlin.math.roundToInt

private val BrandBlue = Color(0xFF1E88E5)
private val BrandBlueDark = Color(0xFF1565C0)
private val SoftBlueBg = Color(0xFFEAF4FE)
private val PageBg = Color(0xFFF4F8FC)

@Composable
fun CalculatorScreen(navController: NavController, viewModel: AppViewModel) {
    var weight by remember { mutableStateOf(60f) }
    var exercise by remember { mutableStateOf(30f) }
    var climateOffset by remember { mutableStateOf(0) } // 0 / 150 / 300

    val base = weight * 35f
    val exercisePart = exercise * 15f
    val total = (base + exercisePart + climateOffset).roundToInt()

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
                Column {
                    Text("Science Goal Calculator", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
                    Text("Personalized hydration target", fontSize = 13.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 体重滑块卡片
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Body Weight", fontWeight = FontWeight.Bold)
                        Text("${weight.roundToInt()} kg", color = BrandBlueDark, fontWeight = FontWeight.ExtraBold)
                    }
                    Slider(
                        value = weight,
                        onValueChange = { weight = it },
                        valueRange = 40f..120f
                    )
                    Text("Formula: weight × 35 ml", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 运动滑块卡片
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Exercise Duration", fontWeight = FontWeight.Bold)
                        Text("${exercise.roundToInt()} min", color = BrandBlueDark, fontWeight = FontWeight.ExtraBold)
                    }
                    Slider(
                        value = exercise,
                        onValueChange = { exercise = it },
                        valueRange = 0f..120f
                    )
                    Text("Formula: exercise × 15 ml", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 气候修正卡片
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Weather / Climate Adjustment", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Normal", 150 to "Warm +150", 300 to "Hot +300").forEach { (offset, label) ->
                            FilterChip(
                                selected = climateOffset == offset,
                                onClick = { climateOffset = offset },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 计算结果卡片
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SoftBlueBg)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Calculated Daily Goal", fontSize = 14.sp, color = BrandBlueDark)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("$total ml", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
                    Spacer(modifier = Modifier.height(12.dp))

                    // 公式拆解
                    FormulaRow("Base hydration", "${base.roundToInt()} ml")
                    FormulaRow("Exercise boost", "${exercisePart.roundToInt()} ml")
                    FormulaRow("Climate adjustment", "+$climateOffset ml")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // ⭐️ 调用 ViewModel 现有 3 参数方法，更新 StateFlow 的 dailyGoal
                    viewModel.calculateAndSetGoal(
                        weight = weight.roundToInt(),
                        exercise = exercise.roundToInt(),
                        tempOffset = climateOffset
                    )
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("Apply This Goal", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FormulaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = Color(0xFF37474F))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF37474F))
    }
}