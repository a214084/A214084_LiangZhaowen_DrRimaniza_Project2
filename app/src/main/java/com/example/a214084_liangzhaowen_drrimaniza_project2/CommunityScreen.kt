package com.example.a214084_liangzhaowen_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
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
fun CommunityScreen(navController: NavController, viewModel: AppViewModel) {
    // ⭐️ [Project 2 - Cloud 支柱] Firestore 实时列表
    val communityList by viewModel.community.collectAsState()
    val cloudMessage by viewModel.cloudMessage.collectAsState()

    var amountText by remember { mutableStateOf("") }
    var messageText by remember { mutableStateOf("") }

    val quickAmounts = listOf(250, 500, 1000, 2000)
    val totalCommunitySaved = communityList.sumOf { it.amount }

    Box(modifier = Modifier.fillMaxSize().background(PageBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = BrandBlueDark)
                }
                Column {
                    Text("Community Water Wall", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
                    Text("Firebase Firestore cloud sync", fontSize = 13.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 社区总览
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(modifier = Modifier.weight(1f), color = SoftBlueBg, shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Contributors", fontSize = 11.sp, color = Color.Gray)
                        Text("${communityList.size}", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
                    }
                }
                Surface(modifier = Modifier.weight(1f), color = SoftGreenBg, shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Saved", fontSize = 11.sp, color = Color.Gray)
                        Text("$totalCommunitySaved ml", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SoftGreenText)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 捐赠表单
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Donate Your Saved Water", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1F2937))
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Saved Water (ml)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        quickAmounts.forEach { q ->
                            AssistChip(
                                onClick = { amountText = q.toString() },
                                label = { Text("+$q") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        label = { Text("Message to Community") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val amt = amountText.toIntOrNull() ?: 0
                            if (amt > 0) {
                                // ⭐️ 写入 Firestore
                                viewModel.donateToCommunity(amt, messageText.ifBlank { "Saving water for SDG 6" })
                                amountText = ""
                                messageText = ""
                            }
                        },
                        enabled = (amountText.toIntOrNull() ?: 0) > 0,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Donate to Cloud Community", fontWeight = FontWeight.Bold)
                    }

                    if (cloudMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(cloudMessage, fontSize = 13.sp, color = BrandBlueDark, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("Live Cloud Feed", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
            Spacer(modifier = Modifier.height(8.dp))

            if (communityList.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No cloud donations yet", color = Color.Gray, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Be the first to contribute!", color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(communityList, key = { if (it.id.isNotEmpty()) it.id else it.hashCode().toString() }) { item ->
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(SoftBlueBg, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        item.userName.take(1).ifEmpty { "U" },
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BrandBlueDark
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.userName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1F2937))
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(item.message, fontSize = 13.sp, color = Color.Gray)
                                }
                                Surface(color = SoftGreenBg, shape = RoundedCornerShape(50)) {
                                    Text(
                                        "${item.amount} ml",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SoftGreenText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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