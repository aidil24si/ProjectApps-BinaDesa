package com.example.projectapps.main

import android.content.Context
import android.os.Bundle
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.SimpleAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projectapps.R
import com.example.projectapps.databinding.FragmentMessageBinding
import com.example.projectapps.favorite.AppDatabase
import com.example.projectapps.favorite.ForumMessageEntity
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MessageFragment : Fragment() {

    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup Mode Switcher (ChipGroup)
        binding.cgMessageMode.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            if (checkedId == R.id.chipForum) {
                binding.layoutForum.visibility = View.VISIBLE
                binding.layoutDemo.visibility = View.GONE
                loadForumMessages()
            } else if (checkedId == R.id.chipDemo) {
                binding.layoutForum.visibility = View.GONE
                binding.layoutDemo.visibility = View.VISIBLE
            }
        }

        // ================= LOGIKA FORUM KONSULTASI (Fitur Baru) =================
        binding.rvForumMessages.layoutManager = LinearLayoutManager(requireContext())

        // Setup Spinner Topik Forum
        val forumTopics = arrayOf("Pemasaran", "Perizinan NIB", "Permodalan", "Packaging")
        val spinnerForumAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, forumTopics)
        spinnerForumAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spForumTopic.adapter = spinnerForumAdapter

        binding.btnSendForum.setOnClickListener {
            sendForumMessage()
        }

        loadForumMessages()

        // ================= LOGIKA DEMO LISTVIEW ASLI (Pertemuan 7) =================
        val spinnerOptions = arrayOf(
            "ArrayAdapter (List Teks)",
            "SimpleAdapter (List Subteks)",
            "Custom Adapter (List Gambar & Teks)"
        )
        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            spinnerOptions
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spAdapterSelector.adapter = spinnerAdapter

        binding.spAdapterSelector.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> setupArrayAdapter()
                    1 -> setupSimpleAdapter()
                    2 -> setupCustomAdapter()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // Memuat Pesan Forum Konsultasi dari Room SQLite
    private fun loadForumMessages() {
        if (_binding == null) return
        val dao = AppDatabase.getDatabase(requireContext()).forumMessageDao()
        val messages = dao.allMessages

        binding.rvForumMessages.adapter = ForumAdapter(messages) { item, action ->
            handleForumAction(item, action)
        }
    }

    // Menangani aksi dari klik item forum (Tandai Dijawab / Hapus)
    private fun handleForumAction(item: ForumMessageEntity, action: String) {
        val dao = AppDatabase.getDatabase(requireContext()).forumMessageDao()
        when (action) {
            "ANSWERED" -> {
                dao.updateStatus(item.id, "✅ Dijawab Karang Taruna")
                Toast.makeText(requireContext(), "Pesan ditandai sebagai Dijawab", Toast.LENGTH_SHORT).show()
                loadForumMessages()
            }
            "DELETE" -> {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Hapus Pesan")
                    .setMessage("Pesan dari \"${item.senderName}\" akan dihapus secara permanen. Lanjutkan?")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Hapus") { _, _ ->
                        dao.deleteById(item.id)
                        Toast.makeText(requireContext(), "Pesan dihapus", Toast.LENGTH_SHORT).show()
                        loadForumMessages()
                    }
                    .show()
            }
        }
    }

    // Mengirim Pesan Forum & Simpan ke Room Database
    private fun sendForumMessage() {
        val sender = binding.etForumSender.text.toString().trim()
        val messageText = binding.etForumMessage.text.toString().trim()
        val topic = binding.spForumTopic.selectedItem?.toString() ?: "Umum"

        binding.tilForumSender.error = null
        binding.tilForumMessage.error = null

        var isValid = true
        if (sender.isEmpty()) {
            binding.tilForumSender.error = "Nama pengirim wajib diisi"
            isValid = false
        }
        if (messageText.isEmpty()) {
            binding.tilForumMessage.error = "Isi pesan tidak boleh kosong"
            isValid = false
        }

        if (!isValid) return

        val dao = AppDatabase.getDatabase(requireContext()).forumMessageDao()
        val newMessage = ForumMessageEntity(
            sender,
            topic,
            messageText,
            System.currentTimeMillis(),
            "Menunggu Tanggapan"
        )
        dao.insertMessage(newMessage)

        Toast.makeText(requireContext(), "Pesan dikirim ke forum konsultasi!", Toast.LENGTH_SHORT).show()

        // Reset field
        binding.etForumMessage.text = null

        // Refresh list
        loadForumMessages()
    }

    // Adapter RecyclerView Kustom untuk Gelembung Chat Forum (DENGAN interaksi klik)
    private class ForumAdapter(
        private val list: List<ForumMessageEntity>,
        private val onAction: (ForumMessageEntity, String) -> Unit
    ) : RecyclerView.Adapter<ForumAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val cardForumItem: com.google.android.material.card.MaterialCardView =
                view.findViewById(R.id.cardForumItem)
            val tvForumAvatar: TextView = view.findViewById(R.id.tvForumAvatar)
            val tvForumSender: TextView = view.findViewById(R.id.tvForumSender)
            val tvForumTopicBadge: TextView = view.findViewById(R.id.tvForumTopicBadge)
            val tvForumMessageText: TextView = view.findViewById(R.id.tvForumMessageText)
            val tvForumStatus: TextView = view.findViewById(R.id.tvForumStatus)
            val tvForumTime: TextView = view.findViewById(R.id.tvForumTime)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_forum_message, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            holder.tvForumSender.text = item.senderName
            holder.tvForumTopicBadge.text = item.topic
            holder.tvForumMessageText.text = item.messageText

            // Warna badge status: hijau jika sudah dijawab, oranye jika pending
            val isAnswered = item.status.contains("Dijawab")
            holder.tvForumStatus.text = if (isAnswered) item.status else "⏳ Menunggu Tanggapan"
            holder.tvForumStatus.setTextColor(
                if (isAnswered) holder.itemView.context.getColor(android.R.color.holo_green_dark)
                else 0xFFFF9F43.toInt()
            )
            holder.tvForumStatus.setBackgroundResource(
                if (isAnswered) R.drawable.bg_status_answered else R.drawable.bg_status_pending
            )

            // Avatar inisial
            val initial = if (item.senderName.isNotEmpty()) item.senderName.take(1).uppercase() else "U"
            holder.tvForumAvatar.text = initial

            // Format waktu relatif
            val relativeTime = DateUtils.getRelativeTimeSpanString(
                item.timestamp,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
            )
            holder.tvForumTime.text = relativeTime

            // Klik item → tampilkan dialog opsi (FORUM DUA ARAH)
            holder.cardForumItem.setOnClickListener {
                val options = if (isAnswered) {
                    arrayOf("🗑️ Hapus Pesan")
                } else {
                    arrayOf("✅ Tandai Dijawab", "🗑️ Hapus Pesan")
                }
                MaterialAlertDialogBuilder(holder.itemView.context)
                    .setTitle("Opsi Pesan — ${item.senderName}")
                    .setItems(options) { _, which ->
                        if (isAnswered) {
                            onAction(item, "DELETE")
                        } else {
                            when (which) {
                                0 -> onAction(item, "ANSWERED")
                                1 -> onAction(item, "DELETE")
                            }
                        }
                    }
                    .setNegativeButton("Tutup", null)
                    .show()
            }
        }

        override fun getItemCount(): Int = list.size
    }

    // ================= SINKRONISASI MATERI ASLI PERTEMUAN 7 =================

    // 1. ListView dengan ArrayAdapter (Teks Sederhana)
    private fun setupArrayAdapter() {
        val dataList = arrayOf(
            "Pemberitahuan: Rapat Karang Taruna",
            "Pengumuman: Jadwal Posyandu Desa",
            "Informasi: Gotong Royong Kebersihan",
            "Pesan Masuk: Bantuan UMKM Cair",
            "Pemberitahuan: Pembagian Bibit Gratis"
        )
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            dataList
        )
        binding.lvMessages.adapter = adapter

        binding.lvMessages.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(requireContext(), "ArrayAdapter: ${dataList[position]}", Toast.LENGTH_SHORT).show()
        }
    }

    // 2. ListView dengan SimpleAdapter (Dua Baris Teks: Judul + Subjudul)
    private fun setupSimpleAdapter() {
        val dataList = ArrayList<Map<String, String>>()
        val dataRaw = arrayOf(
            Pair("Rapat Karang Taruna", "Membahas persiapan HUT RI Ke-81 di Balai Desa"),
            Pair("Jadwal Posyandu Desa", "Hari Sabtu pukul 08.00 WIB di Posko RW 02"),
            Pair("Gotong Royong Kebersihan", "Diharapkan membawa peralatan masing-masing"),
            Pair("Bantuan UMKM Cair", "Silakan cek rekening dan bawa berkas ke kelurahan"),
            Pair("Pembagian Bibit Gratis", "Bibit cabe dan mangga gratis di rumah ketua RT")
        )

        for (item in dataRaw) {
            val map = HashMap<String, String>()
            map["title"] = item.first
            map["subtitle"] = item.second
            dataList.add(map)
        }

        val from = arrayOf("title", "subtitle")
        val to = intArrayOf(android.R.id.text1, android.R.id.text2)

        val adapter = SimpleAdapter(
            requireContext(),
            dataList,
            android.R.layout.simple_list_item_2,
            from,
            to
        )
        binding.lvMessages.adapter = adapter

        binding.lvMessages.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(requireContext(), "SimpleAdapter: ${dataRaw[position].first}", Toast.LENGTH_SHORT).show()
        }
    }

    // 3. ListView dengan Custom Adapter (Teks + Gambar dari Web dimuat via Glide)
    private fun setupCustomAdapter() {
        val dataList = listOf(
            MessageItem("UMKM Keripik Tempe", "Produksi keripik tempe renyah Ibu Sumi.", "https://picsum.photos/200/200?random=1"),
            MessageItem("Kerajinan Bambu Desa", "Anyaman bambu berkualitas ekspor Pak Joko.", "https://picsum.photos/200/200?random=2"),
            MessageItem("Madu Hutan Asli", "Madu hutan murni tanpa pemanis tambahan.", "https://picsum.photos/200/200?random=3"),
            MessageItem("Kopi Robusta Lokal", "Kopi hitam khas perkebunan desa binaan.", "https://picsum.photos/200/200?random=4"),
            MessageItem("Batik Tulis Khas", "Karya pengrajin batik tulis motif alam.", "https://picsum.photos/200/200?random=5")
        )

        val adapter = CustomMessageAdapter(requireContext(), dataList)
        binding.lvMessages.adapter = adapter

        binding.lvMessages.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(requireContext(), "CustomAdapter: ${dataList[position].title}", Toast.LENGTH_SHORT).show()
        }
    }

    // Data Class untuk Custom Adapter
    data class MessageItem(val title: String, val desc: String, val imageUrl: String)

    // Custom Adapter Class dengan Glide (Pertemuan 7)
    private class CustomMessageAdapter(
        private val context: Context,
        private val list: List<MessageItem>
    ) : BaseAdapter() {

        override fun getCount(): Int = list.size
        override fun getItem(position: Int): Any = list[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_list, parent, false)

            val imgItem = view.findViewById<ImageView>(R.id.imgItem)
            val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
            val tvSubtitle = view.findViewById<TextView>(R.id.tvSubtitle)

            val item = list[position]
            tvTitle.text = item.title
            tvSubtitle.text = item.desc

            // Menggunakan library Glide untuk memuat gambar dari internet ke ImageView
            Glide.with(context)
                .load(item.imageUrl)
                .placeholder(android.R.color.darker_gray)
                .error(android.R.color.holo_red_light)
                .into(imgItem)

            return view
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
