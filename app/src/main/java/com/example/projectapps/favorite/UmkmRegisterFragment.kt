package com.example.projectapps.favorite

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.projectapps.R
import com.example.projectapps.databinding.FragmentUmkmRegisterBinding
import java.io.File

class UmkmRegisterFragment : Fragment() {

    private var _binding: FragmentUmkmRegisterBinding? = null
    private val binding get() = _binding!!

    private var capturedImagePath: String? = null
    private var tempPhotoFile: File? = null

    // Launcher untuk mengambil foto resolusi penuh (Materi Kamera - Pertemuan Lanjutan)
    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && tempPhotoFile != null) {
            capturedImagePath = tempPhotoFile!!.absolutePath
            binding.cardProductPreview.visibility = View.VISIBLE
            Glide.with(this)
                .load(tempPhotoFile)
                .into(binding.imgProductPreview)
        } else {
            Toast.makeText(requireContext(), "Batal mengambil foto", Toast.LENGTH_SHORT).show()
        }
    }

    // Launcher untuk meminta izin kamera dinamis
    private val requestCameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            launchCamera()
        } else {
            Toast.makeText(requireContext(), "Izin kamera diperlukan untuk mengambil foto produk", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUmkmRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCaptureProduct.setOnClickListener {
            val permission = Manifest.permission.CAMERA
            if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
                launchCamera()
            } else {
                requestCameraPermissionLauncher.launch(permission)
            }
        }

        binding.btnSaveUmkm.setOnClickListener {
            saveUmkmData()
        }
    }

    private fun launchCamera() {
        // Buat file temporary di folder cache internal aplikasi
        val timeStamp = System.currentTimeMillis()
        val storageDir = requireContext().cacheDir
        tempPhotoFile = File.createTempFile("umkm_prod_${timeStamp}_", ".jpg", storageDir)
        
        val photoUri: Uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            tempPhotoFile!!
        )
        
        takePictureLauncher.launch(photoUri)
    }

    private fun saveUmkmData() {
        val name = binding.etUmkmName.text.toString().trim()
        val owner = binding.etUmkmOwner.text.toString().trim()
        val category = binding.etUmkmCategory.text.toString().trim()
        val phone = binding.etUmkmPhone.text.toString().trim()
        val address = binding.etUmkmAddress.text.toString().trim()
        val desc = binding.etUmkmDesc.text.toString().trim()

        binding.tilUmkmName.error = null
        binding.tilUmkmOwner.error = null
        binding.tilUmkmCategory.error = null
        binding.tilUmkmPhone.error = null
        binding.tilUmkmAddress.error = null
        binding.tilUmkmDesc.error = null

        var isValid = true
        if (name.isEmpty()) {
            binding.tilUmkmName.error = "Nama UMKM tidak boleh kosong"
            isValid = false
        }
        if (owner.isEmpty()) {
            binding.tilUmkmOwner.error = "Nama pemilik tidak boleh kosong"
            isValid = false
        }
        if (category.isEmpty()) {
            binding.tilUmkmCategory.error = "Kategori tidak boleh kosong"
            isValid = false
        }
        if (phone.isEmpty()) {
            binding.tilUmkmPhone.error = "Nomor WA tidak boleh kosong"
            isValid = false
        }
        if (address.isEmpty()) {
            binding.tilUmkmAddress.error = "Alamat tidak boleh kosong"
            isValid = false
        }
        if (desc.isEmpty()) {
            binding.tilUmkmDesc.error = "Deskripsi produk tidak boleh kosong"
            isValid = false
        }

        if (!isValid) return

        // Simpan ke SQLite via Room Database
        val umkm = UmkmEntity(
            name, owner, category, phone, address, desc, capturedImagePath ?: ""
        )
        AppDatabase.getDatabase(requireContext()).umkmDao().insertUmkm(umkm)

        Toast.makeText(requireContext(), "Data UMKM berhasil disimpan!", Toast.LENGTH_SHORT).show()

        // Reset form
        binding.etUmkmName.text = null
        binding.etUmkmOwner.text = null
        binding.etUmkmCategory.text = null
        binding.etUmkmPhone.text = null
        binding.etUmkmAddress.text = null
        binding.etUmkmDesc.text = null
        binding.cardProductPreview.visibility = View.GONE
        capturedImagePath = null

        // Pindah ke Tab 0 (Direktori UMKM)
        activity?.findViewById<ViewPager2>(R.id.viewPagerUmkm)?.currentItem = 0
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
