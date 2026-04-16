package com.app_rr4tub_uuf73bfdg4.goaltrack.ui.dashboard

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.app_rr4tub_uuf73bfdg4.goaltrack.R
import com.app_rr4tub_uuf73bfdg4.goaltrack.data.Goal
import com.app_rr4tub_uuf73bfdg4.goaltrack.databinding.FragmentAddGoalBinding
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.MainViewModel
import java.util.*

class AddGoalFragment : Fragment() {

    private var _binding: FragmentAddGoalBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private var selectedDeadline: Long? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddGoalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            closeFragment()
        }

        val categories = arrayOf("Health", "Finance", "Education", "Personal", "Work")
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        (binding.spinnerCategory.editText as? AutoCompleteTextView)?.setAdapter(categoryAdapter)

        val priorities = arrayOf("Low", "Medium", "High")
        val priorityAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, priorities)
        (binding.spinnerPriority.editText as? AutoCompleteTextView)?.setAdapter(priorityAdapter)

        binding.etDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, year, month, day ->
                calendar.set(year, month, day)
                selectedDeadline = calendar.timeInMillis
                binding.etDeadline.setText("$day/${month + 1}/$year")
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnSaveGoal.setOnClickListener {
            val title = binding.etGoalTitle.text.toString()
            val desc = binding.etGoalDesc.text.toString()
            val category = binding.spinnerCategory.editText?.text.toString()
            val priority = binding.spinnerPriority.editText?.text.toString()
            val targetStr = binding.etTargetValue.text.toString()

            var isValid = true

            if (title.isEmpty()) {
                binding.layoutGoalTitle.error = "Title is required"
                isValid = false
            } else {
                binding.layoutGoalTitle.error = null
            }

            if (category.isEmpty()) {
                binding.spinnerCategory.error = "Select a category"
                isValid = false
            } else {
                binding.spinnerCategory.error = null
            }

            if (priority.isEmpty()) {
                binding.spinnerPriority.error = "Select priority"
                isValid = false
            } else {
                binding.spinnerPriority.error = null
            }

            if (targetStr.isEmpty()) {
                binding.layoutTargetValue.error = "Enter target"
                isValid = false
            } else {
                binding.layoutTargetValue.error = null
            }

            if (selectedDeadline == null) {
                binding.layoutDeadline.error = "Set a deadline"
                isValid = false
            } else {
                binding.layoutDeadline.error = null
            }

            if (isValid) {
                val target = targetStr.toIntOrNull() ?: 100
                viewModel.insert(Goal(
                    title = title,
                    description = desc,
                    progress = 0,
                    targetValue = target,
                    category = category,
                    priority = priority,
                    deadline = selectedDeadline
                ))
                closeFragment()
            }
        }
    }

    private fun closeFragment() {
        requireActivity().findViewById<View>(R.id.fragment_container).visibility = View.GONE
        parentFragmentManager.popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
