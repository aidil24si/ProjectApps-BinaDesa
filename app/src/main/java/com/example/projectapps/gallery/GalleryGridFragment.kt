package com.example.projectapps.gallery

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projectapps.R
import com.example.projectapps.databinding.FragmentGalleryGridBinding
import com.example.projectapps.favorite.AppDatabase
import com.example.projectapps.favorite.FavoriteProduct
import com.example.projectapps.favorite.UmkmEntity
import com.example.projectapps.favorite.UmkmManagerActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.io.File

class GalleryGridFragment : Fragment() {

    private var _binding: FragmentGalleryGridBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGalleryGridBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up RecyclerView Grid (Materi RecyclerView Grid - Pertemuan 10)
        binding.rvGallery.layoutManager = GridLayoutManager(requireContext(), 2)

        // Tombol empty state → menuju UmkmManagerActivity untuk registrasi UMKM baru
        binding.btnGoToRegister.setOnClickListener {
            startActivity(Intent(requireContext(), UmkmManagerActivity::class.java))
        }

        loadGallery()
    }

    override fun onResume() {
        super.onResume()
        // Refresh galeri setiap kali tab ini dibuka kembali (misal setelah daftar UMKM baru)
        loadGallery()
    }

    private fun loadGallery() {
        if (_binding == null) return

        // Membaca data UMKM dari Room Database (terintegrasi dengan UmkmRegisterFragment)
        val db = AppDatabase.getDatabase(requireContext())
        val umkmList = db.umkmDao().getAllUmkm()

        if (umkmList.isEmpty()) {
            // Tampilkan empty state, sembunyikan RecyclerView
            binding.rvGallery.visibility = View.GONE
            binding.layoutGalleryEmpty.visibility = View.VISIBLE
        } else {
            // Tampilkan galeri produk UMKM yang terdaftar
            binding.layoutGalleryEmpty.visibility = View.GONE
            binding.rvGallery.visibility = View.VISIBLE

            binding.rvGallery.adapter = GalleryAdapter(umkmList) { item ->
                // Dialog konfirmasi tambah ke favorit (Room Database - Pertemuan Lanjutan)
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Tambah ke Favorit")
                    .setMessage("Apakah Anda ingin menambahkan produk \"${item.name}\" ke daftar favorit?")
                    .setPositiveButton("Ya") { _, _ ->
                        val dao = db.favoriteProductDao()
                        // Gunakan imagePath dari UmkmEntity (foto kamera asli)
                        if (dao.isFavorite(item.name)) {
                            Snackbar.make(
                                binding.root,
                                "${item.name} sudah ada di daftar favorit",
                                Snackbar.LENGTH_SHORT
                            ).show()
                        } else {
                            dao.insertFavorite(FavoriteProduct(item.name, item.imagePath ?: ""))
                            Snackbar.make(
                                binding.root,
                                "✅ ${item.name} ditambahkan ke favorit",
                                Snackbar.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    // Adapter menggunakan UmkmEntity dari database (bukan ProductItem hardcoded)
    private class GalleryAdapter(
        private val list: List<UmkmEntity>,
        private val onItemClick: (UmkmEntity) -> Unit
    ) : RecyclerView.Adapter<GalleryAdapter.GalleryViewHolder>() {

        class GalleryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val imgProduct: ImageView = view.findViewById(R.id.imgProduct)
            val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_gallery, parent, false)
            return GalleryViewHolder(view)
        }

        override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
            val item = list[position]
            holder.tvProductName.text = item.name

            // Memuat gambar dari file lokal (foto kamera) atau placeholder jika tidak ada
            // Menggunakan Glide (Pertemuan 10) — mendukung URL dan file path lokal
            if (!item.imagePath.isNullOrEmpty()) {
                val imgFile = File(item.imagePath)
                Glide.with(holder.itemView.context)
                    .load(if (imgFile.exists()) imgFile else R.drawable.logo)
                    .placeholder(android.R.color.darker_gray)
                    .centerCrop()
                    .into(holder.imgProduct)
            } else {
                Glide.with(holder.itemView.context)
                    .load(R.drawable.logo)
                    .centerCrop()
                    .into(holder.imgProduct)
            }

            holder.itemView.setOnClickListener {
                onItemClick(item)
            }
        }

        override fun getItemCount(): Int = list.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
