package com.app_rr4tub_uuf73bfdg4.goaltrack.ui

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.dashboard.DashboardFragment
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.goals.GoalsFragment
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.progress.ProgressFragment
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.settings.SettingsFragment

class MainPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> DashboardFragment()
            1 -> GoalsFragment()
            2 -> ProgressFragment()
            3 -> SettingsFragment()
            else -> DashboardFragment()
        }
    }
}
