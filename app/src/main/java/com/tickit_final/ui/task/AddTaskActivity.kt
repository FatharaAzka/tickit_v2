package com.tickit_final.ui.task

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.snackbar.Snackbar
import com.tickit_final.data.local.entity.Task
import com.tickit_final.databinding.ActivityAddTaskBinding
import com.tickit_final.utils.SessionManager
import com.tickit_final.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding
    private lateinit var taskViewModel: TaskViewModel

    private val calendar = Calendar.getInstance()

    private lateinit var session: SessionManager

    private val currentUserId: Long
        get() = session.getUserId()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        taskViewModel = ViewModelProvider(this)[TaskViewModel::class.java]

        setupDropdown()

        setupCategory()

        setupListener()

    }

    private fun setupDropdown() {

        val priority = listOf(
            "HIGH",
            "MEDIUM",
            "LOW"
        )

        binding.actPriority.setAdapter(

            ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                priority
            )

        )

        val status = listOf(
            "To Do",
            "In Progress",
            "Completed"
        )

        binding.actStatus.setAdapter(

            ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                status
            )

        )

    }

    private fun setupListener() {

        binding.btnBack.setOnClickListener {

            finish()

        }

        binding.cardDeadline.setOnClickListener {

            showDatePicker()

        }

        binding.cardReminder.setOnClickListener {

            showTimePicker()

        }

        binding.btnSaveTask.setOnClickListener {

            saveTask()

        }

    }

    private fun showDatePicker() {

        val dialog = DatePickerDialog(

            this,

            { _, year, month, day ->

                calendar.set(year, month, day)

                val formatter = SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale.getDefault()
                )

                binding.tvDeadline.text =
                    formatter.format(calendar.time)

            },

            calendar.get(Calendar.YEAR),

            calendar.get(Calendar.MONTH),

            calendar.get(Calendar.DAY_OF_MONTH)

        )

        dialog.show()

    }

    private fun showTimePicker() {

        val dialog = TimePickerDialog(

            this,

            { _, hour, minute ->

                binding.tvReminder.text =
                    String.format("%02d:%02d", hour, minute)

            },

            calendar.get(Calendar.HOUR_OF_DAY),

            calendar.get(Calendar.MINUTE),

            true

        )

        dialog.show()

    }

    private fun saveTask() {

        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()

        val priority = binding.actPriority.text.toString()
        val status = binding.actStatus.text.toString()

        val dueDate = "${binding.tvDeadline.text} ${binding.tvReminder.text}"

        val category = getSelectedCategory()

        if (title.isEmpty()) {
            binding.layoutTitle.error = "Judul tidak boleh kosong"
            return
        }

        binding.layoutTitle.error = null

        val task = Task(
            userId = currentUserId,
            title = title,
            description = description,
            category = category,
            priority = priority,
            dueDate = dueDate,
            isCompleted = status == "Completed"
        )

        taskViewModel.insert(task)

        Toast.makeText(
            this,
            "Task berhasil ditambahkan",
            Toast.LENGTH_SHORT
        ).show()

        finish()

    }

    private fun getSelectedCategory(): String {

        return when {

            binding.chipWork.isChecked -> "Work"

            binding.chipPersonal.isChecked -> "Personal"

            binding.chipHealth.isChecked -> "Health"

            binding.chipEducation.isChecked -> "Education"

            else -> "Work"

        }

    }

    private fun setupCategory() {

        val chips = listOf(
            binding.chipWork,
            binding.chipPersonal,
            binding.chipHealth,
            binding.chipEducation
        )

        chips.forEach { selectedChip ->

            selectedChip.setOnClickListener {

                chips.forEach {

                    it.isChecked = false

                }

                selectedChip.isChecked = true

            }

        }

        binding.chipWork.isChecked = true

    }

}