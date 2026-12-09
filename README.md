<p align="center">
  <img src="docs/readme/hero.png" alt="Tilas · Kantor Pos Halimun: Burung Pos di samping deretan landmark Surabaya yang mulai tertutup kabut" width="100%">
</p>

<p align="center">
  <b>Game penjelajahan Surabaya berbasis lokasi untuk Android.</b><br>
  Kotlin · Jetpack Compose · MapLibre · CameraX · ARCore · Room<br>
  Proyek akhir Pemrograman Mobile · <a href="https://github.com/Rkaaaa404/tilas">github.com/Rkaaaa404/tilas</a>
</p>

---

## Masalah

Banyak bangunan ikonik dan landmark Surabaya perlahan memudar dari ingatan sehari-hari. Warga dan pendatang sering melintasinya tanpa tahu sejarah atau cerita di baliknya. Dalam fiksi Tilas, lupa massal ini hadir sebagai **Halimun**, kabut pelupa yang ditiupkan oleh *Sang Lupa* untuk menutupi kota.

## Solusi

Tilas mengubah penjelajahan kota menjadi cara merawat sejarahnya. Di game Android berbasis lokasi ini, kamu berperan sebagai **Lelana** yang berjalan langsung mendatangi landmark nyata di Surabaya. Di tiap tempat, kamu menyimak kisahnya, mengamati satu detail sungguhan, lalu menyimpan kartu pos sebagai bukti bahwa tempat itu masih diingat. Setelah landmark pertama di sebuah kecamatan tertangkap, kamu meniup mikrofon untuk menyibak kabut kecamatan itu.

## Cara bermain

Satu perjalanan membawa pulang satu kartu pos lewat enam langkah singkat:

1. Pilih satu dari 44 landmark di 31 kecamatan pada peta diorama kertas Surabaya lalu berjalan ke sana; GPS memastikan kamu benar-benar tiba.
2. Surat terbuka di adegan amplop (2D dengan opsi AR). Ketuk **Terima surat**, lalu **Burung Pos** atau **Penjaga** menyerahkan amplop pixel dan dialog visual novel dimulai.
3. Sebelum memilih tugas, kamu bisa memakai **Tanya Penjaga** (opsional) untuk mengajukan pertanyaan bebas; jawabannya disusun Gemini dengan Google Search, tampil satu kalimat per halaman, maksimal tiga pertanyaan per kunjungan.
4. Pilih jalur pengamatan: **Aksara** (foto plakat, papan nama, atau tulisan) atau **Sosok** (foto keseluruhan landmark). HP hanya memeriksa apakah foto cukup terang dan tajam, kalau tidak ambil ulang; sketsa hanya tersedia di mode debug.
5. Di tahap **Tera Cap**, kocok HP tiga kali (atau ketuk tombolnya) untuk melempar dadu enam sisi: 1–2 **Perunggu**, 3–4 **Perak**, dan 5–6 **Emas**.
6. Landmark tertangkap sebagai **Kartu Pos** dua sisi (foto di depan, cerita dan catatanmu di belakang) lalu tersimpan ke **Album**.

Setelah kartu pertama di sebuah kecamatan, **tiup mikrofon** untuk mengusir Halimun dari kecamatan itu (atau ketuk **Kibas kabut** 4 kali). HP hanya membaca kerasnya suara; tidak ada yang direkam.

<p align="center">
  <img src="docs/readme/stamps.png" alt="Enam cap pos Tilas dalam tiga tier: Perunggu, Perak, dan Emas" width="100%">
</p>

<p align="center">
  <img src="docs/readme/card-front.png" alt="Sisi depan kartu pos #15 Monumen Titik Nol ITS dengan sketsa papan nama" width="49%">
  <img src="docs/readme/card-back.png" alt="Sisi belakang kartu pos #15 dengan cerita, catatan, dan cap pos" width="49%">
</p>
<p align="center"><sub>Kartu #15 dari HP uji memakai sketsa (mode debug); baris koordinat dikosongkan untuk README.</sub></p>

<img src="docs/readme/burung-pos.gif" alt="Burung Pos, maskot pixel art Tilas" width="120" align="right">

Di sepanjang permainan, kamu ditemani Burung Pos yang menjadi maskot sekaligus ikon aplikasi, sementara tiga landmark unggulan memiliki Penjaga, roh penjaga orisinal berbentuk pria Surabaya berbeskap putih, berblangkon, dan berjarik (bukan tokoh nyata). Lawan dalam cerita dibuat abstrak (*Sang Lupa* dan *Halimun*) agar fokus tetap pada ingatan kota.

<br clear="right">

Album menyusun koleksimu sebagai buku per kecamatan bermotif pixel khas tiap wilayah hingga grid #01–#44. Di peta maupun Album, landmark yang belum tertangkap tetap tampil sebagai siluet batu sampai kamu membawa pulang kartu posnya.

<p align="center">
  <img src="docs/readme/album.png" alt="Layar Album: daftar kecamatan dengan motif pixel khas wilayah" width="260">
</p>

## Di balik layar (untuk developer)

Beberapa aturan menjaga permainan tetap adil, aman, dan bisa dimainkan di HP apa pun:

