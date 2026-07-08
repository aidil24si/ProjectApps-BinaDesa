package com.example.projectapps.main

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.projectapps.R
import com.example.projectapps.auth.LoginActivity
import com.example.projectapps.databinding.FragmentHomeBinding
import com.example.projectapps.favorite.UmkmManagerActivity
import com.example.projectapps.reminder.ReminderReceiver
import com.example.projectapps.web.WebActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // Launcher untuk mengambil foto menggunakan Kamera (Materi Kamera - Pertemuan Lanjutan)
    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            binding.cardCaptured.visibility = View.VISIBLE
            binding.imgCaptured.setImageBitmap(bitmap)
        }
    }

    // Launcher untuk meminta izin Kamera dinamis (Materi Kamera)
    private val requestCameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            takePictureLauncher.launch(null)
        } else {
            Toast.makeText(requireContext(), "Izin kamera diperlukan untuk mengambil foto", Toast.LENGTH_SHORT).show()
        }
    }

    // Launcher untuk meminta izin Posting Notifikasi (Materi Notifikasi Android 13+ - Pertemuan Lanjutan)
    private val requestNotificationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            scheduleReminder()
        } else {
            Toast.makeText(requireContext(), "Izin notifikasi ditolak, pengingat tetap dijadwalkan namun notifikasi mungkin tidak muncul di Android 13+", Toast.LENGTH_LONG).show()
            scheduleReminder()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Membaca username dari intent Activity induk (Materi Intent - Pertemuan 3)
        val username = activity?.intent?.getStringExtra("USERNAME") ?: "Pengguna"
        binding.tvWelcome.text = "Selamat Datang, $username di Bina Desa"

        // Listener Pilihan Kategori Layanan (Materi Chip & ChipGroup - Pertemuan 9)
        binding.cgCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            val category = when (checkedId) {
                R.id.chipAgriculture -> "Pertanian"
                R.id.chipUmkm -> "UMKM"
                R.id.chipHealth -> "Kesehatan"
                else -> null
            }
            if (category != null) {
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    "Layanan $category dipilih",
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                ).show()
            }
        }

        // Buka WebView (Materi WebView - Pertemuan 5)
        binding.btnWebView.setOnClickListener {
            val intent = Intent(requireContext(), WebActivity::class.java)
            startActivity(intent)
        }

        // Buka Kelola & Branding UMKM Binaan (Fitur Pendataan & Branding UMKM)
        binding.btnManageUmkm.setOnClickListener {
            val intent = Intent(requireContext(), UmkmManagerActivity::class.java)
            startActivity(intent)
        }

        // Scan QR & Barcode menggunakan Google Code Scanner (Materi Scanner - Pertemuan Lanjutan)
        binding.btnScanQr.setOnClickListener {
            val scanner = GmsBarcodeScanning.getClient(requireContext())
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    val rawValue = barcode.rawValue ?: "Kode tidak valid"
                    binding.tvScanResult.visibility = View.VISIBLE
                    binding.tvScanResult.text = "Hasil Scan QR: $rawValue"
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Gagal memindai: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
        }

        // Ambil Foto dari Kamera (Materi Kamera - Pertemuan Lanjutan)
        binding.btnCamera.setOnClickListener {
            val permission = Manifest.permission.CAMERA
            if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
                takePictureLauncher.launch(null)
            } else {
                requestCameraPermissionLauncher.launch(permission)
            }
        }

        // Klik Tombol Jadwalkan Pengingat (Materi Notification & Reminder - Pertemuan Lanjutan)
        binding.btnScheduleReminder.setOnClickListener {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                val permission = Manifest.permission.POST_NOTIFICATIONS
                if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
                    scheduleReminder()
                } else {
                    requestNotificationPermissionLauncher.launch(permission)
                }
            } else {
                scheduleReminder()
            }
        }

        // Logout Sesi dengan Dialog Konfirmasi (Materi SharedPreferences & Dialog - Pertemuan 4 & 6)
        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah Anda yakin ingin keluar dari aplikasi?")
                .setPositiveButton("Ya") { _, _ ->
                    // Membuka SharedPreferences
                    val sharedPref = requireContext().getSharedPreferences("BinaDesaPref", Context.MODE_PRIVATE)
                    val editor = sharedPref.edit()

                    // Mengubah status isLogin menjadi false
                    editor.putBoolean("isLogin", false)
                    editor.apply()

                    // Memberikan notifikasi singkat
                    Toast.makeText(requireContext(), "Berhasil Logout", Toast.LENGTH_SHORT).show()

                    // Berpindah kembali ke LoginActivity
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    startActivity(intent)

                    // Menutup MainActivity agar tidak bisa kembali dengan tombol back HP
                    activity?.finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun scheduleReminder() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        val intent = Intent(requireContext(), ReminderReceiver::class.java)

        val pendingIntent = android.app.PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        // Jadwalkan 10 detik dari sekarang
        val triggerTime = System.currentTimeMillis() + 10 * 1000
        alarmManager.set(
            android.app.AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )

        com.google.android.material.snackbar.Snackbar.make(
            binding.root,
            "Pengingat dijadwalkan dalam 10 detik!",
            com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
