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
| **Burung Pos** | `Postbird` (`content/sprites/postbird.png`), `speaker = "burung-pos"` | Maskot pendamping pembawa suasana ringan/jenaka yang memandu Lelana membuka surat. |
| **Bab (template)** | `Chapter` (`id`, `kind`: `"history"` \| `"legend"` \| `"landmark"`) | Cerita dan dua jalur pengamatan yang dipakai bersama oleh beberapa landmark: `suara-tertinggal` (sejarah), `dua-bayang` (legenda Sura & Baya), `sudut-kota` (landmark sehari-hari, tanpa tokoh). |

---

## 2. Lokasi, Peta, dan Katalog

| Istilah Game (UI / Cerita) | Identifier Kode / Data | Arti dalam Domain |
|---|---|---|
| **Titik / Pos Tujuan** | `Landmark` (Demo), `SurveyPlace` (live), `GeoPoint` | Lokasi fisik di dunia nyata (dari OpenStreetMap & survei lapangan) tempat sebuah surat dapat dibuka. |
| **Katalog Live** | `SurveyCatalog` (`content/places/surabaya-live.json`) | Daftar titik lokasi nyata di dalam batas administratif Kota Surabaya (termasuk area kampus ITS Sukolilo) yang telah lulus validasi survei lapangan (`publishedLive = true`). |
| **Mode Demo** | `mode = "demo"` (`content/fixtures/surabaya-demo-v2.json`, `content/places/surabaya-landmarks.json`), Teleport debug | Mode berlabel *Demo* dengan hasil lokal (khusus build `debug` dan `demo` (`BuildConfig.DEMO`) di `tilas-demo.db`, sesuai [ADR-0001](docs/adr/0001-debug-demo-and-live-boundary.md) dan [ADR-0005](docs/adr/0005-optimized-demo-build.md)) untuk pengujian dan presentasi di dalam ruangan. |
| **Mode debug** | `GameViewModel.debugTools`, `DebugToggleTarget`, `BuildConfig.DEBUG_TOOLS_DEFAULT` | Alat debug Demo yang tersembunyi (Teleport, pembacaan sensor goyang). Ketuk tiga kali area kosong di tengah atas peta untuk menyalakan/mematikan; aktif bawaan di build `debug`, tersembunyi di build `demo`. Tidak ada di build live. |
| **Pencocokan Nama / Alias** | `AliasMatcher.normalize()`, `AliasMatcher.match()` | Fungsi murni yang menormalisasi nama jalan/monumen OSM (menghapus tanda baca, awalan *Jalan/Jl./Monumen*, gelar) dan mencocokkannya dengan daftar alias titik tanpa ambiguitas. |
| **Gerbang Bukti** | `EvidenceGate`, `EvidenceStatus` | Foto atau sketsa hanya bisa diambil dengan bacaan GPS segar (≤30 detik, akurasi ≤25 m) dalam radius + akurasi. Lokasinya disimpan di kartu ([ADR-0006](docs/adr/0006-evidence-at-location.md)). UI: "Kembali ke dekat lokasi untuk memotret". |
| **Gerbang Kedatangan (Geofence)** | `ArrivalGate`, `PositionFix`, `ArrivalStatus` | Aturan pembuka surat di foreground: membutuhkan **2 pembacaan GPS segar berurutan** di dalam radius titik (`radiusM`, default `50 m`) dengan akurasi `≤ 25 m`. |

---

## 3. Alur Pertemuan (6 Fase Pengiriman Surat)

Setiap surat (satu per landmark) direpresentasikan oleh `Encounter` (Room) yang bergerak maju melalui 6 nilai `enum class Phase`. Aksi repository: `arrive`, `openLetter`, `choose`, `useSketch`, `roll`, `resolve` (`GameRepository`).

