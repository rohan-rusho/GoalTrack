package com.app_rr4tub_uuf73bfdg4.goaltrack.ui.goals

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.app_rr4tub_uuf73bfdg4.goaltrack.R
import com.app_rr4tub_uuf73bfdg4.goaltrack.databinding.FragmentGoalsBinding
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.MainViewModel
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.dashboard.GoalAdapter

class GoalsFragment : Fragment() {

    private var _binding: FragmentGoalsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGoalsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = GoalAdapter { goal ->
            val detailFragment = GoalDetailFragment.newInstance(goal.id)
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, detailFragment)
                .addToBackStack(null)
                .commit()
            // Make sure the container is visible if we use it for details
            requireActivity().findViewById<View>(R.id.fragment_container).visibility = View.VISIBLE
        }

        binding.rvAllGoals.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAllGoals.adapter = adapter

        viewModel.allGoals.observe(viewLifecycleOwner) { goals ->
            filterGoals(goals, adapter)
        }

        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            viewModel.allGoals.value?.let { filterGoals(it, adapter) }
        }
    }

    private fun filterGoals(goals: List<com.app_rr4tub_uuf73bfdg4.goaltrack.data.Goal>, adapter: GoalAdapter) {
        val filtered = when (binding.chipGroupFilter.checkedChipId) {
            R.id.chipActive -> goals.filter { !it.isCompleted }
            R.id.chipCompleted -> goals.filter { it.isCompleted }
            else -> goals
        }
        adapter.submitList(filtered)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
