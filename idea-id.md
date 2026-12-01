# Tilas — Proposal Proyek Akhir Pemrograman Mobile

> English version: [idea-en.md](idea-en.md) · Blueprint Produksi (SSOT): [docs/BLUEPRINT.md](docs/BLUEPRINT.md) · Kamus Domain: [GLOSSARY.md](GLOSSARY.md)
>
> **Judul topik:** *Tilas: Gim Petualangan Augmented Reality Berbasis Lokasi untuk Mengenalkan Pahlawan dan Legenda Nusantara melalui GPS, Kamera, Akselerometer, dan Narator AI.*
>
> Nama sebelumnya *Jelajah Nusantara*. Asal-usul nama dan catatan merek ada di [§13.3](#133-nama-dan-merek). Implementasi produksi edisi Surabaya memakai kerangka **Tilas · Kantor Pos Halimun** ([docs/BLUEPRINT.md](docs/BLUEPRINT.md)).

## 1. Ringkasan
**Tilas** adalah gim petualangan berbasis lokasi untuk Android dengan gaya **pixel-art**. Ceritanya: *Sang Lupa* menyebarkan *Halimun* (kabut lupa) yang menghapus ingatan tentang **pahlawan dan legenda daerah Indonesia** dari tempat-tempat yang terkait dengan mereka. Pemain berperan sebagai **Lelana** (pengembara penjaga ingatan) yang berjalan ke tempat-tempat nyata di sekitarnya untuk:
- bertemu pahlawan dan tokoh legenda berupa **sprite 2D pixel-art yang berdiri di Augmented Reality (AR)**,
- berbincang dengan mereka lewat cerita yang dinarasikan **AI (text generation)**,
- **mengamati dan memotret jejak nyata di lokasi dengan kamera** (diverifikasi secara *on-device* lewat OCR dan analisis ketajaman/kontur gambar agar hemat token AI, lalu dikompresi dan diberi *watermark* Kartu Pos Tilas untuk **Papan Arsip Bersama**),
- **mengocok ponsel untuk melempar dadu** (akselerometer) dan mengecap kartu pos (*haptic stamp*) dengan tingkat kelangkaan (*rarity*) cap.

Mekanik GPS andalannya: **hampir setiap kota di Indonesia punya jalan dan monumen yang memakai nama pahlawan nasional** (Jalan Diponegoro, Jalan Sudirman, Monumen Pattimura, dan seterusnya). Gim ini mengubah nama-nama itu menjadi titik cerita.

Nuansanya **semi-jenaka dengan sedikit ketegangan**. Maskot pendamping membawa humor, sedangkan makhluk kabut membawa ketegangan. Tidak ada hantu dan tidak ada unsur horor.

Aplikasi ini memakai **tiga sensor perangkat yang langsung menggerakkan permainan: GPS, kamera, dan akselerometer**, ditambah peta, AR, dan AI.

## 2. Latar Belakang dan Urgensi

### 2.1 Syarat mata kuliah
Tugas akhir meminta aplikasi nyata yang memanfaatkan **GPS dan peta** serta **minimal tiga sensor**, dengan nilai tambah untuk **kamera dan AI**.

### 2.2 Masyarakat mengenal ceritanya, tetapi jarang mendatangi tempatnya
Angka resmi dari *Statistik Sosial Budaya 2024* BPS (Susenas MSBP 2024, penduduk berumur 5 tahun ke atas) [[1]](#referensi):

| Indikator (BPS 2024) | Semua umur 5+ | Pemuda 16–30 |
|---|---|---|
| Mengetahui dongeng atau cerita rakyat Indonesia | **79,36%** | **88,63%** |
| Menonton pertunjukan atau pameran seni dalam 3 bulan terakhir (langsung atau tidak langsung) | **75,46%** | **81,77%** |
| Menonton secara langsung | 47,56% | 52,33% |
| **Mengunjungi tempat peninggalan sejarah/warisan budaya dalam setahun terakhir** | **15,59%** | **18,24%** |
| Terlibat sebagai pelaku atau pendukung pertunjukan dalam 3 bulan terakhir | 3,47% | — |

Total yang menonton adalah 100% dikurangi 24,54% yang tidak pernah menonton (pemuda: 18,22%). Beberapa media menulis 75,64%, dan itu salah ketik.

Yang ditunjukkan data ini:
- **Penonton dan keakraban sudah ada.** Hampir 9 dari 10 pemuda sudah mengenal cerita rakyat, dan 8 dari 10 menikmati pertunjukan seni.
- **Format modern lebih diminati.** Seni musik/suara (52,55%) dan film (50,74%) paling banyak ditonton [[1]](#referensi). Teater/pewayangan (8,69%) dan pertunjukan tradisional seperti reog atau kuda lumping (20,32%) jauh tertinggal [[2]](#referensi).
- **Celahnya ada pada kunjungan fisik.** Hanya **15,59%** yang mengunjungi tempat peninggalan sejarah dalam setahun, dan hanya 18,24% di kalangan pemuda. Dalam paparan tingkat nasional, BPS juga menyebut wisata budaya baru sekitar **13,19%** dari total wisata komersial, masih di bawah wisata alam [[3]](#referensi).

**Intinya:** masyarakat tidak perlu diajari bahwa budayanya ada. Mereka butuh alasan untuk **datang ke tempatnya**, dalam format yang sudah mereka sukai (mobile dan interaktif). Gim berbasis lokasi menjawab hal itu.

### 2.3 Orang Indonesia bermain di ponsel, tetapi kebanyakan gim asing
- Pasar gim Indonesia bernilai sekitar **Rp30 triliun**, terbesar di Asia Tenggara dan peringkat ke-15 dunia. Namun hanya sekitar **2,5%** yang dinikmati pengembang lokal (Asosiasi Game Indonesia/AGI, akhir 2025) [[4]](#referensi). White paper Agate (2025) menyebut **99,5%** pangsa pasar dikuasai pengembang asing [[5]](#referensi).
- Pasarnya **mengutamakan mobile**: laporan riset pasar memperkirakan sekitar 150 juta pemain, dengan mobile menyumbang kira-kira tiga perempat pendapatan [[6]](#referensi) [[7]](#referensi).
- Penetrasi internet mencapai **80,66%** (229 juta jiwa) pada 2025, dan **87,8% di kalangan Gen Z** [[8]](#referensi).

### 2.4 Gim berbasis lokasi sudah terbukti, dengan konten asing
- Pokémon GO diperkirakan meraup **US$520 juta** dari pembelian dalam aplikasi pada 2024. Pada 2025, divisi gim Niantic dijual ke Scopely senilai **US$3,5 miliar** [[9]](#referensi).
- Belum ada gim berbasis lokasi berskala besar yang berakar pada sejarah atau legenda Indonesia.

### 2.5 Pelajaran sejarah di sekolah belum mencakup semua tokoh
Penelitian tentang pendidikan sejarah menemukan bahwa **tidak semua pahlawan nasional dimuat dalam buku teks sekolah** [[10]](#referensi). Akibatnya, banyak pahlawan yang namanya dipakai untuk jalan di sekitar kita nyaris tidak dikenal warganya. Gim ini mengisi celah itu dengan menempatkan kisah setiap pahlawan di jalan atau monumen yang memakai namanya.

> Catatan: kami **tidak menemukan survei nasional** yang menunjukkan "Gen Z tidak kenal pahlawannya", dan sejarawan mengingatkan agar tidak menggeneralisasi seperti itu [[11]](#referensi). Proposal ini tidak membuat klaim tersebut.

## 3. Tujuan
1. Membangun aplikasi Android yang berfungsi penuh dengan GPS dan peta sebagai inti permainan.
2. Memakai minimal **tiga sensor (GPS, kamera, akselerometer)** yang masing-masing mengubah hasil permainan.
3. Meningkatkan kunjungan ke tempat bersejarah dan keakraban dengan pahlawan serta legenda Indonesia, sebagai langkah menuju produk yang bisa dirilis dan didaftarkan Hak Kekayaan Intelektual (HKI).

## 4. Konsep Permainan

**Premis:** *Sang Lupa* menyebarkan *Halimun*. Di mana pun halimun itu menyentuh, ingatan tentang pahlawan dan legenda yang terkait dengan tempat itu memudar. Jalan bernama "Jalan Diponegoro" tinggal nama tanpa cerita. Pemain, sang **Lelana**, menyibak halimun dan memulihkan ingatan itu, dipandu seorang maskot pendamping.

**Nuansa dan tokoh:**
| Unsur | Contoh | Kesan |
|---|---|---|
| **Pahlawan** (tokoh sejarah, sekutu utama) | Diponegoro, Cut Nyak Dhien, Pattimura, Gajah Mada, Sultan Hasanuddin, Kartini, Ki Hajar Dewantara | Hormat dan menginspirasi |
| **Tokoh Legenda** (variasi) | Timun Mas, Sangkuriang, Roro Jonggrang, Lutung Kasarung, Malin Kundang | Magis dan penuh petualangan |
| **Halimun** (antagonis) | Makhluk halimun, anak buah *Sang Lupa* | Sedikit menyeramkan, tanpa unsur sadis atau hantu |
| **Pendamping** | Maskot (desain menyusul) | Penyegar suasana |

**Alur utama (Edisi Produksi *Kantor Pos Halimun* — lihat [docs/BLUEPRINT.md](docs/BLUEPRINT.md)):**
1. **Buka peta (`MAP`)** → titik-titik surat muncul di tempat nyata di sekitar pemain.
2. **Berjalan ke titik (`ARRIVED`)** → dalam radius ±50 meter (2 pembacaan GPS akurat melalui `ArrivalGate`), amplop surat terbuka.
3. **Pertemuan AR (`ENVELOPE`)** → tokoh pixel-art dan maskot Burung Pos berdiri di lantai nyata melalui kamera, disertai pengantar **Narator AI (Text-Only)**.
4. **Pengamatan Kamera (`OBSERVE`) + Tera Cap (`STAMP`)** → memotret objek nyata sesuai jalur pengamatan (diverifikasi *on-device* lewat OCR/ketajaman untuk bonus +1 dadu, lalu dikompresi & diberi watermark Kartu Pos Tilas) dan mengocok ponsel (akselerometer) untuk mengundi kelangkaan Cap Pos.
5. **Kartu Pos & Arsip (`CARD`)** → pemain mengecap kartu (*long-press haptic stamp*), menyimpan **Kartu Pos** dua sisi ke dalam **Album**, dan membagikannya ke **Papan Arsip Bersama** lokasi tersebut.

**Lapisan jelajah & tangkap (Demo berjalan sejak 1 Desember 2026, lihat [docs/design/exploration-and-capture.md](docs/design/exploration-and-capture.md)):** alur di atas dibungkus menjadi penjelajah peta bergaya *Pokémon GO*.
- Peta kota menjadi beranda dan tertutup **Kabut Halimun** per kecamatan.
- Setiap **landmark** bersejarah adalah satu surat. Tiba di landmark memicu **dialog bergaya visual novel** dengan Burung Pos atau **Penjaga** (karakter orisinal yang mempersonifikasikan tempat itu).
- Menyelesaikan kartu pos berarti **menangkap** landmark tersebut: kabut kecamatannya tersibak dan bangunan pixel-art berwarna muncul di peta, sehingga kota yang sudah dijelajahi terlihat makin hidup.
- Menu **Wilayah** merekap koleksi per kecamatan (31 kecamatan di Surabaya), seperti Pokédex wilayah.

## 5. Fitur Utama

### 5.1 Peta & GPS — "Titik Ingatan"
> **Catatan cakupan:** build produksi Edisi Surabaya hanya memakai **titik terkurasi yang sudah disurvei** (`SurveyCatalog`) untuk 2 bab, dengan `AliasMatcher` untuk mencocokkan nama tempat. Pembuatan titik otomatis dari nama pahlawan di kota mana pun, titik *Pusaka*, dan titik *filler* di bawah adalah visi jangka panjang dan **pengembangan lanjutan**, bukan bagian dari build proyek akhir ([docs/BLUEPRINT.md](docs/BLUEPRINT.md)).

Titik permainan ditempatkan di **tempat nyata dari data OpenStreetMap**:

| Jenis titik | Lokasi nyata | Isi |
|---|---|---|
| **Kisah Pahlawan** | Jalan, monumen, museum yang **memakai nama pahlawan**, serta gedung kampus/sekolah/perpustakaan (*archetype fallback*) | Bab cerita pahlawan tersebut |
| **Legenda** | Danau, gunung, pantai, sungai, taman | Tokoh legenda daerah |
| **Pusaka** | Pasar, toko, warung, kantin | Benda pusaka / item |

- **Pencocokan nama pahlawan:** aplikasi membaca nama tempat dari OSM, membuang awalan/gelar seperti "Jalan", "Monumen", "Dr.", "Ir.", lalu mencocokkannya dengan tabel pahlawan (termasuk variasi ejaan seperti *Dipanegara* atau *Cut Nyak Dien*, serta penanda peristiwa seperti *Sepuluh Nopember* → pahlawan Pertempuran Surabaya). Setiap kota langsung punya konten cerita tanpa perlu menempatkan titik secara manual.
- **Pemetaan konteks tempat (*archetype fallback*):** di lingkungan seperti bagian dalam kampus yang jalan-jalannya tidak memakai nama pahlawan, gedung pendidikan/perpustakaan (`amenity=university|library`, `building=university`) dipetakan ke pahlawan pemikir/pendidikan atau pahlawan lokal, sehingga area kampus tetap kaya titik permainan.
- Interaksi hanya terbuka bila pemain benar-benar berada di dekat titik (*geofence*).
- Bila suatu area tetap minim data tempat, aplikasi menambahkan titik buatan (*filler*) agar tetap bisa dimainkan.

### 5.2 Narator AI (Text-Only, Hemat Token)
- Saat pemain tiba dan membuka amplop surat, AI bercerita **berdasarkan tempat nyata tersebut** dan tokoh yang terkait dengannya, secara singkat dan ringan. Contoh: *"Kabut di sekitar Tugu Pahlawan makin tebal. Burung pos mematuk kolom penerima surat yang luntur..."*
- AI memerankan narator/tokoh berdasarkan **lembar referensi** (asal daerah, masa, fakta penting, sumber) serta memberikan catatan arsip singkat dari sinyal pengamatan pemain.
- **Penggunaan AI difokuskan murni pada generasi teks (narasi & catatan arsip)** tanpa mengirim foto ke LLM Vision agar kuota token sangat hemat dan respons cepat.
- **Angka dadu dan penyelesaian pertemuan dihitung oleh server** (dengan mode demo offline khusus build debug sesuai [ADR-0001](docs/adr/0001-debug-demo-and-live-boundary.md)). AI hanya menarasikan, sehingga tidak bisa dimanipulasi untuk mengubah hasil.

### 5.3 Akselerometer — "Tera Cap" (Stempel Pos & Dadu Kelangkaan)
Tahap penyegelan surat (**Tera Cap** / `Phase.STAMP`) memakai **undian dadu 6 sisi yang dipicu dengan mengocok ponsel** untuk menyibak kabut *Halimun* dari amplop:

1. Muncul ajakan *"Kocok untuk Tera Cap!"* saat layar fase cap siap.
2. Aplikasi membaca **akselerometer** (`TYPE_LINEAR_ACCELERATION` / `TYPE_ACCELEROMETER` dengan filter gravitasi). Kocokan terhitung bila percepatan mencapai minimal **3 puncak `≥ 14 m/s²`** (dipisahkan lembah `< 7 m/s²` dan jarak antarpuncak `≥ 180 ms`) dalam jendela **1,2 detik** (`ShakeDetector.kt`). Berjalan biasa atau satu kali benturan tidak terhitung.
3. Saat kocokan terdeteksi, sensor langsung dinonaktifkan (*disarm* agar idempoten) dan aplikasi meminta angka dadu (`1..6`, ditambah bonus +1 bila foto pengamatan tajam). Angka ini menentukan **tingkat kelangkaan (*rarity*) Cap Pos**:
   - **1–2 (Perunggu):** *Cap Terbalik + panah*
   - **3–4 (Perak):** *Cap Rapi*
   - **5–6 (Emas):** *Cap Sayap*
4. Kekuatan kocokan hanya memengaruhi animasi/getaran, tidak memengaruhi angka.
5. **Cadangan:** tombol *"Lempar dadu"* demi aksesibilitas dan untuk perangkat tanpa sensor.

### 5.4 AR — "Mata Ingatan"
- Tokoh dan maskot Burung Pos tampil sebagai **sprite 2D pixel-art** yang berdiri di lantai nyata melalui ARCore/SceneView, dengan bidang bayangan elips di bawahnya agar terlihat benar-benar berdiri di sana (lihat §7.1).
- Tersedia **mode cadangan 2D** menggunakan aset sprite yang sama persis bila perangkat tidak mendukung ARCore atau bidang lantai sulit terdeteksi.

### 5.5 Kamera + Verifikasi On-Device & Arsip Bersama — "Jejak Pengamatan Kartu Pos"
- Di setiap titik cerita, pemain memilih sudut pandang pengamatan (misalnya **Jalur Aksara/Kata** untuk memotret tulisan/prasasti/plang nama, atau **Jalur Bentuk/Pilar/Arus** untuk memotret siluet monumen/bangunan/tepian air).
- **Verifikasi dilakukan langsung di perangkat (*on-device*, 0 token AI):** aplikasi memeriksa kualitas foto (kecerahan, ketajaman/anti-blur) serta kesesuaian objek menggunakan **On-Device OCR (ML Kit Text Recognition)** untuk jalur aksara dan **analisis kepadatan kontur/tepi (*edge density*)** untuk jalur bentuk. Pendekatan ini instan, gratis, tidak bergantung pada dataset bangunan langka, dan menghemat kuota token AI sepenuhnya untuk narasi & dialog teks.
- Foto yang tajam dan sesuai jalur memberikan **bonus +1 pada lemparan dadu** (meningkatkan peluang mendapat *Cap Sayap Emas*).
- Foto yang lulus otomatis dihapus metadata EXIF-nya. Setelah undian cap, aplikasi merender gambar kartu pos akhir (foto + **Watermark Kartu Pos Tilas** + cap hasil dadu) yang dikompresi `≤50 KB`, lalu dapat dibagikan ke **Papan Arsip Bersama** di titik lokasi tersebut agar pemain lain dapat melihat galeri jejak kartu pos yang ditinggalkan Lelana sebelumnya.

### 5.6 Koleksi Kartu Pos, Album & Papan Arsip Bersama
- **Kartu Pos 2 Sisi & Haptic Stamp:** Pemain menekan-tahan (*long-press*) area prangko untuk mengecap kartu pos dengan getaran *haptic feedback* dan dapat membalik kartu (Sisi Depan: foto ber-watermark/sketsa, lokasi, dan *rarity* cap; Sisi Belakang: pengamatan, fakta sejarah/legenda, dan sumber).
- **Album Lokal (Room):** Menyimpan koleksi Kartu Pos dan variasi Cap Pos secara permanen di perangkat (tahan *force-stop* / restart).
- **Papan Arsip Bersama:** Galeri daring per lokasi (`GET /places/{placeId}/archive`) tempat pemain melihat kartu pos terkompresi (`≤ 50 KB`) ber-watermark Tilas milik Lelana lain.

## 6. Analisis Celah: Karya Sejenis

| Kategori | Contoh | Yang belum ada |
|---|---|---|
| Gim berbasis lokasi global | Pokémon GO, Monster Hunter Now, Pikmin Bloom (Scopely, dulu Niantic) [[9]](#referensi) | Konten asing, tidak ada sejarah Indonesia |
| Gim cerita rakyat Indonesia | DreadOut, Pamali, Dread Eye, Kejora [[12]](#referensi) [[13]](#referensi) | Hampir semuanya **horor** dan dimainkan di PC atau konsol di rumah |
| Gim budaya/wayang | *Wayang Tarung* [[14]](#referensi), gim aksi-petualangan wayang (skripsi UGM, 2025) [[15]](#referensi) | Tidak berbasis lokasi, sebagian besar prototipe riset |
| Aplikasi AR lokasi cagar budaya | Tur cagar budaya Surabaya, Pura Taman Ayun, Prambanan [[16]](#referensi) | Informasi atau pemandu wisata, tanpa cerita atau alur permainan |

**Celahnya:** kami belum menemukan gim rilis yang menggabungkan **(1) permainan berbasis lokasi yang mengaitkan pahlawan dengan jalan dan monumen bernama mereka + (2) legenda daerah di tempat-tempat alam + (3) narasi AI yang menyesuaikan tempat + (4) nuansa jenaka tanpa horor**. Sebelum mengklaim kebaruan di presentasi akhir, cari langsung di Play Store.

## 7. Arsitektur & Teknologi

```
[Aplikasi Android] ──HTTPS──> [Backend (FastAPI)] ──> [Layanan AI (Text-Only LLM)]
  Peta OSM (MapLibre), GPS,      │
  AR/2D, CameraX + On-Device     └──> [Database & Papan Arsip Bersama:
  OCR/Edge + Watermark,                katalog tempat, progres, kartu pos <=50KB]
  Akselerometer, Room DB
```

| Komponen | Teknologi |
|---|---|
| Aplikasi mobile | Kotlin + Jetpack Compose (Android native) |
| AR & Fallback 2D | ARCore melalui SceneView + mode kanvas 2D *nearest-neighbor* |
| Peta | MapLibre Native dengan peta berbasis OpenStreetMap |
| Lokasi & geofence | Android `LocationManager` (GPS/network) + `ArrivalGate` |
| Kamera & Verifikasi Foto | CameraX + On-Device OCR (Google ML Kit Text Recognition) + analisis ketajaman/tepi piksel + kompresi & Watermark Kartu Pos |
| Akselerometer | `SensorManager` Android (`ShakeDetector` 3 puncak) |
| Jaringan & data lokal | Retrofit, Room (`TilasDatabase`) |
| Backend | FastAPI |
| AI | Model bahasa teks (Text-Only LLM untuk narasi & catatan arsip) dengan keluaran JSON terstruktur |
| Pixel art | Aseprite / LibreSprite / Piskel (sprite sheet PNG) |

**Catatan keamanan:** kunci API AI disimpan di backend, tidak pernah di dalam aplikasi. Foto diverifikasi di perangkat (*on-device*) dan foto yang diunggah ke Papan Arsip Bersama sudah dihapus EXIF-nya, dikompresi `≤ 50 KB`, serta diberi watermark Tilas.

### 7.1 Pixel art di AR: cara kerjanya
AR tidak harus memakai model 3D. Kami memakai **sprite 2D di dalam adegan 3D**:

1. **Bidang datar:** setiap tokoh berupa bidang persegi dengan tekstur sprite PNG transparan, ditambatkan pada lantai yang terdeteksi.
2. **Pixel tetap tajam:** atur filter tekstur ke **nearest-neighbor** agar pixel art tidak buram saat kamera mendekat.
3. **Animasi:** pakai *sprite sheet* (2 frame diam + 1 frame reaksi per tokoh, 3 frame untuk Burung Pos), lalu ganti frame dengan menggeser UV offset tekstur (animasi *flipbook*).
4. **Arah hadap:** *billboarding*, sehingga sprite selalu menghadap kamera dan hanya berputar pada sumbu vertikal agar tokoh tidak terlihat miring.
5. **Bayangan:** bidang kedua yang gelap dan semi-transparan, rebah di lantai di bawah kaki tokoh.
6. **Opsi "semi-pixel":** sprite digambar pada resolusi 64–128 px, ditambah pencahayaan lembut dan partikel (kabut, percikan).

**Keunggulan dibanding 3D:** produksi aset jauh lebih cepat, ukuran APK lebih kecil, gaya visual konsisten di peta, UI, dan AR, serta mode cadangan 2D (kamera tanpa ARCore) bisa memakai aset yang sama persis.

## 8. Lingkup Produk Minimum (MVP — lihat [docs/BLUEPRINT.md](docs/BLUEPRINT.md))
1. Peta MapLibre OSM dengan posisi pemain, katalog titik Surabaya/ITS (`SurveyCatalog`), dan pencocokan nama/alias (`AliasMatcher`).
2. Pertemuan AR/2D untuk 2 bab surat Surabaya (**Bung Tomo** & **Sura–Baya**) bersama maskot Burung Pos dan dialog narator AI (Text-Only).
3. Pengamatan kamera (`CameraX`) yang diverifikasi *on-device* (ML Kit OCR untuk jalur *Aksara*, analisis kontur/tepi untuk jalur *Bentuk*, plus cek ketajaman/kecerahan) yang memberi bonus +1 dadu, lengkap dengan kompresi `≤ 50 KB`, penghapusan EXIF, watermark Kartu Pos Tilas, serta fallback sketsa.
4. **Tera Cap** dengan deteksi kocokan akselerometer (`ShakeDetector`), undian tingkat kelangkaan (*rarity*) Cap Pos (*Perunggu / Perak / Emas*), dan *long-press haptic stamp*.
5. **Kartu Pos** 2 sisi yang tersimpan permanen di **Album** lokal (Room) serta galeri **Papan Arsip Bersama** di backend.
6. Mode simulasi lokasi berlabel Demo (`tilas-demo.db`) untuk pengujian dan demo di dalam ruangan.

**Pengembangan lanjutan (bila waktu cukup):** penambahan bab surat/tokoh daerah lain, efek animasi tambahan di AR.

## 9. Pembagian Tugas (Disesuaikan untuk Tim 2 Orang di [docs/BLUEPRINT.md](docs/BLUEPRINT.md))
| Peran | Tanggung jawab |
|---|---|
| **Anggota A: Rayka** (Perangkat, Kamera & AR) | Room schema v2, layar pengamatan `CameraX` + verifikasi *on-device* (OCR/Edge/Blur), adegan ARCore/SceneView (sprite billboard + bayangan) & fallback 2D, *long-press haptic stamp*, kartu 2 sisi, Album, panorama, survei lapangan, uji kocokan/GPS/AR di perangkat |
| **Anggota B: Ardhan** (Backend, Konten & Visual) | Server FastAPI (`/encounter/*`, `/places/{id}/archive`), Text-Only AI Narrator, klien Retrofit & galeri Papan Arsip Bersama, renderer gambar kartu pos (bingkai + watermark + cap), seluruh pixel art (sprite tokoh, cap, bingkai kartu, sketsa), konten Surabaya/ITS, data katalog & audit sumber |

Kedua anggota hanya bertemu di empat sambungan yang disepakati (interface jaringan, manifest sprite sheet, fungsi renderer kartu pos, schema konten). Rinciannya di [docs/BLUEPRINT.md §7](docs/BLUEPRINT.md).

## 10. Rencana Kerja
M1 (alur Demo offline) dan M2 (peta OSM, gerbang GPS, deteksi kocokan) sudah selesai. Sisa rencana:

| Minggu | Target |
|---|---|
| 1 | Bekukan empat sambungan, Room schema v2, fungsi verifikasi on-device, kerangka FastAPI + deployment demo, pilih hosting & penyedia AI |
| 2 | Pengamatan CameraX + OCR, endpoint backend + narator AI, adegan AR Bab 1, survei lapangan; Bab 1 berjalan live dari awal sampai akhir |
| 3 | Renderer kartu pos, haptic stamp, Album, klien Retrofit, galeri Papan Arsip Bersama, konten & sprite Bab 2, terbitkan katalog live |
| 4 | Panorama, aset cap, uji perangkat di lapangan, moderasi arsip, pindai APK untuk kunci API |
| 5 | Cadangan: polish, laporan uji, video demo, rilis APK |

## 11. Rencana Pengujian
- **Uji data:** katalog terkurasi Surabaya/ITS lolos validasi `SurveyCatalog` (metadata survei, di dalam batas kota, alias tidak ambigu), dan `AliasMatcher` mencocokkan nama OSM nyata (termasuk variasi ejaan).
- **Uji lapangan:** berjalan ke titik nyata di Surabaya/ITS, menyelesaikan pertemuan, dan memastikan kartu pos tersimpan di Album serta tampil di Papan Arsip Bersama.
- **Uji AR:** deteksi lantai, penempatan dan ketajaman sprite, fallback 2D, dan sesi AR melepas kamera sebelum foto pengamatan di setiap ponsel tim.
- **Uji kamera:** foto gelap/blur ditolak, foto tajam mendapat bonus +1, dan kartu pos yang dibagikan berukuran `≤ 50 KB` tanpa EXIF.
- **Uji sensor:** kalibrasi ambang kocokan di setiap ponsel tim. Berjalan atau memasukkan ponsel ke saku tidak boleh terhitung sebagai lemparan. Tombol cadangan ketuk harus berfungsi.
- **Uji keadilan:** hasil dadu live selalu berasal dari server dan tidak bisa diubah oleh aplikasi. Pada mode live tanpa koneksi, aplikasi menunggu di fase cap alih-alih mengundi lokal ([ADR-0002](docs/adr/0002-live-outcomes-require-network.md)). Bonus foto +1 dilaporkan HP dan dibatasi server.
- **Uji demo:** mode simulasi lokasi di dalam ruangan dan cerita cadangan saat layanan AI gagal.
- **Uji keamanan:** memastikan tidak ada kunci API di dalam file APK.

## 12. Risiko & Mitigasi
| Risiko | Mitigasi |
|---|---|
| Ponsel tidak mendukung ARCore | Dicek di minggu 1; tersedia mode kamera 2D dengan sprite yang sama |
| Layanan AI lambat atau gagal saat demo | Narasi cadangan yang sudah disiapkan |
| Demo di dalam kelas (tanpa berjalan) | Mode simulasi lokasi |
| Server data peta publik lambat | Data tempat diunduh sekali dan disimpan di backend sendiri |
| Kocokan salah terbaca | Ambang + jumlah puncak minimum, diuji di tiap ponsel; cadangan tombol ketuk |
| Penggambaran pahlawan kurang hormat atau tidak akurat | Lembar referensi bersumber untuk setiap tokoh, batasan AI, nuansa jenaka dibawa oleh pendamping (bukan oleh pahlawan), tinjauan dosen sebelum rilis |
| Tokoh sensitif | Tokoh agama dan tokoh yang kontroversial secara sejarah tidak dipakai; antagonis bersifat abstrak, tidak pernah berupa bangsa atau suku |

## 13. Dampak dan Hak Kekayaan Intelektual (HKI)

### 13.1 Dampak yang diharapkan
- Mengubah keakraban yang sudah ada (79% mengenal cerita rakyat) menjadi **kunjungan nyata** ke tempat bersejarah (saat ini 15,59%).
- Mengenalkan sosok di balik nama jalan yang dilewati warga setiap hari.
- Gim lokal berbasis budaya, di pasar yang 97,5% pendapatannya mengalir ke pengembang asing.
- **Visi jangka panjang: kembaran digital (*digital twin*) cagar budaya.** Setiap tangkapan landmark menghasilkan foto dari sudut yang berbeda-beda, lengkap dengan titik posisi pemain saat memotret. Bila dikumpulkan dari banyak pemain, arsip foto multi-sudut ini dapat direkonstruksi menjadi model 3D bangunan bersejarah (fotogrametri). Hasilnya berpotensi membantu pemerintah atau kementerian dalam konservasi dan pengarsipan cagar budaya, sehingga bangunan dan landmark bersejarah "diabadikan" di dunia digital. Rekonstruksi 3D tidak dibangun dalam proyek akhir ini; realisasinya memerlukan persetujuan pemain, kebijakan privasi foto (tanpa wajah), dan kerja sama dengan pemegang data cagar budaya.

### 13.2 Apa yang bisa didaftarkan
| Objek | Jalur | Catatan |
|---|---|---|
| Kode sumber aplikasi | **Hak cipta: program komputer** melalui e-Hak Cipta DJKI (hakcipta.dgip.go.id) | Unggah cover, program, dan manual penggunaan |
| Gim secara keseluruhan | **Hak cipta: permainan video** | Termasuk dalam 19 jenis ciptaan pada Pasal 40 ayat (1) UU 28/2014 |
| Sprite pixel, ilustrasi, naskah | Hak cipta: karya seni atau tulisan | Desain dan penggambaran kami milik kami |
| Nama dan logo | **Merek** (permohonan terpisah, berbayar) | Lihat §13.3 |

- **Biaya:** akhir Oktober 2026 pemerintah mengumumkan **tarif Rp0** untuk pencatatan 19 jenis ciptaan, termasuk program komputer dan permainan video [[17]](#referensi). Sumber berbeda soal tanggal mulai berlakunya, jadi cek dgip.go.id sebelum mengajukan. Tarif gratis ini hanya untuk hak cipta, bukan merek.
- Banyak kampus punya **Sentra HKI** yang membantu mahasiswa mengajukan permohonan. Tanyakan ke fakultas.
- **Batasan:** hak cipta melindungi *ekspresi* (kode, gambar, tulisan), bukan *ide* atau mekanik permainan.
- **Tokoh sejarah vs. cerita rakyat:**
  - Tokoh sejarah adalah orang nyata, bukan ekspresi budaya tradisional. Penggambaran dan cerita kami tentang mereka adalah karya kami, tetapi harus akurat dan hormat.
  - **Cerita rakyat dan legenda adalah ekspresi budaya tradisional** yang hak ciptanya **dipegang oleh negara** (Pasal 38 UU 28/2014). Penggunaannya wajib memperhatikan nilai-nilai yang hidup dalam masyarakat pengembannya [[18]](#referensi). Kami bisa memiliki gambar dan penceritaan ulang buatan kami, tetapi tidak ceritanya itu sendiri.

### 13.3 Nama dan merek
Nama sebelumnya, "Jelajah Nusantara", terlalu umum (banyak dipakai program TV dan kampanye pariwisata) sehingga sulit didaftarkan sebagai merek. Nama barunya memakai kata-kata lama:

| Nama | Asal dan arti | Peran |
|---|---|---|
| **Tilas** | Jawa: *bekas, jejak*. Dari *napak tilas*, menyusuri jejak sejarah | Nama utama gim |
| **Halimun** | Kata lama Sunda/Melayu untuk *kabut*; di sini kabut lupa yang disebarkan *Sang Lupa* | Antagonis (sebelumnya *Kabut Lupa*) |
| **Lelana** | Jawa: *pengembara* | Peran pemain (sebelumnya *Penjaga Ingatan*) |

**Sebelum mendaftar:** cocokkan arti kata ke KBBI dan kamus Jawa Kuna (Zoetmulder), lalu cek ketersediaan merek "Tilas" di PDKI (pdki-indonesia.dgip.go.id). Cadangan bila sudah dipakai: *Eling*, *Dwipantara*, *Babad Halimun*.

---

## Referensi
1. BPS, *Statistik Sosial Budaya 2024* (Susenas MSBP 2024; rilis 28 Mei 2025), Bab 5 "Partisipasi pada Kebudayaan": Tabel 5.1, Tabel 5.12, Subbab 5.1, 5.2, 5.8. https://www.bps.go.id/id/publication/2025/05/28/1b5cdf50f49c754c3b581bd2/statistik-sosial-budaya-2024.html
2. GoodStats, "Pertunjukan Musik Jadi Pertunjukan Favorit Warga Indonesia" (2025), mengutip Gambar 5.1 BPS (rincian jenis seni). https://data.goodstats.id/statistic/pertunjukan-musik-jadi-pertunjukan-favorit-warga-indonesia-RZlTi
3. detikNews, "Kemenbud Gandeng BPS Perkuat Pemajuan Kebudayaan Berbasis Data" (April 2026), paparan BPS "Kebudayaan dalam Data Statistik". https://news.detik.com/berita/d-8433683/kemenbud-gandeng-bps-perkuat-pemajuan-kebudayaan-berbasis-data
4. detikInet, "Duit Industri Game RI Rp 30 Triliun, tapi 97,5% Lari ke Luar Negeri" (2025). https://inet.detik.com/law-and-policy/d-7923644/duit-industri-game-ri-rp-30-triliun-tapi-97-5-lari-ke-luar-negeri
5. Bisnis.com, "99,5% Pangsa Pasar Gim Indonesia Dikuasai Pengembang Asing" (2025). https://teknologi.bisnis.com/read/20250925/84/1914731/995-pangsa-pasar-gim-indonesia-dikuasai-pengembang-asing-pemain-lokal-gigit-jari
6. Ken Research, Indonesia Video Game Market (2025). https://www.kenresearch.com/indonesia-video-game-market
7. Antom, Indonesia Gaming Payment Trends Report (2025). https://knowledge.antom.com/indonesia-gaming-payment-trends-report-mobile-only-nation-community-driven-play-and-a-new-generation-of-paying-gamers
8. Bisnis.com, "Data APJII: Pengguna Internet di Indonesia Tembus 229,43 Juta Orang pada 2025"; GoodStats, Penetrasi Internet Menurut Generasi 2025. https://teknologi.bisnis.com/read/20250806/101/1899997/data-apjii-pengguna-internet-di-indonesia-tembus-22943-juta-orang-pada-2025 · https://data.goodstats.id/statistic/penetrasi-internet-indonesia-menurut-generasi-2025-milenial-dan-gen-z-terdepan-jw8fn
9. TechCrunch, "Pokémon Go maker Niantic is selling its games division to Scopely for $3.5B" (2025); The Hollywood Reporter (2025). https://techcrunch.com/2025/03/12/pokemon-go-maker-niantic-is-selling-its-games-division-to-scopely-for-3-5b · https://www.hollywoodreporter.com/business/digital/pokemon-go-studio-niantic-sold-scopely-1236161480/
10. Indonesian Journal of History Education (Unnes), "Students' Knowledge and Perceptions of Heroic Values in History Education". https://journal.unnes.ac.id/journals/ijhe/article/view/9934
11. NU Online, "Sejarawan: Jangan Generalisir Gen Z sebagai Golongan yang Tidak Kenal para Pahlawan". https://www.nu.or.id/nasional/sejarawan-jangan-generalisir-gen-z-sebagai-golongan-yang-tidak-kenal-para-pahlawan-96FYY
12. Kemenparekraf, "Top 10 Indonesian Horror Games". https://kemenparekraf.go.id/en/articles/top-10-indonesian-horror-games-that-are-exciting-and-thrilled
13. Good News From Indonesia, "5 Game Horor Karya Anak Bangsa" (2025). https://www.goodnewsfromindonesia.id/2025/08/15/5-game-horor-karya-anak-bangsa-yang-mengguncang-dunia-gaming
14. Journal of Games, Game Art and Gamification (Binus), *Wayang Tarung* (2021). https://journal.binus.ac.id/index.php/jggag/article/download/7922/4367/42803
15. Repositori ETD UGM, skripsi gim aksi-petualangan wayang (2025). https://etd.repository.ugm.ac.id/home/detail_pencarian_downloadfiles/1499610
16. Inform (Unitomo), "Tourism Guide Application for Heritage Sites in Surabaya Based on AR and GPS Gamification". https://ejournal.unitomo.ac.id/index.php/inform/article/view/8317
17. IDX Channel, "Kemenkum Gratiskan 19 Jenis Layanan Hak Cipta" (2026); DDTCNews (2026). https://www.idxchannel.com/news/kemenkum-gratiskan-19-jenis-layanan-hak-cipta-ini-rinciannya/all · https://news.ddtc.co.id/berita/nasional/1823601/kemenkum-gratiskan-19-jenis-hak-cipta-begini-strategi-jaga-pnbp
18. UU No. 28 Tahun 2014 tentang Hak Cipta, Pasal 38 dan Pasal 40; jurnal IUS QUIA IUSTUM (UII) tentang ekspresi budaya tradisional. https://jdih.kemenkeu.go.id/download/0751e9af-b7ce-4d05-87e0-6bd95b373ea7/28TAHUN2014UU.pdf · https://journal.uii.ac.id/IUSTUM/article/download/7630/6648/13919

---

## Lampiran: Ide Awal
Tiga ide awal hasil diskusi tim. Proposal di atas menggabungkan ide 1 dan 2.

1. An AI narrated text based RPG Game (like my past project, or you could take a different path or twist: https://github.com/Rkaaaa404/NarpatiQuest) with quick time event utilizing AR and lootboxes or items being scattered in real world map
2. A Pokémon Go-like game, but the twist is that the characters and the mechanism will use Indonesian culture or Nusantara culture as a base.
3. An interactive web GIS app that utilizes point of interest data to clusterize and make visualization or analysis of each area or kecamatan in Indonesia and then adds an agentic AI feature to help the user pick a point of interest area to go to (or even do real-time analysis using the data and manipulating the backend)
