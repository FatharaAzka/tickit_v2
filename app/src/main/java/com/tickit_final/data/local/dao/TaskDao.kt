package com.tickit_final.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.tickit_final.data.local.entity.Task

@Dao
interface TaskDao {

    @Insert
    suspend fun insert(task: Task)

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("""
    SELECT * FROM tasks
    WHERE user_id = :userId
    ORDER BY id DESC
    """)
    fun getAllTask(userId: Long): LiveData<List<Task>>

    @Query("""
        SELECT *
        FROM tasks
        WHERE id = :id
        LIMIT 1
    """)
    suspend fun getTask(id: Long): Task?

    @Query("""
        SELECT COUNT(*)
        FROM tasks
        WHERE user_id = :userId
    """)
    fun getTotalTask(userId: Long): LiveData<Int>

    @Query("""
        SELECT COUNT(*)
        FROM tasks
        WHERE user_id = :userId
        AND isCompleted = 1
    """)
    fun getCompletedTask(userId: Long): LiveData<Int>

    @Query("""
        SELECT COUNT(*)
        FROM tasks
        WHERE user_id = :userId
        AND isCompleted = 0
    """)
    fun getRemainingTask(userId: Long): LiveData<Int>

}