| Urutan & Fase (`Phase`) | Nama Tahap di UI | Arti & Aturan Transisi |
|---|---|---|
| 1. `Phase.MAP` | **Meja Pos / Peta** | Pemain memilih landmark di peta dan masih berjalan menuju radiusnya. Encounter baru dibuat saat tiba. |
| 2. `Phase.ARRIVED` | **Tiba di Lokasi** | `ArrivalGate` telah memvalidasi 2 pembacaan lokasi di dalam radius. Status ini dikunci (*latched*) di Room (`arrive`) sehingga surat siap dibuka. |
| 3. `Phase.ENVELOPE` | **Amplop & Pertemuan AR/2D** | Layar amplop (`EnvelopeScene`) memanggil `openLetter`, lalu Penjaga atau Burung Pos berdiri di adegan pixel 2D (bawaan) atau, bila pemain menyalakan switch **AR**, di lantai nyata (ARCore lewat SceneView). Ketersediaan ARCore dan izin kamera baru dicek saat switch dinyalakan; bila gagal, switch kembali mati dengan catatan. Tombol kamera menyimpan screenshot adegan. **Terima surat** membuka **Dialog VN** ([§5](#5-jelajah--tangkap-landmark-demo-sudah-berjalan)) yang berakhir dengan pilihan jalur (`choose`). |
| 4. `Phase.OBSERVE` | **Jejak Pengamatan** | Pemain mengamati objek nyata sesuai jalur yang dipilih. Kamera `CameraX` (`CameraObserve`) diperiksa di HP oleh `PhotoCheck` lalu `usePhoto`; sketsa cadangan lewat `useSketch`. Mode live: `POST /encounter/observe`. |
| 5. `Phase.STAMP` | **Tera Cap (Stempel Pos)** | Pemain mengocok ponsel 3 kali terpisah (`ShakeDetector`) atau mengetuk tombol 3 kali untuk mengundi dadu 6 sisi penentu kelangkaan Cap Pos (`roll`). |
| 6. `Phase.CARD` | **Kartu Pos Selesai** | Pemain menera cap (`resolve`); landmark tertangkap. Menghasilkan `Postcard` dua sisi di dalam **Album**, opsional dibagikan ke **Papan Arsip Bersama**. Long-press haptic stamp direncanakan (M4). |

---

## 4. Pengamatan Kamera, Tera Cap, Kartu Pos, dan Arsip

| Istilah Game (UI / Cerita) | Identifier Kode / Data | Arti dalam Domain |
|---|---|---|
| **Jalur Pengamatan** | `Prompt` (`path`: `"aksara"`, `"pilar"`, `"arus"`, `"tepian"`) | Dua pilihan sudut pandang pengamatan pada setiap bab surat. Setiap jalur memberikan motif **Cap Pos** yang berbeda. |
| **Verifikasi On-Device** | `qualityTier`, `detectedSignal`, `diceBonus` (`0..1`) | Pemeriksaan foto secara lokal di HP (**0 token AI**): mengecek kecerahan & ketajaman (*anti-blur*), ditambah **ML Kit Text Recognition (OCR)** untuk jalur *Aksara* atau **Sobel Edge Density** untuk jalur *Bentuk*. Foto tajam & valid memberi **+1 bonus dadu**. |
| **Jejak Foto vs Jejak Sketsa** | `evidenceKind` (`"photo"` \| `"sketch"`) | Jenis bukti pengamatan yang tercatat di Kartu Pos. Keduanya sama-sama mengizinkan penyelesaian surat, namun hanya `photo` yang tajam yang memberikan bonus +1 dadu dan foto ber-watermark. |
| **Tera Cap & Kelangkaan Cap** | `GameRules.variant(roll)`, `stampVariant`, `rarityTier` | Hasil undian dadu (`1..6`, termasuk bonus +1 dari foto tajam, maks 6) yang menentukan bentuk dan *rarity* Cap Pos:<br/>• 🎲 **1–2 → Perunggu:** `"Terbalik + panah"`<br/>• 🎲 **3–4 → Perak:** `"Rapi"`<br/>• 🎲 **5–6 → Emas:** `"Sayap"`<br/>Nama varian adalah ID tersimpan. Gambarnya (`drawPostalStamp`) sama untuk semua tier: perangko bergerigi berisi sprite landmark, bingkai foil dan ★ sebanyak tier (1–3), plus cap tanggal TILAS. |
| **Kartu Pos** | `Postcard` | Arsip dua sisi hasil pengiriman satu surat (Sisi Depan: foto ber-watermark/sketsa + lokasi + cap; Sisi Belakang: pengamatan, fakta sejarah/legenda, dan sumber). |
| **Watermark Kartu Pos Tilas** | `renderCard` (`card/CardRenderer.kt`) | Bingkai kertas + cap + teks identitas `TILAS · KANTOR POS HALIMUN` yang ditempelkan pada foto pengamatan (atau sketsa) tanpa EXIF, dikompresi `≤ 50 KB`. |
| **Album** | `GameDao.observeCaptured()`, `AlbumScreen` | Koleksi permanen Kartu Pos dan Cap milik pemain yang tersimpan secara lokal di Room (`TilasDatabase`). *(Menggantikan istilah lama "Codex & Inventaris Pusaka")*. |
| **Papan Arsip Bersama** | `GET /places/{placeId}/archive` | Galeri publik per lokasi di server yang menampilkan Kartu Pos terkompresi ber-watermark yang ditinggalkan oleh Lelana-Lelana sebelumnya di titik tersebut. |

---

## 5. Jelajah & Tangkap Landmark (Demo, sudah berjalan)

Lihat [docs/design/exploration-and-capture.md](docs/design/exploration-and-capture.md) dan [ADR-0003](docs/adr/0003-landmark-catalog-and-regions.md). Identifier kode di bawah ada di `Landmarks.kt`, `Dialogue.kt`, `Content.kt` dan `ui/`.

| Istilah Game (UI / Cerita) | Identifier Kode / Data | Arti dalam Domain |
|---|---|---|
| **Landmark** | `Landmark`, `LandmarkCatalog` (`content/places/surabaya-landmarks.json`) | Bangunan, tempat bersejarah, atau tempat publik khas di peta yang bisa ditangkap. Satu landmark = satu surat/encounter (`placeId`). Kategori (`LandmarkCategory`): `monumen`, `museum`, `gedung`, `jembatan`, `taman`, `kapal`, `stasiun`, `stadion`, `pasar`, `air`, `menara`. Landmark biasa memakai bab netral `sudut-kota` (Jejak Sudut Kota). |
| **Wilayah / Kecamatan** | `Region`, `Regions`, `RegionProgress`, `Progress.of`, `kecamatanId` (`content/maps/surabaya-kecamatan.geojson`) | Unit koleksi peta: 31 kecamatan Kota Surabaya dari snapshot OSM `admin_level=6`. Setiap landmark masuk tepat satu kecamatan. |
| **Album** | `AlbumScreen`, `albumNumber` | Gabungan Menu Wilayah dan Album (3 Desember 2026), bergaya Pokédex: daftar kartu kecamatan dengan progres `x/y`; mengetuk satu kartu membuka satu grid bersambung #01–#44 (nomor = urutan katalog) dengan judul sebelum tiap kecamatan. Landmark tertangkap membuka kartu 3D-nya; yang belum tampil sebagai siluet `???` dan membawa ke peta. |
| **Terdaftar di Album** | tahap `Registered` di `CaptureScreen` | Layar setelah kabut tersibak: sprite landmark, nomor Album, dan tetangga sekecamatan. |
| **Tangkap (*Capture*)** | `CapturedCard` (`GameDao.observeCaptured`): kartu pos ada untuk `placeId` | Menyelesaikan loop surat di sebuah landmark. **Kartu Pos adalah bukti tangkap**; tidak ada flag status terpisah. |
| **Kemiringan peta** | `MapTilt.forZoom` | Kemiringan kamera peta ditentukan zoom: jauh 20° (2.5D), dekat 60° (3D). |
| **Kabut Halimun (peta)** | lapisan `fog-fill`/`fog-edge` di `DioramaMap` (MapLibre, per kecamatan) | Lapisan abu-abu berkabut di atas kecamatan yang belum dijelajah. Tersibak saat landmark pertama di kecamatan itu tertangkap, lalu menipis sesuai progres. |
| **Tanya Penjaga** | `AskRules`, `AskApi`, `AskState`, `worker/` (`POST /ask`) | Pertanyaan bebas pemain kepada pembicara landmark di Dialog VN (Penjaga atau Burung Pos), dijawab AI dengan Google Search dan rujukan. Maks. 3 per kunjungan; tidak memengaruhi hasil permainan ([ADR-0007](docs/adr/0007-tanya-penjaga-ai-worker.md)). |
| **Penjaga** | `Landmark.keeperId`, `KeeperPortrait`, `content/sprites/penjaga.png`, `dialogue.speaker = "penjaga"` | Roh orisinal sebuah landmark unggulan dalam wujud pria Surabaya berbeskap putih dan blangkon, yang bercerita tentang sejarah tempatnya. Bukan tokoh nyata dan bukan tokoh religius. |
| **Dialog VN** | `DialogueGraph`, `DialogueRunner`, `DialogueScreen` (`content/dialogue/<dialogueId>.json`) | Dialog bergaya visual novel (potret, kotak nama, teks mesin ketik, pilihan) yang muncul otomatis saat `ArrivalGate` membuka landmark. Menggantikan layar amplop pada fase `ENVELOPE`. |
| **Kembaran Digital (*Digital Twin*)** | — (visi jangka panjang) | Rekonstruksi 3D landmark dari arsip foto multi-sudut beserta titik posisi pemotretan, untuk konservasi dan pengarsipan cagar budaya. Tidak dibangun semester ini. |

---

## 6. Label UI untuk Pemain Baru

Istilah dunia tetap dipakai di cerita dan dialog (selalu disertai penjelasan, mis. "Halimun, kabut lupa yang menutupi kota"). Tombol dan label memakai kata sehari-hari:

| Istilah dunia / kode | Label UI |
| :--- | :--- |
| Halimun tersibak | **Kabut terangkat!** · Kec. X terbuka di peta |
| Jalur `aksara` / `pilar` / `arus` / `tepian` | **Tulisan atau prasasti / Papan nama atau penanda**, **Tiang, pilar, atau tugu**, **Ukiran atau pola melengkung**, **Seluruh landmark dari jauh** (cap *Sosok*; id jalur tetap `tepian` agar kartu lama aman) |
| Fase Dialog · Amati · Tera Cap · Tangkap | **Ngobrol · Foto · Kocok cap · Kartu** |
| Potret jejak / gunakan sketsa | **Ambil foto** / **Pakai sketsa saja** |
| Tera cap & tangkap | **Cap & simpan kartu** |
| Pengaturan (`AppSettings`) | Suara, Animasi (`motionOn()`), Getaran, Cara bermain (`HowToPlay`), Kredit & sumber, Reset progres |

## 7. Istilah Lama yang Sudah Ditinggalkan (Jangan Dipakai Lagi)

| Istilah Lama (Usang) | Digantikan Oleh | Alasan Perubahan |
|---|---|---|
| *Sesaji / Tempa Pusaka via AI Vision* | **Jejak Pengamatan (`OBSERVE`) + Verifikasi On-Device** | Menghindari kesan mistis/gimik dan menghemat kuota token AI dengan memverifikasi foto di HP (OCR/Edge/Blur). |
| *Duel Dadu / Duel Cap* | **Tera Cap / Stempel Pos (`STAMP`)** | Tidak ada pertarungan menang/kalah; lemparan dadu menyibak kabut amplop dan menentukan tingkat kelangkaan (*rarity*) Cap Pos. |
| *Codex & Inventaris Pusaka* | **Album Kartu Pos & Koleksi Cap (`Postcard`)** | Selaras dengan tema pengarsipan sejarah dan Kartu Pos dua sisi. |
