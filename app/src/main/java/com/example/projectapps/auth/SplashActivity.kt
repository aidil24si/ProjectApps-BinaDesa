package com.example.projectapps.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.projectapps.databinding.ActivitySplashBinding
import com.example.projectapps.main.MainActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Delay selama 3000ms (3 detik)
        Handler(Looper.getMainLooper()).postDelayed({

            // Cek SharedPreferences (Materi SharedPreferences - Pertemuan 6 & Onboarding)
            val sharedPref = getSharedPreferences("BinaDesaPref", Context.MODE_PRIVATE)
            val isFirstRun = sharedPref.getBoolean("isFirstRun", true)
            val isLogin = sharedPref.getBoolean("isLogin", false)

            val intent = if (isFirstRun) {
                // Jika pertama kali, arahkan ke OnboardActivity (Materi Onboard Screen)
                Intent(this, OnboardActivity::class.java)
            } else if (isLogin) {
                // Jika sudah login, pergi ke MainActivity
                Intent(this, MainActivity::class.java)
            } else {
                // Jika belum login, pergi ke LoginActivity
                Intent(this, LoginActivity::class.java)
            }

            startActivity(intent)
            // Tutup SplashActivity agar tidak bisa di-back
            finish()

        }, 3000)
    }
}
