package com.tickit_final.ui.profile

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.tickit_final.databinding.ActivityProfileBinding
import com.tickit_final.utils.SessionManager
import com.tickit_final.viewmodel.GoalViewModel
import com.tickit_final.viewmodel.HabitViewModel
import com.tickit_final.viewmodel.TaskViewModel

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    private lateinit var session: SessionManager

    private lateinit var taskViewModel: TaskViewModel

    private lateinit var goalViewModel: GoalViewModel

    private lateinit var habitViewModel: HabitViewModel

    private var currentUserId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityProfileBinding.inflate(layoutInflater)

        setContentView(binding.root)

        session = SessionManager(this)

        currentUserId = session.getUserId()

        taskViewModel =
            ViewModelProvider(this)[TaskViewModel::class.java]

        goalViewModel =
            ViewModelProvider(this)[GoalViewModel::class.java]

        habitViewModel =
            ViewModelProvider(this)[HabitViewModel::class.java]

        setupHeader()

        observeSummary()

        setupListener()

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

    /**
     * Summary
     */

    private fun observeSummary() {

        taskViewModel
            .getAllTask(currentUserId)
            .observe(this) { tasks ->

                binding.tvTotalTask.text =
                    tasks.size.toString()

            }

        goalViewModel
            .getAllGoal(currentUserId)
            .observe(this) { goals ->

                binding.tvTotalGoal.text =
                    goals.size.toString()

            }

        habitViewModel
            .getAllHabit(currentUserId)
            .observe(this) { habits ->

                binding.tvTotalHabit.text =
                    habits.size.toString()

            }

    }

    /**
     * Listener
     */

    private fun setupListener() {

        binding.btnLogout.setOnClickListener {

            showLogoutDialog()

        }

        setupBottomNavigation()

    }

    /**
     * Logout
     */

    private fun showLogoutDialog() {

        androidx.appcompat.app.AlertDialog.Builder(this)

            .setTitle("Logout")

            .setMessage("Apakah kamu yakin ingin keluar dari akun ini?")

            .setNegativeButton("Batal", null)

            .setPositiveButton("Logout") { _, _ ->

                session.logout()

                startActivity(

                    android.content.Intent(

                        this,

                        com.tickit_final.ui.auth.login.LoginActivity::class.java

                    )

                )

                finishAffinity()

            }

            .show()

    }

    /**
     * Bottom Navigation
     */

    private fun setupBottomNavigation() {

        binding.bottomNavigation.selectedItemId =
            com.tickit_final.R.id.nav_profile

        binding.bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                com.tickit_final.R.id.nav_home -> {

                    startActivity(

                        android.content.Intent(

                            this,

                            com.tickit_final.ui.dashboard.MainActivity::class.java

                        )

                    )

                    finish()

                    true

                }

                com.tickit_final.R.id.nav_goal -> {

                    startActivity(

                        android.content.Intent(

                            this,

                            com.tickit_final.ui.goal.GoalActivity::class.java

                        )

                    )

                    finish()

                    true

                }

                com.tickit_final.R.id.nav_habit -> {

                    startActivity(

                        android.content.Intent(

                            this,

                            com.tickit_final.ui.habit.HabitActivity::class.java

                        )

                    )

                    finish()

                    true

                }

                com.tickit_final.R.id.nav_stats -> {

                    startActivity(

                        android.content.Intent(

                            this,

                            com.tickit_final.ui.statistics.StatisticsActivity::class.java

                        )

                    )

                    finish()

                    true

                }

                com.tickit_final.R.id.nav_profile -> {

                    true

                }

                else -> false

            }

        }

    }

}