# Laporan Implementasi Materi Praktikum Mobile Programming

Dokumen ini berisi rangkuman detail mengenai **Outline (Konsep)**, **Lokasi Implementasi (File)**, dan **Hasil** dari setiap materi praktikum pemrograman mobile (Pertemuan 2 hingga Pertemuan 14) ditambah dengan fitur kustom **Pendataan & Branding UMKM** serta **Forum Konsultasi** pada proyek **Bina Desa** saat ini.

---

## Pertemuan 2: Pengenalan Kotlin & Komponen Dasar Android
* **Outline:**
  * Dasar sintaks Kotlin (variabel, tipe data, kondisi, perulangan).
  * Membuat Activity baru dengan `ConstraintLayout`.
  * Menambahkan komponen dasar UI: `TextView`, `EditText`, dan `Button`.
  * Menangani event klik dengan `setOnClickListener` dan menampilkan pesan `Toast`.
  * Menampilkan keluaran log pesan ke `Logcat`.
* **Lokasi Implementasi:**
  * [LoginActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/auth/LoginActivity.kt) (Logika validasi input & tombol login)
  * [activity_login.xml](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/res/layout/activity_login.xml) (Tata letak form login)
* **Hasil:**
  * Form Login dengan kolom input Username dan Password beserta tombol Masuk. Bila input kosong, program memunculkan notifikasi peringatan. Jika login berhasil, memunculkan Toast *"Login Berhasil!"*.

---

## Pertemuan 3: Intent, ViewBinding & Resource Management
* **Outline:**
  * Menggunakan `Intent` untuk navigasi antar Activity dan mentransfer data (`putExtra`).
  * Mengaktifkan `ViewBinding` di build gradle untuk mempermudah referensi widget UI tanpa `findViewById`.
  * Mengelola sumber daya resource: `strings.xml`, `colors.xml`, `fonts`, dan `drawables`.