- **Dadu adil.** Undian 1–6 tidak bisa dipengaruhi pemain; cek foto dan kekuatan kocokan tidak pernah mengubah hasilnya.
- **Tanpa rahasia di APK.** Kunci Gemini hanya ada di Cloudflare Worker (`worker/`). AI hanya menulis teks, tidak pernah menyentuh dadu atau kartu.
- **Foto tetap privat.** Foto dikodekan ulang tanpa EXIF dan hanya tinggal di HP.
- **Empat sensor bermakna, selalu ada cadangan.** GPS, kamera, akselerometer, dan mikrofon mengubah status permainan; cadangannya mode 2D, tombol ketuk, dan Kibas kabut (sketsa hanya di mode debug).
- **Teruji.** Logika murni (`GameRules`, `PhotoCheck`, `ArrivalGate`, `EvidenceGate`, `ShakeDetector`, `BlowDetector`) punya unit test; sensor, kamera, dan AR diuji di HP fisik.

| Lapisan | Teknologi |
|---|---|
| UI | Kotlin, Jetpack Compose, Material 3, Fraunces |
| Peta | MapLibre Android 13.7.1, tile OpenFreeMap, GeoJSON 31 kecamatan OpenStreetMap |
| Data lokal | Room 2.7.2 (skema v6) di `tilas-demo.db` |
| Kamera & cek foto | CameraX 1.4.2, `PhotoCheck` (pencahayaan + buram, tanpa library) |
| AR | ARCore lewat SceneView 2.3.3, fallback 2D |
| Sensor | `LocationManager` GPS + jaringan (`ArrivalGate`, `EvidenceGate`), akselerometer (`ShakeDetector`), mikrofon (`BlowDetector`, hanya kerasnya suara) |
| AI | Gemini + Grounding with Google Search lewat Cloudflare Worker (TypeScript, Wrangler) |
| Backend | FastAPI (Demo) dengan tes kontrak |
| Target | Android 8.0 (API 26) sampai API 36 |

Build `debug` dan build `demo` teroptimasi adalah bentuk akhir Tilas: seluruh alur di atas berjalan langsung di keduanya dengan penyimpanan Room, sementara backend FastAPI di repo ini menjadi acuan lokal yang diuji lewat tes kontrak.

## Mencoba di HP

Kamu bisa langsung mencoba seluruh alur Tilas di HP Android tanpa perlu menyiapkan server:

1. Siapkan HP Android 8.0+ dengan *USB debugging* aktif, lalu sambungkan ke komputer.
2. Pasang APK lewat tombol **Run** di Android Studio, atau unduh artifact CI `tilas-debug-apk` dan jalankan `adb install -r app-debug.apk`.
3. Ketuk **Mulai menjelajah**, lalu pilih landmark di peta (atau buka lewat Album).
4. Ketuk **Aktifkan lokasi** untuk GPS sungguhan, atau **Teleport · debug** di build `debug`. Mode debug dinyalakan atau dimatikan dengan tiga ketukan di tengah atas peta, dan tersembunyi secara bawaan di build `demo`.
5. Ketuk **Buka surat** (pil **AR** di kanan atas butuh *Google Play Services for AR*), lalu ketuk **Terima surat**.
6. Ikuti dialognya, ambil foto (sketsa hanya di mode debug), lalu kocok HP tiga kali atau ketuk **Lempar dadu**.
7. Ketuk **Cap & simpan kartu** untuk menyimpan kartu pos ke Album.

Perhatian: `OfflineJourneyTest` menghapus database Demo, jadi jangan jalankan suite tes instrumented penuh di HP yang menyimpan koleksi penting.

Untuk menjalankan dari Android Studio, buka folder `android/`, atur Gradle JDK ke 21, pasang Android SDK Platform 36, pilih variant `debug`, lalu tekan Run.

## Build dan pengujian

Gunakan perintah berikut untuk membangun APK dan memverifikasi seluruh komponen dari terminal:

```powershell
cd android
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest
.\gradlew.bat assembleDemo
```

Tes di HP fisik dijalankan dari root repo dengan `bash scripts/device_acceptance.sh`, tes backend dengan `py -m pytest -c backend/pytest.ini backend/tests -q` (detail di [backend/README.md](backend/README.md)), dan tes Worker dengan `npm test` di folder `worker/` (detail di [worker/README.md](worker/README.md)). CI menjalankan build, lint, unit test, tes backend, dan tes Worker di setiap pull request serta push ke `main`; tes di HP fisik tetap dijalankan manual.

## Struktur repo

Berikut peta singkat letak kode, konten, dan aset di repositori ini:

| Folder | Isi |
|---|---|
| `android/` | Aplikasi Android dan tesnya |
| `content/` | Data landmark, kecamatan, dialog, dan sprite ([content/README.md](content/README.md)) |
| `backend/` | FastAPI Demo dan tes kontrak ([backend/README.md](backend/README.md)) |
| `worker/` | Cloudflare Worker Tanya Penjaga dan tesnya ([worker/README.md](worker/README.md)) |
| `art/` | Sumber aset, QA, dan [kredit](art/credits.csv) |
| `scripts/` | Skrip pembuat sprite, audio, masker peta, dan uji perangkat |
| `docs/` | Gambar untuk README |

## Kredit

- Peta OpenFreeMap · OpenMapTiles
- © kontributor [OpenStreetMap](https://www.openstreetmap.org/copyright) (ODbL)
- Tim Tilas

Huruf judul memakai Fraunces (SIL Open Font License, [art/Fraunces-OFL.txt](art/Fraunces-OFL.txt)). Asal setiap aset lainnya, termasuk ilustrasi yang dibuat dengan bantuan AI, tercatat di [art/credits.csv](art/credits.csv).
