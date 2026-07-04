package com.tickit_final.ui.goal

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.tickit_final.R
import com.tickit_final.adapter.GoalAdapter
import com.tickit_final.data.local.entity.Goal
import com.tickit_final.databinding.ActivityGoalBinding
import com.tickit_final.ui.dashboard.MainActivity
import com.tickit_final.ui.habit.HabitActivity
import com.tickit_final.ui.profile.ProfileActivity
import com.tickit_final.ui.statistics.StatisticsActivity
import com.tickit_final.utils.SessionManager
import com.tickit_final.viewmodel.GoalViewModel

class GoalActivity : AppCompatActivity(),
    GoalAdapter.OnGoalClickListener {

    private lateinit var binding: ActivityGoalBinding

    private lateinit var goalAdapter: GoalAdapter

    private val goalViewModel: GoalViewModel by viewModels()

    private lateinit var session: SessionManager

    private val currentUserId: Long
        get() = session.getUserId()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityGoalBinding.inflate(layoutInflater)

        setContentView(binding.root)

        // Initialize SessionManager
        session = SessionManager(this)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->

            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets

        }

        setupRecyclerView()

        observeGoal()

        setupClickListener()

        setupBottomNavigation()

        setupHeader()

    }

    /**
     * RecyclerView
     */
    private fun setupRecyclerView() {

        goalAdapter = GoalAdapter(
            mutableListOf(),
            this
        )

        binding.goalSectionLayout.rvGoal.apply {

            layoutManager = LinearLayoutManager(this@GoalActivity)

            adapter = goalAdapter

        }

    }

    /**
     * Observe Room
     */
    private fun observeGoal() {

        goalViewModel
            .getAllGoal(currentUserId)
            .observe(this) { goals ->

                goalAdapter.updateData(goals)

                binding.goalSectionLayout.tvGoalCount.text =
                    "${goals.size} Goals"

                binding.goalSectionLayout.layoutEmptyGoal.visibility =
                    if (goals.isEmpty())
                        android.view.View.VISIBLE
                    else
                        android.view.View.GONE

                binding.goalSectionLayout.rvGoal.visibility =
                    if (goals.isEmpty())
                        android.view.View.GONE
                    else
                        android.view.View.VISIBLE

            }

    }

    /**
     * Click Listener
     */
    private fun setupClickListener() {

        binding.fabAddGoal.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    AddGoalActivity::class.java
                )
            )

        }

    }

    /**
     * Bottom Navigation
     */
    private fun setupBottomNavigation() {

        binding.bottomNavigation.selectedItemId = R.id.nav_goal

        binding.bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {

                    startActivity(
                        Intent(
                            this,
                            MainActivity::class.java
                        )
                    )

                    overridePendingTransition(
                        android.R.anim.fade_in,
                        android.R.anim.fade_out
                    )

                    finish()

                    true

                }

                R.id.nav_goal -> {

                    true

                }

                R.id.nav_habit -> {

                    startActivity(
                        Intent(
                            this,
                            HabitActivity::class.java
                        )
                    )

                    overridePendingTransition(
                        android.R.anim.fade_in,
                        android.R.anim.fade_out
                    )

                    finish()

                    true

                }

                R.id.nav_stats -> {

                    startActivity(

                        Intent(

                            this,

                            StatisticsActivity::class.java

                        )

                    )

                    finish()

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
     * Edit Goal
     */
    override fun onGoalClick(goal: Goal) {

        val intent = Intent(
            this,
            EditGoalActivity::class.java
        )

        intent.putExtra(
            "goal_id",
            goal.id
        )

        startActivity(intent)

    }

    /**
     * Checkbox Complete
     */
    override fun onGoalChecked(
        goal: Goal,
        isChecked: Boolean
    ) {

        val updatedGoal = goal.copy(

            isCompleted = isChecked,

            progress = if (isChecked) 100 else goal.progress

        )

        goalViewModel.update(updatedGoal)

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