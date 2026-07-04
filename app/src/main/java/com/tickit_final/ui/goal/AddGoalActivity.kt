package com.tickit_final.ui.goal

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.tickit_final.data.local.entity.Goal
import com.tickit_final.databinding.ActivityAddGoalBinding
import com.tickit_final.utils.SessionManager
import com.tickit_final.viewmodel.GoalViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddGoalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddGoalBinding

    private lateinit var goalViewModel: GoalViewModel

    private val calendar = Calendar.getInstance()

    private lateinit var session: SessionManager

    private val currentUserId: Long
        get() = session.getUserId()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityAddGoalBinding.inflate(layoutInflater)

        setContentView(binding.root)

        // Initialize SessionManager
        session = SessionManager(this)

        goalViewModel =
            ViewModelProvider(this)[GoalViewModel::class.java]

        setupCategory()

        setupSlider()

        setupListener()

    }

    /**
     * Click Listener
     */

    private fun setupListener() {

        binding.btnBack.setOnClickListener {

            finish()

        }

        binding.cardTargetDate.setOnClickListener {

            showDatePicker()

        }

        binding.btnSaveGoal.setOnClickListener {

            saveGoal()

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

        binding.chipCareer.isChecked = true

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
     * Save Goal
     */

    private fun saveGoal() {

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

        val goal = Goal(

            userId = currentUserId,

            title = title,

            description = description,

            category = getSelectedCategory(),

            targetDate = binding.tvTargetDate.text.toString(),

            progress = binding.sliderProgress.value.toInt(),

            isCompleted =
                binding.sliderProgress.value.toInt() == 100

        )

        goalViewModel.insert(goal)

        Toast.makeText(

            this,

            "Goal berhasil ditambahkan",

            Toast.LENGTH_SHORT

        ).show()

        finish()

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