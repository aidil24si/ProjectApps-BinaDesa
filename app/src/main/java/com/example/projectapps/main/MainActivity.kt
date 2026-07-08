package com.example.projectapps.main

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.projectapps.R
import com.example.projectapps.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val TAG = "MainActivityLifecycle"

    // Instance fragment yang dipertahankan agar state tidak hilang saat pindah tab
    private val homeFragment = HomeFragment()
    private val messageFragment = MessageFragment()
    private val moreFragment = MoreFragment()
    private var activeFragment: Fragment = homeFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate dipanggil")

        // 1. Mengaktifkan tampilan edge-to-edge agar layout memenuhi layar
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 2. Mengatur padding agar konten tidak tertutup oleh System Bars (Status Bar/Nav Bar)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 3. Inisialisasi Toolbar
        setSupportActionBar(binding.toolbarMain)

        // 4. Setup semua fragment sekaligus, hanya tampilkan yang aktif (show/hide pattern)
        //    Pola ini mempertahankan state fragment (scroll position, input, dll)
        //    sehingga tidak perlu dibuat ulang setiap kali pindah tab (Pertemuan 7)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, moreFragment, "more").hide(moreFragment)
                .add(R.id.fragmentContainer, messageFragment, "message").hide(messageFragment)
                .add(R.id.fragmentContainer, homeFragment, "home")
                .commit()
        } else {
            // Setelah rotasi layar: ambil kembali fragment yang sudah ada
            val home = supportFragmentManager.findFragmentByTag("home") ?: homeFragment
            val message = supportFragmentManager.findFragmentByTag("message") ?: messageFragment
            val more = supportFragmentManager.findFragmentByTag("more") ?: moreFragment
            // Tentukan fragment aktif berdasarkan tab yang dipilih
            activeFragment = when (binding.bottomNavigation.selectedItemId) {
                R.id.action_message -> message
                R.id.action_more -> more
                else -> home
            }
        }

        // 5. Penanganan klik Bottom Navigation dengan show/hide (Pertemuan 7)
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val target: Fragment = when (item.itemId) {
                R.id.action_home -> homeFragment
                R.id.action_message -> messageFragment
                R.id.action_more -> moreFragment
                else -> return@setOnItemSelectedListener false
            }
            // Hanya lakukan transaksi jika tab benar-benar berganti
            if (target != activeFragment) {
                supportFragmentManager.beginTransaction()
                    .hide(activeFragment)
                    .show(target)
                    .commit()
                activeFragment = target
            }
            true
        }
    }

    // Pemantauan Siklus Hidup Aktivitas (Pertemuan 4)
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart dipanggil")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume dipanggil")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause dipanggil")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop dipanggil")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy dipanggil")
    }

    // Menambahkan Option Menu (Pertemuan 5)
    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    // Menangani Klik pada Item Menu (Pertemuan 5)
    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search -> {
                Toast.makeText(this, "Pencarian diklik", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_settings -> {
                Toast.makeText(this, "Pengaturan diklik", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
