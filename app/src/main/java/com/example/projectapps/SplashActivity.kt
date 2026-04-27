package com.example.projectapps

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Delay selama 3000ms (3 detik)
        Handler(Looper.getMainLooper()).postDelayed({

            // Cek SharedPreferences
            val sharedPref = getSharedPreferences("BinaDesaPref", Context.MODE_PRIVATE)
            val isLogin = sharedPref.getBoolean("isLogin", false)

            if (isLogin) {
                // Jika sudah login, pergi ke MainActivity
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            } else {
                // Jika belum login, pergi ke LoginActivity
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
            }

            // Tutup SplashActivity agar tidak bisa di-back
            finish()

        }, 3000)
    }
}