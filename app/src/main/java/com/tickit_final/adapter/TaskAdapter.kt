package com.tickit_final.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tickit_final.R
import com.tickit_final.data.local.entity.Task
import com.tickit_final.databinding.ItemTaskBinding

class TaskAdapter(
    private val taskList: MutableList<Task>,
    private val listener: OnTaskClickListener
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    interface OnTaskClickListener {

        fun onTaskClick(task: Task)

        fun onTaskChecked(task: Task, isChecked: Boolean)

    }

    inner class TaskViewHolder(
        val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {

        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {

        val task = taskList[position]

        with(holder.binding) {

            tvTaskTitle.text = task.title
            tvTaskDescription.text = task.description
            tvDeadline.text = task.dueDate

            // Checkbox

            cbTask.setOnCheckedChangeListener(null)

            cbTask.isChecked = task.isCompleted

            cbTask.jumpDrawablesToCurrentState()

            cbTask.setOnCheckedChangeListener { _, isChecked ->

                listener.onTaskChecked(task, isChecked)

            }

            // Priority

            when (task.priority) {

                "HIGH" -> {

                    chipPriority.setCardBackgroundColor(
                        root.context.getColor(R.color.priority_high_bg)
                    )

                    tvPriority.text = "Tinggi"

                    tvPriority.setTextColor(
                        root.context.getColor(R.color.priority_high_text)
                    )

                }

                "MEDIUM" -> {

                    chipPriority.setCardBackgroundColor(
                        root.context.getColor(R.color.priority_medium_bg)
                    )

                    tvPriority.text = "Sedang"

                    tvPriority.setTextColor(
                        root.context.getColor(R.color.priority_medium_text)
                    )

                }

                else -> {

                    chipPriority.setCardBackgroundColor(
                        root.context.getColor(R.color.priority_low_bg)
                    )

                    tvPriority.text = "Rendah"

                    tvPriority.setTextColor(
                        root.context.getColor(R.color.priority_low_text)
                    )

                }

            }

            // Completed

            if (task.isCompleted) {

                tvTaskTitle.paintFlags =
                    tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                tvTaskDescription.paintFlags =
                    tvTaskDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                root.alpha = 0.6f

            } else {

                tvTaskTitle.paintFlags =
                    tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                tvTaskDescription.paintFlags =
                    tvTaskDescription.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                root.alpha = 1f

            }

            // Edit

            root.setOnClickListener {

                listener.onTaskClick(task)

            }

        }

    }

    override fun getItemCount(): Int = taskList.size

    fun updateData(newTasks: List<Task>) {

        taskList.clear()

        taskList.addAll(newTasks)

        notifyDataSetChanged()

    }

    fun getTask(position: Int): Task {

        return taskList[position]

    }

}