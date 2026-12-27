### Minggu 9 — Pengumpulan Judul, Deskripsi, dan Fitur Proyek(9 - 15 November 2026)

Pada minggu ini, dilakukan penentuan konsep awal proyek akhir SiagaRonda. Kegiatan yang dilakukan meliputi:

- Menentukan judul proyek, yaitu SiagaRonda.
- Menyusun deskripsi singkat mengenai aplikasi yang akan dikembangkan.
- Mengidentifikasi permasalahan yang ingin diselesaikan melalui aplikasi.
- Menentukan tujuan dan manfaat pengembangan aplikasi.
- Menentukan fitur-fitur utama yang akan dikembangkan.
- Mendokumentasikan hasil penentuan judul, deskripsi, dan fitur proyek.

**Hasil:** dari kegiatan ini adalah ditetapkannya judul, deskripsi, serta daftar fitur utama SiagaRonda sebagai dasar untuk tahap analisis dan perancangan sistem.

### Minggu 10 — Penyusunan Awal Software Requirements Specification (SRS) (16 - 22 November 2026)

Pada minggu ini, dilakukan penyusunan awal dokumen Software Requirements Specification (SRS) untuk proyek SiagaRonda. Kegiatan yang dilakukan meliputi:

- Membuat struktur awal dokumen SRS.
- Menyusun identitas dokumen, tujuan, dan ruang lingkup sistem.
- Menjelaskan gambaran umum aplikasi SiagaRonda.
- Mengidentifikasi karakteristik pengguna dan hak akses masing-masing role.
- Menyusun kebutuhan fungsional berdasarkan fitur yang telah ditentukan pada minggu sebelumnya.
- Menentukan kebutuhan nonfungsional dan teknologi yang akan digunakan.
- Mendokumentasikan hasil analisis kebutuhan sebagai dasar penyusunan SRS lebih lanjut.

**Hasil:** dari kegiatan ini adalah tersusunnya draf awal dokumen SRS SiagaRonda yang akan dikembangkan dan disempurnakan pada tahap berikutnya.

### Pertemuan 11 — Penyusunan Software Requirements Specification (SRS) (23 - 29 November 2026)

Pada pertemuan ke-12, dilakukan penyusunan dan penyelesaian dokumen Software Requirements Specification (SRS) untuk proyek SiagaRonda. Kegiatan yang dilakukan meliputi:

- Menyusun identitas dokumen, tujuan, ruang lingkup, dan referensi sistem.
- Menentukan gambaran umum sistem, karakteristik pengguna, serta hak akses Ketua RT dan Warga.
- Menyusun kebutuhan fungsional dan nonfungsional aplikasi.
- Mendokumentasikan seluruh fitur utama SiagaRonda, meliputi autentikasi, manajemen warga, manajemen jadwal ronda, manajemen kehadiran, manajemen tukar giliran, manajemen catatan kejadian, serta manajemen rekap dan ekspor data.
- Menyusun dan merevisi Use Case Diagram untuk menggambarkan interaksi pengguna dengan sistem.
- Menyusun Activity Diagram untuk setiap proses dan operasi pada fitur aplikasi, termasuk alur interaksi antara pengguna, aplikasi Android, Backend API, database, dan penyimpanan lokal.
- Menyusun Entity Relationship Diagram (ERD) untuk menggambarkan entitas dan hubungan antar data.
- Menyusun Relational Attribute Table (RAT) untuk menggambarkan struktur tabel, atribut, primary key, foreign key, dan relasi database.
- Menyusun daftar endpoint REST API yang digunakan sebagai penghubung aplikasi Android dengan Backend API.
- Menyusun Appendix C: Issues List untuk mencatat hal-hal yang masih memerlukan keputusan dalam pengembangan.
- Melakukan pemeriksaan dan revisi keseluruhan dokumen agar kebutuhan sistem, diagram, rancangan database, dan endpoint tetap konsisten dengan ruang lingkup proyek.

**Hasil:** Dokumen SRS SiagaRonda beserta rancangan diagram, database, daftar endpoint API, dan Issues List.

### Pertemuan 12 — Revisi Dokumen SRS SiagaRonda (30 November - 6 Desember 2026)

