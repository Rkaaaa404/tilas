# Tilas · Kantor Pos Halimun

Game petualangan Android berbasis lokasi (Kotlin + Jetpack Compose). Peta Surabaya tertutup **Kabut Halimun** per kecamatan. Pemain mendatangi landmark, berbincang lewat dialog bergaya visual novel, lalu **menangkap** landmark itu: amati satu detail, kocok HP untuk Tera Cap, dan simpan Kartu Pos ke Album. Setiap tangkapan menyibak kabut kecamatannya.

Repo tim: https://github.com/Rkaaaa404/tilas. Proyek akhir Pemrograman Mobile.

## Status

| Sudah berjalan (build debug, mode Demo) | Belum |
|---|---|
| Peta diorama MapLibre + OpenFreeMap, kabut 31 kecamatan, 44 landmark (minimal satu per kecamatan) | Papan Arsip Bersama (Cloudflare Worker) |
| GPS `ArrivalGate` + Teleport debug, adegan amplop AR (ARCore/SceneView) dengan fallback 2D, dialog VN dengan 3 Penjaga orisinal | |
| Sketsa pengamatan, `ShakeDetector` + tombol, momen tangkap dengan kartu 3D | |
| Kamera `OBSERVE` + pemeriksaan foto di HP (OCR ML Kit, ketajaman, arah tepi), bonus +1 dadu, kartu foto ≤50 KB tanpa EXIF | |
| Album ala Pokédex (daftar kecamatan → grid #01–#44), Room v4 tahan force-stop | Mode live (Retrofit ke backend), katalog hasil survei |
| Backend FastAPI Demo + narator lokal opsional (belum dipanggil app) | |

Hasil Demo dihitung lokal dan hanya ada di build debug ([ADR-0001](docs/adr/0001-debug-demo-and-live-boundary.md)). Titik landmark berasal dari snapshot OpenStreetMap dan **belum disurvei**, jadi bukan petunjuk navigasi ([ADR-0003](docs/adr/0003-landmark-catalog-and-regions.md)).

## Mencoba di HP

1. Siapkan HP Android 8.0 (API 26) atau lebih baru. Aktifkan Developer options dan USB debugging, sambungkan kabel, lalu terima dialog sidik jari komputer.
2. Pasang APK debug dengan salah satu cara:
   - Tekan **Run** di Android Studio (lihat bawah).
   - Unduh artifact dari workflow *Android debug*, lalu pasang lewat `adb install -r app-debug.apk`.
3. Ketuk **Mulai menjelajah**, lalu ketuk satu landmark di peta (atau buka **Album**, pilih kecamatan, lalu ketuk landmark di grid).
4. Di lembar landmark, ketuk **Aktifkan lokasi** untuk GPS nyata, atau **Teleport · debug** untuk mensimulasikan dua bacaan.
5. Layar amplop terbuka dalam mode 2D: pengirim berdiri di adegan pixel. Untuk AR, nyalakan switch **AR** di kanan atas (butuh "Google Play Services for AR" dan izin kamera), arahkan kamera ke lantai, lalu ketuk lantai bertitik. Tombol kamera di tengah atas menyimpan screenshot ke `Pictures/Tilas`. Ketuk tombol bulat **Terima surat**.
6. Dialog muncul. Pilih jalur, ketuk **Potret jejak** (atau **Gunakan sketsa ini**), lalu kocok HP tiga kali atau ketuk **Lempar dadu**.
7. Ketuk **Tera cap & tangkap**. Kabut tersobek, kartu muncul dan bisa diputar. Kabut kecamatan itu tersibak dan kartunya masuk Album.

Kalau ingin mempertahankan koleksi, pasang versi baru sebagai update dengan signing key yang sama, jangan uninstall atau clear data. Tes instrumented menghapus database Demo, jadi jangan jalankan di HP yang menyimpan koleksi penting.

### Android Studio

Buka folder `android/` (yang berisi `settings.gradle.kts`). Atur Gradle JDK ke 21 di *Settings → Build Tools → Gradle*. Pasang Android SDK Platform 36 dan Build Tools 36.0.0. Pilih variant **debug**, lalu **Run**.

Jika `adb devices -l` menampilkan `unauthorized`, dialog izin di HP belum diterima. Di Windows mungkin perlu driver USB vendor.

## Build dan pengujian

```powershell
cd android
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest
```

Untuk menjalankan tes instrumented di emulator atau HP uji (dari root repo, Git Bash):

```bash
bash scripts/device_acceptance.sh
```

Backend:

```powershell
py -m pytest -c backend/pytest.ini backend/tests -q
```

Cara menjalankan server ada di [backend/README.md](backend/README.md).

Hasil aktual tercatat di [docs/test-results.md](docs/test-results.md). CI (`.github/workflows/`) menjalankan build, unit test, dan lint, serta tes backend. Device acceptance di emulator dijalankan manual atau saat push ke `main`. Emulator tidak menggantikan uji sensor di HP fisik.

## Dokumen

| Topik | Sumber tunggal |
|---|---|
| Lingkup, alur 6 fase, pembagian tim, milestone | [docs/BLUEPRINT.md](docs/BLUEPRINT.md) |
| Istilah dan pemetaan ke kode | [GLOSSARY.md](GLOSSARY.md) |
| Skema konten, Room, HTTP API | [docs/data-contract.md](docs/data-contract.md) |
| Lapisan Jelajah & Tangkap | [docs/design/exploration-and-capture.md](docs/design/exploration-and-capture.md) |
| Keputusan arsitektur | [docs/adr/](docs/adr/) |
| Arah visual, palet, aksesibilitas | [PRODUCT.md](PRODUCT.md) |
| Komponen gratis tanpa API key | [docs/free-stack.md](docs/free-stack.md) |
| Tiket kerja | [docs/tickets/](docs/tickets/) |
| Proposal akademik dan kajian HKI | [idea-id.md](idea-id.md) / [idea-en.md](idea-en.md) |

## Struktur repo

| Folder | Isi |
|---|---|
| `android/` | Aplikasi dan tesnya (satu modul) |
| `content/` | Konten yang dibundel ke APK dan dibaca backend ([content/README.md](content/README.md)) |
| `backend/` | FastAPI Demo dan tes kontrak |
| `art/` | Sumber aset, prompt, QA, dan [kredit](art/credits.csv) |
| `design/` | Wireframe FigCraft |
| `scripts/` | Normalisasi aset, smoke narator, device acceptance |
| `docs/` | Dokumen di atas |
