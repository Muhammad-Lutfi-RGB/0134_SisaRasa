#### `README.md` untuk `0134_SisaRasa`
Buat file `README.md` di root folder **`0134_SisaRasa`**:

```markdown
# SisaRasa Android (`0134_SisaRasa`)

Aplikasi Android **SisaRasa: Platform Community Recipe dan Meal Planner Berbasis Pemanfaatan Bahan Makanan**.

- **Nama:** Muhammad Lutfi Sirajul Huda
- **NIM:** 20240140134
- **Institusi:** Universitas Muhammadiyah Yogyakarta (UMY)
- **Backend API:** https://github.com/Muhammad-Lutfi-RGB/0134_API_SisaRasa

## Teknologi
- Kotlin + Jetpack Compose (Material 3)
- Navigation Compose & ViewModel Compose
- Retrofit 2 + Gson + OkHttp (`AuthInterceptor` & `TokenAuthenticator` refresh token otomatis)
- Penyimpanan & pembacaan file lokal `grocery-list-sisarasa.txt` + `CreateDocument` SAF + Share Intent

## Fitur Utama
- **Auth & Profil:** Register, Login, Refresh Token otomatis, Edit Profil, Logout, dan daftar user khusus Admin.
- **Resep Komunitas & Resep Saya:** Pencarian judul/bahan sisa, filter status (`PRIVATE`, `PENDING`, `APPROVED`, `REJECTED`), CRUD resep dengan bahan dinamis, dan ajukan publikasi.
- **Moderasi Admin:** Dashboard statistik jumlah user dan status resep, filter antrean, persetujuan/penolakan dengan catatan moderasi.
- **Meal Plan & Export `.txt`:** Penjadwalan makan harian (`Pagi`, `Siang`, `Malam`), filter rentang tanggal, ekspor daftar belanja agregasi ke `.txt`, simpan & baca ulang file lokal.
- **Koleksi Pribadi:** Bookmark resep dan edit catatan memasak pribadi.

## Menjalankan di Emulator Android
1. Pastikan MySQL XAMPP (`3307`) dan backend `0134_API_SisaRasa` (`npm run dev` di port `3000`) aktif.
2. Pada emulator Android standar gunakan `BASE_URL = "http://10.0.2.2:3000/api/"` di `di/ContainerApp.kt`.
3. Jika emulator mengalami *timeout* ke `10.0.2.2`, aktifkan `adb reverse tcp:3000 tcp:3000` dan arahkan `BASE_URL` ke `"http://127.0.0.1:3000/api/"`.
4. Jalankan proyek dari Android Studio (Min SDK 24).

## Progress Mingguan (P9–P16)
| Pertemuan | Target & Progres |
| --- | --- |
| P9 | Penentuan alur UI/UX SisaRasa dan struktur navigasi Role User & Admin |
| P10 | Inisialisasi proyek Kotlin Jetpack Compose dan konfigurasi Gradle |
| P11 | Pembuatan `ApiModels`, `TokenManager`, `ApiService`, `AuthInterceptor`, dan `TokenAuthenticator` |
| P12 | Implementasi `ContainerApp`, `SisaRasaRepository`, `LoginScreen`, dan `RegisterScreen` |
| P13 | Implementasi `HomeScreen`, pencarian resep, `ResepDetailScreen`, dan bookmark |
| P14 | Implementasi `MyResepScreen` dan `ResepFormScreen` dengan daftar bahan dinamis |
| P15 | Implementasi `KoleksiScreen`, `MealPlanScreen`, ekspor & baca lokal `.txt`, `AdminModerasiScreen`, dan `ProfileScreen` |
| P16 | Pengujian end-to-end emulator (User & Admin), pembaruan `README.md`, dan final push GitHub |
