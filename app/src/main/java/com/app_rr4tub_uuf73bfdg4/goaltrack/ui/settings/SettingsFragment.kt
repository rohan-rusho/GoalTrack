package com.app_rr4tub_uuf73bfdg4.goaltrack.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.app_rr4tub_uuf73bfdg4.goaltrack.databinding.FragmentSettingsBinding

import androidx.fragment.app.activityViewModels
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.MainViewModel

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireActivity().getSharedPreferences("GoalTrackPrefs", android.content.Context.MODE_PRIVATE)
        binding.tvProfileName.text = prefs.getString("user_name", "User")

        val sdf = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault())
        val joinDate = prefs.getString("join_date", sdf.format(java.util.Date()))
        if (!prefs.contains("join_date")) {
            prefs.edit().putString("join_date", joinDate).apply()
        }
        binding.tvJoinedDate.text = "Joined $joinDate"

        binding.btnEditProfile.setOnClickListener {
            showEditNameDialog(prefs)
        }

        binding.btnDeleteAll.setOnClickListener {
            showDeleteAllConfirmation()
        }

        binding.btnShareApp.setOnClickListener {
            val shareIntent = android.content.Intent().apply {
                action = android.content.Intent.ACTION_SEND
                putExtra(android.content.Intent.EXTRA_TEXT, "Hey! Check out GoalTrack – the ultimate app for tracking your personal goals and achieving success. Download it now to start your journey! #GoalTrack #Productivity")
                type = "text/plain"
            }
            startActivity(android.content.Intent.createChooser(shareIntent, "Share GoalTrack via"))
        }
    }

    private fun showEditNameDialog(prefs: android.content.SharedPreferences) {
        val currentName = binding.tvProfileName.text.toString()
        val builder = androidx.appcompat.app.AlertDialog.Builder(requireContext(), com.app_rr4tub_uuf73bfdg4.goaltrack.R.style.Theme_GoalTrack_Dialog)
        val dialogBinding = com.app_rr4tub_uuf73bfdg4.goaltrack.databinding.DialogAddGoalBinding.inflate(layoutInflater)
        
        dialogBinding.tvDialogTitle.text = "Update Name"
        dialogBinding.etGoalTitle.hint = "New Name"
        dialogBinding.etGoalTitle.setText(currentName)
        dialogBinding.etGoalDesc.visibility = View.GONE
        dialogBinding.spinnerCategory.visibility = View.GONE
        dialogBinding.spinnerPriority.visibility = View.GONE
        dialogBinding.etTargetValue.visibility = View.GONE
        dialogBinding.etDeadline.visibility = View.GONE
        dialogBinding.btnSaveGoal.text = "Confirm"

        val dialog = builder.setView(dialogBinding.root).create()

        dialogBinding.btnSaveGoal.setOnClickListener {
            val newName = dialogBinding.etGoalTitle.text.toString()
            if (newName.isNotEmpty()) {
                prefs.edit().putString("user_name", newName).apply()
                binding.tvProfileName.text = newName
                android.widget.Toast.makeText(requireContext(), "Name updated from $currentName to $newName", android.widget.Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun showDeleteAllConfirmation() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext(), com.app_rr4tub_uuf73bfdg4.goaltrack.R.style.Theme_GoalTrack_Dialog)
            .setTitle("Delete All Data?")
            .setMessage("This will permanently remove all your goals and progress. This action cannot be undone.")
            .setPositiveButton("Delete Everything") { _, _ ->
                viewModel.allGoals.value?.forEach { viewModel.delete(it) }
                android.widget.Toast.makeText(requireContext(), "All data cleared", android.widget.Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
