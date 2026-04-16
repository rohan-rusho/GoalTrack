package com.app_rr4tub_uuf73bfdg4.goaltrack.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.app_rr4tub_uuf73bfdg4.goaltrack.data.Goal
import com.app_rr4tub_uuf73bfdg4.goaltrack.databinding.DialogAddGoalBinding
import com.app_rr4tub_uuf73bfdg4.goaltrack.databinding.FragmentDashboardBinding
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.MainViewModel
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.goals.GoalDetailFragment
import com.app_rr4tub_uuf73bfdg4.goaltrack.R

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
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
            requireActivity().findViewById<View>(R.id.fragment_container).visibility = View.VISIBLE
        }
        binding.rvGoals.layoutManager = LinearLayoutManager(requireContext())
        binding.rvGoals.adapter = adapter

        viewModel.allGoals.observe(viewLifecycleOwner) { goals ->
            adapter.submitList(goals.filter { !it.isCompleted })
        }

        binding.btnAddNewGoal.setOnClickListener {
            showAddGoalFragment()
        }

        binding.ivProfile.setOnClickListener {
            val bottomNav = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)
            bottomNav.selectedItemId = R.id.navigation_settings
        }

        binding.ivMenu.setOnClickListener {
            showMenuPopup(it)
        }
    }

    private fun showMenuPopup(view: View) {
        val popup = androidx.appcompat.widget.PopupMenu(requireContext(), view)
        popup.menu.add("About GoalTrack")
        popup.menu.add("Privacy Policy")
        popup.menu.add("Feedback")
        popup.setOnMenuItemClickListener { item ->
            android.widget.Toast.makeText(requireContext(), "Clicked: ${item.title}", android.widget.Toast.LENGTH_SHORT).show()
            true
        }
        popup.show()
    }

    private fun showAddGoalFragment() {
        val addGoalFragment = AddGoalFragment()
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, addGoalFragment)
            .addToBackStack(null)
            .commit()
        requireActivity().findViewById<View>(R.id.fragment_container).visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
