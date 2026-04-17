package com.rr4tub_grhfug676_hfbdhfy34.dailycheck

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.databinding.ActivityMainBinding
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui.DashboardFragment
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui.ChecklistFragment
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui.HistoryFragment
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui.SettingsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fragments = listOf(
            DashboardFragment(),
            ChecklistFragment(),
            HistoryFragment(),
            SettingsFragment()
        )

        val adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = fragments.size
            override fun createFragment(position: Int): Fragment = fragments[position]
        }

        binding.viewPager.adapter = adapter
        
        // Bottom Navigation logic
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_dashboard -> binding.viewPager.currentItem = 0
                R.id.navigation_checklist -> binding.viewPager.currentItem = 1
                R.id.navigation_history -> binding.viewPager.currentItem = 2
                R.id.navigation_settings -> binding.viewPager.currentItem = 3
            }
            true
        }

        // Side Drawer Navigation logic
        binding.navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> binding.viewPager.currentItem = 0
                R.id.nav_checklist -> binding.viewPager.currentItem = 1
                R.id.nav_history -> binding.viewPager.currentItem = 2
                R.id.nav_settings -> binding.viewPager.currentItem = 3
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.bottomNavigation.menu.getItem(position).isChecked = true
                // Sync drawer selection
                val drawerMenuItemId = when(position) {
                    0 -> R.id.nav_dashboard
                    1 -> R.id.nav_checklist
                    2 -> R.id.nav_history
                    3 -> R.id.nav_settings
                    else -> R.id.nav_dashboard
                }
                binding.navigationView.setCheckedItem(drawerMenuItemId)
            }
        })
    }

    fun openDrawer() {
        binding.drawerLayout.openDrawer(GravityCompat.START)
    }

    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
