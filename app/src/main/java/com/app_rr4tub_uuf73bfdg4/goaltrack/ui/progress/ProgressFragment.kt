package com.app_rr4tub_uuf73bfdg4.goaltrack.ui.progress

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.app_rr4tub_uuf73bfdg4.goaltrack.databinding.FragmentProgressBinding
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.MainViewModel

class ProgressFragment : Fragment() {

    private var _binding: FragmentProgressBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = com.app_rr4tub_uuf73bfdg4.goaltrack.ui.dashboard.GoalAdapter { goal ->
            val days = calculateDaysRemaining(goal.deadline)
            android.widget.Toast.makeText(requireContext(), "$days days remaining for ${goal.title}", android.widget.Toast.LENGTH_SHORT).show()
        }
        binding.rvProgressGoals.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        binding.rvProgressGoals.adapter = adapter

        viewModel.allGoals.observe(viewLifecycleOwner) { goals ->
            if (goals.isNotEmpty()) {
                val totalProgress = goals.sumOf { it.progress }
                val averageProgress = totalProgress / goals.size
                binding.overallProgress.progress = averageProgress
                binding.tvOverallPercent.text = "$averageProgress%"

                // Calculate total days remaining across all active goals
                var totalDaysRemaining = 0L
                goals.filter { !it.isCompleted && it.deadline != null }.forEach {
                    totalDaysRemaining += calculateDaysRemaining(it.deadline!!)
                }
                binding.tvTotalDaysRemaining.text = "$totalDaysRemaining Days"

                adapter.submitList(goals.filter { !it.isCompleted && it.deadline != null })
            } else {
                binding.overallProgress.progress = 0
                binding.tvOverallPercent.text = "0%"
                binding.tvTotalDaysRemaining.text = "0 Days"
                adapter.submitList(emptyList())
            }
        }

        val infoClickListener = View.OnClickListener {
            val text = binding.tvTotalDaysRemaining.text
            android.widget.Toast.makeText(requireContext(), "Total time remaining for all goals: $text", android.widget.Toast.LENGTH_LONG).show()
        }
        binding.cardStreak.setOnClickListener(infoClickListener)
        binding.ivInfo.setOnClickListener(infoClickListener)
    }

    private fun calculateDaysRemaining(deadline: Long?): Long {
        if (deadline == null) return 0
        val diff = deadline - System.currentTimeMillis()
        return if (diff > 0) diff / (24 * 60 * 60 * 1000) else 0
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
