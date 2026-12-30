# 0134_SisaRasa

Aplikasi Android berbasis **Kotlin & Jetpack Compose** untuk **SisaRasa: Platform Community Recipe dan Meal Planner Berbasis Pemanfaatan Bahan Makanan**. Aplikasi ini membantu pengguna memanfaatkan sisa bahan dapur menjadi menu harian, berbagi resep ke komunitas melalui alur moderasi admin, menyimpan resep favorit beserta catatan pribadi, menyusun jadwal makan (*meal plan*), dan mengekspor daftar belanja ke file `.txt`.

Aplikasi ini terhubung ke REST API backend **`0134_API_SisaRasa`** (Node.js, Express, JWT, dan MySQL XAMPP port `3307`).

## Identitas Proyek

- **Nama:** Muhammad Lutfi Sirajul Huda
- **NIM:** 20240140134
- **Institusi:** Universitas Muhammadiyah Yogyakarta (UMY)
- **Mata Kuliah:** Pengembangan Aplikasi Mobile (Project Akhir)
- **Repositori Android:** https://github.com/Muhammad-Lutfi-RGB/0134_SisaRasa
- **Backend Pendamping:** `0134_API_SisaRasa`

## Teknologi & Arsitektur

- **Bahasa & UI:** Kotlin, Jetpack Compose, Material 3
- **Navigasi:** Navigation Compose (`SisaRasaNavhost.kt` & `SisaRasaDestinations.kt`)
- **Arsitektur:** MVVM + Repository dengan *manual dependency injection* (`ContainerApp` & `PenyediaViewModel`)
- **Networking:** Retrofit 2, Gson, OkHttp (`AuthInterceptor` dan `TokenAuthenticator` untuk *auto refresh token*)
- **Penyimpanan Lokal:** `SharedPreferences` (`TokenManager` untuk sesi login), internal storage (`grocery-list-sisarasa.txt`), serta Android Storage Access Framework (`CreateDocument`) dan `Intent.ACTION_SEND`
- **Resource & Komponen:** `strings.xml`, `dimens.xml`, serta komponen *reusable* (`ResepCard`, `StatusBadge`, `LoadingView`, `ErrorStateView`, `EmptyStateView`, `ConfirmDeleteDialog`)

## Fitur Utama

### Pengguna (`user`)
- **Autentikasi:** Login, register akun baru, manajemen sesi otomatis, dan *refresh token*.
- **Beranda:** Jelajah resep komunitas (`APPROVED`), pencarian berdasarkan judul/bahan, *chip* pencarian cepat bahan sisa (`Nasi`, `Telur`, `Tahu`, `Ayam`, `Bawang`), indikator *refresh*, dan tombol *bookmark*.
- **Resep Saya & Form Resep:** Filter status (`Semua`, `PRIVATE`, `PENDING`, `APPROVED`, `REJECTED`), tambah/edit/hapus resep dengan input bahan dinamis dan penanda bahan utama, serta pengajuan moderasi ke admin.
- **Detail Resep:** Informasi lengkap porsi, waktu masak, bahan utama, langkah memasak, catatan moderasi admin, *bookmark*, penjadwalan langsung ke *meal plan*, serta aksi edit/hapus untuk pemilik resep atau admin.
- **Koleksi Pribadi:** Daftar resep tersimpan, tambah/edit catatan pribadi, dan hapus dari koleksi.
- **Meal Plan & Ekspor `.txt`:** Filter rentang tanggal, CRUD jadwal makan dengan pemilih resep dan *chip* tanggal cepat (`Hari Ini` / `Besok`), **Export `.txt`** ke internal storage (`grocery-list-sisarasa.txt`), **Baca `.txt`** lokal, **Simpan ke...** (Storage Access Framework), dan **Bagikan** ke aplikasi lain.
- **Profil Akun:** Lihat informasi akun, ubah nama dan bio, serta logout dengan dialog konfirmasi.