Pada pertemuan ke-12, dilakukan revisi dokumen Software Requirements Specification (SRS) proyek SiagaRonda berdasarkan masukan dan evaluasi pada pertemuan sebelumnya. Kegiatan yang dilakukan meliputi:

- Memperbaiki Use Case Diagram dengan melengkapi relasi antar use case, termasuk relasi `include` dan `extend` sesuai kebutuhan sistem.
- Memperbaiki interaksi aktor dengan fitur autentikasi, termasuk menambahkan fungsi Logout untuk Ketua RT dan Warga.
- Merapikan ERD agar susunan entitas, atribut, dan hubungan antar tabel lebih jelas dan mudah dipahami.
- Menyusun Kamus Data untuk menjelaskan nama atribut, tipe data, keterangan, primary key, dan foreign key pada setiap tabel.
- Menyesuaikan Relational Attribute Table (RAT) dengan ERD dan Kamus Data.
- Memeriksa kembali kesesuaian diagram dengan kebutuhan fungsional dan hak akses pengguna.
- Memperbaiki format dokumen, penomoran, dan daftar isi.

**Hasil:** Dokumen SRS SiagaRonda yang telah direvisi berdasarkan masukan evaluasi, mencakup perbaikan Use Case Diagram, ERD, RAT, dan penambahan Kamus Data.

### Minggu 13 (7–13 Desember 2026)

Berikut adalah catatan progres pengembangan backend SiagaRonda yang direkonstruksi secara riil berdasarkan riwayat git commit:
- **Fondasi API** (`6de4a13`): Skema MySQL dan seed akun awal (`ketuart`, `warga01`–`warga08`), skeleton Express, autentikasi JWT (login, refresh, logout), CRUDS warga, jadwal ronda, kehadiran, tukar giliran, dan catatan kejadian, rekap kehadiran, pemasangan seluruh route dengan zona waktu WIB, serta skrip uji end-to-end.
- **Database Tepat 5 Tabel SRS** (`d6b57de`, `7a85e6b`): Lima tabel `users`, `jadwal_ronda`, `kehadiran`, `tukar_giliran`, `catatan_kejadian` dengan nama kolom persis kamus data SRS B.4.1, foreign key `ON DELETE CASCADE` dari jadwal ke kehadiran dan tukar giliran, dan peserta jadwal pada kolom JSON `peserta_ids` yang divalidasi di service layer.
- **Perbaikan Logika Inti** (`35e48fb`, `7bec251`): Jadwal lampau tetap dapat diubah status/posnya tanpa mengubah tanggal, dan pengajuan tukar yang masih menunggu otomatis ditolak saat warga terkait dinonaktifkan agar tidak menggantung.
- **Hardening Autentikasi** (`e771c74`, `007b52c`, `48a878d`): Pencabutan access token sesi lama melalui `session_version` saat refresh, login, dan logout; kode error 401 yang stabil untuk klien (`ACCESS_TOKEN_EXPIRED`, `SESSION_REVOKED`, `ACCESS_TOKEN_INVALID`, `TOKEN_MISSING`, `ACCOUNT_INACTIVE`); refresh token 7 hari bergulir terotasi dengan hash SHA-256 di database, akses token 15 menit untuk dua role (`ketua_rt`, `warga`).
- **Endpoint Tepat 28 SRS B.5** (`62a426c`, `bf1a48e`): Nama kolom disamakan persis kamus data (`id_user`, `alamat_blok`, `aktif`, `status_kehadiran`, `waktu_pencatatan`, `status_pengajuan`, `nama_file_foto`), path tukar giliran menjadi `/tukar-giliran` dengan `PUT /:id/keputusan`, dan seluruh endpoint berjumlah tepat 28 — warga melihat jadwal/riwayat miliknya lewat `GET /jadwal` dan `GET /kehadiran` yang terfilter per role, memilih pengganti dari daftar dasar `GET /warga`, serta ekspor CSV lewat `GET /rekap?format=csv` dalam satu transaksi untuk perpindahan penugasan dan penyesuaian kehadiran.
- **Validasi & Pengujian** (`b5f71ad`): Validasi pada setiap modul (username unik dan pola, kata sandi 8–100 karakter, tanggal tidak lampau, anti-bentrok tanggal + shift, status dari enum, alasan tukar wajib, nama berkas foto anti-traversal, periode `YYYY-MM`) dengan respons `400`/`403`/`404`/`409` yang konsisten; koleksi Thunder Client 72 request (118 assertion) dan uji end-to-end 66 skenario dinyatakan lulus semua.

