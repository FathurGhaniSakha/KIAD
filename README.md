# KIAD — Kumpulan Informasi Aksesibilitas untuk Disabilitas

Aplikasi Android (Kotlin + Jetpack Compose) untuk membantu penyandang disabilitas menemukan
fasilitas publik yang aksesibel (ramp, toilet difabel, lift, guiding block) di sekitar mereka.

Proyek Akhir Praktikum Pengembangan Aplikasi Perangkat Bergerak — TIF-F, FILKOM Universitas Brawijaya 2026.
Dikerjakan oleh **Fathur Ghani Sakha (235150207111025)**.

## Fitur
- **Rekomendasi fasilitas terdekat (Fungsi Utama 1)** — lokasi GPS pengguna → jarak ke setiap fasilitas
  dihitung dengan rumus Haversine → difilter radius 5 km → diurutkan dari yang terdekat.
- **Ulasan & rating komunitas (Fungsi Utama 2)** — setiap ulasan baru/dihapus memicu perhitungan ulang
  rata-rata rating secara atomik dengan Firestore Transaction.
- Pencarian & filter kategori fasilitas, peta Google Maps dengan marker.
- Detail fasilitas, simpan ke **Tersimpan**, tombol **Navigasi** ke Google Maps.
- Profil dengan **Riwayat Ulasan**.
- Login/Register/Lupa kata sandi (Firebase Authentication).
- **Panel Admin**: CRUD fasilitas & moderasi ulasan.

## Teknologi
Kotlin · Jetpack Compose (Material 3) · MVVM (ViewModel + StateFlow) · Kotlin Coroutines ·
Firebase Authentication · Cloud Firestore · Google Maps Compose · Fused Location Provider · JUnit 4

## Struktur
```
app/src/main/java/com/example/kiad/
├── data/model          # Facility, Review, User
├── data/repository     # AuthRepository, FacilityRepository, SavedRepository
├── ui/<fitur>          # Screen (Composable) + ViewModel per fitur
└── utils               # HaversineUtils, RatingCalculator, LocationUtils
```

## Menjalankan
1. Tambahkan `app/google-services.json` dari Firebase Console (Authentication Email/Password + Firestore aktif).
2. Tambahkan API key Google Maps di `local.properties`:
   ```
   MAPS_API_KEY=AIza...
   ```
3. Buka di Android Studio lalu Run, atau `./gradlew assembleDebug`.
4. Unit test: `./gradlew testDebugUnitTest`.

Untuk akun admin, ubah field `role` dokumen `users/{uid}` menjadi `admin` di Firestore.
