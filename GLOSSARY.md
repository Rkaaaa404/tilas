# Glossary — Kamus Domain & Pemetaan Kode Tilas

Dokumen ini adalah **Single Source of Truth (SSOT)** untuk kosakata domain permainan **Tilas · Kantor Pos Halimun**. Gunakan istilah Bahasa Indonesia di bawah ini untuk teks antarmuka (UI) dan dokumentasi, serta padanan identifier bahasa Inggrisnya di dalam kode Kotlin (`android/`) dan Backend (`backend/`).

---

## 1. Peran, Dunia, dan Cerita

| Istilah Game (UI / Cerita) | Identifier Kode / Data | Arti dalam Domain |
|---|---|---|
| **Tilas** | `id.tilas.demo` / `Tilas` | Nama utama permainan (dari bahasa Jawa: *bekas/jejak*, *napak tilas*). |
| **Kantor Pos Halimun** | — | Latar kerangka permainan edisi Surabaya: layanan pos penjaga ingatan kota yang surat-suratnya luntur karena kabut. |
| **Lelana** | *Player / User* (`senderAlias`) | Peran pemain sebagai pengembara/kurir yang mengantarkan surat ke tempat nyata dan memulihkan arsip ingatan kota. |
| **Sang Lupa & Halimun** | — | Antagonis abstrak: *Sang Lupa* menyebarkan *Halimun* (kabut lupa) yang melunturkan isi surat dan menahan prangko/cap pos. Tidak pernah berupa hantu, bangsa, atau suku nyata. |
| **Burung Pos** | `placeholder-postbird` (`sprite`) | Maskot pendamping pembawa suasana ringan/jenaka yang memandu Lelana membuka surat. |
| **Tokoh Sejarah / Legenda** | `Chapter.figure`, `Chapter.kind` (`"history"` \| `"legend"`) | Sosok pahlawan nasional (misal: *Bung Tomo*) atau tokoh legenda daerah (misal: *Sura dan Baya*) yang kisahnya dipulihkan melalui surat di lokasi terkait. |

---

## 2. Lokasi, Peta, dan Katalog

| Istilah Game (UI / Cerita) | Identifier Kode / Data | Arti dalam Domain |
|---|---|---|
| **Titik / Pos Tujuan** | `PlaceInfo`, `SurveyPlace`, `GeoPoint` | Lokasi fisik di dunia nyata (dari OpenStreetMap & survei lapangan) tempat sebuah surat dapat dibuka. |
| **Katalog Live** | `SurveyCatalog` (`content/places/surabaya-live.json`) | Daftar titik lokasi nyata di dalam batas administratif Kota Surabaya (termasuk area kampus ITS Sukolilo) yang telah lulus validasi survei lapangan (`publishedLive = true`). |
| **Mode Demo** | `mode = "demo"` (`content/fixtures/surabaya-demo.json`, `geofence-demo.json`) | Mode simulasi offline berlabel *Demo* (khusus build debug di `tilas-demo.db`, sesuai [ADR-0001](docs/adr/0001-debug-demo-and-live-boundary.md)) untuk pengujian dan presentasi di dalam ruangan. |
| **Pencocokan Nama / Alias** | `AliasMatcher.normalize()`, `AliasMatcher.match()` | Fungsi murni yang menormalisasi nama jalan/monumen OSM (menghapus tanda baca, awalan *Jalan/Jl./Monumen*, gelar) dan mencocokkannya dengan daftar alias titik tanpa ambiguitas. |
| **Gerbang Kedatangan (Geofence)** | `ArrivalGate`, `PositionFix`, `ArrivalStatus` | Aturan pembuka surat di foreground: membutuhkan **2 pembacaan GPS segar berurutan** di dalam radius titik (`radiusM`, default `50 m`) dengan akurasi `≤ 25 m`. |

---

## 3. Alur Pertemuan (6 Fase Pengiriman Surat)

Setiap pengiriman surat direpresentasikan oleh `EncounterEntity` (`Encounter`) yang bergerak maju melalui 6 nilai `enum class Phase`:

