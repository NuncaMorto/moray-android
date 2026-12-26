package com.moray.todo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ProjectEntity::class, TaskEntity::class, SubtaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MorayDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: MorayDatabase? = null

        fun getInstance(context: Context): MorayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MorayDatabase::class.java,
                    "moray_tasks.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
