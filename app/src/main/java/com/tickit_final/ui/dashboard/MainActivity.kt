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
import com.tickit_final.adapter.TaskAdapter
import com.tickit_final.data.local.entity.Task
import com.tickit_final.databinding.ActivityMainBinding
import com.tickit_final.ui.task.AddTaskActivity
import com.tickit_final.ui.task.EditTaskActivity
import com.tickit_final.viewmodel.TaskViewModel

class MainActivity : AppCompatActivity(),
    TaskAdapter.OnTaskClickListener {

    private lateinit var binding: ActivityMainBinding

    private lateinit var taskAdapter: TaskAdapter

    private val taskViewModel: TaskViewModel by viewModels()

    // sementara hardcode
    // nanti diganti SessionManager
    private val currentUserId = 1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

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
     * FAB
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

}