| Urutan & Fase (`Phase`) | Nama Tahap di UI | Arti & Aturan Transisi |
|---|---|---|
| 1. `Phase.MAP` | **Meja Pos / Peta** | Surat sudah diambil (`startEncounter`), tetapi pemain masih berjalan menuju radius titik tujuan. |
| 2. `Phase.ARRIVED` | **Tiba di Lokasi** | `ArrivalGate` telah memvalidasi 2 pembacaan lokasi di dalam radius. Status ini dikunci (*latched*) di Room sehingga surat siap dibuka (`openEnvelope`). |
| 3. `Phase.ENVELOPE` | **Amplop & Pertemuan AR/2D** | Amplop dibuka; sprite tokoh & Burung Pos tampil di lantai nyata (ARCore/SceneView atau mode 2D) bersama pengantar **Narator AI (Text-Only)**, dan pemain memilih salah satu jalur pengamatan (`choosePath`). *Rencana:* disajikan sebagai **Dialog VN** dengan Penjaga/Burung Pos ([§5](#5-jelajah--tangkap-landmark-rencana-belum-diimplementasikan)). |
| 4. `Phase.OBSERVE` | **Jejak Pengamatan** | Pemain mengamati objek nyata sesuai jalur yang dipilih menggunakan kamera (`CameraX`) atau memilih sketsa cadangan (`submitSketch` / `POST /encounter/observe`). |
| 5. `Phase.STAMP` | **Tera Cap (Stempel Pos)** |*(Menggantikan istilah lama "Duel Dadu / Duel Cap")* Pemain mengocok ponsel (`ShakeDetector`) atau mengetuk tombol untuk mengundi dadu 6 sisi penentu kelangkaan Cap Pos (`rollStamp`). |
| 6. `Phase.CARD` | **Kartu Pos Selesai** | Pemain menekan-tahan (*long-press haptic stamp*) untuk mengecap dan menyelesaikan surat (`resolveCard`). Menghasilkan `CardEntity` dua sisi di dalam **Album** dan opsional diunggah ke **Papan Arsip Bersama**. |

---

## 4. Pengamatan Kamera, Tera Cap, Kartu Pos, dan Arsip

| Istilah Game (UI / Cerita) | Identifier Kode / Data | Arti dalam Domain |
|---|---|---|
| **Jalur Pengamatan** | `PromptInfo` (`path`: `"aksara"`, `"pilar"`, `"arus"`, `"tepian"`) | Dua pilihan sudut pandang pengamatan pada setiap bab surat. Setiap jalur memberikan motif **Cap Pos** yang berbeda. |
| **Verifikasi On-Device** | `qualityTier`, `detectedSignal`, `diceBonus` (`0..1`) | Pemeriksaan foto secara lokal di HP (**0 token AI**): mengecek kecerahan & ketajaman (*anti-blur*), ditambah **ML Kit Text Recognition (OCR)** untuk jalur *Aksara* atau **Sobel Edge Density** untuk jalur *Bentuk*. Foto tajam & valid memberi **+1 bonus dadu**. |
| **Jejak Foto vs Jejak Sketsa** | `evidenceKind` (`"photo"` \| `"sketch"`) | Jenis bukti pengamatan yang tercatat di Kartu Pos. Keduanya sama-sama mengizinkan penyelesaian surat, namun hanya `photo` yang tajam yang memberikan bonus +1 dadu dan foto ber-watermark. |
| **Tera Cap & Kelangkaan Cap** | `GameRules.variant(roll)`, `stampVariant`, `rarityTier` | Hasil undian dadu (`1..6`, termasuk bonus +1 dari foto tajam, maks 6) yang menentukan bentuk dan *rarity* Cap Pos:<br/>• 🎲 **1–2 → Perunggu:** `"Terbalik + panah"`<br/>• 🎲 **3–4 → Perak:** `"Rapi"`<br/>• 🎲 **5–6 → Emas:** `"Sayap"` |
| **Kartu Pos** | `CardEntity` (`Card`) | Arsip dua sisi hasil pengiriman satu surat (Sisi Depan: foto ber-watermark/sketsa + lokasi + cap; Sisi Belakang: pengamatan, fakta sejarah/legenda, dan sumber). |
| **Watermark Kartu Pos Tilas** | `watermarkedCardImage` | Bingkai visual krem `#F4E8CE` + stempel merah `#A23A35` + teks identitas `TILAS · KANTOR POS HALIMUN` yang ditempelkan pada foto pengamatan yang telah dihapus EXIF-nya dan dikompresi (`≤ 50 KB`). |
| **Album** | `GameDao.observeCards()` | Koleksi permanen Kartu Pos dan Cap milik pemain yang tersimpan secara lokal di Room (`TilasDatabase`). *(Menggantikan istilah lama "Codex & Inventaris Pusaka")*. |
| **Papan Arsip Bersama** | `GET /places/{placeId}/archive` | Galeri publik per lokasi di server yang menampilkan Kartu Pos terkompresi ber-watermark yang ditinggalkan oleh Lelana-Lelana sebelumnya di titik tersebut. |

---

## 5. Jelajah & Tangkap Landmark (Demo, sudah berjalan)

Lihat [docs/design/exploration-and-capture.md](docs/design/exploration-and-capture.md) dan [ADR-0003](docs/adr/0003-landmark-catalog-and-regions.md). Identifier kode di bawah ada di `Landmarks.kt`, `Dialogue.kt`, `Content.kt` dan `ui/`.

| Istilah Game (UI / Cerita) | Identifier Kode / Data | Arti dalam Domain |
|---|---|---|
| **Landmark** | `Landmark`, `LandmarkCatalog` (`content/places/surabaya-landmarks.json`) | Bangunan atau tempat bersejarah publik di peta yang bisa ditangkap. Satu landmark = satu surat/encounter (`placeId`). Kategori (`LandmarkCategory`): `monumen`, `museum`, `gedung`, `jembatan`, `taman`, `kapal`. |
| **Wilayah / Kecamatan** | `Region`, `Regions`, `RegionProgress`, `Progress.of`, `kecamatanId` (`content/maps/surabaya-kecamatan.geojson`) | Unit koleksi peta: 31 kecamatan Kota Surabaya dari snapshot OSM `admin_level=6`. Setiap landmark masuk tepat satu kecamatan. |
| **Menu Wilayah** | `WilayahScreen` | Daftar kecamatan bergaya Pokédex: progres `x/y landmark`, sprite tertangkap, dan siluet yang belum. |
| **Tangkap (*Capture*)** | `CapturedCard` (`GameDao.observeCaptured`): kartu pos ada untuk `placeId` | Menyelesaikan loop surat di sebuah landmark. **Kartu Pos adalah bukti tangkap**; tidak ada flag status terpisah. |
| **Kabut Halimun (peta)** | lapisan `fog-fill`/`fog-edge` di `DioramaMap` (MapLibre, per kecamatan) | Lapisan abu-abu berkabut di atas kecamatan yang belum dijelajah. Tersibak saat landmark pertama di kecamatan itu tertangkap, lalu menipis sesuai progres. |
| **Penjaga** | `Landmark.keeperId`, `penjagaGrid`, `dialogue.speaker = "penjaga"` | Karakter pixel orisinal yang mempersonifikasikan sebuah landmark unggulan dan bercerita tentang sejarah tempatnya. Bukan tokoh nyata dan bukan tokoh religius. |
| **Dialog VN** | `DialogueGraph`, `DialogueRunner`, `DialogueScreen` (`content/dialogue/<dialogueId>.json`) | Dialog bergaya visual novel (potret, kotak nama, teks mesin ketik, pilihan) yang muncul otomatis saat `ArrivalGate` membuka landmark. Menggantikan layar amplop pada fase `ENVELOPE`. |
| **Kembaran Digital (*Digital Twin*)** | — (visi jangka panjang) | Rekonstruksi 3D landmark dari arsip foto multi-sudut beserta titik posisi pemotretan, untuk konservasi dan pengarsipan cagar budaya. Tidak dibangun semester ini. |

---

## 6. Istilah Lama yang Sudah Ditinggalkan (Jangan Dipakai Lagi)

| Istilah Lama (Usang) | Digantikan Oleh | Alasan Perubahan |
|---|---|---|
| *Sesaji / Tempa Pusaka via AI Vision* | **Jejak Pengamatan (`OBSERVE`) + Verifikasi On-Device** | Menghindari kesan mistis/gimik dan menghemat kuota token AI dengan memverifikasi foto di HP (OCR/Edge/Blur). |
| *Duel Dadu / Duel Cap* | **Tera Cap / Stempel Pos (`STAMP`)** | Tidak ada pertarungan menang/kalah; lemparan dadu menyibak kabut amplop dan menentukan tingkat kelangkaan (*rarity*) Cap Pos. |
| *Codex & Inventaris Pusaka* | **Album Kartu Pos & Koleksi Cap (`CardEntity`)** | Selaras dengan tema pengarsipan sejarah dan Kartu Pos dua sisi. |