* **Lokasi Implementasi:**
  * [LoginActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/auth/LoginActivity.kt) (Mengirim username via Intent `putExtra`)
  * [MainActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/MainActivity.kt) (Membaca kiriman username via `intent.getStringExtra`)
  * [build.gradle.kts (App level)](file:///c:/mobile-2sia-aidil/ProjectApps/app/build.gradle.kts#L37-L39) (Konfigurasi ViewBinding)
* **Hasil:**
  * Username yang dimasukkan saat login berhasil dioperasikan dan ditampilkan secara dinamis di teks selamat datang dashboard utama (*"Selamat Datang, [Username] di Bina Desa"*).

---

## Pertemuan 4: Lifecycle, Dialog & Material Components
* **Outline:**
  * Memahami siklus hidup Activity (`onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, `onDestroy`).
  * Menggunakan `finish()` untuk menutup Activity dari tumpukan memori.
  * Menampilkan dialog pesan melayang `MaterialAlertDialogBuilder` dan pesan mengambang `Snackbar`.
  * Menerapkan pembungkus `MaterialCardView` untuk elevasi, sudut membulat, dan layout di dalamnya.
* **Lokasi Implementasi:**
  * [MainActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/MainActivity.kt) (Logcat siklus hidup)
  * [HomeFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/HomeFragment.kt) (Pemicu Dialog konfirmasi Logout & Snackbar chip)
  * [GalleryGridFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/gallery/GalleryGridFragment.kt) (Pemicu Dialog Material tambah favorit)
* **Hasil:**
  * Logcat menampilkan logs siklus hidup saat aplikasi berpindah halaman. Tombol keluar memunculkan dialog konfirmasi *Ya/Batal*, dan tombol jepret produk memunculkan Snackbar pemberitahuan.

---

## Pertemuan 5: WebView, Toolbar, Option Menu & Scrollable Content
* **Outline:**
  * Menerapkan `Toolbar` sebagai Action Bar pendukung dan tombol kembali (*Back Button*).
  * Membuat Option Menu (Pencarian, Pengaturan) di toolbar atas dengan `showAsAction`.
  * Membuat area kontainer gulir vertikal responsif menggunakan `NestedScrollView`.
  * Memasang `WebView` untuk membuka halaman situs web internal dengan izin internet dan JavaScript aktif.
  * Mengimpor dan menggunakan `Vector Asset` (.xml) untuk ikon toolbar.
* **Lokasi Implementasi:**
  * [WebActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/web/WebActivity.kt) (Konfigurasi WebView & URL profil)
  * [MainActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/MainActivity.kt) (Toolbar & onOptionsItemSelected menu)
  * [res/menu/menu_main.xml](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/res/menu/menu_main.xml) (Definisi menu item)
* **Hasil:**
  * Halaman web profil eksternal dimuat secara lancar di dalam aplikasi. Toolbar menampilkan menu ikon kaca pembesar dan gir pengaturan, serta navigasi kembali di sub-halaman.

---

## Pertemuan 6: SharedPreferences & Splash Screen
* **Concept/Outline:**
  * Mengimplementasikan `SharedPreferences` untuk menyimpan flag login dan flag onboarding secara permanen.
  * Membuat halaman pembuka `Splash Screen` dengan delay asinkron 3 detik.
  * Mengatur pengalihan alur halaman (*Redirect*) secara dinamis berdasarkan status sesi login.
* **Lokasi Implementasi:**
  * [SplashActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/auth/SplashActivity.kt) (Logika routing 3 detik & SharedPreferences)
  * [LoginActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/auth/LoginActivity.kt) (Menyimpan sesi `isLogin = true`)
  * [HomeFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/HomeFragment.kt) (Mereset sesi `isLogin = false` saat logout)
* **Hasil:**
  * Saat pertama kali aplikasi dibuka, pengguna diarahkan ke Onboarding. Di pembukaan berikutnya, langsung ke halaman Login. Jika statusnya sudah masuk, Splash langsung mengarahkan ke Dashboard Utama tanpa melewati form login.

---

## Pertemuan 7: Bottom Navigation & ListView
* **Outline:**
  * Membuat `BottomNavigationView` untuk kontrol tab navigasi halaman utama.
  * Mengaktifkan pola **Show/Hide Fragment** untuk memelihara state internal (posisi scroll & input) saat berpindah tab tanpa melakukan instansiasi ulang (*re-creation*).
  * Menerapkan `ListView` menggunakan `ArrayAdapter`, `SimpleAdapter`, dan `CustomAdapter` yang memuat gambar internet secara asinkron lewat Glide.
* **Lokasi Implementasi:**
  * [MainActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/MainActivity.kt) (Transaksi Fragment Bottom Navigation berbasis Show/Hide)
  * [MessageFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/MessageFragment.kt) (ListView dengan 3 varian adapter)
  * [res/layout/item_list.xml](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/res/layout/item_list.xml) (Layout baris ListView kustom)
* **Hasil:**
  * Navigasi tab bawah berjalan mulus dengan fragment yang menyimpan state secara utuh. Halaman pesan (ListView) dapat berganti jenis daftar dari teks saja, teks detail, hingga daftar produk dengan gambar internet yang diunduh otomatis via Glide.

---

## Pertemuan 9: Material Design & UI Components Lanjutan
* **Outline:**
  * TextInputLayout (floating label, error/helper text).
  * MaterialButton dengan ikon, sudut membulat (*cornerRadius*), dan efek ripple sentuh.
  * Chip & ChipGroup dengan mode pemilihan tunggal (*singleSelection*).
  * Kustomisasi background menggunakan Shape Drawable dan Vector Path.
  * Menyusun tata letak grid tombol menggunakan `GridLayout`.
* **Lokasi Implementasi:**
  * [LoginActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/auth/LoginActivity.kt) (Penerapan TextInputLayout error)
  * [HomeFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/HomeFragment.kt) (ChipGroup listener & susunan GridLayout)
  * [item_list.xml (Drawable)](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/res/drawable/item_list.xml) (Shape border rounded kotak abu-abu)
* **Hasil:**
  * Dashboard tersusun atas kartu-kartu tombol modern yang memiliki ikon di atasnya. Memilih Chip Kategori layanan desa langsung menampilkan pop-up Snackbar pemberitahuan.

---

## Pertemuan 10: TabLayout & RecyclerView
* **Outline:**
  * Mengintegrasikan `TabLayout` + `ViewPager2` menggunakan `FragmentStateAdapter`.
  * Kustomisasi indikator tab, ikon, dan penyematan lencana informasi (`BadgeDrawable`).
  * RecyclerView untuk menampilkan data besar dalam bentuk daftar (*List*) vertikal maupun kisi (*Grid*).
* **Lokasi Implementasi:**
  * [MoreFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/MoreFragment.kt) (ViewPager2 & TabLayout mediator)
  * [NewsListFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/news/NewsListFragment.kt) (RecyclerView List Berita)
  * [GalleryGridFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/gallery/GalleryGridFragment.kt) (RecyclerView Grid Galeri terintegrasi database UMKM)
* **Hasil:**
  * Halaman More memiliki tab geser dinamis dengan badge notifikasi merah angka `3` di tab Berita. Tab galeri memuat kisi produk kreatif yang terdaftar di database secara dinamis dengan visualisasi Empty State informatif jika data kosong.

---

## Pertemuan 11: Onboard Screen & REST API dengan Retrofit
* **Outline:**
  * Membuat alur onboarding berbasis slide `ViewPager2` sebelum masuk ke login.
  * Mengakses data internet secara asinkron menggunakan library HTTP client `Retrofit` dan parsing data JSON via `Gson`.
  * Merakit Model Data Class, ApiService, ApiClient, dan penanganan loading `ProgressBar`.
* **Lokasi Implementasi:**
  * [OnboardActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/auth/OnboardActivity.kt) (Slides ViewPager2)
  * [ApiClient.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/news/ApiClient.kt) / [ApiService.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/news/ApiService.kt) / [PostResponse.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/news/PostResponse.kt) (Konfigurasi Retrofit)
  * [NewsListFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/news/NewsListFragment.kt) (Melakukan pemanggilan Retrofit API sesungguhnya menggunakan `enqueue()`)
* **Hasil:**
  * Slides onboarding menyajikan info pengenalan aplikasi saat pembukaan pertama. Tab Berita secara aktif mengambil data post dari server untuk menentukan jumlah rilis berita UMKM/Ekonomi Desa yang dikurasi, serta memiliki penanganan fallback offline yang andal.

---

## Pertemuan 12: Room Database
* **Outline:**
  * Membuat arsitektur penyimpanan lokal SQLite berbasis Room (Entity, DAO, Database Class).
  * Mengaktifkan singleton instance database lokal.
  * Mengimplementasikan operasi penyimpanan (Insert), pembacaan (Get All), pembaharuan status (Update), dan penghapusan (Delete) data lokal.
  * Menerapkan `fallbackToDestructiveMigration()` untuk reset database otomatis saat skema diubah.
* **Lokasi Implementasi (Java-Kotlin Interop):**
  * [FavoriteProduct.java](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/favorite/FavoriteProduct.java) / [FavoriteProductDao.java](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/favorite/FavoriteProductDao.java) (Entity & DAO favorit)
  * [ForumMessageEntity.java](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/favorite/ForumMessageEntity.java) / [ForumMessageDao.java](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/favorite/ForumMessageDao.java) (Entity & DAO forum chat dengan perbaikan operasi CRUD lengkap)
  * [AppDatabase.java](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/favorite/AppDatabase.java) (RoomDatabase Builder singleton terpadu)
  * [FavoriteListFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/favorite/FavoriteListFragment.kt) (List item favorit SQLite lokal)
* **Hasil:**
  * Pengguna dapat menambahkan item produk langsung dari Direktori UMKM maupun Galeri ke daftar Favorit. Item tersimpan di SQLite lokal HP dan dapat dibaca serta dihapus secara instan.

---

## Pertemuan 13: Kamera, QR Code & Barcode Scanner
* **Outline:**
  * Mengakses kamera bawaan HP menggunakan intent hasil aktivitas modern (`ActivityResultContracts.TakePicturePreview`).
  * Menggunakan `FileProvider` untuk perizinan berbagi URI berkas foto secara aman.
  * Mengintegrasikan library Google Play Services **Google Code Scanner (ML Kit)** untuk membaca QR/Barcode tanpa menulis kode izin kamera yang rumit.
* **Lokasi Implementasi:**
  * [HomeFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/HomeFragment.kt) (TakePicture kontrak & startScan Google ML Kit)
  * [AndroidManifest.xml](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/AndroidManifest.xml) (Uses-permission CAMERA & FileProvider)
* **Hasil:**
  * Tombol **Ambil Foto** membuka kamera HP untuk memotret thumbnail foto jepretan di dashboard. Tombol **Scan QR** memicu Google Play Scanner otomatis untuk memindai kode dan mencetak teks hasilnya di dashboard.

---

## Pertemuan 14: Local Notification & Reminder
* **Outline:**
  * Membuat saluran notifikasi (`NotificationChannel`) untuk API 26+.
  * Meminta izin runtime notifikasi (`POST_NOTIFICATIONS`) untuk Android 13+.
  * Menggunakan `AlarmManager` untuk menjadwalkan tugas latar belakang.
  * Menggunakan `BroadcastReceiver` dan `PendingIntent` untuk memicu notifikasi lokal.
* **Lokasi Implementasi:**
  * [ReminderReceiver.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/reminder/ReminderReceiver.kt) (Pembuat notifikasi status bar)
  * [HomeFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/HomeFragment.kt) (AlarmManager scheduler & permission)
* **Hasil:**
  * Mengklik tombol **Ingatkan** di dashboard menjadwalkan alarm. Setelah 10 detik, notifikasi berbunyi *"Pengingat Kegiatan Desa"* muncul di bar status atas HP Anda bahkan ketika aplikasi dalam posisi tertutup.

---

## Modul Khusus: Pendataan & Branding UMKM Desa Binaan
* **Outline:**
  * Fitur utama topik Bina Desa yang mengintegrasikan Room DB, Kamera Resolusi Penuh, WhatsApp API, Share Intent Promosi Digital, SearchView Filter, dan penandaan Favorit instan.
* **Lokasi Implementasi:**
  * [UmkmEntity.java](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/favorite/UmkmEntity.java) / [UmkmDao.java](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/favorite/UmkmDao.java) (Room SQLite lokal)
  * [UmkmRegisterFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/favorite/UmkmRegisterFragment.kt) (Registrasi UMKM & Kamera capture simpan ke `cacheDir`)
  * [UmkmDirectoryFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/favorite/UmkmDirectoryFragment.kt) (Direktori UMKM, penapis SearchView, tombol Favorit bintang, Direct WA Chat, dialog Generator Brosur Promosi otomatis & Share Intent Brosur)
  * [UmkmManagerActivity.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/favorite/UmkmManagerActivity.kt) (TabLayout & ViewPager2 halaman Kelola UMKM)
* **Hasil:**
  * User dapat mendata profil UMKM binaan lengkap dengan foto produk asli. Di direktori, user dapat mencari UMKM dengan SearchView, memfavoritkan langsung, mengeklik tombol Hubungi WA untuk mengirim chat pemesanan instan, serta memicu dialog selebaran Brosur Promosi dengan slogan otomatis dan opsi membagikan brosur gambar + teks.

---

## Modul Khusus: Forum Konsultasi Interaktif Dua Arah (Peningkatan Halaman Pesan)
* **Outline:**
  * Fitur interaksi forum konsultasi UMKM terpadu yang memisahkan demonstrasi ListView asli (Pertemuan 7) dan tanya jawab interaktif berbasis SQLite Room dengan fitur kelola status tanggapan dan penghapusan pesan.
* **Lokasi Implementasi:**
  * [MessageFragment.kt](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/java/com/example/projectapps/main/MessageFragment.kt) (Logika mode switcher ChipGroup, dialog tanggapan forum/penghapusan, dan RecyclerView chat adapter)
  * [fragment_message.xml](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/res/layout/fragment_message.xml) (Layout split forum dan listview demo)
  * [item_forum_message.xml](file:///c:/mobile-2sia-aidil/ProjectApps/app/src/main/res/layout/item_forum_message.xml) (Layout kustom gelembung percakapan avatar & status dengan dynamic background drawable)
* **Hasil:**
  * Halaman Message memiliki tampilan interaktif. User dapat mengirim pertanyaan konsultasi. Pesan forum otomatis tersimpan di SQLite Room lokal dan dirender dalam gelembung percakapan. User dapat mengetuk gelembung chat untuk mengubah statusnya menjadi "Dijawab Karang Taruna" (mengubah warna badge menjadi hijau) atau menghapusnya secara permanen.