package com.carrie.carriejourneyfirstlevel.collapsing

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.carrie.carriejourneyfirstlevel.R
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import kotlin.math.abs

class CollapsingProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_collapsing_profile)

        val appBarLayout = findViewById<AppBarLayout>(R.id.appBarLayout)
        val llCollapsedUser = findViewById<View>(R.id.llCollapsedUser)
        
        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        
        // Initialize top non-fixed RecyclerView
        val rvTopList = findViewById<RecyclerView>(R.id.rvTopList)
        rvTopList.layoutManager = object : LinearLayoutManager(this) {
            override fun canScrollVertically() = false
        }
        val topMockData = List(4) { index ->
            MockData(index, "Pinned Highlight ${index + 1}", "This is an important pinned item that scrolls with the header.")
        }
        rvTopList.adapter = MockAdapter(topMockData)

        ViewCompat.setOnApplyWindowInsetsListener(viewPager) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, 0, 0, systemBars.bottom)
            insets
        }

        // Set up ViewPager and Tabs
        val tabs = listOf("Posts", "Likes", "Collections")
        viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = tabs.size
            override fun createFragment(position: Int) = MockListFragment.newInstance(tabs[position])
        }

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = tabs[position]
        }.attach()

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        val collapsingToolbar = findViewById<com.google.android.material.appbar.CollapsingToolbarLayout>(R.id.collapsingToolbar)

        // Handle collapsed title visibility based on scroll offset
        appBarLayout.addOnOffsetChangedListener { appBar, verticalOffset ->
            val collapseRange = collapsingToolbar.height - toolbar.height
            if (collapseRange <= 0) return@addOnOffsetChangedListener
            
            val percentage = (abs(verticalOffset).toFloat() / collapseRange.toFloat()).coerceIn(0f, 1f)
            
            // Show collapsed title when scrolled more than 80%
            if (percentage > 0.8f) {
                // Fade in
                val alpha = (percentage - 0.8f) / 0.2f
                llCollapsedUser.alpha = alpha
            } else {
                llCollapsedUser.alpha = 0f
            }
        }
    }
}
