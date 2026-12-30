package com.example.a214084_liangzhaowen_drrimaniza_project2

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// ⭐️ [Project 2 - Room 支柱] Room 数据库单例
// 作用：防止重复创建数据库实例，避免内存泄漏
@Database(entities = [WaterLogEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun waterLogDao(): WaterLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aquatrack_project2.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}