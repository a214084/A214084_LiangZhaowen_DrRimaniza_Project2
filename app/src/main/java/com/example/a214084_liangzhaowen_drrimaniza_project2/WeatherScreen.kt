package com.example.a214084_liangzhaowen_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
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
private val PageBg = Color(0xFFF4F8FC)

@Composable
fun WeatherScreen(navController: NavController, viewModel: AppViewModel) {
    // ⭐️ [Project 2 - API 支柱] 收集 Retrofit 返回的实时天气
    val weather by viewModel.weather.collectAsState()

    // 默认城市快捷芯片，方便现场演示无需 GPS
    val cities = listOf(
        Triple("Kuala Lumpur", 3.139, 101.6869),
        Triple("Penang", 5.4141, 100.3288),
        Triple("Johor Bahru", 1.4927, 103.7414),
        Triple("Kuching", 1.5535, 110.3593),
        Triple("Kota Kinabalu", 5.9804, 116.0735)
    )
    var selectedCity by remember { mutableStateOf(cities[0]) }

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
                    Text("Live Weather", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
                    Text("Open-Meteo REST API via Retrofit", fontSize = 13.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 城市选择
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Choose a city", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(cities[0], cities[1], cities[2]).forEach { city ->
                            FilterChip(
                                selected = selectedCity.first == city.first,
                                onClick = { selectedCity = city },
                                label = { Text(city.first) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(cities[3], cities[4]).forEach { city ->
                            FilterChip(
                                selected = selectedCity.first == city.first,
                                onClick = { selectedCity = city },
                                label = { Text(city.first) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    // ⭐️ 调用 ViewModel.fetchWeather -> Retrofit 请求
                    viewModel.fetchWeather(selectedCity.second, selectedCity.third)
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Fetch Live Weather for ${selectedCity.first}", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(18.dp))

            weather?.let { w ->
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(selectedCity.first, fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Temperature", fontSize = 12.sp, color = Color.Gray)
                                Text("${w.temperature} °C", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Humidity", fontSize = 12.sp, color = Color.Gray)
                                Text("${w.humidity} %", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.4f))
                        Spacer(modifier = Modifier.height(16.dp))

                        val advice = when {
                            w.temperature >= 30.0 -> "High temperature: add +300 ml to today's target."
                            w.temperature >= 24.0 -> "Warm weather: keep your normal hydration goal."
                            else -> "Cool weather: drink regularly and avoid dehydration."
                        }
                        Text("Hydration Advice", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1F2937))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(advice, fontSize = 14.sp, color = BrandBlueDark)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 实用性：把高温建议应用到目标
                OutlinedButton(
                    onClick = {
                        val offset = if (w.temperature >= 30.0) 300 else 0
                        viewModel.calculateAndSetGoal(70, 30, offset)
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (w.temperature >= 30.0) "Apply Hot-Weather Goal (+300 ml)" else "Recalculate Standard Goal")
                }
            } ?: Column(
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Tap fetch to load live weather", color = Color.Gray, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Data source: api.open-meteo.com", fontSize = 12.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}