package com.carrie.carriejourneyfirstlevel.tab

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class TabPagerAdapter(
    activity: FragmentActivity,
    private val tabTitles: List<String>
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = tabTitles.size

    override fun createFragment(position: Int): Fragment {
        val title = tabTitles[position]
        return TabContentFragment.newInstance("$title 画面")
    }
}
