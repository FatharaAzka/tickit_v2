package com.tickit_final.ui.statistics

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.tickit_final.R
import com.tickit_final.data.local.database.AppDatabase
import com.tickit_final.databinding.ActivityStatisticsBinding
import com.tickit_final.ui.dashboard.MainActivity
import com.tickit_final.ui.goal.GoalActivity
import com.tickit_final.ui.habit.HabitActivity
import com.tickit_final.ui.profile.ProfileActivity
import com.tickit_final.utils.SessionManager
import com.tickit_final.viewmodel.StatisticsViewModel
class StatisticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatisticsBinding

    private lateinit var viewModel: StatisticsViewModel

    private lateinit var session: SessionManager

    // sementara hardcode
    // nanti diganti SessionManager
    private val currentUserId = 1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityStatisticsBinding.inflate(layoutInflater)

        setContentView(binding.root)

        session = SessionManager(this)

        setupViewModel()

        observeStatistic()

        setupBottomNavigation()

        setupHeader()

    }

    /**
     * ViewModel
     */

    private fun setupViewModel() {

        val database = AppDatabase.getInstance(this)

        val factory = StatisticsViewModel.Factory(database)

        viewModel = ViewModelProvider(
            this,
            factory
        )[StatisticsViewModel::class.java]

    }

    /**
     * Observe
     */

    private fun observeStatistic() {

        viewModel

            .getStatistic(currentUserId)

            .observe(this) { summary ->

                updateSummary(summary)

            }

    }

    /**
     * Update UI
     */

    private fun updateSummary(

        summary: StatisticSummary

    ) {

        // Summary

        binding.layoutSummary.tvTotalTask.text =
            summary.totalTask.toString()

        binding.layoutSummary.tvTotalGoal.text =
            summary.activeGoal.toString()

        binding.layoutSummary.tvTotalHabit.text =
            summary.totalHabit.toString()

        // Task

        val taskPercent =

            if (summary.totalTask == 0) {

                0

            } else {

                (summary.completedTask * 100) / summary.totalTask

            }

        binding.layoutTaskProgress.progressTask.progress =
            taskPercent

        binding.layoutTaskProgress.tvTaskProgress.text =
            "$taskPercent%"

        binding.layoutTaskProgress.tvTaskCompleted.text =
            "${summary.completedTask} / ${summary.totalTask} Task Completed"

        // Goal

        binding.layoutGoalProgress.progressGoal.progress =
            summary.averageGoalProgress

        binding.layoutGoalProgress.tvGoalProgress.text =
            "${summary.averageGoalProgress}%"

        binding.layoutGoalProgress.tvGoalDescription.text =
            "Average Goal Progress"

        // Habit

        val habitPercent =

            if (summary.totalHabit == 0) {

                0

            } else {

                (summary.completedHabit * 100) / summary.totalHabit

            }

        binding.layoutHabit.progressHabit.progress =
            habitPercent

        binding.layoutHabit.tvHabitProgress.text =
            "${summary.completedHabit} / ${summary.totalHabit}"

        binding.layoutHabit.tvHabitDescription.text =
            "${summary.completedHabit} Habit Completed Today"

    }

    /**
     * Bottom Navigation
     */

    private fun setupBottomNavigation() {

        binding.bottomNavigation.selectedItemId =
            R.id.nav_stats

        binding.bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {

                    startActivity(

                        Intent(

                            this,

                            MainActivity::class.java

                        )

                    )

                    finish()

                    true

                }

                R.id.nav_goal -> {

                    startActivity(

                        Intent(

                            this,

                            GoalActivity::class.java

                        )

                    )

                    finish()

                    true

                }

                R.id.nav_habit -> {

                    startActivity(

                        Intent(

                            this,

                            HabitActivity::class.java

                        )

                    )

                    finish()

                    true

                }

                R.id.nav_stats -> {

                    true

                }

                R.id.nav_profile -> {

                    startActivity(

                        Intent(

                            this,

                            ProfileActivity::class.java

                        )

                    )

                    finish()

                    true

                }

                else -> false

            }

        }

    }

    /**
     * Profile
     */

    private fun setupHeader() {

        val name = session.getUserName()

        binding.headerLayout.tvName.text =
            "Halo, $name 👋"

        binding.headerLayout.tvGreeting.text =
            getGreeting()

    }

    private fun getGreeting(): String {

        val hour = java.util.Calendar.getInstance()
            .get(java.util.Calendar.HOUR_OF_DAY)

        return when {

            hour in 0..10 ->
                "Selamat pagi,"

            hour in 11..14 ->
                "Selamat siang,"

            hour in 15..17 ->
                "Selamat sore,"

            else ->
                "Selamat malam,"

        }

    }

}