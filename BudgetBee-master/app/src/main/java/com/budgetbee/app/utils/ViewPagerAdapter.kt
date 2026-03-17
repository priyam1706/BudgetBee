package com.budgetbee.app.utils

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.budgetbee.app.fragments.AboutFragment
import com.budgetbee.app.fragments.AddExpenseFragment
import com.budgetbee.app.fragments.HistoryFragment
import com.budgetbee.app.fragments.HomeFragment
import com.budgetbee.app.fragments.StatsFragment

class ViewPagerAdapter(activity: FragmentActivity): FragmentStateAdapter(activity) {
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> HomeFragment()
            1 -> HistoryFragment()
            2 -> AddExpenseFragment()
            3 -> StatsFragment()
            4 -> AboutFragment()
            else -> HomeFragment()
        }
    }
    override fun getItemCount(): Int = 5
}
