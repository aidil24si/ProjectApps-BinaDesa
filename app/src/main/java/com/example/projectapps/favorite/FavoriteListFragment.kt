package com.example.projectapps.favorite

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projectapps.R
import com.example.projectapps.databinding.FragmentFavoriteListBinding

class FavoriteListFragment : Fragment() {

    private var _binding: FragmentFavoriteListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoriteListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup LayoutManager
        binding.rvFavorites.layoutManager = LinearLayoutManager(requireContext())

        // Memuat list produk favorit lokal (Materi Room Database - Pertemuan Lanjutan)
        loadFavorites()
    }

    // Dipanggil juga di onResume() agar memperbarui list ketika user berpindah tab setelah menambah favorit baru
    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {
        val dao = AppDatabase.getDatabase(requireContext()).favoriteProductDao()
        val favorites = dao.getAllFavorites()

        if (favorites.isEmpty()) {
            binding.tvNoFavorites.visibility = View.VISIBLE
            binding.rvFavorites.visibility = View.GONE
        } else {
            binding.tvNoFavorites.visibility = View.GONE
            binding.rvFavorites.visibility = View.VISIBLE
            binding.rvFavorites.adapter = FavoriteAdapter(favorites) { productToDelete ->
                // Aksi menghapus favorit
                dao.deleteFavoriteByName(productToDelete.name)
                
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    "${productToDelete.name} dihapus dari favorit lokal",
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                ).show()

                // Memuat ulang daftar secara responsif
                loadFavorites()
            }
        }
    }

    private class FavoriteAdapter(
        private val list: List<FavoriteProduct>,
        private val onDeleteClick: (FavoriteProduct) -> Unit
    ) : RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder>() {

        class FavoriteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val imgFavProduct: ImageView = view.findViewById(R.id.imgFavProduct)
            val tvFavProductName: TextView = view.findViewById(R.id.tvFavProductName)
            val btnDeleteFav: ImageButton = view.findViewById(R.id.btnDeleteFav)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_favorite, parent, false)
            return FavoriteViewHolder(view)
        }

        override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
            val item = list[position]
            holder.tvFavProductName.text = item.name

            // Muat gambar dengan Glide (Pertemuan 10 & Onboarding)
            Glide.with(holder.itemView.context)
                .load(item.imageUrl)
                .placeholder(android.R.color.darker_gray)
                .error(android.R.color.holo_red_light)
                .into(holder.imgFavProduct)

            // Klik tombol hapus
            holder.btnDeleteFav.setOnClickListener {
                onDeleteClick(item)
            }
        }

        override fun getItemCount(): Int = list.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
