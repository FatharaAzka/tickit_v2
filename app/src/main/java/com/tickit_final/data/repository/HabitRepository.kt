package com.tickit_final.data.repository

import com.tickit_final.data.local.dao.HabitDao
import com.tickit_final.data.local.entity.Habit

class HabitRepository(
    private val dao: HabitDao
) {

    suspend fun insert(habit: Habit) =
        dao.insert(habit)

    suspend fun update(habit: Habit) =
        dao.update(habit)

    suspend fun delete(habit: Habit) =
        dao.delete(habit)

    fun getAll(userId: Long) =
        dao.getAllHabit(userId)

    suspend fun getHabit(id: Long) =
        dao.getHabit(id)

}