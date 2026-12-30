package com.example.a214084_liangzhaowen_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

private val BrandBlue = Color(0xFF1E88E5)
private val BrandBlueDark = Color(0xFF1565C0)
private val SoftBlueBg = Color(0xFFEAF4FE)
private val PageBg = Color(0xFFF4F8FC)

@Composable
fun AboutScreen(navController: NavController) {
    val screens = listOf(
        "1. Home Dashboard",
        "2. Add Log",
        "3. History & Delete",
        "4. Science Goal Calculator",
        "5. Live Weather (Retrofit)",
        "6. Sensors (GPS + Accelerometer)",
        "7. Community Wall (Firestore)",
        "8. Profile & Achievements",
        "9. About SDG 3 & Tech"
    )

    val techStack = listOf(
        "Kotlin", "Jetpack Compose", "Material 3", "Navigation Compose",
        "ViewModel", "StateFlow", "Room Database", "Retrofit", "Gson",
        "Firebase Firestore", "GPS LocationManager", "Accelerometer Sensor"
    )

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
                    Text("About AquaTrack 2.0", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
                    Text("SDG 3 • Project 2", fontSize = 13.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SDG Problem & Solution
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = BrandBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SDG 3: Good Health and well being", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Problem: People often lack awareness of daily water intake and water waste.",
                        fontSize = 14.sp,
                        color = Color(0xFF37474F)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Solution: AquaTrack tracks personal hydration, calculates scientific goals, gives weather-aware advice, and enables community water-saving contributions.",
                        fontSize = 14.sp,
                        color = Color(0xFF37474F)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 四大技术支柱
            Text("Four Technical Pillars", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
            Spacer(modifier = Modifier.height(10.dp))

            PillarCard(
                icon = Icons.Default.Build,
                title = "Local Persistence — Room Database",
                desc = "WaterLogEntity + DAO + Repository + Singleton AppDatabase. Offline data survives app restarts."
            )
            Spacer(modifier = Modifier.height(10.dp))
            PillarCard(
                icon = Icons.Default.Refresh,
                title = "Internet Data — Retrofit REST API",
                desc = "Open-Meteo API fetches live temperature and humidity using latitude and longitude."
            )
            Spacer(modifier = Modifier.height(10.dp))
            PillarCard(
                icon = Icons.Default.LocationOn,
                title = "Hardware Sensors — GPS + Accelerometer",
                desc = "LocationManager gets GPS coordinates; SensorEventListener detects shaking to log 250 ml."
            )
            Spacer(modifier = Modifier.height(10.dp))
            PillarCard(
                icon = Icons.Default.Cloud,
                title = "Cloud Integration — Firebase Firestore",
                desc = "Community donations are stored in Firestore and updated in real time via snapshot listeners."
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 9 屏导航地图
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("9-Screen Navigation Flow", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
                    Spacer(modifier = Modifier.height(10.dp))
                    screens.forEach { s ->
                        Text(s, fontSize = 14.sp, color = BrandBlueDark, modifier = Modifier.padding(vertical = 3.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 技术栈
            Text("Tech Stack", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                techStack.joinToString(" • "),
                fontSize = 13.sp,
                color = Color(0xFF37474F),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                color = SoftBlueBg,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Student", fontSize = 12.sp, color = Color.Gray)
                    Text("Liang Zhaowen — A214084", fontWeight = FontWeight.Bold, color = BrandBlueDark)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Instructor", fontSize = 12.sp, color = Color.Gray)
                    Text("Dr Rimaniza", fontWeight = FontWeight.Bold, color = BrandBlueDark)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PillarCard(icon: ImageVector, title: String, desc: String) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(SoftBlueBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = BrandBlueDark)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1F2937))
                Spacer(modifier = Modifier.height(3.dp))
                Text(desc, fontSize = 12.sp, color = Color.Gray, lineHeight = 17.sp)
            }
        }
    }
}