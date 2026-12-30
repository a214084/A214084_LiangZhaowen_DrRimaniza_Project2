package com.example.a214084_liangzhaowen_drrimaniza_project2

import androidx.room.Entity
import androidx.room.PrimaryKey

// ⭐️ [Project 2 - Room 支柱] 本地数据库实体类
// 作用：在 SQLite 中创建 water_logs 表，持久化保存饮水/节水记录
@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Int,
    val type: String, // "Intake" = drank water, "Saved" = saved water
    val quality: String = "Good"
)