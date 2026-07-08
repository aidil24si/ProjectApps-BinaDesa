package com.example.projectapps.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.projectapps.R
import com.example.projectapps.about.AboutFragment
import com.example.projectapps.databinding.FragmentMoreBinding
import com.example.projectapps.favorite.FavoriteListFragment
import com.example.projectapps.gallery.GalleryGridFragment
import com.example.projectapps.news.NewsListFragment
import com.google.android.material.tabs.TabLayoutMediator

class MoreFragment : Fragment() {

    private var _binding: FragmentMoreBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inisialisasi adapter ViewPager2 (Materi TabLayout & ViewPager2 - Pertemuan 10)
        binding.viewPagerMore.adapter = MorePagerAdapter(this)

        // Array judul tab dan ikon tab kustom
        val tabTitles = arrayOf("Berita", "Galeri", "Favorit", "Tentang")
        val tabIcons = arrayOf(R.drawable.ic_news, R.drawable.ic_gallery, R.drawable.ic_favorite, R.drawable.ic_info)

        // Sinkronisasi TabLayout dengan ViewPager2 menggunakan TabLayoutMediator (Pertemuan 10)
        TabLayoutMediator(binding.tabLayoutMore, binding.viewPagerMore) { tab, position ->
            tab.text = tabTitles[position]
            tab.setIcon(tabIcons[position])
        }.attach()

        // Menambahkan Badge (Lencana) pada Tab Berita (Materi Kustomisasi Tab - Pertemuan 10)
        val newsTab = binding.tabLayoutMore.getTabAt(0)
        val badge = newsTab?.orCreateBadge
        badge?.number = 3 // Misalnya terdapat 3 berita baru
    }

    // Kelas adapter PagerAdapter turunan FragmentStateAdapter (Pertemuan 10)
    private class MorePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        override fun getItemCount(): Int = 4

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> NewsListFragment()
                1 -> GalleryGridFragment()
                2 -> FavoriteListFragment()
                3 -> AboutFragment()
                else -> throw IllegalArgumentException("Posisi tidak valid")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
