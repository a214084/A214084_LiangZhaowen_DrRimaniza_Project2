package com.example.a214084_liangzhaowen_drrimaniza_project2

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ⭐️ [Project 2] 核心 ViewModel
// 作用：统一管理 Room(本地)、Retrofit(API)、Firestore(云端) 状态
class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WaterLogRepository
    private val cloud = CommunityFirestore(application)

    // Room 数据 -> StateFlow 给 UI 收集
    val logsState: StateFlow<List<WaterLogEntity>>

    // 每日目标
    private val _dailyGoal = MutableStateFlow(2400)
    val dailyGoal: StateFlow<Int> = _dailyGoal.asStateFlow()

    // 天气 API 状态
    private val _weather = MutableStateFlow<CurrentWeather?>(null)
    val weather: StateFlow<CurrentWeather?> = _weather.asStateFlow()

    // 云端社区状态
    private val _community = MutableStateFlow<List<CommunityItem>>(emptyList())
    val community: StateFlow<List<CommunityItem>> = _community.asStateFlow()

    // 云端状态提示
    private val _cloudMessage = MutableStateFlow("")
    val cloudMessage: StateFlow<String> = _cloudMessage.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = WaterLogRepository(db.waterLogDao())

        logsState = repository.allLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // 启动 Firestore 实时监听
        viewModelScope.launch {
            cloud.listenCommunity().collect { list ->
                _community.value = list
            }
        }
    }

    // Room 添加记录
    fun addLog(amount: Int, type: String, quality: String = "Good") {
        if (amount <= 0) return
        viewModelScope.launch {
            repository.insert(WaterLogEntity(amount = amount, type = type, quality = quality))
        }
    }

    // Room 单条删除
    fun deleteLog(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    // 清空 Room
    fun resetData() {
        viewModelScope.launch {
            repository.clearAll()
            _dailyGoal.value = 2400
        }
    }

    // 科学计算目标
    fun calculateAndSetGoal(weight: Int, exercise: Int, tempOffset: Int = 0) {
        val newGoal = (weight * 35) + (exercise * 15) + tempOffset
        _dailyGoal.value = if (newGoal > 0) newGoal else 2400
    }

    // ⭐️ Retrofit API 调用
    fun fetchWeather(lat: Double, lon: Double) {
        viewModelScope.launch {
            try {
                val response = WeatherApiClient.service.getWeather(lat, lon)
                _weather.value = response.current
            } catch (e: Exception) {
                _weather.value = CurrentWeather(0.0, 0)
            }
        }
    }

    // ⭐️ Firestore 上传捐赠
    fun donateToCommunity(amount: Int, message: String) {
        viewModelScope.launch {
            val ok = cloud.donate(
                CommunityItem(
                    userName = "A214084",
                    amount = amount,
                    message = message
                )
            )
            _cloudMessage.value = if (ok) "Uploaded to Firestore!" else "Firebase not configured"
        }
    }
}