package com.tickit_final.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.tickit_final.data.local.database.AppDatabase
import com.tickit_final.data.local.entity.Habit
import com.tickit_final.data.repository.HabitRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository

    init {

        val dao = AppDatabase
            .getInstance(application)
            .habitDao()

        repository = HabitRepository(dao)

    }

    fun getAllHabit(userId: Long): LiveData<List<Habit>> {

        return repository.getAll(userId)

    }

    fun getHabit(
        id: Long,
        callback: (Habit?) -> Unit
    ) {

        viewModelScope.launch {

            callback(
                repository.getHabit(id)
            )

        }

    }

    fun insert(habit: Habit) {

        viewModelScope.launch {

            repository.insert(habit)

        }

    }

    fun update(habit: Habit) {

        viewModelScope.launch {

            repository.update(habit)

        }

    }

    fun delete(habit: Habit) {

        viewModelScope.launch {

            repository.delete(habit)

        }

    }

}