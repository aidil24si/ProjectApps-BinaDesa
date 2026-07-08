package com.example.projectapps.favorite

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.projectapps.databinding.ActivityUmkmManagerBinding
import com.google.android.material.tabs.TabLayoutMediator

class UmkmManagerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUmkmManagerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUmkmManagerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar
        setSupportActionBar(binding.toolbarUmkm)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        // Setup ViewPager2 & TabLayout
        binding.viewPagerUmkm.adapter = UmkmPagerAdapter(this)

        val tabTitles = arrayOf("Direktori UMKM", "Registrasi Baru")
        TabLayoutMediator(binding.tabLayoutUmkm, binding.viewPagerUmkm) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private class UmkmPagerAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 2

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> UmkmDirectoryFragment()
                1 -> UmkmRegisterFragment()
                else -> throw IllegalArgumentException("Posisi tidak valid")
            }
        }
    }
}