### Admin (`admin`)
- Seluruh fitur pengguna ditambah tab **Panel Moderasi**.
- Ringkasan statistik (`User`, `Pending`, `Approved`, `Rejected`), pencarian judul/penulis, dan filter status.
- Persetujuan (`APPROVED`) atau penolakan (`REJECTED`) resep dengan catatan moderasi (alasan wajib saat menolak).
- Daftar seluruh pengguna terdaftar pada halaman **Profil Akun**.

## Cara Menjalankan Secara Lokal

1. **Jalankan backend & database**
   - Nyalakan **MySQL** di XAMPP pada port `3307` dan pastikan database beserta data awal sudah diimpor.
   - Jalankan server `0134_API_SisaRasa` dengan `npm run dev` (berjalan di port `3000`).
   - Pastikan server aktif dengan `curl.exe http://localhost:3000/api/health`.

2. **Atur `BASE_URL` di `ContainerApp.kt`**
   - Emulator standar: `"http://10.0.2.2:3000/api/"`
   - Jika koneksi ke `10.0.2.2` mengalami *timeout* (seperti pada pengujian dengan Pixel 4 API 37.2), gunakan `"http://127.0.0.1:3000/api/"` lalu aktifkan port forwarding:
     ```powershell
     adb reverse tcp:3000 tcp:3000
     ```
     *(Jika `adb` belum terdaftar di `PATH` Windows, jalankan `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:3000 tcp:3000`.)*

3. **Build & Run**
   - Buka proyek `0134_SisaRasa` di Android Studio, tunggu Gradle Sync selesai, lalu tekan **Run** pada emulator (diuji pada **Pixel 4 API 37.2**).

## Akun Uji Coba (Seeder)

| Peran | Email | Password |
| --- | --- | --- |
| User | `budi@sisarasa.local` | `budi123` |
| Admin | `admin@sisarasa.local` | `admin123` |

## Progress Pengerjaan (Minggu Ini — Desember 2026)

Seluruh pengerjaan dan riwayat *commit* implementasi pada repositori ini difokuskan pada minggu akhir pengerjaan proyek (terlihat langsung pada riwayat *commit* branch `main` tanggal **30 Desember 2026**).

| Periode | Tahap | Keterangan Progress | Status |
| --- | --- | --- | --- |
| Minggu ini (Desember 2026) | Perancangan & Inisialisasi | Penentuan konsep akhir **SisaRasa**, inisialisasi proyek Android Jetpack Compose, setup Gradle dependencies, tema `SisaRasaTheme`, dan komponen dasar UI. | Selesai |
| Minggu ini (30 Des 2026) | Networking, Auth & Resep | Setup Retrofit/OkHttp (`AuthInterceptor`, `TokenAuthenticator`), `TokenManager`, Login/Register, Beranda komunitas, Resep Saya (CRUD & bahan dinamis), serta Detail Resep. | Selesai |
| Minggu ini (30 Des 2026) | Fitur Lanjutan & Admin | Implementasi Koleksi Pribadi (catatan pribadi), Meal Plan (filter tanggal, ekspor & baca `.txt` lokal, SAF, bagikan), Panel Moderasi Admin, dan Profil Akun. | Selesai |
| Minggu ini (30 Des 2026) | Refactor & Penyempurnaan UI | Pemindahan teks ke `strings.xml`, standarisasi jarak/radius di `dimens.xml`, ekstraksi `ConfirmDeleteDialog`, perbaikan ikon *deprecated* `MenuBook` ke `AutoMirrored`, penyesuaian label tab admin (`Resep` + `ellipsis`), serta penambahan *chip* pencarian cepat bahan sisa dan `LinearProgressIndicator` di Beranda. | Selesai |
| Minggu ini (30 Des 2026) | Pengujian Emulator | Pengujian seluruh alur **User** dan **Admin** pada emulator **Pixel 4 API 37.2** yang terhubung ke backend lokal (`adb reverse tcp:3000 tcp:3000`). | Selesai |
