package com.tickit_final.ui.habit

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.tickit_final.R
import com.tickit_final.adapter.HabitAdapter
import com.tickit_final.data.local.entity.Habit
import com.tickit_final.databinding.ActivityHabitBinding
import com.tickit_final.ui.dashboard.MainActivity
import com.tickit_final.ui.goal.GoalActivity
import com.tickit_final.ui.profile.ProfileActivity
import com.tickit_final.ui.statistics.StatisticsActivity
import com.tickit_final.utils.SessionManager
import com.tickit_final.viewmodel.HabitViewModel

class HabitActivity : AppCompatActivity(),
    HabitAdapter.OnHabitClickListener {

    private lateinit var binding: ActivityHabitBinding

    private lateinit var habitAdapter: HabitAdapter

    private val habitViewModel: HabitViewModel by viewModels()

    private lateinit var session: SessionManager

    private val currentUserId: Long
        get() = session.getUserId()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityHabitBinding.inflate(layoutInflater)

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

        observeHabit()

        setupClickListener()

        setupBottomNavigation()

        setupHeader()

    }

    /**
     * RecyclerView
     */
    private fun setupRecyclerView() {

        habitAdapter = HabitAdapter(
            mutableListOf(),
            this
        )

        binding.habitSectionLayout.rvHabit.apply {

            layoutManager =
                LinearLayoutManager(this@HabitActivity)

            adapter = habitAdapter

        }

    }

    /**
     * Observe Habit
     */
    private fun observeHabit() {

        habitViewModel
            .getAllHabit(currentUserId)
            .observe(this) { habits ->

                habitAdapter.updateData(habits)

                binding.habitSectionLayout.tvHabitCount.text =
                    "${habits.size} Habits"

                binding.habitSectionLayout.layoutEmptyHabit.visibility =
                    if (habits.isEmpty())
                        View.VISIBLE
                    else
                        View.GONE

                binding.habitSectionLayout.rvHabit.visibility =
                    if (habits.isEmpty())
                        View.GONE
                    else
                        View.VISIBLE

            }

    }

    /**
     * Click Listener
     */
    private fun setupClickListener() {

        binding.fabAddHabit.setOnClickListener {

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

        binding.bottomNavigation.selectedItemId =
            R.id.nav_habit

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
     * Edit Habit
     */
    override fun onHabitClick(habit: Habit) {

        val intent = Intent(
            this,
            EditHabitActivity::class.java
        )

        intent.putExtra(
            "habit_id",
            habit.id
        )

        startActivity(intent)

    }

    /**
     * Checkbox
     */
    override fun onHabitChecked(
        habit: Habit,
        isChecked: Boolean
    ) {

        val updatedHabit = habit.copy(
            completedToday = isChecked
        )

        habitViewModel.update(updatedHabit)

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