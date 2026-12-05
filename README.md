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
# Siapkan debug.keystore dari debug.keystore.base64 (wajib pada clone baru)
base64 -d debug.keystore.base64 > debug.keystore

# Build APK Debug
chmod +x gradlew
./gradlew assembleDebug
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

---

## Build APK Otomatis di GitHub (Tanpa PC / Android Studio)

GitHub menolak upload folder `.github/workflows/` jika diunggah lewat ZIP/OAuth tanpa izin `workflow`. Untuk mengatasinya:

1. Upload seluruh file proyek **tanpa** folder `.github/workflows` terlebih dahulu (atau gunakan token dengan izin `workflow`).
2. Di halaman repositori GitHub Anda, klik **Add file -> Create new file**.
3. Isi nama file: `.github/workflows/build-apk.yml`
4. Tempel konfigurasi berikut lalu klik **Commit changes**:

```yaml
name: Build Home Gym APK

on:
  workflow_dispatch:
  push:
    branches: [ main, master ]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v5
        with:
          distribution: temurin
          java-version: '17'
      - uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '9.3.1'
      - name: Prepare debug keystore
        run: |
          if [ -f debug.keystore.base64 ]; then
            base64 -d debug.keystore.base64 > debug.keystore
          elif [ ! -f debug.keystore ]; then
            keytool -genkeypair -v \
              -keystore debug.keystore \
              -storepass android \
              -alias androiddebugkey \
              -keypass android \
              -keyalg RSA \
              -keysize 2048 \
              -validity 10000 \
              -dname "CN=Android Debug,O=Android,C=US"
          fi
      - name: Build Debug APK
        run: |
          if [ -f gradlew ]; then
            chmod +x gradlew
            ./gradlew assembleDebug
          else
            gradle assembleDebug
          fi
      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: home-gym-debug-apk
          path: app/build/outputs/apk/debug/app-debug.apk
```

5. Buka tab **Actions** di GitHub, pilih run terbaru, lalu unduh **home-gym-debug-apk** di bagian **Artifacts**.

