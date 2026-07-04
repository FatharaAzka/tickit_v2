package com.tickit_final.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.tickit_final.data.local.entity.Habit

@Dao
interface HabitDao {

    @Insert
    suspend fun insert(habit: Habit)

    @Update
    suspend fun update(habit: Habit)

    @Delete
    suspend fun delete(habit: Habit)

    @Query("""
        SELECT *
        FROM habits
        WHERE user_id = :userId
        ORDER BY id DESC
    """)
    fun getAllHabit(userId: Long): LiveData<List<Habit>>

    @Query("""
        SELECT *
        FROM habits
        WHERE id = :id
        LIMIT 1
    """)
    suspend fun getHabit(id: Long): Habit?

}