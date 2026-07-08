package com.example.projectapps.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.projectapps.R
import com.example.projectapps.databinding.ActivityOnboardBinding

class OnboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Definisi konten slide onboarding
        val slides = listOf(
            OnboardPage("Selamat Datang", "Aplikasi Bina Desa mendukung pemberdayaan masyarakat dan UMKM lokal secara mandiri.", R.drawable.logo),
            OnboardPage("Galeri Produk", "Lihat katalog galeri produk kreatif UMKM yang terus bertumbuh dan dimuat secara modern.", R.drawable.ic_gallery),
            OnboardPage("Aman & Terintegrasi", "Simpan sesi masuk Anda dengan aman dan dapatkan pemantauan riwayat siklus hidup aplikasi.", R.drawable.ic_info)
        )

        // Setup ViewPager2 Adapter (Materi Onboard Screen)
        binding.viewPagerOnboard.adapter = OnboardPagerAdapter(slides)

        // Event listener saat berpindah halaman slide
        binding.viewPagerOnboard.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                
                // Perbarui teks indikator halaman
                binding.tvOnboardIndicator.text = "${position + 1} / ${slides.size}"

                // Ubah teks tombol di slide terakhir
                if (position == slides.size - 1) {
                    binding.btnOnboardAction.text = "Mulai"
                } else {
                    binding.btnOnboardAction.text = "Lanjut"
                }
            }
        })

        // Aksi tombol lanjut / mulai
        binding.btnOnboardAction.setOnClickListener {
            val currentItem = binding.viewPagerOnboard.currentItem
            if (currentItem < slides.size - 1) {
                // Ke slide berikutnya
                binding.viewPagerOnboard.currentItem = currentItem + 1
            } else {
                // Menyelesaikan onboarding, simpan flag isFirstRun ke SharedPreferences
                val sharedPref = getSharedPreferences("BinaDesaPref", Context.MODE_PRIVATE)
                val editor = sharedPref.edit()
                editor.putBoolean("isFirstRun", false)
                editor.apply()

                // Navigasi ke LoginActivity
                val intent = Intent(this@OnboardActivity, LoginActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
    }

    data class OnboardPage(val title: String, val desc: String, val imageResId: Int)

    // Adapter kustom sederhana untuk halaman ViewPager2
    private class OnboardPagerAdapter(private val list: List<OnboardPage>) :
        RecyclerView.Adapter<OnboardPagerAdapter.OnboardViewHolder>() {

        class OnboardViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val imgOnboard: ImageView = view.findViewById(R.id.imgOnboard)
            val tvOnboardTitle: TextView = view.findViewById(R.id.tvOnboardTitle)
            val tvOnboardDesc: TextView = view.findViewById(R.id.tvOnboardDesc)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_onboard_page, parent, false)
            return OnboardViewHolder(view)
        }

        override fun onBindViewHolder(holder: OnboardViewHolder, position: Int) {
            val item = list[position]
            holder.imgOnboard.setImageResource(item.imageResId)
            holder.tvOnboardTitle.text = item.title
            holder.tvOnboardDesc.text = item.desc
        }

        override fun getItemCount(): Int = list.size
    }
}
