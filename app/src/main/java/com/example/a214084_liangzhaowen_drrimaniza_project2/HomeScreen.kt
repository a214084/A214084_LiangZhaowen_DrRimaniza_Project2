package com.example.a214084_liangzhaowen_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// ⭐️ 统一品牌蓝色系，避免默认主题紫色轨道破坏视觉
private val BrandBlue = Color(0xFF1E88E5)
private val BrandBlueDark = Color(0xFF1565C0)
private val SoftBlueBg = Color(0xFFEAF4FE)
private val SoftGreenBg = Color(0xFFE8F5E9)
private val SoftGreenText = Color(0xFF2E7D32)
private val PageBg = Color(0xFFF4F8FC)

@Composable
fun HomeScreen(navController: NavController, viewModel: AppViewModel) {
    // ⭐️ [Project 2] 收集 Room 数据库 Flow 与每日目标（逻辑未改）
    val logs by viewModel.logsState.collectAsState()
    val goal by viewModel.dailyGoal.collectAsState()

    val intake = logs.filter { it.type == "Intake" }.sumOf { it.amount }
    val saved = logs.filter { it.type == "Saved" }.sumOf { it.amount }
    val progress = if (goal > 0) (intake.toFloat() / goal.toFloat()).coerceIn(0f, 1f) else 0f
    val percent = (progress * 100).toInt()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding() // ⭐️ 避开状态栏和挖孔
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ================= 顶部品牌栏 =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AquaTrack",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandBlueDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        color = SoftBlueBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "SDG 3  •  A214084",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { navController.navigate("profile") }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Profile",
                            tint = BrandBlueDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ================= Hero 进度卡片 =================
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 圆环 + 百分比徽章
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(190.dp),
                            color = BrandBlue,
                            strokeWidth = 16.dp,
                            trackColor = SoftBlueBg, // ⭐️ 明确用浅蓝轨道，不再发紫
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                color = SoftBlueBg,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "$percent%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandBlueDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "$intake",
                                fontSize = 46.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrandBlueDark
                            )
                            Text(
                                text = "of $goal ml",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 饮水与节水 mini 统计
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MiniStatCard(
                            title = "Drink Target",
                            value = "$goal ml",
                            background = SoftBlueBg,
                            textColor = BrandBlueDark,
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatCard(
                            title = "Water Saved",
                            value = "$saved ml",
                            background = SoftGreenBg,
                            textColor = SoftGreenText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ================= 主操作按钮 =================
            Button(
                onClick = { navController.navigate("add_log") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandBlue,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add New Log",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // ================= 功能模块标题 =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tools & Insights",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
                Text(
                    text = "7 modules",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ================= 2 列功能卡片网格 =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureTile(
                    title = "History",
                    subtitle = "Room logs & delete",
                    icon = Icons.Default.List,
                    accentBg = Color(0xFFE3F2FD),
                    accentColor = Color(0xFF1565C0),
                    onClick = { navController.navigate("history") },
                    modifier = Modifier.weight(1f)
                )
                FeatureTile(
                    title = "Goal Calculator",
                    subtitle = "Science-based target",
                    icon = Icons.Default.Edit,
                    accentBg = Color(0xFFE8F5E9),
                    accentColor = Color(0xFF2E7D32),
                    onClick = { navController.navigate("calculator") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureTile(
                    title = "Live Weather",
                    subtitle = "Retrofit REST API",
                    icon = Icons.Default.Refresh,
                    accentBg = Color(0xFFFFF3E0),
                    accentColor = Color(0xFFEF6C00),
                    onClick = { navController.navigate("weather_api") },
                    modifier = Modifier.weight(1f)
                )
                FeatureTile(
                    title = "Sensors",
                    subtitle = "GPS & shake to log",
                    icon = Icons.Default.LocationOn,
                    accentBg = Color(0xFFF3E5F5),
                    accentColor = Color(0xFF6A1B9A),
                    onClick = { navController.navigate("sensor_gps") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureTile(
                    title = "Community Wall",
                    subtitle = "Firebase Firestore",
                    icon = Icons.Default.Share,
                    accentBg = Color(0xFFE0F7FA),
                    accentColor = Color(0xFF00838F),
                    onClick = { navController.navigate("community_cloud") },
                    modifier = Modifier.weight(1f)
                )
                FeatureTile(
                    title = "Profile",
                    subtitle = "Badges & reset data",
                    icon = Icons.Default.Person,
                    accentBg = Color(0xFFEDE7F6),
                    accentColor = Color(0xFF4527A0),
                    onClick = { navController.navigate("profile") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 第 7 个模块做成全宽横幅，收尾更平衡
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate("about_sdg") },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SoftBlueBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = BrandBlueDark
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "About SDG 6 & Architecture",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F2937)
                        )
                        Text(
                            text = "Problem statement and 4 technical pillars",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "View",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ⭐️ 迷你统计胶囊卡片
@Composable
private fun MiniStatCard(
    title: String,
    value: String,
    background: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = background
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = textColor.copy(alpha = 0.75f),
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
        }
    }
}

// ⭐️ 2 列功能卡片
@Composable
private fun FeatureTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentBg: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}