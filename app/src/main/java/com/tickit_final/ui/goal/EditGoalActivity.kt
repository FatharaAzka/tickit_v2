package com.tickit_final.ui.goal

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import com.tickit_final.data.local.entity.Goal
import com.tickit_final.databinding.ActivityEditGoalBinding
import com.tickit_final.viewmodel.GoalViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditGoalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditGoalBinding

    private lateinit var goalViewModel: GoalViewModel

    private val calendar = Calendar.getInstance()

    private var goalId: Long = 0

    private var currentGoal: Goal? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityEditGoalBinding.inflate(layoutInflater)

        setContentView(binding.root)

        goalViewModel =
            ViewModelProvider(this)[GoalViewModel::class.java]

        goalId = intent.getLongExtra("goal_id", 0)

        setupCategory()

        setupSlider()

        setupListener()

        loadGoal()

    }

    /**
     * Listener
     */

    private fun setupListener() {

        binding.btnBack.setOnClickListener {

            finish()

        }

        binding.cardTargetDate.setOnClickListener {

            showDatePicker()

        }

        binding.btnSaveGoal.setOnClickListener {

            updateGoal()

        }

        binding.btnDeleteGoal.setOnClickListener {

            showDeleteDialog()

        }

    }

    /**
     * Load Goal
     */

    private fun loadGoal() {

        goalViewModel.getGoal(goalId) { goal ->

            if (goal == null) {

                Toast.makeText(
                    this,
                    "Goal tidak ditemukan",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

                return@getGoal

            }

            currentGoal = goal

            fillForm(goal)

        }

    }

    /**
     * Fill Form
     */

    private fun fillForm(goal: Goal) {

        binding.etTitle.setText(goal.title)

        binding.etDescription.setText(goal.description)

        binding.sliderProgress.value =
            goal.progress.toFloat()

        binding.tvProgress.text =
            "${goal.progress}%"

        binding.tvTargetDate.text =
            goal.targetDate

        when (goal.category) {

            "Career" ->

                binding.chipCareer.isChecked = true

            "Education" ->

                binding.chipEducation.isChecked = true

            "Finance" ->

                binding.chipFinance.isChecked = true

            "Personal" ->

                binding.chipPersonal.isChecked = true

        }

    }

    /**
     * Category
     */

    private fun setupCategory() {

        val chips = listOf(

            binding.chipCareer,

            binding.chipEducation,

            binding.chipFinance,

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
     * Progress Slider
     */

    private fun setupSlider() {

        binding.sliderProgress.addOnChangeListener { _, value, _ ->

            binding.tvProgress.text =
                "${value.toInt()}%"

        }

    }

    /**
     * Date Picker
     */

    private fun showDatePicker() {

        val dialog = DatePickerDialog(

            this,

            { _, year, month, day ->

                calendar.set(
                    year,
                    month,
                    day
                )

                val formatter = SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale.getDefault()
                )

                binding.tvTargetDate.text =
                    formatter.format(calendar.time)

            },

            calendar.get(Calendar.YEAR),

            calendar.get(Calendar.MONTH),

            calendar.get(Calendar.DAY_OF_MONTH)

        )

        dialog.show()

    }

    /**
     * Update Goal
     */

    private fun updateGoal() {

        val oldGoal = currentGoal ?: return

        val title =
            binding.etTitle.text.toString().trim()

        val description =
            binding.etDescription.text.toString().trim()

        if (title.isEmpty()) {

            binding.layoutTitle.error =
                "Judul Goal tidak boleh kosong"

            return

        }

        binding.layoutTitle.error = null

        val updatedGoal = oldGoal.copy(

            title = title,

            description = description,

            category = getSelectedCategory(),

            targetDate = binding.tvTargetDate.text.toString(),

            progress = binding.sliderProgress.value.toInt(),

            isCompleted =
                binding.sliderProgress.value.toInt() >= 100

        )

        goalViewModel.update(updatedGoal)

        Toast.makeText(

            this,

            "Goal berhasil diperbarui",

            Toast.LENGTH_SHORT

        ).show()

        finish()

    }

    /**
     * Delete Goal
     */

    private fun showDeleteDialog() {

        val goal = currentGoal ?: return

        AlertDialog.Builder(this)

            .setTitle("Hapus Goal")

            .setMessage("Apakah kamu yakin ingin menghapus goal ini?")

            .setNegativeButton("Batal", null)

            .setPositiveButton("Hapus") { _, _ ->

                goalViewModel.delete(goal)

                Toast.makeText(

                    this,

                    "Goal berhasil dihapus",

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

            binding.chipCareer.isChecked ->
                "Career"

            binding.chipEducation.isChecked ->
                "Education"

            binding.chipFinance.isChecked ->
                "Finance"

            binding.chipPersonal.isChecked ->
                "Personal"

            else ->
                "Career"

        }

    }

}