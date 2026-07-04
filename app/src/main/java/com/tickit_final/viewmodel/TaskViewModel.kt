package com.tickit_final.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.tickit_final.data.local.database.AppDatabase
import com.tickit_final.data.local.entity.Task
import com.tickit_final.data.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    init {
        val dao = AppDatabase
            .getInstance(application)
            .taskDao()

        repository = TaskRepository(dao)
    }

    fun getAllTask(userId: Long): LiveData<List<Task>> {
        return repository.getAll(userId)
    }

    fun insert(task: Task) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insert(task)
        }
    }

    fun update(task: Task) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.update(task)
        }
    }

    fun delete(task: Task) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.delete(task)
        }
    }

    fun getTask(
        id: Long,
        onResult: (Task?) -> Unit
    ) {
        viewModelScope.launch {
            val task = withContext(Dispatchers.IO) {
                repository.getTask(id)
            }
            onResult(task)
        }
    }

    fun getTotalTask(userId: Long) =
        repository.getTotalTask(userId)

    fun getCompletedTask(userId: Long) =
        repository.getCompletedTask(userId)

    fun getRemainingTask(userId: Long) =
        repository.getRemainingTask(userId)
}