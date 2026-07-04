package com.tickit_final.data.repository

import com.tickit_final.data.local.dao.GoalDao
import com.tickit_final.data.local.entity.Goal

class GoalRepository(
    private val dao: GoalDao
) {

    suspend fun insert(goal: Goal) =
        dao.insert(goal)

    suspend fun update(goal: Goal) =
        dao.update(goal)

    suspend fun delete(goal: Goal) =
        dao.delete(goal)

    fun getAll(userId: Long) =
        dao.getAllGoal(userId)

    suspend fun getGoal(id: Long) =
        dao.getGoal(id)

}