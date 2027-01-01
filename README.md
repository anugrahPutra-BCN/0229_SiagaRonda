### Minggu 9 (9 - 15 November 2026)

Pada minggu ini, dilakukan penentuan konsep awal proyek akhir SiagaRonda. Kegiatan yang dilakukan meliputi:

- Menentukan judul proyek, yaitu SiagaRonda.
- Menyusun deskripsi singkat mengenai aplikasi yang akan dikembangkan.
- Mengidentifikasi permasalahan yang ingin diselesaikan melalui aplikasi.
- Menentukan tujuan dan manfaat pengembangan aplikasi.
- Menentukan fitur-fitur utama yang akan dikembangkan.
- Mendokumentasikan hasil penentuan judul, deskripsi, dan fitur proyek.

**Hasil:** dari kegiatan ini adalah ditetapkannya judul, deskripsi, serta daftar fitur utama SiagaRonda sebagai dasar untuk tahap analisis dan perancangan sistem.

### Minggu 10 (16 - 22 November 2026)

Pada minggu ini, dilakukan penyusunan awal dokumen Software Requirements Specification (SRS) untuk proyek SiagaRonda. Kegiatan yang dilakukan meliputi:

- Membuat struktur awal dokumen SRS.
- Menyusun identitas dokumen, tujuan, dan ruang lingkup sistem.
- Menjelaskan gambaran umum aplikasi SiagaRonda.
- Mengidentifikasi karakteristik pengguna dan hak akses masing-masing role.
- Menyusun kebutuhan fungsional berdasarkan fitur yang telah ditentukan pada minggu sebelumnya.
- Menentukan kebutuhan nonfungsional dan teknologi yang akan digunakan.
- Mendokumentasikan hasil analisis kebutuhan sebagai dasar penyusunan SRS lebih lanjut.

**Hasil:** dari kegiatan ini adalah tersusunnya draf awal dokumen SRS SiagaRonda yang akan dikembangkan dan disempurnakan pada tahap berikutnya.

### Pertemuan 11 (23 - 29 November 2026)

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

### Pertemuan 12 (30 November - 6 Desember 2026)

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

### Minggu 16 (28 Desember 2026 - 30 Desember 2026)

