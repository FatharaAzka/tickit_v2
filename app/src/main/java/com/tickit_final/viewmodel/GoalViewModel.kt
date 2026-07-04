package com.tickit_final.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.tickit_final.data.local.database.AppDatabase
import com.tickit_final.data.local.entity.Goal
import com.tickit_final.data.repository.GoalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GoalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GoalRepository

    init {
        val dao = AppDatabase
            .getInstance(application)
            .goalDao()

        repository = GoalRepository(dao)
    }

    fun getAllGoal(userId: Long): LiveData<List<Goal>> {
        return repository.getAll(userId)
    }

    fun getGoal(
        id: Long,
        callback: (Goal?) -> Unit
    ) {
        viewModelScope.launch {
            val goal = withContext(Dispatchers.IO) {
                repository.getGoal(id)
            }
            callback(goal)
        }
    }

    fun insert(goal: Goal) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insert(goal)
        }
    }

    fun update(goal: Goal) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.update(goal)
        }
    }

    fun delete(goal: Goal) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.delete(goal)
        }
    }
}