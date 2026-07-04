package com.tickit_final.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.tickit_final.data.local.entity.Goal

@Dao
interface GoalDao {

    @Insert
    suspend fun insert(goal: Goal)

    @Update
    suspend fun update(goal: Goal)

    @Delete
    suspend fun delete(goal: Goal)

    @Query("""
        SELECT *
        FROM goals
        WHERE user_id = :userId
        ORDER BY id DESC
    """)
    fun getAllGoal(userId: Long): LiveData<List<Goal>>

    @Query("""
        SELECT *
        FROM goals
        WHERE id = :id
        LIMIT 1
    """)
    suspend fun getGoal(id: Long): Goal?

}