Pada minggu ini, dilakukan penyelesaian modul Kehadiran, Tukar Giliran, Catatan Kejadian, dan Rekap/Ekspor CSV sebagai kelanjutan pengembangan modul Jadwal Ronda pada Minggu 15 Lanjutan, beserta penyesuaian alur Beranda, navigasi, dan validasi form terhadap SRS. Kegiatan yang dilakukan meliputi:
- **Modul Kehadiran** (`54e9af0`, `30964ab`, `e991578`, `6be086f`, `4ee3fe7`, `af98126`, `bc737d4`, `e389a52`, `3b19e9d`, `cfa1ef8`, `e7c1592`, `76a1f3c`, `8dc2632`): Menambahkan DTO, endpoint, dan repository kehadiran, lalu membangun daftar Ketua RT yang dikelompokkan per jadwal dengan checklist peserta dan riwayat Warga yang datar. Menambahkan form catat dan ubah yang hanya menawarkan jadwal belum lengkap dan peserta yang belum tercatat, membatasi pencarian hanya untuk Ketua RT di frontend dan backend, serta menambahkan label dan warna chip untuk tiap status kehadiran.
- **Modul Tukar Giliran** (`22348c2`, `77c318b`, `9de2448`, `8190a13`, `1d43844`, `ea6d4c5`, `05440d0`, `ec2a680`, `97e6423`, `d1896e4`, `9ca1876`, `e33e520`): Menambahkan DTO request dan keputusan, endpoint tulis beserta endpoint keputusan, dan repository tukar. Membangun daftar pengajuan dengan filter peran, detail dengan aksi sesuai relasi (pengaju mengubah/membatalkan, calon pengganti menyetujui/menolak, Ketua hanya memantau), formulir ajukan dan ubah, label dan warna chip status, serta tombol Ajukan Tukar pada Detail Jadwal untuk warga peserta.
- **Modul Catatan Kejadian** (`c642687`, `f4dbb38`, `bbdf170`, `2025be1`, `a06a894`, `f5c4a48`, `40ed28f`, `9ade3fc`, `cf9ba69`, `dc0291f`, `d700cfd`, `932ed4a`): Menambahkan DTO request, endpoint CRUD lengkap, repository yang menyalin foto terpilih ke penyimpanan lokal perangkat, daftar dan pencarian catatan dengan thumbnail, detail dengan foto lokal, dan formulir buat/ubah dengan Photo Picker. Menambahkan dependensi Coil untuk menampilkan foto dari berkas lokal. Placeholder Segera Hadir digantikan layar Catatan yang sesungguhnya.
- **Modul Rekap dan Ekspor CSV** (`fb8b7bb`, `001bd98`, `0dcd8a8`, `35d5224`, `c2a51f9`, `8550c35`): Menambahkan DTO dan endpoint rekap, repository yang menyimpan CSV hasil ekspor ke penyimpanan lokal perangkat, ViewModel periode dan berkas, serta layar rekap dengan daftar berkas ekspor. Backend disederhanakan menjadi hanya ringkasan total per periode, menghapus agregasi per warga dari respons JSON dan CSV.
- **Navigasi, Beranda, dan Profil** (`a2b649e`, `fc3ff02`, `925f7b2`, `44fc1a7`, `aeb4764`, `ceebf30`, `4f15be3`): Menambahkan tab Rekap dan Tukar khusus Ketua RT pada navbar dengan label satu baris, menghubungkan seluruh rute kehadiran, tukar, catatan, dan rekap, serta menambahkan data tukar menunggu untuk kartu Beranda. Menata ulang Beranda menjadi urutan Catatan Terbaru, Ringkasan Warga, satu kartu Jadwal Malam Ini, kartu Tukar yang menunggu, lalu Ringkasan Kehadiran Bulanan. Menghapus kartu menu Rekap dan Tukar dari Profil sehingga Profil hanya berisi info akun dan tombol Keluar, sekaligus memperbaiki pemulihan state tab yang membuat tab Profil membuka layar Tukar atau Rekap.
- **Penyesuaian Jadwal dan Validasi Form** (`501f2fc`, `a24e458`, `b8b9d42`, `2932e9f`, `a88e4c9`, `ac17dfa`, `2271e7d`, `116f4b4`, `ee3df82`, `f1e9bdf`, `82c3c4d`, `bf329b0`, `90d4a20`, `1c5b89b`): Membatasi pencarian jadwal hanya untuk Ketua RT di frontend dan backend, menambahkan penanda bentrok peserta dan batas panjang pos pada form jadwal, menambahkan validasi batas maksimal nama, nomor HP, dan alamat, mewajibkan nomor HP hanya berisi angka di frontend dan backend, memperbaiki teks keterangan error yang terpotong pada field form, serta menambahkan teks dan ukuran baru untuk tukar, catatan, dan rekap.
- **Penyesuaian Aset Gambar dan Validasi Form** (`fd61cd0`, `4058e58`, `da6e8cd`, `e6245ae`, `6f6330c`, `857f14a`, `b6974e3`, `4dbee64`): Mengganti drawable vector latar siluet header, latar login, dan logo gazebo terang dengan PNG raster bernama sama sehingga pemanggilan `painterResource` yang sudah ada tidak berubah, menghapus vector lama beserta logo gelap, dan mempertahankan ikon launcher adaptif. Menyesuaikan daftar warga menjadi filter Aktif saja dan Nonaktif saja, menyembunyikan tombol Hapus untuk akun nonaktif, memuat ulang detail setelah diubah, dan memisahkan pesan error kosong dari format yang salah. Menata teks pendukung field dan `strings.xml` agar tidak ada validasi sebelum Simpan, setelah Simpan hanya satu baris merah berisi kalimat formatnya, serta menghapus banner duplikat pada form catatan mengikuti pola inline yang sama.
