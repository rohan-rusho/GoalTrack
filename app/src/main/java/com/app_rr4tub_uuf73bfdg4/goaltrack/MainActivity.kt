package com.app_rr4tub_uuf73bfdg4.goaltrack

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.app_rr4tub_uuf73bfdg4.goaltrack.databinding.ActivityMainBinding
import com.app_rr4tub_uuf73bfdg4.goaltrack.ui.MainPagerAdapter

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = MainPagerAdapter(this)
        binding.viewPager.adapter = adapter
        binding.viewPager.isUserInputEnabled = true // Enable swiping

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_dashboard -> binding.viewPager.currentItem = 0
                R.id.navigation_goals -> binding.viewPager.currentItem = 1
                R.id.navigation_progress -> binding.viewPager.currentItem = 2
                R.id.navigation_settings -> binding.viewPager.currentItem = 3
            }
            true
        }

        binding.viewPager.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.bottomNavigation.menu.getItem(position).isChecked = true
            }
        })
    }

    override fun onBackPressed() {
        if (binding.fragmentContainer.visibility == View.VISIBLE) {
            binding.fragmentContainer.visibility = View.GONE
            supportFragmentManager.popBackStack()
        } else {
            super.onBackPressed()
        }
    }
}
