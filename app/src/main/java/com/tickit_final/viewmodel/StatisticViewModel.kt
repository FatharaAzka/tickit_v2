package com.tickit_final.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tickit_final.data.local.database.AppDatabase
import com.tickit_final.data.repository.GoalRepository
import com.tickit_final.data.repository.HabitRepository
import com.tickit_final.data.repository.TaskRepository
import com.tickit_final.ui.statistics.StatisticSummary

class StatisticsViewModel(
    private val taskRepository: TaskRepository,
    private val goalRepository: GoalRepository,
    private val habitRepository: HabitRepository
) : ViewModel() {

    fun getStatistic(
        userId: Long
    ): LiveData<StatisticSummary> {

        val result = MediatorLiveData<StatisticSummary>()

        val taskLiveData =
            taskRepository.getAll(userId)

        val goalLiveData =
            goalRepository.getAll(userId)

        val habitLiveData =
            habitRepository.getAll(userId)

        result.addSource(taskLiveData) {

            updateStatistic(

                result,

                taskLiveData.value,

                goalLiveData.value,

                habitLiveData.value

            )

        }

        result.addSource(goalLiveData) {

            updateStatistic(

                result,

                taskLiveData.value,

                goalLiveData.value,

                habitLiveData.value

            )

        }

        result.addSource(habitLiveData) {

            updateStatistic(

                result,

                taskLiveData.value,

                goalLiveData.value,

                habitLiveData.value

            )

        }

        return result

    }

    private fun updateStatistic(

        liveData: MediatorLiveData<StatisticSummary>,

        tasks: List<com.tickit_final.data.local.entity.Task>?,

        goals: List<com.tickit_final.data.local.entity.Goal>?,

        habits: List<com.tickit_final.data.local.entity.Habit>?

    ) {

        val taskList = tasks ?: emptyList()

        val goalList = goals ?: emptyList()

        val habitList = habits ?: emptyList()

        val totalTask =
            taskList.size

        val completedTask =
            taskList.count {

                it.isCompleted

            }

        val activeGoal =
            goalList.size

        val averageGoalProgress =

            if (goalList.isEmpty()) {

                0

            } else {

                goalList.sumOf {

                    it.progress

                } / goalList.size

            }

        val totalHabit =
            habitList.size

        val completedHabit =
            habitList.count {

                it.completedToday

            }

        liveData.value = StatisticSummary(

            totalTask = totalTask,

            completedTask = completedTask,

            activeGoal = activeGoal,

            averageGoalProgress = averageGoalProgress,

            totalHabit = totalHabit,

            completedHabit = completedHabit

        )

    }

    class Factory(

        private val database: AppDatabase

    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")

        override fun <T : ViewModel> create(

            modelClass: Class<T>

        ): T {

            return StatisticsViewModel(

                TaskRepository(

                    database.taskDao()

                ),

                GoalRepository(

                    database.goalDao()

                ),

                HabitRepository(

                    database.habitDao()

                )

            ) as T

        }

    }

}