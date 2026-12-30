package com.example.a214084_liangzhaowen_drrimaniza_project2

import kotlinx.coroutines.flow.Flow

// ⭐️ [Project 2 - MVVM 架构] Repository 层
// 作用：隔离 ViewModel 和 DAO，方便以后替换数据源（如加网络同步）
class WaterLogRepository(private val dao: WaterLogDao) {

    val allLogs: Flow<List<WaterLogEntity>> = dao.getAllLogs()

    suspend fun insert(log: WaterLogEntity) {
        dao.insert(log)
    }

    suspend fun deleteById(id: Int) {
        dao.deleteById(id)
    }

    suspend fun clearAll() {
        dao.deleteAll()
    }
}