# Tilas · Kantor Pos Halimun

Aplikasi Android Kotlin/Compose dengan satu surat **Demo · Surabaya** yang dapat diselesaikan offline dan disimpan di Room. Fondasi M2 menambahkan peta OpenStreetMap melalui MapLibre, lokasi foreground, validasi kedatangan, dan kocokan untuk dadu dengan tombol alternatif. Repo tim: https://github.com/Rkaaaa404/tilas.

Fondasi B menyediakan backend Demo SQLite, interface/fake API, renderer JPEG kartu, dan fixture dua bab v2. Android belum terhubung ke backend/v2. Burung Pos tiga pose, empat ilustrasi pengamatan, dan 12 kombinasi cap sudah tersedia. AR, kamera, AI eksternal, sprite tokoh sejarah/legenda, dan arsip bersama belum diimplementasikan. Katalog live masih kosong sampai survei. Hasil lokal hanya tersedia pada build debug; lihat [keputusan arsitektur](docs/adr/0001-debug-demo-and-live-boundary.md).

## Mencoba di HP

Panduan membuka proyek di Android Studio, memasang APK, dan checklist validasi: [Android Studio + HP](docs/android-hp-validation.md).

1. Gunakan Android 8.0/API 26 atau lebih baru. Build APK debug, atau unduh artifact APK dari workflow GitHub yang berhasil. APK lokal berada di `android/app/build/outputs/apk/debug/app-debug.apk`.
2. Salin dan instal APK di HP, atau gunakan `adb install -r android/app/build/outputs/apk/debug/app-debug.apk` melalui USB debugging.
3. Buka **Tilas · Demo → Ambil surat pertama**. Buka **Kontrol Demo**, coba **Bacaan di luar (Demo)**, lalu **Bacaan di dalam (Demo)** dua kali sampai **Buka surat** aktif. Ini koordinat sintetis berlabel Demo, bukan bukti kunjungan lapangan.
4. Buka surat, pilih kata/bentuk, gunakan sketsa. Goyangkan HP tiga kali atau ketuk **Lempar dadu**, lalu **Cap & kirim surat**. Baca kedua sisi kartu dan **Album (1)**.
5. Paksa berhenti aplikasi lewat Pengaturan Android, lalu buka lagi. Kartu dan hasil dadu harus tetap tersimpan. Jangan hapus data atau uninstall bila ingin mempertahankan koleksi.
6. Untuk peta nyata, ketuk tab **Peta**, pilih **Aktifkan lokasi**, lalu **Muat peta OSM (internet)**. Demo tetap bisa dimainkan tanpa izin lokasi. Belum ada titik live yang diterbitkan.

Penyelesaian bersifat idempoten: satu encounter menghasilkan satu kartu. Mencoba jalur alternatif dari awal memerlukan perangkat lain atau penghapusan data Demo secara sengaja.

## Build dan pengujian

Prasyarat: JDK 21, Android SDK Platform 36 dan Build Tools 36.0.0. Atur ANDROID_HOME atau `android/local.properties` dengan sdk.dir. Dependensi pertama memerlukan internet.

```powershell
cd android
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest
# Emulator atau HP pengujian terhubung:
.\gradlew.bat connectedDebugAndroidTest
```

Linux/macOS: gunakan `sh gradlew`. Tes instrumentasi menghapus database Demo; jalankan pada perangkat pengujian. Pemeriksaan force-stop terpisah, dari root repo setelah APK terinstal:

```powershell
py scripts/process_restart_smoke.py --adb C:/path/to/Android/Sdk/platform-tools/adb.exe --serial emulator-5554 --clear-demo-data --output docs/evidence-m2
```

Hasil aktual: [Laporan Uji M1 & M2](docs/test-results.md). Workflow GitHub membangun APK, unit test dan lint. Workflow Device acceptance menjalankan instrumentation dan force-stop pada emulator bersih; ini tidak menggantikan uji sensor pada HP fisik. Fondasi B dan bukti baru: [laporan B](docs/test-results-b.md).

## Dokumen Utama (Single Source of Truth)

- **[docs/BLUEPRINT.md](docs/BLUEPRINT.md)**: Blueprint produksi Edisi Surabaya (2 pengembang, pembagian tugas & jadwal M3–M5), alur 6 fase (`MAP → ARRIVED → ENVELOPE → OBSERVE → STAMP → CARD`), verifikasi kamera *on-device* + watermark Kartu Pos, **Tera Cap**, dan **Papan Arsip Bersama**.
- **[GLOSSARY.md](GLOSSARY.md)**: Kamus istilah permainan dan pemetaannya ke kode Kotlin/API.
- **[docs/data-contract.md](docs/data-contract.md)**: Skema fixture JSON, Room database, dan kontrak endpoint HTTP M3.
- **[PRODUCT.md](PRODUCT.md)**: Arahan visual, palet warna *Kantor Pos Halimun*, dan prinsip UX.
- **[idea-id.md](idea-id.md) / [idea-en.md](idea-en.md)**: Proposal akademik proyek akhir dan kajian HKI.

## Data dan batas implementasi

`android/` aplikasi/tests; `content/` fixture, style OSM dan katalog live; `art/` kredit placeholder; `backend/` FastAPI Demo dan tes kontrak; `docs/` blueprint, desain, bukti dan survei. Proposal dan skill tim dipertahankan. Blueprint merupakan acuan produksi untuk milestone berjalan.

Room menyimpan fase surat, hasil dadu sekali, dan kartu dalam transaksi dengan unique constraints. Tidak memakai destructive migration. Narasi berasal dari fixture bundled; rilis konten berikutnya perlu menetapkan strategi versi/snapshot narasi kartu lama.

MapLibre dan OSM tidak memerlukan API key. Tile publik tetap mengikuti atribusi, cache, dan batas penggunaan; bukan layanan tanpa batas. Lihat [stack gratis](docs/free-stack.md), [survei lapangan](docs/field-survey.md), dan [validasi perangkat](docs/tickets/m2/02-field-validation.md). Landing memakai ilustrasi orisinal dan font Fraunces berlisensi OFL. Ilustrasi pengamatan bersifat imajinatif; teks fiksi Demo bukan fakta sejarah terverifikasi. Kredit ada di art/.

Aset mengikuti ilustrasi kantor pos: [preview keluarga aset](art/observations-preview.png), [sprite Burung Pos](art/postbird-preview.png), [manifest S2](content/sprites/postbird.json), dan [catatan produksi/prompt](art/asset-prompts.md). Hasil validasi: [laporan aset](docs/test-results-art.md) dan [validasi pengalaman, variasi kartu, serta batas fitur](docs/playability-validation.md).

Kelanjutan world: [inventaris aset dan batas integrasi](docs/world-assets-status.md). Halimun tiga frame kini muncul sebelum undian dan hilang setelah hasil disimpan; motif cap ditampilkan langsung di meja cap. Backend memiliki narator Ollama lokal opsional dengan deadline dua detik dan fallback fixture; Android belum memanggil layanan itu. Detail ada di [stack gratis](docs/free-stack.md) dan [hasil validasi world/narator](docs/test-results-world.md).
