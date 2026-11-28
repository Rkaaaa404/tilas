# Tilas — Proposal Proyek Akhir Pemrograman Mobile

> English version: [idea-en.md](idea-en.md)
>
> **Judul topik:** *Tilas: Gim Petualangan Augmented Reality Berbasis Lokasi untuk Mengenalkan Pahlawan dan Legenda Nusantara melalui GPS, Kamera, Akselerometer, dan Narator AI.*
>
> Nama sebelumnya *Jelajah Nusantara*. Asal-usul nama dan catatan merek ada di [§13.3](#133-nama-dan-merek).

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

**Alur utama:**
1. **Buka peta** → titik-titik muncul di tempat nyata di sekitar pemain.
2. **Berjalan ke titik** → dalam radius ±30–50 meter, interaksi terbuka.
3. **Pertemuan AR** → tokoh pixel-art berdiri di lantai nyata melalui kamera, diselimuti kabut.
4. **Dialog AI + Tempa Bekal/Pusaka (kamera + AI Vision) + Duel Dadu (akselerometer) + QTE**.
5. **Hasil** → kabut terangkat, ingatan tentang tokoh itu pulih dan tersimpan di **Codex**, dan pemain mendapat pusaka.

## 5. Fitur Utama

### 5.1 Peta & GPS — "Titik Ingatan"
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

### 5.2 Narator AI
- Saat pemain tiba, AI bercerita **berdasarkan tempat nyata tersebut** dan tokoh yang terkait dengannya, secara singkat dan ringan. Contoh: *"Kabut di Jalan Pattimura makin tebal. Dari kejauhan, sosok berikat kepala merah tampak lupa mengapa ia berdiri di sana..."*
- AI memerankan tokoh berdasarkan **lembar referensi** (asal daerah, masa, fakta penting, sumber). Pemain bisa membujuk, memberi sesaji, atau menantang.
- **Hasil pertemuan dihitung oleh server** (statistik dan lemparan dadu). AI hanya menarasikan, sehingga tidak bisa "dibujuk" untuk memberi kemenangan.
- AI mengingat pilihan dan sekutu pemain sehingga cerita berlanjut antar-pertemuan. Bagian ini dikembangkan dari proyek kami sebelumnya, [NarpatiQuest](https://github.com/Rkaaaa404/NarpatiQuest).

### 5.3 Akselerometer — "Dadu Takdir"
Duel melawan makhluk kabut memakai **dadu yang dilempar dengan mengocok ponsel**.

1. Muncul ajakan *"Kocok dadu!"* dan dadu di layar mulai bergetar.
2. Aplikasi membaca **akselerometer** (`TYPE_LINEAR_ACCELERATION` / `TYPE_ACCELEROMETER`). Kocokan terhitung bila percepatan melewati ambang minimal 3 kali dalam ±1 detik. Berjalan atau satu kali benturan tidak terhitung.
3. Saat kocokan berhenti, aplikasi mengirim "dadu dilempar" ke server. **Server menentukan angkanya**, lalu animasi dadu berhenti di angka itu disertai getaran.
4. Kekuatan kocokan hanya memengaruhi animasi dan suara, tidak memengaruhi hasil.
5. **Cadangan:** tombol "ketuk untuk melempar" demi aksesibilitas dan untuk perangkat tanpa sensor.

### 5.4 AR — "Mata Ingatan"
- Tokoh tampil sebagai **sprite 2D pixel-art** yang berdiri di lantai nyata melalui ARCore, dengan bayangan di bawahnya agar terlihat benar-benar berdiri di sana (lihat §7.1).
- **QTE di AR:** saat duel, serangan makhluk kabut dan sigil bercahaya muncul di sekitar tokoh, lalu pemain mengetuknya dalam batas waktu. Skornya menambah bonus pada hasil dadu.
- **Pusaka di AR:** benda pusaka muncul di tanah dan diambil dengan mendekat lalu mengetuknya.

### 5.5 Kamera + Verifikasi On-Device & Arsip Bersama — "Jejak Pengamatan Kartu Pos"
- Di setiap titik cerita, pemain memilih sudut pandang pengamatan (misalnya **Jalur Aksara/Kata** untuk memotret tulisan/prasasti/plang nama, atau **Jalur Bentuk/Pilar/Arus** untuk memotret siluet monumen/bangunan/tepian air).
- **Verifikasi dilakukan langsung di perangkat (*on-device*, 0 token AI):** aplikasi memeriksa kualitas foto (kecerahan, ketajaman/anti-blur) serta kesesuaian objek menggunakan **On-Device OCR (ML Kit Text Recognition)** untuk jalur aksara dan **analisis kepadatan kontur/tepi (*edge density*)** untuk jalur bentuk. Pendekatan ini instan, gratis, tidak bergantung pada dataset bangunan langka, dan menghemat kuota token AI sepenuhnya untuk narasi & dialog teks.
- Foto yang tajam dan sesuai jalur memberikan **bonus +1 pada lemparan dadu** (meningkatkan peluang mendapat *Cap Sayap Emas*).
- Foto yang lulus otomatis dihapus metadata EXIF-nya, dikompresi (`≤50 KB`), dan dibingkai dengan **Watermark Kartu Pos Tilas** (lengkap dengan cap hasil dadu), lalu dapat dibagikan ke **Papan Arsip Bersama** di titik lokasi tersebut agar pemain lain dapat melihat galeri jejak kartu pos yang ditinggalkan Lelana sebelumnya.

### 5.6 Koleksi & Progres
- **Codex:** 15–20 tokoh, masing-masing dengan sprite pixel, asal daerah, kisah singkat, sumber, dan **tempat nyata** tempat pemain bertemu dengannya.
- **Inventaris pusaka:** item yang memengaruhi peluang duel.
- Level dan statistik pemain.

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
[Aplikasi Android] ──HTTPS──> [Backend] ──> [Layanan AI (teks + vision)]
  Peta, GPS, AR,                  │
  kamera, akselerometer,          └──> [Database: tempat OSM, tabel pahlawan, progres pemain]
  data lokal
```

| Komponen | Teknologi |
|---|---|
| Aplikasi mobile | Kotlin + Jetpack Compose (Android native) |
| AR | ARCore melalui SceneView |
| Peta | MapLibre / osmdroid dengan peta berbasis OpenStreetMap |
| Lokasi & geofence | Fused Location Provider |
| Kamera | Kamera sesi AR / CameraX |
| Akselerometer | `SensorManager` Android (deteksi kocokan) |
| Jaringan & data lokal | Retrofit, Room |
| Backend | FastAPI / Supabase / Firebase Functions |
| AI | Model bahasa yang mendukung gambar (vision), dengan keluaran JSON terstruktur |
| Pixel art | Aseprite / LibreSprite / Piskel (sprite sheet PNG) |

**Catatan keamanan:** kunci API AI disimpan di backend, tidak pernah di dalam aplikasi.

### 7.1 Pixel art di AR: cara kerjanya
AR tidak harus memakai model 3D. Kami memakai **sprite 2D di dalam adegan 3D**:

1. **Bidang datar:** setiap tokoh berupa bidang persegi dengan tekstur sprite PNG transparan, ditambatkan pada lantai yang terdeteksi.
2. **Pixel tetap tajam:** atur filter tekstur ke **nearest-neighbor** agar pixel art tidak buram saat kamera mendekat.
3. **Animasi:** pakai *sprite sheet* (4–8 frame untuk diam, menyerang, dan terkena serangan), lalu ganti frame dengan menggeser UV offset tekstur (animasi *flipbook*).
4. **Arah hadap:** *billboarding*, sehingga sprite selalu menghadap kamera dan hanya berputar pada sumbu vertikal agar tokoh tidak terlihat miring.
5. **Bayangan:** bidang kedua yang gelap dan semi-transparan, rebah di lantai di bawah kaki tokoh.
6. **Opsi "semi-pixel":** sprite digambar pada resolusi 64–128 px, ditambah pencahayaan lembut dan partikel (kabut, percikan).

**Keunggulan dibanding 3D:** produksi aset jauh lebih cepat, ukuran APK lebih kecil, gaya visual konsisten di peta, UI, dan AR, serta mode cadangan 2D (kamera tanpa ARCore) bisa memakai aset yang sama persis.

## 8. Lingkup Produk Minimum (MVP)
1. Peta dengan posisi pemain dan titik Kisah Pahlawan/Legenda/Pusaka di tempat nyata, termasuk pencocokan nama pahlawan.
2. Pertemuan AR dengan 3–5 tokoh pixel-art (minimal 2 pahlawan dan 1 legenda) dan dialog narator AI.
3. Duel Dadu dengan deteksi kocokan (akselerometer) dan lemparan dari server.
4. Tempa Bekal/Pusaka melalui kamera yang dinilai AI Vision (memberi bonus duel) serta QTE di AR.
5. Codex dan inventaris yang tersimpan permanen.
6. Mode simulasi lokasi untuk demo di dalam ruangan.

**Pengembangan lanjutan (bila waktu cukup):** penambahan tokoh, tokoh khusus per daerah, animasi pusaka di AR, papan peringkat.

## 9. Pembagian Tugas (Tim 3–4 Orang)
| Peran | Tanggung jawab |
|---|---|
| Anggota 1 | Peta, GPS, geofence, pengolahan data OSM dan pencocokan nama pahlawan |
| Anggota 2 | Adegan AR: bidang sprite, animasi flipbook, QTE, pengambilan pusaka |
| Anggota 3 | Backend: narator AI, penghitung hasil pertemuan dan dadu, penilaian Sesaji, lembar referensi tokoh |
| Anggota 4 | Duel Dadu (akselerometer), Codex dan inventaris, pixel art, mode demo |

## 10. Rencana Kerja (±4 Minggu)
| Minggu | Target |
|---|---|
| 1 | Penyiapan proyek, cek dukungan ARCore di ponsel tim, ekstraksi data tempat + tabel pahlawan, peta + GPS dasar, panduan gaya visual + sprite pertama |
| 2 | Adegan AR dengan satu tokoh sprite, narator AI di backend, geofence, prototipe deteksi kocokan |
| 3 | QTE, Duel Dadu dari awal sampai akhir, Sesaji kamera + AI vision, Codex dan inventaris, sprite lainnya |
| 4 | Integrasi, mode demo, pengujian lapangan, perbaikan, persiapan presentasi |

## 11. Rencana Pengujian
- **Uji data:** data tempat di kota kampus termuat, kategorinya sesuai jenis titik, dan pencocokan nama pahlawan berhasil pada nama jalan nyata (termasuk variasi ejaan).
- **Uji lapangan:** berjalan ke titik nyata di sekitar kampus, menyelesaikan pertemuan, dan memastikan Codex tersimpan.
- **Uji AR:** deteksi lantai, penempatan dan ketajaman sprite, QTE, dan pengambilan gambar Sesaji di setiap ponsel tim.
- **Uji sensor:** kalibrasi ambang kocokan di setiap ponsel tim. Berjalan atau memasukkan ponsel ke saku tidak boleh terhitung sebagai lemparan. Tombol cadangan ketuk harus berfungsi.
- **Uji keadilan:** hasil dadu selalu berasal dari server dan tidak bisa diubah oleh aplikasi.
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
