package com.example.a214084_liangzhaowen_drrimaniza_project2

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// ⭐️ [Project 2 - Room 支柱] DAO 数据访问对象
// 作用：定义 insert / query / delete，支持 Flow 自动刷新 UI
@Dao
interface WaterLogDao {

    @Insert
    suspend fun insert(log: WaterLogEntity)

    @Query("SELECT * FROM water_logs ORDER BY id DESC")
    fun getAllLogs(): Flow<List<WaterLogEntity>>

    // ⭐️ 单条删除：回应老师上次 Q&A 关于 delete 的提问
    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteById(id: Int)

    // 清空全部数据
    @Query("DELETE FROM water_logs")
    suspend fun deleteAll()
}