### Minggu 14 (13 - 20 Desember 2026)

Pada minggu ini, dilakukan pengembangan aplikasi Android SiagaRonda dengan fokus pada pembangunan fondasi proyek, implementasi autentikasi, serta pengembangan tampilan dan fitur manajemen warga. Kegiatan yang dilakukan meliputi:
- **Fondasi Proyek Android** (`2b03acf`): Mengatur konfigurasi awal proyek Android dengan minSdk 26 sesuai SRS, memindahkan teks, ukuran, dan warna ke dalam resources, serta menambahkan dependensi Navigator Compose, ViewModel, StateFlow, Retrofit, OkHttp, dan DataStore Preferences. Selain itu, mengatur alamat backend melalui BuildConfig.
- **Implementasi Autentikasi** (`2dc0bff`): Mengembangkan fitur login dan logout, penyimpanan sesi menggunakan DataStore, serta mekanisme refresh token otomatis. Menambahkan validasi login, navigasi berdasarkan status autentikasi, halaman beranda sesuai role, dan dialog konfirmasi logout.
- **Desain Ulang Login dan Beranda** (`310cf66`): Memperbarui tampilan halaman login dan beranda dengan header aplikasi, kartu formulir login, ikon pada kolom input, fitur menampilkan dan menyembunyikan password, kartu profil, serta menu dashboard.
- **Manajemen Data Warga** (`724b8e1`): Mengembangkan fitur pengelolaan data warga sesuai kebutuhan SRS, meliputi daftar dan pencarian warga, melihat detail, menambahkan warga sekaligus membuat akun, mengubah data, serta menghapus data dengan konfirmasi. Menu manajemen warga hanya dapat diakses oleh Ketua RT.
- **Refactor Struktur Package** (`279fbcd`): Merapikan struktur package proyek dengan memisahkan bagian modeldata, repositori, view, dan viewmodel agar susunan kode lebih terorganisasi dan mudah dikembangkan tanpa mengubah logika utama aplikasi.
- **Pengembangan Beranda dan NavigationBar** (`48b3b7e`, `4fc05b4`): Menambahkan NavigationBar Material 3 yang berisi menu Beranda, Warga, dan Profil. Selain itu, memperbarui tampilan header profil dan kartu menu pada halaman beranda.
- **Penyempurnaan Palet Warna dan Layout** (`ba1559f`): Memperbarui palet warna aplikasi menggunakan kombinasi hijau hutan, warna gading, dan aksen bata. Menyesuaikan tampilan beranda dengan header, kartu profil, grid menu tiga kolom, dan banner informasi. Perubahan juga diterapkan pada splash screen dan ikon aplikasi, kemudian diperiksa melalui screenshot emulator.
Hasil dari kegiatan minggu ini adalah terbentuknya fondasi aplikasi Android SiagaRonda, implementasi autentikasi dengan refresh token otomatis, fitur manajemen data warga, serta tampilan login dan beranda yang telah diperbarui.

### Minggu 15 (21 - 27 Desember 2026)

