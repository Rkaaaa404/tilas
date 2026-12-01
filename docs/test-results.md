# Hasil aktual M1 & M2 · 27–28 November 2026

## Lingkungan

Windows, Java 21.0.11, Gradle 9.6.0, AGP 9.4.1, compile/target SDK 36. Emulator `Medium_Phone_API_36.1`, serial `emulator-5554`, Android 16 / API 36, x86_64. Tidak ada HP fisik terhubung.

## Jelajah & Tangkap Landmark di HP fisik (1 Desember 2026)

Perangkat: HP Xiaomi model `25069PTEBG` (codename `goya`), Android 16, USB debugging, layar 1280×2772.

| Pemeriksaan | Hasil aktual |
|---|---|
| `assembleDebug`, `testDebugUnitTest`, `lintDebug`, `assembleDebugAndroidTest` | LULUS; lint 0 error, 21 warning (versi dependensi, saran KTX) |
| Unit test (termasuk `LandmarksTest`, `DialogueTest` yang memuat konten asli) | LULUS, 29 tes |
| Instrumented di HP (`am instrument`) | LULUS, `OK (20 tests)`: `CardRendererTest`, `CatalogTest`, `MigrationTest` (Room 1→2), `OfflineJourneyTest` (Wilayah → Teleport → dialog VN → sketsa → dadu → tangkap → kabut tersibak → recreate → Album), `PersistenceTest` (per landmark), `PostalArtworkTest` |
| Peta diorama nyata (`adb exec-out screencap`) | LULUS: kamera miring, gedung ekstrusi warna kertas, kabut menutup 30 kecamatan, Bubutan tersibak setelah Tugu Pahlawan tertangkap, standee landmark tampil |

Masalah yang ditemukan di HP lalu diperbaiki:
- Header Menu Wilayah tidak berjarak dari "Tertangkap" pada teks besar (spacer 12 dp).
- Kartu kecamatan bertinggi tetap memotong "Berkabut" dan chip tier pada skala font HP (kini tinggi minimum, mengikuti isi).
- Chip GPS dan chip lembar landmark membungkus jadi beberapa baris (chip satu baris + `FlowRow`; chip GPS memakai label pendek).
- Overlay inspektur Album tembus pandang sehingga grid di belakangnya terlihat (latar kini opak).
- Thumbnail grid Album kehilangan gambar dan memotong judul di sel sempit (kini `CardFace` ringkas: gambar saja, nama dan cap di bawah kartu). Diverifikasi dengan screencap di HP.
- `connectedDebugAndroidTest` melaporkan 0 tes saat HP tersambung ulang di tengah run; APK dipasang manual lalu dijalankan lewat `am instrument`.

Catatan: snapshot `captureToImage` dari UI test tidak merekam permukaan MapLibre (peta tampak kosong/hitam); peta diverifikasi dengan screencap nyata. GPS lapangan di landmark sungguhan belum diuji; kedatangan diuji lewat Teleport debug.

## Tambahan Verifikasi M2 (28 November 2026)

- **Unit Tests (`GameRulesTest` & `SensorRulesTest`):** LULUS (`ArrivalGate` dua pembacaan GPS segar dalam radius ≤50 m dengan akurasi ≤25 m, penolakan lokasi kedaluwarsa/mock/di luar radius; `ShakeDetector` tiga puncak ≥14 m/s² dengan lembah <7 m/s² dalam 1.2 detik dan pencegahan lempar ganda; `AliasMatcher` normalisasi nama jalan/monumen; `SurveyBoundary` & `SurveyCatalog` penolakan titik belum disurvei/di luar batas kota).
- **Instrumented Tests (`CatalogTest`, `OfflineJourneyTest`, `PersistenceTest`):** LULUS (perjalanan UI Demo dari fase `MAP → ARRIVED → ENVELOPE → OBSERVE → STAMP → CARD`, ketahanan data Room terhadap restart proses, dan penguncian katalog live sebelum survei).
- **GitHub Actions CI (`.github/workflows/android.yml`):** LULUS (`assembleDebug`, `testDebugUnitTest`, `lintDebug`, `assembleDebugAndroidTest`).

## Hasil

