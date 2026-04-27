package com.example.projectapps

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 1. Mengaktifkan tampilan edge-to-edge agar layout memenuhi layar
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // 2. Mengatur padding agar konten tidak tertutup oleh System Bars (Status Bar/Nav Bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 3. Inisialisasi Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbarMain)
        setSupportActionBar(toolbar)
        // Karena ini halaman Dashboard utama, kita tidak perlu tombol Back ke Login

        // 4. Inisialisasi komponen Button dari XML
        val btnWebView = findViewById<Button>(R.id.btnWebView)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // 5. Logika Klik Tombol Buka Web Bina Desa
        btnWebView.setOnClickListener {
            val intent = Intent(this, WebActivity::class.java)
            startActivity(intent)
        }

        // 6. Logika Klik Tombol Logout
        btnLogout.setOnClickListener {
            // Membuka SharedPreferences
            val sharedPref = getSharedPreferences("BinaDesaPref", Context.MODE_PRIVATE)
            val editor = sharedPref.edit()

            // Mengubah status isLogin menjadi false
            editor.putBoolean("isLogin", false)
            editor.apply()

            // Memberikan notifikasi singkat
            Toast.makeText(this, "Berhasil Logout", Toast.LENGTH_SHORT).show()

            // Berpindah kembali ke LoginActivity
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)

            // Menutup MainActivity agar tidak bisa kembali dengan tombol back HP
            finish()
        }
    }
}