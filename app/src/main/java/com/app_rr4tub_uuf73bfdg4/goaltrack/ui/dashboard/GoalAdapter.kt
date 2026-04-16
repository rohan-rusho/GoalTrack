package com.app_rr4tub_uuf73bfdg4.goaltrack.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.app_rr4tub_uuf73bfdg4.goaltrack.data.Goal
import com.app_rr4tub_uuf73bfdg4.goaltrack.databinding.ItemGoalBinding

class GoalAdapter(private val onGoalClick: (Goal) -> Unit) :
    ListAdapter<Goal, GoalAdapter.GoalViewHolder>(GoalDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val binding = ItemGoalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GoalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        val goal = getItem(position)
        holder.bind(goal)
    }

    inner class GoalViewHolder(private val binding: ItemGoalBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(goal: Goal) {
            binding.tvGoalTitle.text = goal.title
            binding.tvGoalDesc.text = goal.description
            binding.tvProgressPercent.text = "${goal.progress}%"
            binding.progressIndicator.progress = goal.progress
            binding.root.setOnClickListener { onGoalClick(goal) }
        }
    }

    class GoalDiffCallback : DiffUtil.ItemCallback<Goal>() {
        override fun areItemsTheSame(oldItem: Goal, newItem: Goal): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Goal, newItem: Goal): Boolean = oldItem == newItem
    }
}
