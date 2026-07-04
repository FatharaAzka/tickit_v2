package com.tickit_final.ui.dashboard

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
import com.tickit_final.adapter.TaskAdapter
import com.tickit_final.data.local.entity.Task
import com.tickit_final.databinding.ActivityMainBinding
import com.tickit_final.ui.goal.AddGoalActivity
import com.tickit_final.ui.goal.GoalActivity
import com.tickit_final.ui.habit.AddHabitActivity
import com.tickit_final.ui.habit.HabitActivity
import com.tickit_final.ui.profile.ProfileActivity
import com.tickit_final.ui.task.AddTaskActivity
import com.tickit_final.ui.task.EditTaskActivity
import com.tickit_final.ui.statistics.StatisticsActivity
import com.tickit_final.utils.SessionManager
import com.tickit_final.viewmodel.TaskViewModel

class MainActivity : AppCompatActivity(),
    TaskAdapter.OnTaskClickListener {

    private lateinit var binding: ActivityMainBinding

    private lateinit var taskAdapter: TaskAdapter

    private val taskViewModel: TaskViewModel by viewModels()

    private lateinit var session: SessionManager

    private val currentUserId: Long
        get() = session.getUserId()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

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

        observeTask()

        setupClickListener()

        setupBottomNavigation()

        setupHeader()

    }

    /**
     * RecyclerView
     */
    private fun setupRecyclerView() {

        taskAdapter = TaskAdapter(
            mutableListOf(),
            this
        )

        binding.taskSectionLayout.rvTask.apply {

            layoutManager = LinearLayoutManager(this@MainActivity)

            adapter = taskAdapter

        }

    }

    /**
     * Observe LiveData Room
     */
    private fun observeTask() {

        taskViewModel
            .getAllTask(currentUserId)
            .observe(this) { tasks ->

                taskAdapter.updateData(tasks)

            }

    }

    /**
     * Click Listener
     */
    private fun setupClickListener() {

        binding.fabAddTask.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    AddTaskActivity::class.java
                )
            )

        }

        binding.quickMenuLayout.cardTask.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    AddTaskActivity::class.java
                )
            )
        }

        binding.quickMenuLayout.cardGoal.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    AddGoalActivity::class.java
                )
            )

        }

        binding.quickMenuLayout.cardStats.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    StatisticsActivity::class.java
                )
            )

        }

        binding.quickMenuLayout.cardHabit.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    AddHabitActivity::class.java
                )
            )

        }

    }

    /**
     * Bottom Navigation
     */
    private fun setupBottomNavigation() {

        binding.bottomNavigation.selectedItemId = R.id.nav_home

        binding.bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {

                    true

                }

                R.id.nav_goal -> {

                    startActivity(
                        Intent(
                            this,
                            GoalActivity::class.java
                        )
                    )

                    overridePendingTransition(
                        android.R.anim.fade_in,
                        android.R.anim.fade_out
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
     * Edit Task
     */
    override fun onTaskClick(task: Task) {

        val intent = Intent(
            this,
            EditTaskActivity::class.java
        )

        intent.putExtra(
            "task_id",
            task.id
        )

        startActivity(intent)

    }

    /**
     * Checkbox Complete
     */
    override fun onTaskChecked(
        task: Task,
        isChecked: Boolean
    ) {

        val updatedTask = task.copy(
            isCompleted = isChecked
        )

        taskViewModel.update(updatedTask)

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