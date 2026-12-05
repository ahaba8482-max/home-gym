# Home Gym (Android Offline Workout App)

**Home Gym** adalah aplikasi Android berbasis Jetpack Compose yang dirancang 100% offline untuk membantu pengguna mencatat dan menjalankan latihan di **rumah** maupun di **gym** secara aman sesuai kondisi tubuh.

## Fitur Utama

- **Profil Tubuh & Rekomendasi Otomatis**: Input tinggi badan (cm), berat badan (kg), umur, lokasi latihan (Rumah / Gym), target otot (`Kaki`, `Perut`, `Lengan`, `Dada`, `Punggung`, `Bahu`, `Seluruh Tubuh`), serta pilihan level (`Pemula`, `Menengah`, `Lanjut`).
- **Mode Aman Usia < 17 Tahun & Berat < 45 kg**:
  - Repetisi ringan otomatis (`8–12` per set) dengan fokus pada gerakan dasar.
  - Pengingat makan bergizi dan tidur cukup (8–9 jam).
  - Pengingat tambah berat badan khusus pengguna `< 45 kg`: saran makan **3 kali sehari + camilan sehat**.
- **Mode Rumah & Mode Gym**:
  - **Rumah**: Push-up, Squat, Plank, Lunges, Sit-up, Pull-up (jika ada palang), Pike Push-up, Tricep Dip, Superman Hold.
  - **Gym**: Mesin terpandu & latihan dasar (`Leg Press`, `Chest Press`, `Lat Pulldown`, `Seated Row`, `Shoulder Press`, `Cable Crunch`, `Dumbbell Curl`). Latihan barbel hanya ditampilkan dengan peringatan **wajib didampingi pelatih**.
- **Pemanasan & Pendinginan 5 Menit**: Timer terpandu 5 menit sebelum latihan dan 5 menit setelah latihan.
- **Timer Istirahat Antar Set**: Timer otomatis 60–90 detik antar set dengan tombol tambah waktu (+15d) dan lewati.
- **Catatan Rasa Nyeri (Safety Stop)**: Jika pengguna merasakan nyeri atau tidak nyaman, latihan langsung dihentikan, tercatat di riwayat, dan muncul saran istirahat/pemulihan.
- **Target Mingguan & Jeda 1 Hari**: Pelacak target 2–3x latihan per minggu dengan pengingat jeda pemulihan 1 hari.
- **Catatan Harian, Riwayat & Grafik Progres**: Penyimpanan lokal offline menggunakan Room Database dan grafik batang 7 hari terakhir.
- **Panduan Gerakan Offline**: Ilustrasi postur vektor dan langkah pelaksanaan lengkap tanpa koneksi internet.
- **Pengingat Latihan Harian**: Alarm & notifikasi terjadwal pada jam pilihan pengguna yang tetap muncul saat aplikasi ditutup dan dapat dimatikan dari Pengaturan.

---

## Panduan Upload ke GitHub (`home-gym`)

Jika Anda ingin mengunggah proyek ini ke repositori GitHub baru bernama `home-gym`:

1. Dari menu **Settings** di AI Studio, Anda dapat langsung memilih **Push to GitHub** atau **Export as ZIP**.
2. Jika menggunakan Git CLI dari folder proyek hasil export:
   ```bash
   git init
   git add .
   git commit -m "Initial commit: Home Gym Android offline app"
   git branch -M main
   git remote add origin https://github.com/<USERNAME_ANDA>/home-gym.git
   git push -u origin main
   ```

---

## Panduan Clone & Build APK

### Prasyarat
- **JDK 17** atau **JDK 11+**
- **Android SDK** (API Level 36 / Android Gradle Plugin 9.x) atau **Android Studio** terbaru

### 1. Clone Repositori
```bash
git clone https://github.com/<USERNAME_ANDA>/home-gym.git
cd home-gym
```

### 2. Build APK (Debug)
Di Android Studio atau terminal:
```bash
# Menggunakan Gradle Wrapper (jika tersedia)
./gradlew assembleDebug

# Atau menggunakan Gradle sistem
gradle assembleDebug
```

File APK hasil build akan berada di:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### 3. Build APK (Release)
Untuk membuat APK rilis, siapkan keystore penandatanganan lalu jalankan:
```bash
./gradlew assembleRelease
```
File APK rilis berada di:
```text
app/build/outputs/apk/release/app-release.apk
```
