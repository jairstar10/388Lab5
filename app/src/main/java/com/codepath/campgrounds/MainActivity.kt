package com.codepath.campgrounds

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navView = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        // Set default fragment
        if (savedInstanceState == null) {
            replaceFragment(CampgroundsFragment())
        }

        // Handle bottom navigation item clicks
        navView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_campgrounds -> {
                    replaceFragment(CampgroundsFragment())
                    true
                }
                R.id.navigation_parks -> {
                    replaceFragment(ParksFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.main_frame_layout, fragment)
            .commit()
    }
}
