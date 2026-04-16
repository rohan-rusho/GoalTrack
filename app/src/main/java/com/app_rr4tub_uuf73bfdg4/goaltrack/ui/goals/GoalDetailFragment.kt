package com.app_rr4tub_uuf73bfdg4.goaltrack.ui.goals

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.app_rr4tub_uuf73bfdg4.goaltrack.data.Goal
import com.app_rr4tub_uuf73bfdg4.goaltrack.databinding.FragmentGoalDetailBinding
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.MainViewModel

class GoalDetailFragment : Fragment() {

    private var _binding: FragmentGoalDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private var goalId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        goalId = arguments?.getInt("goal_id") ?: -1
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGoalDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.allGoals.observe(viewLifecycleOwner) { goals ->
            val goal = goals.find { it.id == goalId }
            goal?.let { setupUI(it) }
        }

        binding.btnBack.setOnClickListener {
            requireActivity().onBackPressed()
        }

        binding.btnDelete.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(requireContext(), com.app_rr4tub_uuf73bfdg4.goaltrack.R.style.Theme_GoalTrack_Dialog)
                .setTitle("Delete Goal?")
                .setMessage("Are you sure you want to remove this goal? This action cannot be undone.")
                .setPositiveButton("Delete") { _, _ ->
                    val goal = viewModel.allGoals.value?.find { it.id == goalId }
                    goal?.let {
                        viewModel.delete(it)
                        requireActivity().onBackPressed()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.btnMarkComplete.setOnClickListener {
            val goal = viewModel.allGoals.value?.find { it.id == goalId }
            goal?.let {
                viewModel.update(it.copy(isCompleted = true, progress = 100))
            }
        }

        binding.btnEditGoal.setOnClickListener {
            val goal = viewModel.allGoals.value?.find { it.id == goalId }
            goal?.let { showEditGoalDialog(it) }
        }
    }

    private fun showEditGoalDialog(goal: Goal) {
        val dialogBinding = com.app_rr4tub_uuf73bfdg4.goaltrack.databinding.DialogAddGoalBinding.inflate(layoutInflater)
        dialogBinding.etGoalTitle.setText(goal.title)
        dialogBinding.etGoalDesc.setText(goal.description)
        dialogBinding.etTargetValue.setText(goal.targetValue.toString())
        dialogBinding.btnSaveGoal.text = "Update Goal"

        val categories = arrayOf("Health", "Finance", "Education", "Personal", "Work")
        val categoryAdapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        val categoryEditText = dialogBinding.spinnerCategory.editText as? android.widget.AutoCompleteTextView
        categoryEditText?.setAdapter(categoryAdapter)
        categoryEditText?.setText(goal.category, false)

        val priorities = arrayOf("Low", "Medium", "High")
        val priorityAdapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, priorities)
        val priorityEditText = dialogBinding.spinnerPriority.editText as? android.widget.AutoCompleteTextView
        priorityEditText?.setAdapter(priorityAdapter)
        priorityEditText?.setText(goal.priority, false)

        var selectedDeadline = goal.deadline
        if (selectedDeadline != null) {
            val cal = java.util.Calendar.getInstance().apply { timeInMillis = selectedDeadline }
            dialogBinding.etDeadline.setText("${cal.get(java.util.Calendar.DAY_OF_MONTH)}/${cal.get(java.util.Calendar.MONTH) + 1}/${cal.get(java.util.Calendar.YEAR)}")
        }

        dialogBinding.etDeadline.setOnClickListener {
            val calendar = java.util.Calendar.getInstance()
            selectedDeadline?.let { calendar.timeInMillis = it }
            android.app.DatePickerDialog(requireContext(), { _, year, month, day ->
                calendar.set(year, month, day)
                selectedDeadline = calendar.timeInMillis
                dialogBinding.etDeadline.setText("$day/${month + 1}/$year")
            }, calendar.get(java.util.Calendar.YEAR), calendar.get(java.util.Calendar.MONTH), calendar.get(java.util.Calendar.DAY_OF_MONTH)).show()
        }

        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext(), com.app_rr4tub_uuf73bfdg4.goaltrack.R.style.Theme_GoalTrack_Dialog)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnSaveGoal.setOnClickListener {
            val title = dialogBinding.etGoalTitle.text.toString()
            val desc = dialogBinding.etGoalDesc.text.toString()
            val category = dialogBinding.spinnerCategory.editText?.text.toString()
            val priority = dialogBinding.spinnerPriority.editText?.text.toString()
            val target = dialogBinding.etTargetValue.text.toString().toIntOrNull() ?: 100

            if (title.isNotEmpty()) {
                viewModel.update(goal.copy(
                    title = title,
                    description = desc,
                    category = category,
                    priority = priority,
                    targetValue = target,
                    deadline = selectedDeadline
                ))
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun setupUI(goal: Goal) {
        binding.tvDetailTitle.text = goal.title
        binding.tvDetailDesc.text = goal.description
        binding.tvDetailPercent.text = "${goal.progress}%"
        binding.detailProgress.progress = goal.progress
        
        if (goal.isCompleted) {
            binding.btnMarkComplete.text = "Completed"
            binding.btnMarkComplete.isEnabled = false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(goalId: Int): GoalDetailFragment {
            val fragment = GoalDetailFragment()
            val args = Bundle()
            args.putInt("goal_id", goalId)
            fragment.arguments = args
            return fragment
        }
    }
}