| Pemeriksaan | Hasil aktual |
|---|---|
| `assembleDebug` | LULUS; APK debug dapat diinstal pada emulator |
| `testDebugUnitTest` | LULUS, 3/3: enam sisi dadu, penolakan angka salah, penolakan fase salah |
| `lintDebug` | LULUS, 0 error, 11 warning tentang versi Gradle/SDK/dependensi yang lebih baru; tidak disembunyikan dengan baseline |
| `assembleDebugAndroidTest` | LULUS |
| AndroidJUnitRunner di emulator | LULUS, 6/6, `OK (6 tests)`; 11,587 detik |
| Instalasi/data bersih → surat → kartu | LULUS lewat UI test dan skrip adb |
| Ganti pilihan sebelum bukti | LULUS: pilih Aksara, ganti Pilar, selesaikan, baca pengamatan Pilar |
| Recreate Activity | LULUS; album dan kartu tetap terbaca |
| Tutup/buka database di fase MAP, OBSERVE, STAMP, CARD | LULUS; identitas, pilihan, dadu, dan kartu tetap sama |
| Sepuluh panggilan roll dan resolve | LULUS; generator hanya sekali, satu kartu, hasil stabil |
| Gagal di antara insert kartu dan update encounter | LULUS; trigger abort simulasi membatalkan seluruh transaksi; retry menghasilkan satu kartu |
| Resolve sebelum bukti/dadu | LULUS; ditolak, album tetap kosong |
| Database terpisah | LULUS; database lain tidak berisi progres Demo. Ini bukan pengujian mode live yang belum diimplementasikan |
| Force-stop setelah roll | LULUS; dadu 5 sebelum dan sesudah proses dihentikan |
| Force-stop setelah selesai | LULUS; Album (1), kartu Aksara, jenis sketsa, dan pengamatan yang sama tetap terbaca |
| Pemeriksaan visual | Landing, dadu, depan kartu, dan belakang kartu pada emulator diperiksa; teks dan tombol utama terbaca, konten panjang dapat digulir |

APK final: `android/app/build/outputs/apk/debug/app-debug.apk`.

SHA-256: `97AB708574FE14D1F90E1BD903D06F5F3B0938C086575EA5666215E88AE91023`.

## Perintah yang benar-benar dijalankan

```powershell
cd android
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --console=plain '-Dorg.gradle.jvmargs=-Xmx1024m -Dfile.encoding=UTF-8' --no-daemon
cd ..
adb -s emulator-5554 install -r android/app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5554 install -r android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s emulator-5554 shell am instrument -w -r id.tilas.demo.test/androidx.test.runner.AndroidJUnitRunner
py scripts/process_restart_smoke.py --adb C:/Users/LOQ/AppData/Local/Android/Sdk/platform-tools/adb.exe --serial emulator-5554 --clear-demo-data
```

`adb` pada eksekusi memakai path SDK absolut yang sama. Runner dipanggil langsung setelah build agar daemon Gradle tidak bersaing RAM dengan emulator. Task `connectedDebugAndroidTest` tersedia tetapi tidak dipakai dalam run ini; log instrumentasi tersimpan di `evidence/instrumentation.txt`, bukan laporan HTML connected Gradle. Uji unit HTML dan lint HTML tersedia di folder build.

## Bukti tersimpan

- [Unit test XML](evidence/unit-tests.xml)
- [Lint akhir](evidence/lint-results.txt)
- [Enam instrumented tests](evidence/instrumentation.txt)
- [Hasil force-stop terstruktur](evidence/process-restart-result.json)
- [Dadu sebelum force-stop](evidence/01-roll-before-stop.png) dan [sesudahnya](evidence/02-roll-after-stop.png)
- [Kartu selesai](evidence/03-completed-card.png)
- [Kartu dibaca setelah restart proses](evidence/04-card-after-process-restart.png)

## Masalah yang ditemukan dan diperbaiki

KSP memerlukan opsi kompatibilitas generated source dengan built-in Kotlin AGP; opsi `android.disallowKotlinSourceSets=false` tetap memunculkan peringatan eksperimental. Kesalahan sintaks pembaca JSON dan format path Windows pada local.properties diperbaiki. Ikon serta aturan backup ditambahkan.

Run instrumentasi pertama: 5/6 lulus; uji UI gagal pada Espresso lama (`InputManager.getInstance`), sebelum alur diuji. Pin Espresso 3.7.0, runner 1.7.0 dan test JUnit 1.3.0 memperbaikinya; run ulang 6/6 lulus. Perbaikan API input tercatat di [rilis AndroidX Test](https://developer.android.com/jetpack/androidx/releases/test). Log awal dipertahankan di `evidence/instrumentation-initial-failure.txt`.

## Belum diuji / belum tersedia

HP fisik, reboot penuh HP, Android API 26, font besar, TalkBack, kondisi luar ruangan, tekanan penyimpanan nyata, dan playtest lima pemain belum diuji. Simulasi kegagalan transaksi bukan uji disk penuh sungguhan. Force-stop bukan reboot perangkat.

M1 memakai konten APK dan dadu lokal; tidak memakai jaringan, lokasi, kamera, akselerometer, AR, atau AI. Belum ada uji sensor/geofence atau koordinat survei. Bab kedua dan koleksi jalur ulang belum tersedia. Rincian lapangan ada di [checklist survei](field-survey.md).
