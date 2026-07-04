package com.tickit_final.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tickit_final.R
import com.tickit_final.data.local.entity.Habit
import com.tickit_final.databinding.ItemHabitBinding

class HabitAdapter(
    private val habitList: MutableList<Habit>,
    private val listener: OnHabitClickListener
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    interface OnHabitClickListener {

        fun onHabitClick(habit: Habit)

        fun onHabitChecked(
            habit: Habit,
            isChecked: Boolean
        )

    }

    inner class HabitViewHolder(
        val binding: ItemHabitBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HabitViewHolder {

        val binding = ItemHabitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return HabitViewHolder(binding)

    }

    override fun onBindViewHolder(
        holder: HabitViewHolder,
        position: Int
    ) {

        val habit = habitList[position]

        with(holder.binding) {

            tvHabitTitle.text = habit.title

            tvHabitDescription.text =
                habit.description

            tvCategory.text =
                habit.category

            tvFrequency.text =
                habit.frequency

            tvTarget.text =
                "Target : ${habit.targetPerWeek} Days / Week"

            // Checkbox

            cbHabit.setOnCheckedChangeListener(null)

            cbHabit.isChecked =
                habit.completedToday

            cbHabit.jumpDrawablesToCurrentState()

            cbHabit.setOnCheckedChangeListener { _, isChecked ->

                listener.onHabitChecked(
                    habit,
                    isChecked
                )

            }

            // Completed Style

            if (habit.completedToday) {

                tvHabitTitle.paintFlags =
                    tvHabitTitle.paintFlags or
                            Paint.STRIKE_THRU_TEXT_FLAG

                tvHabitDescription.paintFlags =
                    tvHabitDescription.paintFlags or
                            Paint.STRIKE_THRU_TEXT_FLAG

                root.alpha = 0.6f

            } else {

                tvHabitTitle.paintFlags =
                    tvHabitTitle.paintFlags and
                            Paint.STRIKE_THRU_TEXT_FLAG.inv()

                tvHabitDescription.paintFlags =
                    tvHabitDescription.paintFlags and
                            Paint.STRIKE_THRU_TEXT_FLAG.inv()

                root.alpha = 1f

            }

            // Category Color

            when (habit.category) {

                "Health" -> {

                    chipCategory.setCardBackgroundColor(
                        root.context.getColor(R.color.priority_low_bg)
                    )

                    tvCategory.setTextColor(
                        root.context.getColor(R.color.priority_low_text)
                    )

                }

                "Education" -> {

                    chipCategory.setCardBackgroundColor(
                        root.context.getColor(R.color.priority_medium_bg)
                    )

                    tvCategory.setTextColor(
                        root.context.getColor(R.color.priority_medium_text)
                    )

                }

                "Career" -> {

                    chipCategory.setCardBackgroundColor(
                        root.context.getColor(R.color.priority_high_bg)
                    )

                    tvCategory.setTextColor(
                        root.context.getColor(R.color.priority_high_text)
                    )

                }

                else -> {

                    chipCategory.setCardBackgroundColor(
                        root.context.getColor(R.color.primary_light)
                    )

                    tvCategory.setTextColor(
                        root.context.getColor(R.color.primary)
                    )

                }

            }

            root.setOnClickListener {

                listener.onHabitClick(habit)

            }

        }

    }

    override fun getItemCount(): Int {

        return habitList.size

    }

    fun updateData(
        newHabits: List<Habit>
    ) {

        habitList.clear()

        habitList.addAll(newHabits)

        notifyDataSetChanged()

    }

    fun getHabit(
        position: Int
    ): Habit {

        return habitList[position]

    }

}