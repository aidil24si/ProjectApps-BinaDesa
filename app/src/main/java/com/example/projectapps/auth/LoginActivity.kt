package com.example.projectapps.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projectapps.databinding.ActivityLoginBinding
import com.example.projectapps.main.MainActivity
import com.google.android.material.snackbar.Snackbar

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()

            // Reset error (Materi TextInputLayout - Pertemuan 9)
            binding.tilUsername.error = null
            binding.tilPassword.error = null

            var isValid = true
            if (username.isEmpty()) {
                binding.tilUsername.error = "Username tidak boleh kosong"
                isValid = false
            }
            if (password.isEmpty()) {
                binding.tilPassword.error = "Password tidak boleh kosong"
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            // Dummy Login (Ganti sesuai kebutuhan praktikummu)
            if (username == "admin" && password == "12345") {

                // --- BAGIAN SHAREDPREFERENCES ---
                val sharedPref = getSharedPreferences("BinaDesaPref", Context.MODE_PRIVATE)
                val editor = sharedPref.edit()
                editor.putBoolean("isLogin", true) // Simpan status login
                editor.apply()
                // ---------------------------------

                Toast.makeText(this, "Login Berhasil!", Toast.LENGTH_SHORT).show()

                // Pindah ke MainActivity dengan membawa data username
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("USERNAME", username)
                startActivity(intent)
                finish()
            } else {
                // Menggunakan Snackbar menggantikan Toast
                Snackbar.make(binding.root, "Username atau Password Salah", Snackbar.LENGTH_LONG).show()
            }
        }
    }
}
