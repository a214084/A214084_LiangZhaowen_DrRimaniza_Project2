package com.example.a214084_liangzhaowen_drrimaniza_project2

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlin.math.sqrt

private val BrandBlue = Color(0xFF1E88E5)
private val BrandBlueDark = Color(0xFF1565C0)
private val SoftBlueBg = Color(0xFFEAF4FE)
private val SoftGreenBg = Color(0xFFE8F5E9)
private val SoftGreenText = Color(0xFF2E7D32)
private val PageBg = Color(0xFFF4F8FC)

@SuppressLint("MissingPermission")
@Composable
fun SensorScreen(navController: NavController, viewModel: AppViewModel) {
    val context = LocalContext.current
    var lat by remember { mutableStateOf(0.0) }
    var lon by remember { mutableStateOf(0.0) }
    var accelText by remember { mutableStateOf("0.0, 0.0, 0.0") }
    var magnitudeText by remember { mutableStateOf("0.0") }
    var shakeMessage by remember { mutableStateOf("") }
    var shakeCount by remember { mutableIntStateOf(0) }
    val lastShakeTime = remember { mutableStateOf(0L) }

    val weather by viewModel.weather.collectAsState()

    // 请求定位权限
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // ⭐️ [Project 2 - Sensor 支柱] 加速度计监听 + 摇一摇自动记录
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                accelText = "%.1f, %.1f, %.1f".format(x, y, z)

                val magnitude = sqrt((x * x + y * y + z * z).toDouble())
                magnitudeText = "%.1f".format(magnitude)

                val now = System.currentTimeMillis()
                if (magnitude > 12.0 && now - lastShakeTime.value > 2000) {
                    lastShakeTime.value = now
                    shakeCount++
                    // ⭐️ 摇动触发，自动写入 Room
                    viewModel.addLog(250, "Intake")
                    shakeMessage = "Shake detected! Logged 250 ml."
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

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
                    Text("Hardware Sensors", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
                    Text("GPS Location + Accelerometer", fontSize = 13.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // GPS 卡片
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("GPS Location", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1F2937))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        InfoPill("Latitude", if (lat == 0.0) "--" else "%.4f".format(lat), Modifier.weight(1f))
                        InfoPill("Longitude", if (lon == 0.0) "--" else "%.4f".format(lon), Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            try {
                                val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                                val loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                                    ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                                if (loc != null) {
                                    lat = loc.latitude
                                    lon = loc.longitude
                                }
                            } catch (_: Exception) { }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Read GPS Location")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            if (lat != 0.0 && lon != 0.0) {
                                // ⭐️ 传感器坐标联动 Retrofit API
                                viewModel.fetchWeather(lat, lon)
                            }
                        },
                        enabled = lat != 0.0 && lon != 0.0,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Fetch Weather at My Location")
                    }

                    if (weather != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Local weather: ${weather!!.temperature} °C, ${weather!!.humidity}% humidity",
                            fontSize = 13.sp,
                            color = BrandBlueDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 加速度计卡片
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Accelerometer", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1F2937))
                        Surface(color = SoftGreenBg, shape = RoundedCornerShape(50)) {
                            Text(
                                "Shakes: $shakeCount",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftGreenText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("X, Y, Z: $accelText", fontSize = 14.sp, color = Color(0xFF37474F))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Magnitude: $magnitudeText", fontSize = 14.sp, color = Color(0xFF37474F))

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = SoftBlueBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Shake your phone strongly to automatically log 250 ml into Room.",
                            fontSize = 13.sp,
                            color = BrandBlueDark,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 手动测试按钮，方便演示或模拟器无传感器
                    OutlinedButton(
                        onClick = {
                            shakeCount++
                            viewModel.addLog(250, "Intake")
                            shakeMessage = "Manual sensor log: 250 ml added."
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Simulate Shake (+250 ml)")
                    }

                    if (shakeMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(shakeMessage, color = SoftGreenText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = SoftBlueBg, shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(3.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlueDark)
        }
    }
}