package com.tickit_final.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tickit_final.R
import com.tickit_final.data.local.entity.Goal
import com.tickit_final.databinding.ItemGoalBinding

class GoalAdapter(
    private val goalList: MutableList<Goal>,
    private val listener: OnGoalClickListener
) : RecyclerView.Adapter<GoalAdapter.GoalViewHolder>() {

    interface OnGoalClickListener {

        fun onGoalClick(goal: Goal)

        fun onGoalChecked(goal: Goal, isChecked: Boolean)

    }

    inner class GoalViewHolder(
        val binding: ItemGoalBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): GoalViewHolder {

        val binding = ItemGoalBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return GoalViewHolder(binding)

    }

    override fun onBindViewHolder(
        holder: GoalViewHolder,
        position: Int
    ) {

        val goal = goalList[position]

        with(holder.binding) {

            tvGoalTitle.text = goal.title

            tvGoalDescription.text = goal.description

            tvDeadline.text = goal.targetDate

            progressIndicator.progress = goal.progress

            tvProgress.text = "${goal.progress}%"

            cbGoal.setOnCheckedChangeListener(null)

            cbGoal.isChecked = goal.isCompleted

            cbGoal.setOnCheckedChangeListener { _, isChecked ->

                listener.onGoalChecked(
                    goal,
                    isChecked
                )

            }

            when {

                goal.progress >= 100 -> {

                    progressIndicator.setIndicatorColor(
                        root.context.getColor(R.color.success)
                    )

                }

                goal.progress >= 50 -> {

                    progressIndicator.setIndicatorColor(
                        root.context.getColor(R.color.primary)
                    )

                }

                else -> {

                    progressIndicator.setIndicatorColor(
                        root.context.getColor(R.color.priority_medium_text)
                    )

                }

            }

            if (goal.isCompleted) {

                tvGoalTitle.paintFlags =
                    tvGoalTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                tvGoalDescription.paintFlags =
                    tvGoalDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                root.alpha = 0.6f

            } else {

                tvGoalTitle.paintFlags =
                    tvGoalTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                tvGoalDescription.paintFlags =
                    tvGoalDescription.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                root.alpha = 1f

            }

            root.setOnClickListener {

                listener.onGoalClick(goal)

            }

        }

    }

    override fun getItemCount(): Int = goalList.size

    fun updateData(newGoal: List<Goal>) {

        goalList.clear()

        goalList.addAll(newGoal)

        notifyDataSetChanged()

    }

}