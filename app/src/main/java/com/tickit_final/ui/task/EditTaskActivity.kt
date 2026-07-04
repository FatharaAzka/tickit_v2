package com.tickit_final.ui.task

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.tickit_final.data.local.entity.Task
import com.tickit_final.databinding.ActivityEditTaskBinding
import com.tickit_final.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditTaskBinding
    private lateinit var taskViewModel: TaskViewModel

    private val calendar = Calendar.getInstance()

    private var taskId: Long = 0

    private var currentTask: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        taskViewModel =
            ViewModelProvider(this)[TaskViewModel::class.java]

        taskId = intent.getLongExtra("task_id", 0)

        setupDropdown()
        setupCategory()
        setupListener()
        loadTask()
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

            updateTask()

        }

        binding.btnDeleteTask.setOnClickListener {

            showDeleteDialog()

        }

    }

    private fun loadTask() {

        taskViewModel.getTask(taskId) { task ->

            if (task == null) {

                Toast.makeText(
                    this,
                    "Task tidak ditemukan",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

                return@getTask

            }

            currentTask = task

            fillForm(task)

        }

    }

    private fun fillForm(task: Task) {

        binding.etTitle.setText(task.title)

        binding.etDescription.setText(task.description)

        binding.actPriority.setText(
            task.priority,
            false
        )

        binding.actStatus.setText(
            if (task.isCompleted)
                "Completed"
            else
                "To Do",
            false
        )

        when (task.category) {

            "Work" ->
                binding.chipWork.isChecked = true

            "Personal" ->
                binding.chipPersonal.isChecked = true

            "Health" ->
                binding.chipHealth.isChecked = true

            "Education" ->
                binding.chipEducation.isChecked = true

        }

        val dueDate = task.dueDate.split(" ")

        if (dueDate.size >= 3) {

            binding.tvDeadline.text =
                dueDate.take(3).joinToString(" ")

        }

        if (dueDate.size >= 4) {

            binding.tvReminder.text =
                dueDate.last()

        }

    }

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
                    String.format(
                        "%02d:%02d",
                        hour,
                        minute
                    )

            },

            calendar.get(Calendar.HOUR_OF_DAY),

            calendar.get(Calendar.MINUTE),

            true

        )

        dialog.show()

    }

    private fun updateTask() {

        val oldTask = currentTask ?: return

        val title = binding.etTitle.text.toString().trim()

        val description =
            binding.etDescription.text.toString().trim()

        if (title.isEmpty()) {

            binding.layoutTitle.error =
                "Judul tidak boleh kosong"

            return

        }

        binding.layoutTitle.error = null

        val updatedTask = oldTask.copy(

            title = title,

            description = description,

            category = getSelectedCategory(),

            priority = binding.actPriority.text.toString(),

            dueDate = "${binding.tvDeadline.text} ${binding.tvReminder.text}",

            isCompleted =
                binding.actStatus.text.toString() == "Completed"

        )

        taskViewModel.update(updatedTask)

        Toast.makeText(
            this,
            "Task berhasil diperbarui",
            Toast.LENGTH_SHORT
        ).show()

        finish()

    }

    private fun showDeleteDialog() {

        val task = currentTask ?: return

        AlertDialog.Builder(this)
            .setTitle("Hapus Task")
            .setMessage("Apakah kamu yakin ingin menghapus task ini?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->

                taskViewModel.delete(task)

                Toast.makeText(
                    this,
                    "Task berhasil dihapus",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            }
            .show()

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

}