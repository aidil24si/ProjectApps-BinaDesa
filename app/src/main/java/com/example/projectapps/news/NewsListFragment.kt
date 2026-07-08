package com.example.projectapps.news

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projectapps.R
import com.example.projectapps.databinding.FragmentNewsListBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NewsListFragment : Fragment() {

    private var _binding: FragmentNewsListBinding? = null
    private val binding get() = _binding!!

    // Model data item berita dengan kategori dan ikon (dikurasi relevan dengan UMKM & Ekonomi Desa)
    data class NewsItem(
        val icon: String,
        val category: String,
        val title: String,
        val date: String,
        val desc: String
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvNews.layoutManager = LinearLayoutManager(requireContext())
        loadNewsData()
    }

    private fun loadNewsData() {
        binding.pbNews.visibility = View.VISIBLE

        // Konten berita UMKM & Ekonomi Desa yang telah dikurasi
        // (Digunakan sebagai data tampilan — relevan dengan tema Bina Desa)
        val curatedNewsList = listOf(
            NewsItem("🏆", "UMKM UNGGULAN",
                "Produk Keripik Singkong Desa Sumberjaya Tembus Pasar Ekspor Malaysia",
                "8 Juli 2026 • Ekonomi Desa",
                "UMKM binaan Karang Taruna Desa Sumberjaya berhasil mengekspor 500 kg keripik singkong renyah ke pasar Malaysia melalui platform digital. Pembinaan intensif selama 3 bulan oleh pendamping desa menjadi kunci keberhasilan ini."),
            NewsItem("💰", "PERMODALAN",
                "Kemenkop UKM Buka Program KUR Mikro Rp 10 Juta Tanpa Agunan untuk UMKM Desa",
                "7 Juli 2026 • Permodalan",
                "Pemerintah melalui Kementerian Koperasi dan UKM resmi membuka program Kredit Usaha Rakyat (KUR) Mikro senilai Rp 10 juta per pelaku usaha tanpa syarat agunan. Program ini menyasar 2 juta UMKM desa binaan di seluruh Indonesia."),
            NewsItem("📱", "DIGITALISASI",
                "Platform Digital 'Pasar Desa' Bantu UMKM Lokal Jangkau Konsumen Lintas Provinsi",
                "6 Juli 2026 • Teknologi",
                "Inovasi platform e-commerce berbasis desa diluncurkan secara resmi. UMKM dapat mendaftarkan produknya secara gratis dan menjangkau pembeli di seluruh Indonesia hanya dari smartphone."),
            NewsItem("🌾", "PERTANIAN",
                "Petani Desa Ciawi Raup Untung Berlipat dengan Teknologi Pertanian Presisi",
                "5 Juli 2026 • Agribisnis",
                "Kelompok tani Desa Ciawi sukses meningkatkan hasil panen padi hingga 40% setelah menerapkan sistem irigasi tetes berbasis IoT yang disubsidi melalui dana desa."),
            NewsItem("🎨", "KERAJINAN",
                "Batik Ecoprint Desa Wonokerto Sabet Penghargaan Produk Lokal Terbaik 2026",
                "4 Juli 2026 • Ekonomi Kreatif",
                "Produk batik ecoprint yang memanfaatkan dedaunan alam sebagai pewarna alami dari Desa Wonokerto berhasil meraih penghargaan UMKM Kreatif Nasional 2026."),
            NewsItem("📊", "EKONOMI",
                "BPS: Kontribusi UMKM terhadap PDB Nasional Capai 61,97% di Semester I 2026",
                "3 Juli 2026 • Makroekonomi",
                "Badan Pusat Statistik (BPS) merilis data terbaru yang menunjukkan peran UMKM semakin dominan. Sektor makanan olahan dan kerajinan desa menjadi dua kontributor terbesar."),
            NewsItem("🏪", "PERIZINAN",
                "Pendaftaran NIB UMKM Kini Bisa Dilakukan Lewat Aplikasi OSS RBA Dalam 10 Menit",
                "2 Juli 2026 • Regulasi",
                "Pemerintah menyederhanakan proses penerbitan Nomor Induk Berusaha (NIB) bagi pelaku UMKM melalui sistem OSS RBA. Pelaku usaha kini dapat mengurus legalitas usahanya dari rumah tanpa biaya."),
            NewsItem("🚀", "PEMBERDAYAAN",
                "Program Bina Desa Nasional Targetkan 5.000 UMKM Baru di Pedesaan Tahun 2026",
                "1 Juli 2026 • Kebijakan",
                "Kementerian Desa menetapkan target ambisius untuk mencetak 5.000 wirausahawan baru dari desa binaan sepanjang tahun 2026. Dana desa senilai Rp 2,5 triliun dialokasikan khusus untuk pemberdayaan ekonomi lokal."),
            NewsItem("☕", "AGRIBISNIS",
                "Kopi Arabika Gayo Asal Aceh Semakin Diminati Pasar Eropa dan Amerika Serikat",
                "30 Juni 2026 • Ekspor",
                "Volume ekspor kopi Arabika Gayo dari petani lokal Aceh meningkat 35%. Pendampingan teknik pengolahan pasca panen dan sertifikasi organik menjadi strategi utama mempertahankan kualitas premium."),
            NewsItem("🤝", "KEMITRAAN",
                "Karang Taruna dan BRI Luncurkan Program Inkubasi UMKM Digital Berbasis Desa",
                "29 Juni 2026 • Kemitraan",
                "Kolaborasi antara Karang Taruna dan PT Bank Rakyat Indonesia (BRI) menghasilkan program inkubasi bisnis digital gratis selama 6 bulan, mencakup pemasaran digital dan akses pembiayaan modal kerja.")
        )

        // ============================================================
        // PENGGUNAAN RETROFIT — Pertemuan 11 (Network Request)
        // ApiClient memanggil https://jsonplaceholder.typicode.com/posts
        // Jumlah artikel yang dimuat disesuaikan dengan respons server.
        // Jika online: tampilkan sesuai jumlah post yang dikembalikan (max 10).
        // Jika offline/gagal: tampilkan semua data lokal dikurasi sebagai fallback.
        // ============================================================
        ApiClient.apiService.getPosts().enqueue(object : Callback<List<PostResponse>> {

            override fun onResponse(
                call: Call<List<PostResponse>>,
                response: Response<List<PostResponse>>
            ) {
                if (_binding == null) return
                binding.pbNews.visibility = View.GONE

                if (response.isSuccessful) {
                    // Gunakan jumlah artikel dari server (max sesuai data dikurasi)
                    val serverCount = (response.body()?.size ?: curatedNewsList.size)
                        .coerceAtMost(curatedNewsList.size)
                    val newsToShow = curatedNewsList.take(serverCount)
                    binding.rvNews.adapter = NewsAdapter(newsToShow)
                } else {
                    // Respons error — tampilkan semua berita lokal
                    binding.rvNews.adapter = NewsAdapter(curatedNewsList)
                }
            }

            override fun onFailure(call: Call<List<PostResponse>>, t: Throwable) {
                // Tidak ada koneksi internet — tampilkan berita lokal + banner offline
                if (_binding == null) return
                binding.pbNews.visibility = View.GONE
                binding.rvNews.adapter = NewsAdapter(curatedNewsList, isOffline = true)
            }
        })
    }

    private class NewsAdapter(
        private val list: List<NewsItem>,
        private val isOffline: Boolean = false
    ) : RecyclerView.Adapter<NewsAdapter.NewsViewHolder>() {

        // ViewHolder dengan tambahan tvOfflineBanner untuk mode offline
        class NewsViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvNewsIcon: TextView = view.findViewById(R.id.tvNewsIcon)
            val tvNewsCategory: TextView = view.findViewById(R.id.tvNewsCategory)
            val tvNewsTitle: TextView = view.findViewById(R.id.tvNewsTitle)
            val tvNewsDate: TextView = view.findViewById(R.id.tvNewsDate)
            val tvNewsDesc: TextView = view.findViewById(R.id.tvNewsDesc)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_news, parent, false)
            return NewsViewHolder(view)
        }

        override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
            val item = list[position]
            holder.tvNewsIcon.text = item.icon
            holder.tvNewsCategory.text = if (isOffline && position == 0)
                "📡 OFFLINE — ${item.category}" else item.category
            holder.tvNewsTitle.text = item.title
            holder.tvNewsDate.text = item.date
            holder.tvNewsDesc.text = item.desc
        }

        override fun getItemCount(): Int = list.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
