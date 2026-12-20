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
