package com.tickit_final.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.tickit_final.data.local.dao.TaskDao
import com.tickit_final.data.local.dao.UserDao
import com.tickit_final.data.local.dao.GoalDao
import com.tickit_final.data.local.dao.HabitDao
import com.tickit_final.data.local.entity.User
import com.tickit_final.data.local.entity.Task
import com.tickit_final.data.local.entity.Goal
import com.tickit_final.data.local.entity.Habit

@Database(
    entities = [
        User::class,
        Task::class,
        Goal::class,
        Habit::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao
    abstract fun goalDao(): GoalDao
    abstract fun habitDao(): HabitDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "tickit.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}