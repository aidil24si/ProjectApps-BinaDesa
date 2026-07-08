package com.example.projectapps.favorite

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projectapps.R
import com.example.projectapps.databinding.FragmentUmkmDirectoryBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.io.File

class UmkmDirectoryFragment : Fragment() {

    private var _binding: FragmentUmkmDirectoryBinding? = null
    private val binding get() = _binding!!
    
    private var allUmkmList: List<UmkmEntity> = ArrayList()
    private var filteredUmkmList: ArrayList<UmkmEntity> = ArrayList()
    private var umkmAdapter: UmkmAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUmkmDirectoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvUmkm.layoutManager = LinearLayoutManager(requireContext())
        
        // Setup Search Listener
        binding.svUmkm.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterList(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterList(newText)
                return true
            }
        })

        loadUmkmList()
    }

    override fun onResume() {
        super.onResume()
        loadUmkmList()
    }

    private fun filterList(query: String?) {
        filteredUmkmList.clear()
        if (query.isNullOrEmpty()) {
            filteredUmkmList.addAll(allUmkmList)
        } else {
            val lowerCaseQuery = query.lowercase().trim()
            for (item in allUmkmList) {
                if (item.name.lowercase().contains(lowerCaseQuery) || 
                    item.category.lowercase().contains(lowerCaseQuery)) {
                    filteredUmkmList.add(item)
                }
            }
        }
        
        if (filteredUmkmList.isEmpty()) {
            binding.tvNoUmkm.visibility = View.VISIBLE
            binding.tvNoUmkm.text = "Tidak ada UMKM yang cocok dengan pencarian."
            binding.rvUmkm.visibility = View.GONE
        } else {
            binding.tvNoUmkm.visibility = View.GONE
            binding.rvUmkm.visibility = View.VISIBLE
        }
        umkmAdapter?.notifyDataSetChanged()
    }

    private fun loadUmkmList() {
        val db = AppDatabase.getDatabase(requireContext())
        val dao = db.umkmDao()
        allUmkmList = dao.allUmkm

        filteredUmkmList.clear()
        filteredUmkmList.addAll(allUmkmList)

        if (allUmkmList.isEmpty()) {
            binding.tvNoUmkm.visibility = View.VISIBLE
            binding.tvNoUmkm.text = "Belum ada data UMKM terdaftar."
            binding.rvUmkm.visibility = View.GONE
            binding.svUmkm.setQuery("", false)
        } else {
            binding.tvNoUmkm.visibility = View.GONE
            binding.rvUmkm.visibility = View.VISIBLE
            
            umkmAdapter = UmkmAdapter(
                filteredUmkmList, 
                onDelete = { item ->
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Hapus Data")
                        .setMessage("Apakah Anda yakin ingin menghapus data UMKM ${item.name}?")
                        .setPositiveButton("Ya") { _, _ ->
                            dao.deleteUmkmById(item.id)
                            // Jika ada di favorit, hapus juga dari favorit
                            db.favoriteProductDao().deleteFavoriteByName(item.name)
                            Toast.makeText(requireContext(), "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                            loadUmkmList()
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                },
                onChat = { item ->
                    var formattedPhone = item.phone.trim()
                    if (formattedPhone.startsWith("0")) {
                        formattedPhone = "62" + formattedPhone.substring(1)
                    }
                    val url = "https://api.whatsapp.com/send?phone=$formattedPhone&text=Halo%20saya%20tertarik%20dengan%20produk%20UMKM%20${Uri.encode(item.name)}!"
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "WhatsApp tidak terinstal", Toast.LENGTH_SHORT).show()
                    }
                },
                onBranding = { item ->
                    showBrandingDialog(item)
                },
                onFavorite = { item ->
                    val favDao = db.favoriteProductDao()
                    if (favDao.isFavorite(item.name)) {
                        // Jika sudah favorit, klik tombol akan menghapusnya
                        favDao.deleteFavoriteByName(item.name)
                        Snackbar.make(binding.root, "💔 ${item.name} dihapus dari Favorit", Snackbar.LENGTH_SHORT).show()
                    } else {
                        // Tambah ke favorit
                        favDao.insertFavorite(FavoriteProduct(item.name, item.imagePath ?: ""))
                        Snackbar.make(binding.root, "⭐ ${item.name} ditambahkan ke Favorit", Snackbar.LENGTH_SHORT).show()
                    }
                    umkmAdapter?.notifyDataSetChanged()
                }
            )
            binding.rvUmkm.adapter = umkmAdapter
            
            // Re-apply query if any
            val currentQuery = binding.svUmkm.query.toString()
            if (currentQuery.isNotEmpty()) {
                filterList(currentQuery)
            }
        }
    }

    private fun showBrandingDialog(item: UmkmEntity) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_umkm_branding, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        val imgFlyerProduct = dialogView.findViewById<ImageView>(R.id.imgFlyerProduct)
        val tvFlyerName = dialogView.findViewById<TextView>(R.id.tvFlyerName)
        val tvFlyerSlogan = dialogView.findViewById<TextView>(R.id.tvFlyerSlogan)
        val tvFlyerDesc = dialogView.findViewById<TextView>(R.id.tvFlyerDesc)
        val tvFlyerContact = dialogView.findViewById<TextView>(R.id.tvFlyerContact)
        val tvFlyerAddress = dialogView.findViewById<TextView>(R.id.tvFlyerAddress)
        val btnCancelFlyer = dialogView.findViewById<MaterialButton>(R.id.btnCancelFlyer)
        val btnShareFlyer = dialogView.findViewById<MaterialButton>(R.id.btnShareFlyer)

        tvFlyerName.text = item.name
        tvFlyerDesc.text = item.description
        tvFlyerContact.text = "Hubungi WA: ${item.phone}"
        tvFlyerAddress.text = "Lokasi: ${item.address}"

        val slogan = when {
            item.category.contains("makanan", ignoreCase = true) || item.category.contains("minuman", ignoreCase = true) -> 
                "\"Cita Rasa Khas Tradisional Asli Dari Desa Untuk Nusantara!\""
            item.category.contains("kerajinan", ignoreCase = true) || item.category.contains("tas", ignoreCase = true) -> 
                "\"Kreativitas Anyaman Seni Tangan Berkualitas Unggulan Lokal!\""
            else -> 
                "\"Karya Terbaik Anak Bangsa, Dukung Pertumbuhan Produk Lokal!\""
        }
        tvFlyerSlogan.text = slogan

        if (!item.imagePath.isNullOrEmpty()) {
            val imgFile = File(item.imagePath)
            if (imgFile.exists()) {
                Glide.with(this)
                    .load(imgFile)
                    .placeholder(android.R.color.darker_gray)
                    .error(android.R.color.holo_red_light)
                    .into(imgFlyerProduct)
            } else {
                imgFlyerProduct.setImageResource(R.drawable.logo)
            }
        } else {
            imgFlyerProduct.setImageResource(R.drawable.logo)
        }

        btnCancelFlyer.setOnClickListener {
            dialog.dismiss()
        }

        btnShareFlyer.setOnClickListener {
            val shareText = """
                *PROMOSI DIGITAL UMKM BINAAN DESA*
                
                🚀 *${item.name.uppercase()}*
                _${slogan}_
                
                📦 *Deskripsi Produk:*
                ${item.description}
                
                📍 *Lokasi:* ${item.address}
                📞 *Pemesanan (WA):* ${item.phone}
                
                _Mari dukung kemajuan ekonomi desa dengan membeli produk-produk lokal binaan Karang Taruna!_
            """.trimIndent()

            val shareIntent = Intent(Intent.ACTION_SEND)
            
            if (!item.imagePath.isNullOrEmpty()) {
                val imageFile = File(item.imagePath)
                if (imageFile.exists()) {
                    val imageUri = FileProvider.getUriForFile(
                        requireContext(),
                        "${requireContext().packageName}.fileprovider",
                        imageFile
                    )
                    shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri)
                    shareIntent.type = "image/*"
                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } else {
                    shareIntent.type = "text/plain"
                }
            } else {
                shareIntent.type = "text/plain"
            }

            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText)
            startActivity(Intent.createChooser(shareIntent, "Bagikan Brosur UMKM"))
            dialog.dismiss()
        }

        dialog.show()
    }

    private class UmkmAdapter(
        private val list: List<UmkmEntity>,
        private val onDelete: (UmkmEntity) -> Unit,
        private val onChat: (UmkmEntity) -> Unit,
        private val onBranding: (UmkmEntity) -> Unit,
        private val onFavorite: (UmkmEntity) -> Unit
    ) : RecyclerView.Adapter<UmkmAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val imgUmkmProduct: ImageView = view.findViewById(R.id.imgUmkmProduct)
            val tvUmkmName: TextView = view.findViewById(R.id.tvUmkmName)
            val tvUmkmCategory: TextView = view.findViewById(R.id.tvUmkmCategory)
            val tvUmkmOwner: TextView = view.findViewById(R.id.tvUmkmOwner)
            val tvUmkmAddress: TextView = view.findViewById(R.id.tvUmkmAddress)
            val btnDeleteUmkm: ImageButton = view.findViewById(R.id.btnDeleteUmkm)
            val btnFavoriteUmkm: MaterialButton = view.findViewById(R.id.btnFavoriteUmkm)
            val btnChatWa: MaterialButton = view.findViewById(R.id.btnChatWa)
            val btnBrandingFlyer: MaterialButton = view.findViewById(R.id.btnBrandingFlyer)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_umkm, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            val context = holder.itemView.context
            
            holder.tvUmkmName.text = item.name
            holder.tvUmkmCategory.text = "Kategori: " + item.category
            holder.tvUmkmOwner.text = "Pemilik: " + item.owner
            holder.tvUmkmAddress.text = "Alamat: " + item.address

            // Tampilkan foto produk dengan Glide
            if (!item.imagePath.isNullOrEmpty()) {
                val file = File(item.imagePath)
                if (file.exists()) {
                    Glide.with(context)
                        .load(file)
                        .placeholder(android.R.color.darker_gray)
                        .error(android.R.color.holo_red_light)
                        .into(holder.imgUmkmProduct)
                } else {
                    holder.imgUmkmProduct.setImageResource(R.drawable.logo)
                }
            } else {
                holder.imgUmkmProduct.setImageResource(R.drawable.logo)
            }

            // Ubah Tampilan Tombol Favorit (Ikon & Teks) secara dinamis
            val isFav = AppDatabase.getDatabase(context).favoriteProductDao().isFavorite(item.name)
            if (isFav) {
                holder.btnFavoriteUmkm.setText("Favorit")
                holder.btnFavoriteUmkm.setIconResource(android.R.drawable.btn_star_big_on)
            } else {
                holder.btnFavoriteUmkm.setText("Favorit")
                holder.btnFavoriteUmkm.setIconResource(android.R.drawable.btn_star_big_off)
            }

            holder.btnDeleteUmkm.setOnClickListener { onDelete(item) }
            holder.btnChatWa.setOnClickListener { onChat(item) }
            holder.btnBrandingFlyer.setOnClickListener { onBranding(item) }
            holder.btnFavoriteUmkm.setOnClickListener { onFavorite(item) }
        }

        override fun getItemCount(): Int = list.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
