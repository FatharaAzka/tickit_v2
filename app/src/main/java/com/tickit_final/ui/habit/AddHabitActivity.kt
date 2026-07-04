package com.tickit_final.ui.habit

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.tickit_final.data.local.entity.Habit
import com.tickit_final.databinding.ActivityAddHabitBinding
import com.tickit_final.utils.SessionManager
import com.tickit_final.viewmodel.HabitViewModel

class AddHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddHabitBinding

    private lateinit var habitViewModel: HabitViewModel

    private lateinit var session: SessionManager

    private val currentUserId: Long
        get() = session.getUserId()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityAddHabitBinding.inflate(layoutInflater)

        setContentView(binding.root)

        // Initialize SessionManager
        session = SessionManager(this)

        habitViewModel =
            ViewModelProvider(this)[HabitViewModel::class.java]

        setupFrequency()

        setupCategory()

        setupListener()

    }

    /**
     * Frequency Dropdown
     */

    private fun setupFrequency() {

        val frequencies = listOf(

            "Daily",

            "Weekly",

            "Monthly"

        )

        binding.actFrequency.setAdapter(

            ArrayAdapter(

                this,

                android.R.layout.simple_list_item_1,

                frequencies

            )

        )

    }

    /**
     * Category
     */

    private fun setupCategory() {

        val chips = listOf(

            binding.chipHealth,

            binding.chipEducation,

            binding.chipCareer,

            binding.chipPersonal

        )

        chips.forEach { selectedChip ->

            selectedChip.setOnClickListener {

                chips.forEach {

                    it.isChecked = false

                }

                selectedChip.isChecked = true

            }

        }

        binding.chipHealth.isChecked = true

    }

    /**
     * Listener
     */

    private fun setupListener() {

        binding.btnBack.setOnClickListener {

            finish()

        }

        binding.btnSaveHabit.setOnClickListener {

            saveHabit()

        }

    }

    /**
     * Save Habit
     */

    private fun saveHabit() {

        val title = binding.etTitle.text.toString().trim()

        val description = binding.etDescription.text.toString().trim()

        if (title.isEmpty()) {

            binding.layoutTitle.error = "Judul Habit tidak boleh kosong"

            return

        }

        binding.layoutTitle.error = null

        val targetPerWeek = binding.etTarget.text.toString()
            .toIntOrNull() ?: 7

        val habit = Habit(

            userId = currentUserId,

            title = title,

            description = description,

            category = getSelectedCategory(),

            frequency = binding.actFrequency.text.toString(),

            targetPerWeek = targetPerWeek,

            completedToday = false

        )

        habitViewModel.insert(habit)

        Toast.makeText(

            this,

            "Habit berhasil ditambahkan",

            Toast.LENGTH_SHORT

        ).show()

        finish()

    }

    /**
     * Selected Category
     */

    private fun getSelectedCategory(): String {

        return when {

            binding.chipHealth.isChecked ->

                "Health"

            binding.chipEducation.isChecked ->

                "Education"

            binding.chipCareer.isChecked ->

                "Career"

            binding.chipPersonal.isChecked ->

                "Personal"

            else ->

                "Health"

        }

    }

}