# Menjalankan Tilas di Android Studio dan HP

Paket uji: **Demo · Surabaya**, satu surat offline. Tidak memerlukan backend atau API key. Gunakan branch `codex/b-playability-validation` sampai PR #3 digabung.

## Android Studio

1. Pilih **Open**, buka folder `android` di dalam repo (folder yang berisi `settings.gradle.kts`), lalu tunggu Gradle Sync.
2. Gunakan **Gradle JDK 21** pada Settings → Build, Execution, Deployment → Build Tools → Gradle. SDK yang dibutuhkan: Android SDK Platform 36 dan Build Tools 36.0.0. Instal melalui SDK Manager bila belum tersedia. Proyek memakai Gradle wrapper; jangan mengganti versi build otomatis untuk melewati pesan kompatibilitas IDE.
3. Pilih build variant **debug**, konfigurasi **app**, lalu HP Android 8/API 26 atau lebih baru. Aktifkan Developer options dan USB debugging di HP, sambungkan kabel data, dan terima dialog sidik jari komputer.
4. Tekan **Run**. Jika HP belum terdaftar, jalankan `adb devices -l` dari platform-tools: `unauthorized` berarti dialog izin HP belum diterima. Di Windows, driver USB vendor mungkin diperlukan.

APK lokal: `android/app/build/outputs/apk/debug/app-debug.apk`. Bisa disalin ke HP dan diinstal, atau dari root repo:

```powershell
& "$env:LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe" install -r android/app/build/outputs/apk/debug/app-debug.apk
```

Pembaruan mempertahankan Album bila package dan signing key sama. Bila muncul `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, gunakan APK dari sumber/signing key instalasi sebelumnya; jangan langsung uninstall jika koleksi perlu dipertahankan.

## Uji manual satu surat

| Langkah | Hasil yang diperiksa |
|---|---|
| Ambil surat pertama → Kontrol Demo | Surat belum bisa dibuka sebelum kedatangan |
| Bacaan di luar, lalu Bacaan di dalam dua kali | Buka surat aktif setelah dua bacaan Demo valid |
| Buka surat → Simpan kata atau Simpan bentuk → Gunakan sketsa ini | Ilustrasi dan catatan sesuai pilihan |
| Meja cap sebelum roll | Burung Pos dan dua Halimun tampil, teks/tombol dapat dibaca dan digulir |
| Lempar dadu (atau kocok tiga kali) | Angka muncul sekali, Halimun hilang, motif cap tampil |
| Paksa berhenti lewat Pengaturan Android → buka lagi | Angka sama; tidak mengundi ulang |
| Cap & kirim surat → Balik kartu | Gambar, motif cap dan catatan cocok dengan pilihan |
| Album → Baca kartu, lalu paksa berhenti dan buka lagi | Tetap tepat satu kartu, kedua sisinya dapat dibaca |
| Putar landscape dan besarkan font | Header terbaca dan semua tombol tetap dapat dijangkau dengan menggulir |
| Peta → Aktifkan lokasi → Muat peta OSM | Catat izin, koneksi dan hasil peta nyata secara terpisah dari Demo |

Surat yang sudah selesai tidak direset otomatis. Gunakan emulator/perangkat pengujian lain untuk mengulang dari awal tanpa menghapus koleksi. Tes instrumentasi dan script smoke membersihkan database Demo: **jangan jalankan pada HP yang menyimpan koleksi penting**.

## Catat hasil HP

Isi model HP, versi Android, sumber APK/commit, tanggal, orientasi/font, langkah gagal, hasil yang terlihat dan screenshot. Untuk bug crash, lampirkan Logcat dengan filter package `id.tilas.demo`. Kocokan, haptic, keterbacaan outdoor dan kelancaran animasi memerlukan pengamatan pada HP; tes emulator tidak membuktikannya.

Kamera/OCR, scene AR, bab kedua playable, sambungan Android ke backend/narator dan arsip bersama belum tersedia. GPS live memerlukan survei koordinat, akses aman dan objek observasi; katalog live masih kosong. Detail: [status world](world-assets-status.md) dan [hasil pengujian](test-results-world.md).
