package com.tickit_final.ui.habit

import android.app.AlertDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.tickit_final.data.local.entity.Habit
import com.tickit_final.databinding.ActivityEditHabitBinding
import com.tickit_final.viewmodel.HabitViewModel

class EditHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditHabitBinding

    private lateinit var habitViewModel: HabitViewModel

    private var habitId: Long = 0L

    private var currentHabit: Habit? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityEditHabitBinding.inflate(layoutInflater)

        setContentView(binding.root)

        habitViewModel =
            ViewModelProvider(this)[HabitViewModel::class.java]

        habitId = intent.getLongExtra("habit_id", 0L)

        setupFrequency()

        setupCategory()

        setupListener()

        loadHabit()

    }

    /**
     * Frequency Dropdown
     */

    private fun setupFrequency() {

        val frequency = listOf(

            "Daily",

            "Weekly",

            "Monthly"

        )

        binding.actFrequency.setAdapter(

            ArrayAdapter(

                this,

                android.R.layout.simple_list_item_1,

                frequency

            )

        )

    }

    /**
     * Category Chip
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

    }

    /**
     * Listener
     */

    private fun setupListener() {

        binding.btnBack.setOnClickListener {

            finish()

        }

        binding.btnUpdateHabit.setOnClickListener {

            updateHabit()

        }

        binding.btnDeleteHabit.setOnClickListener {

            showDeleteDialog()

        }

    }

    /**
     * Load Habit
     */

    private fun loadHabit() {

        habitViewModel.getHabit(habitId) { habit ->

            if (habit == null) {

                Toast.makeText(

                    this,

                    "Habit tidak ditemukan",

                    Toast.LENGTH_SHORT

                ).show()

                finish()

                return@getHabit

            }

            currentHabit = habit

            fillForm(habit)

        }

    }

    /**
     * Fill Form
     */

    private fun fillForm(habit: Habit) {

        binding.etTitle.setText(

            habit.title

        )

        binding.etDescription.setText(

            habit.description

        )

        binding.actFrequency.setText(

            habit.frequency,

            false

        )

        binding.etTarget.setText(

            habit.targetPerWeek.toString()

        )

        when (habit.category) {

            "Health" ->

                binding.chipHealth.isChecked = true

            "Education" ->

                binding.chipEducation.isChecked = true

            "Career" ->

                binding.chipCareer.isChecked = true

            "Personal" ->

                binding.chipPersonal.isChecked = true

        }

    }

    /**
     * Update Habit
     */

    private fun updateHabit() {

        val oldHabit = currentHabit ?: return

        val title = binding.etTitle.text.toString().trim()

        val description = binding.etDescription.text.toString().trim()

        if (title.isEmpty()) {

            binding.layoutTitle.error = "Judul Habit tidak boleh kosong"

            return

        }

        binding.layoutTitle.error = null

        val target = binding.etTarget.text.toString()
            .toIntOrNull() ?: 7

        val updatedHabit = oldHabit.copy(

            title = title,

            description = description,

            category = getSelectedCategory(),

            frequency = binding.actFrequency.text.toString(),

            targetPerWeek = target

        )

        habitViewModel.update(updatedHabit)

        Toast.makeText(

            this,

            "Habit berhasil diperbarui",

            Toast.LENGTH_SHORT

        ).show()

        finish()

    }

    /**
     * Delete Habit
     */

    private fun showDeleteDialog() {

        val habit = currentHabit ?: return

        AlertDialog.Builder(this)

            .setTitle("Hapus Habit")

            .setMessage("Apakah kamu yakin ingin menghapus habit ini?")

            .setNegativeButton("Batal", null)

            .setPositiveButton("Hapus") { _, _ ->

                habitViewModel.delete(habit)

                Toast.makeText(

                    this,

                    "Habit berhasil dihapus",

                    Toast.LENGTH_SHORT

                ).show()

                finish()

            }

            .show()

    }

    /**
     * Category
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