- **Tema, Logo, dan Aset Siluet** (`6f2badd`, `36f06a3`, `56c6b6e`, `dd45c84`, `2b09ff6`, `64db08f`, `9ecdd64`, `b42cbcf`, `4ba0611`): Penggantian palet generik aplikasi dengan palet hitam pekat, lentera amber, kertas krem, kayu pos, dan bata. Logo perisai bawaan template diganti dengan logo gazebo pos ronda berlentera untuk header, Login, dan launcher. Ditambahkan pula ilustrasi siluet kampung malam berisi atap rumah, jendela menyala, bintang, bulan sabit, dan tiang lentera untuk hero Login serta header Beranda, Profil, dan Warga. Splash screen, status bar, dan navigation bar juga diselaraskan dengan identitas baru.
- **Resource Teks dan Ukuran** (`9bea320`, `bf0d376`): Pemusatan seluruh teks UI ke dalam `strings.xml` dan ukuran tampilan ke dalam `dimens.xml`, termasuk teks navigasi, dashboard, Login, Profil, dan Manajemen Warga, sehingga tidak ada teks atau ukuran yang ditulis langsung di dalam kode layar.
- **Model Data, API, dan Repository Dashboard** (`9ba7b33`, `45843d8`, `d914891`, `3caa761`, `3ebaf4d`, `fc5f96a`, `95d6120`, `f2dab8c`, `6338a0d`, `d3f73e3`, `a2adb82`): Penambahan DTO Jadwal, Kehadiran, Tukar Giliran, dan Catatan Kejadian sesuai bentuk respons backend SRS B.5, beserta pemusatan nilai enum status pada `KonstantaStatus`. Ditambahkan pula Retrofit API untuk membaca jadwal, kehadiran per periode, tukar giliran, dan catatan terbaru melalui `DashboardRepository` yang dipasangkan pada `AppContainer`. Data yang dibaca telah terfilter sesuai peran oleh backend, sedangkan pencatatan kehadiran tetap merupakan wewenang Ketua RT di server.
- **State dan Dashboard Beranda** (`86c6681`, `e5c94cd`): Penambahan `DashboardUiState` dan fungsi pemuatan data pada BerandaViewModel untuk membaca jadwal, kehadiran bulan ini, tukar giliran yang menunggu keputusan, catatan terbaru, serta daftar warga khusus Ketua RT. Beranda kemudian ditata ulang dari grid menu menjadi dashboard ringkasan dengan urutan Catatan Terbaru sebagai box notifikasi teratas, Ringkasan Warga khusus Ketua RT, jadwal malam ini, kartu keputusan tukar atau pantauan belum tercatat, ringkasan kehadiran bulanan, dan jadwal berikutnya. Dashboard juga dilengkapi header siluet, kartu profil ringkas, keadaan loading, error dengan tombol Coba Lagi, dan keadaan kosong yang jujur ketika belum ada jadwal atau catatan.
- **Navigasi Utama** (`bb3dcfe`, `27a2eb6`): Perubahan NavigationBar menjadi lima tab, yaitu Beranda, Jadwal, tab tengah, Catatan, dan Profil. Tab tengah menyesuaikan peran, yaitu Warga untuk Ketua RT dan Kehadiran untuk Warga. Beranda dipertahankan sebagai dasar back stack, sedangkan tab lain menggunakan navigasi singleTop beserta penyimpanan dan pemulihan state. Tinggi NavigationBar juga diperbaiki agar ikon dan label tab tidak terpotong oleh inset gestur sistem.
- **Login dan Profil** (`045fa6d`, `e0bf54b`): Login menggunakan hero siluet kampung malam dengan logo di tengah dan kartu formulir yang menumpuk di bawahnya, tanpa mengubah validasi maupun alur autentikasi yang sudah berjalan. Profil diselaraskan dengan tema yang sama, dan tombol Keluar diperbaiki agar benar-benar mengakhiri sesi melalui dialog konfirmasi.
- **Manajemen Warga** (`96709ca`, `3b6ef92`, `3595d50`, `c9b890b`): Daftar, detail, dan form warga diselaraskan dengan tema siluet malam. Daftar warga kini memiliki kartu kontrol pencarian, jumlah hasil, toggle pill Nonaktif Tampil/Sembunyi, serta tombol tambah bundar. Baris warga menampilkan avatar, chip status, username–alamat, dan nomor HP berikon. Detail warga ditata ulang agar avatarnya tidak terpotong header, sedangkan form dikelompokkan menjadi Data Warga, Kontak, dan Kata Sandi. Seluruh alur, validasi, dan binding ViewModel Manajemen Warga tetap dipertahankan persis seperti sebelumnya.

Melalui rangkaian perubahan tersebut, tampilan aplikasi kini memiliki identitas visual yang lebih konsisten, dengan Beranda yang menyajikan ringkasan jadwal, kehadiran, tukar giliran, catatan, dan warga berdasarkan data dari API. Pekerjaan minggu ini masih berada pada tahap penyesuaian UI/UX dan penataan dashboard, sehingga pembangunan halaman lengkap Jadwal Ronda, Kehadiran, Tukar Giliran, Catatan Kejadian, dan Rekap akan dilanjutkan pada tahap berikutnya.
