package com.tickit_final.data.repository

import androidx.lifecycle.LiveData
import com.tickit_final.data.local.dao.TaskDao
import com.tickit_final.data.local.entity.Task

class TaskRepository(
    private val dao: TaskDao
) {

    fun getAll(userId: Long): LiveData<List<Task>> =
        dao.getAllTask(userId)

    suspend fun insert(task: Task) =
        dao.insert(task)

    suspend fun update(task: Task) =
        dao.update(task)

    suspend fun delete(task: Task) =
        dao.delete(task)

    suspend fun getTask(id: Long): Task? =
        dao.getTask(id)

    fun getTotalTask(userId: Long) =
        dao.getTotalTask(userId)

    fun getCompletedTask(userId: Long) =
        dao.getCompletedTask(userId)

    fun getRemainingTask(userId: Long) =
        dao.getRemainingTask(userId)
}