# Tilas · Kantor Pos Halimun — Blueprint Produksi (SSOT)

> **Status:** Single Source of Truth (SSOT) untuk produksi aplikasi Android & Backend, cakupan kerja tim **2 pengembang (Edisi Surabaya)**. Status milestone ada di §7; hasil uji aktual di [test-results.md](test-results.md).
>
> - Kamus istilah domain & pemetaan kode: [../GLOSSARY.md](../GLOSSARY.md)
> - Kontrak skema JSON, Room DB, dan HTTP API: [data-contract.md](data-contract.md)
> - Aturan tetap proyek & agen: [../.claude/skills/tilas/SKILL.md](../.claude/skills/tilas/SKILL.md)
> - Proposal akademik & latar belakang riset: [../idea-id.md](../idea-id.md) / [../idea-en.md](../idea-en.md)

---

## 1. Apa yang Dibangun

*Sang Lupa* menyebarkan *Halimun* (kabut lupa) yang melunturkan surat-surat pembawa ingatan sejarah dan legenda kota. Pemain berperan sebagai **Lelana** (kurir pengembara Kantor Pos Halimun), ditemani maskot **Burung Pos**, yang berjalan ke landmark nyata di Surabaya untuk memulihkan surat-surat yang luntur. Setiap landmark memakai satu dari tiga **bab template**:
1. **Sejarah (*Suara yang Tertinggal*)**: tema perjuangan 10 November Surabaya.
2. **Legenda (*Dua Bayang di Satu Kota*)**: legenda Sura dan Baya.
3. **Jejak Sudut Kota**: landmark sehari-hari (kampus, taman, pasar, stasiun), cerita netral tanpa tokoh.

Setiap surat meminta pemain memperhatikan sesuatu di lokasi nyata melalui kamera (**Pengamatan**), menyibak kabut dari amplop dan mengundi kualitas stempel pos dengan mengocok ponsel (**Tera Cap**), lalu mengecap dan menyimpan **Kartu Pos** dua sisi ke dalam **Album** lokal serta membagikannya ke **Papan Arsip Bersama** lokasi tersebut. Target satu pertemuan adalah **2–4 menit** setelah tiba di titik lokasi.

**Arah gamifikasi (Demo berjalan sejak 1 Desember 2026):** permainan berkembang menjadi penjelajah peta bergaya *Pokémon GO*. Peta Surabaya menjadi beranda dan tertutup **Kabut Halimun** per kecamatan (44 landmark, minimal satu di setiap 31 kecamatan). Pemain berjalan ke **landmark** nyata, berbincang lewat **dialog bergaya visual novel** dengan Burung Pos atau **Penjaga** landmark, lalu **menangkap** landmark itu melalui loop surat di bawah. **Kartu pos menjadi bukti tangkap.** Setiap tangkapan menyibak kabut kecamatannya dan memunculkan bangunan pixel-art berwarna di peta, dan menu **Wilayah** merekap progres 31 kecamatan. Detail: [design/exploration-and-capture.md](design/exploration-and-capture.md) dan [ADR-0003](adr/0003-landmark-catalog-and-regions.md).

---

## 2. Pemenuhan Syarat Mata Kuliah & Bukti Penilaian

| Syarat / Fitur | Tindakan Pemain → Akibat dalam Permainan | Bukti Saat Penilaian / Demo |
|---|---|---|
| **GPS, Peta OSM, Geofence** (`ArrivalGate`) | Berjalan ke titik lokasi membuka amplop surat yang terkunci (2 pembacaan GPS segar berturut-turut dalam radius `≤ 50 m`, akurasi `≤ 25 m`). | Lembar landmark menampilkan jarak, jumlah bacaan, dan status GPS; Teleport debug untuk demo di dalam kelas. |
| **Sensor 1: GPS** | Mengubah fase pertemuan dari `MAP` → `ARRIVED` dan membuka tombol **Buka surat**. | Rekaman/demo transisi posisi dari luar radius ke dalam radius hingga surat terbuka. |
| **Sensor 2: Kamera** (`CameraX` + On-Device Verification) | Memotret objek publik sesuai jalur pengamatan (*Aksara* atau *Bentuk*) → diverifikasi **on-device (0 token AI)** → memberi **bonus +1 angka dadu cap**. Foto dibersihkan dari EXIF dan dikompresi; **Watermark Kartu Pos Tilas** beserta cap ditempel di fase `CARD` setelah dadu diundi. | Pratinjau foto, indikator kualitas (*Jejak Sangat Jelas ★*), pengambilan ulang bila gelap/blur, fallback sketsa, dan hasil foto ber-watermark di kartu pos. |
| **Sensor 3: Akselerometer** (`ShakeDetector`) | Mengocok ponsel saat fase **Tera Cap** (`STAMP`) memicu tepat satu lemparan dadu pengundi tingkat kelangkaan (*rarity*) Cap Pos. | Indikator puncak kocokan dan hasil dadu yang stabil/idempoten; tombol ketuk aksesibel menggunakan transaksi yang sama. |
| **Penyimpanan Lokal** (`Room`) | Fase surat, pilihan jalur, hasil dadu, dan Kartu Pos di Album bertahan meskipun aplikasi di-*force-stop* atau perangkat di-restart. | Uji tutup/buka database dan recreate Activity (`PersistenceTest`, `OfflineJourneyTest`), plus force-stop manual di HP. |
| **Nilai Tambah: AR & AI (Text-Only)** | Sprite 2D pixel-art tokoh & Burung Pos berdiri di bidang lantai nyata (ARCore/SceneView dengan fallback 2D); **AI khusus teks**: *Tanya Penjaga* (sudah berjalan) — pemain bertanya bebas di Dialog VN, dijawab Penjaga/Burung Pos oleh Gemini dengan Google Search lewat Cloudflare Worker ([ADR-0007](adr/0007-tanya-penjaga-ai-worker.md)). | Demo sprite berdiri dengan bayangan di lantai; tanya "Kapan tugu ini dibangun?" di Tugu Pahlawan, jawaban sesuai karakter beserta rujukan; mode pesawat memunculkan kalimat lokal. |
| **Nilai Tambah: Papan Arsip Bersama** (`Retrofit` + Backend) | Kartu pos terkompresi (`≤ 50 KB`) ber-watermark Tilas diunggah ke titik lokasi agar pemain lain dapat melihat galeri jejak Lelana sebelumnya. | Buka tab Papan Arsip Bersama di suatu titik lokasi dan tampilkan kartu pos ber-watermark kiriman pemain lain. |

---

## 3. Bab Surat Edisi Surabaya & Kandidat Lokasi Survei

Dua bab bertokoh di bawah menjadi inti cerita. Bab ketiga, **Jejak Sudut Kota** (`sudut-kota`, jalur Aksara/Sosok), dipakai landmark sehari-hari tanpa tokoh ([ADR-0003](adr/0003-landmark-catalog-and-regions.md)). Kandidat lokasi survei untuk mode live:

| Bab & Tokoh | Kandidat Lokasi Survei | Dua Jalur Pengamatan (`OBSERVE`) | Hasil Kartu Pos & Tera Cap (`STAMP` → `CARD`) |
|---|---|---|---|
| **Bab 1 (Sejarah):** *Suara yang Tertinggal* — **Bung Tomo** | **Kandidat Pusat Kota:** Area pejalan kaki kompleks Tugu Pahlawan / Museum 10 Nopember.<br/>**Kandidat Area ITS:** Plasa Dr. Angka / Graha Sepuluh Nopember / Jl. Ir. Soekarno (MERR). | 1. **Jalur Aksara (*Simpan kata*):** Memotret tulisan publik pada prasasti/plang penanda (diverifikasi dengan On-Device OCR).<br/>2. **Jalur Pilar (*Simpan bentuk*):** Memotret garis tegak/siluet monumen atau pilar bangunan (diverifikasi dengan analisis kontur/tepi). | Kartu berlatar siluet monumen dengan motif **Cap Aksara** atau **Cap Pilar**. Sisi belakang memisahkan fakta sejarah tokoh dan konteks lokasi beserta sumbernya. |
| **Bab 2 (Legenda):** *Dua Bayang di Satu Kota* — **Sura dan Baya** | **Kandidat Pusat Kota:** Taman Sejarah Surabaya.<br/>**Kandidat Area ITS:** Danau Rektorat/Fasor ITS atau Taman Alumni ITS. | 1. **Jalur Arus (*Ikuti arus*):** Memotret pola melengkung atau riak permukaan air/taman.<br/>2. **Jalur Sosok (id `tepian`):** Memotret landmark utuh dari jauh; HP mencari garis tegak dan mendatar sekaligus. | Kartu dengan motif **Cap Arus** atau **Cap Sosok** berlabel *"Adaptasi legenda di lokasi ini"*. Ketika Bab 1 & Bab 2 selesai, kedua kartu menyambung menjadi satu ilustrasi panorama Surabaya. |

### Aturan Survei & Batas Area
- **Katalog Terkurasi (`content/places/surabaya-live.json`):** Hanya titik di Kota Surabaya yang sudah disurvei lapangan (koordinat berdiri aman, akurasi GPS, akses publik, dua objek permanen terlihat, batas poligon kota di `SurveyCatalog.kt`) yang diterbitkan ke mode `live`.
- **Mode Demo (`content/fixtures/surabaya-demo-v2.json` + `content/places/surabaya-landmarks.json`):** Titik snapshot OSM yang belum disurvei, untuk pengujian dan demo di kelas melalui database terpisah (`tilas-demo.db`) sesuai [ADR-0001](adr/0001-debug-demo-and-live-boundary.md).

---

## 4. Alur Permainan (6 Fase) & Gamifikasi

```mermaid
flowchart TD
    A["1. MAP (Meja Pos & Peta OSM)"] --> B{"2. ARRIVED (ArrivalGate)<br/>2 bacaan GPS <= 50 m & akurasi <= 25 m?"}
    B -- Belum --> A
    B -- Ya --> C["3. ENVELOPE (Amplop & Pertemuan AR/2D)<br/>Sprite tokoh + Burung Pos & Narasi AI (Text-Only)"]
    C --> D["4. OBSERVE (Pengamatan Kamera / Sketsa)<br/>Pilih jalur (Aksara / Bentuk) & foto objek nyata"]
    D --> E["Verifikasi On-Device (0 Token AI):<br/>OCR / Edge Density + Kecerahan & Ketajaman<br/>Lulus tajam -> +1 Bonus Dadu + hapus EXIF + compress"]
    E --> F["5. STAMP (Tera Cap / Akselerometer)<br/>Kocok HP 3 kali terpisah (atau ketuk 3 kali), dadu berputar, lalu Tercap!"]
    F --> G["Server / Rules hitung angka dadu + bonus -> Rarity Cap:<br/>1-2 Perunggu (Terbalik) | 3-4 Perak (Rapi) | 5-6 Emas (Sayap)"]
    G --> H["6. CARD (Kartu Pos, Album Room & Papan Arsip)<br/>Long-press Haptic Stamp, render kartu + watermark + cap (<=50KB),<br/>balik kartu 2 sisi, simpan ke Room & unggah ke Papan Arsip Bersama"]
    H --> A
```

### Jelajah & Tangkap Landmark (Demo, sudah berjalan)

Enam fase di atas tetap menjadi inti, tetapi dibungkus oleh lapisan jelajah ([design/exploration-and-capture.md](design/exploration-and-capture.md)):

- **Peta sebagai beranda.** Peta MapLibre layar penuh menampilkan landmark: siluet abu-abu saat terkunci, sprite pixel-art berwarna setelah tertangkap. Kecamatan yang belum dijelajah ditutup **Kabut Halimun**.
- **Satu surat per landmark.** `MAP`/`ARRIVED` berlaku per landmark. Tiba di radius (`ArrivalGate`) membuka layar amplop (`ENVELOPE`, AR atau 2D), lalu **dialog VN**.
- **Tangkap = menyelesaikan `CARD`.** Kartu pos landmark itu masuk Album, landmark berstatus tertangkap (diturunkan dari kartu, tanpa flag terpisah), dan kabut kecamatan tersibak.
- **Album (Wilayah + Album digabung):** 31 kartu kecamatan dengan progres `x/y landmark`; tiap kartu membuka grid bersambung #01–#44 dengan judul kecamatan. Navigasi bawah: Pusatkan peta · Album. Setelah tangkap, layar **Terdaftar di Album** menampilkan sprite dan nomornya.
- **Narator:** Burung Pos di semua landmark, Penjaga orisinal di 2–3 landmark unggulan. Teks dialog berasal dari berkas lokal; AI text-only opsional dengan fallback.
- **Katalog Demo:** koordinat landmark dari snapshot OSM (belum disurvei, khusus build debug) dan batas 31 kecamatan dari snapshot OSM (relasi administratif kecamatan) ([ADR-0003](adr/0003-landmark-catalog-and-regions.md)).
- **Momen tangkap layar penuh:** kabut tersobek, lalu kartu muncul dengan sinar dan hentakan cap, lalu kartu bisa diputar 3D (seret ke segala arah, ketuk dua kali untuk membalik).
- **Kedatangan:** GPS nyata (`ArrivalGate`, lokasi mock ditolak) atau tombol *Teleport · debug* yang memberi dua bacaan simulasi. Tombol ini ada di mode debug rahasia (ketuk tiga kali tengah atas peta), aktif bawaan di build `debug` dan tersembunyi di build `demo` ([ADR-0005](adr/0005-optimized-demo-build.md)).
- Aturan tetap tidak berubah: hasil live diputuskan server, tidak ada kunci di APK, pedoman budaya.

### Detail Setiap Tahap & Interaksi
1. **Peta (`MAP`):** Pemain memilih landmark di peta diorama (atau lewat Album). Peta hanya Surabaya: kamera dibatasi ke kotak kota dan area luar ditutup kertas. Kemiringan mengikuti zoom (`MapTilt`: zoom 12 → 20° ala 2.5D, 14 → 40°, ≥16 → 60° 3D); miring dua jari dimatikan, rotasi tetap. Pemain melihat jarak aktual, catatan akses, dan pintu ke **Papan Arsip Bersama** landmark tersebut.
2. **Validasi Kedatangan (`ARRIVED`):** `ArrivalGate` memvalidasi dua pembacaan GPS segar berurutan di dalam radius `50 m` dengan akurasi `≤ 25 m`. Setelah status `ARRIVED` tersimpan di Room, keluar dari radius atau me-restart aplikasi tidak mengunci ulang surat tersebut. Namun foto/sketsa (`OBSERVE`) hanya bisa diambil di lokasi (`EvidenceGate`, [ADR-0006](adr/0006-evidence-at-location.md)), dan titiknya disimpan di kartu.
3. **Amplop & Pertemuan AR (`ENVELOPE`):** Membuka amplop dan menempatkan sprite billboard 2D dengan bayangan elips di lantai nyata (ARCore/SceneView). Adegan dibuka dalam mode 2D (latar pixel); AR bersifat opsional lewat switch **AR** (ala Pokémon GO), lengkap dengan tombol screenshot. Bila perangkat tidak mendukung ARCore atau izin kamera ditolak, switch kembali mati dan sprite tetap tampil di 2D dengan aset yang sama. Setelah adegan ini, **dialog VN** (potret Burung Pos/Penjaga, teks mesin ketik, pilihan) membawakan pengantar dan berujung pada jalur pengamatan. Narator AI text-only opsional di mode live.
4. **Pengamatan On-Device & Watermark (`OBSERVE`):**
   - Pemain memilih satu dari dua sudut pandang pengamatan pada bab tersebut, lalu memotret objek dengan `CameraX`.
   - **Verifikasi On-Device (Tanpa LLM Vision / 0 Token AI):**
     - **Kualitas Citra:** Memeriksa rata-rata kecerahan (*luminance*, menolak foto gelap/ditutup jari atau *overexposed*) dan ketajaman (*Laplacian edge variance*, menolak foto goyang/blur).
     - **Sinyal Jalur:** Jalur *Aksara/Kata* memakai **Google ML Kit Text Recognition (On-Device OCR, model bundled tanpa Play Services)** untuk mendeteksi keberadaan teks nyata. Jalur *Bentuk/Pilar/Arus/Tepian* memakai **analisis kepadatan garis tepi (*Sobel edge density*)** untuk memastikan **struktur bentuk terbidik jelas**. Pemeriksaan ini tidak membedakan pilar, arus, dan tepian secara semantik; jalur Pilar boleh menambah rasio tepi vertikal sebagai heuristik opsional.
   - **Bonus & Pemrosesan Gambar:** Foto yang tajam dan memiliki sinyal jalur mendapat label **`Jejak Sangat Jelas ★`** yang memberikan **bonus +1 pada undian dadu Tera Cap**. Foto yang lulus otomatis dihapus metadata EXIF-nya dan dikompresi. Watermark belum ditempel di tahap ini karena cap baru diketahui setelah `STAMP`.
   - **Batas kepercayaan:** `qualityTier` ditentukan oleh HP. Server hanya memvalidasi bentuk data dan membatasi hasil maksimal 6; server tidak dapat memverifikasi foto. Bonus +1 tidak diklaim anti-curang.
   - **Fallback Sketsa:** Jika kamera ditolak, kondisi gelap di malam hari, atau pemain memilih mode sketsa offline, pemain menggunakan ilustrasi sketsa bab (`evidenceKind = "sketch"`, tanpa bonus dadu +1).
5. **Tera Cap & Tingkat Kelangkaan (`STAMP`):**
   - Kabut *Halimun* menyelimuti kolom prangko. Pemain **mengocok ponsel** (`ShakeDetector`: 3 kocokan terpisah; satu kocokan = ledakan gerak dengan puncak `≥ 14 m/s²`, dan kocokan berikutnya baru dihitung setelah HP tenang `< 7 m/s²` selama `250 ms`) atau mengetuk tombol **"Lempar dadu"** tiga kali. Tiap kocokan bergetar makin kuat; setelah yang ketiga dadu berputar ±1,2 detik dan mendarat di hasil.
   - Angka akhir (`1..6`, setelah ditambah bonus +1 dari foto pengamatan yang tajam, maksimal 6) menentukan **Tier Kelangkaan (*Rarity*) Cap Pos**:
     - 🎲 **1–2 → Perunggu (`Terbalik + panah`):** Cap miring jenaka karena gangguan kabut.
     - 🎲 **3–4 → Perak (`Rapi`):** Cap pos standar kurir Lelana.
     - 🎲 **5–6 → Emas (`Sayap`):** Cap pos bersayap langka dengan aksen kilau emas.
   - **Peluang:** tanpa bonus, setiap tier 1/3. Dengan bonus +1 (dibatasi 6), Perunggu 1/6, Perak 2/6, Emas 3/6. Tier diturunkan dari satu tabel (`GameRules.variant` di aplikasi, tabel yang sama di server); `rarityTier` dan `stampVariant` tidak disimpan sebagai dua sumber kebenaran.
   - **Mode live butuh jaringan:** undian dan penyelesaian kartu live dihitung server. Bila offline, aplikasi menunggu di `STAMP` dengan tombol coba lagi ([ADR-0002](adr/0002-live-outcomes-require-network.md)).
6. **Kartu Pos, Haptic Stamp, Album, & Papan Arsip Bersama (`CARD`):**
   - **Haptic Stamp:** Pemain **menekan-tahan (*long-press*)** area cap pada layar untuk menempelkan stempel ke kartu pos disertai getaran *haptic feedback*.
   - **Render Kartu & Watermark:** Setelah cap diketahui, aplikasi merender gambar kartu `320×200 px` (foto bersih atau sketsa + **Watermark Bingkai Kartu Pos Tilas** `TILAS · KANTOR POS HALIMUN · [Nama Lokasi] · [Jalur]` + cap hasil undian), dikompresi ke `≤ 50 KB` (WebP/JPEG).
   - **Kartu Pos 2 Sisi:** Pemain dapat membalik kartu (*flip* Depan ↔ Belakang). Sisi depan menampilkan foto ber-watermark (atau sketsa), nama lokasi, motif jalur, dan *rarity* cap. Sisi belakang menampilkan catatan pengamatan, kisah sejarah/legenda, dan tautan sumber.
   - **Album Lokal & Papan Arsip Bersama:** Kartu pos disimpan secara transaksional di Room (`TilasDatabase`) dan—ketika terhubung ke backend serta disetujui pemain—gambar kartu pos terkompresi (`≤ 50 KB`) ber-watermark diunggah ke **Papan Arsip Bersama** (`GET /places/{placeId}/archive`) untuk dapat dilihat oleh pemain lain di lokasi tersebut.
   - **Privasi & Moderasi Arsip:** Layar persetujuan menampilkan pratinjau kartu dan peringatan agar tidak memotret wajah orang. Nama pengirim adalah alias acak per perangkat (`senderAlias`), bukan akun. Server membatasi jumlah unggahan per perangkat dan menyediakan endpoint admin untuk menyembunyikan kartu.

---

## 5. Arsitektur & Alur Data (Aplikasi, Backend, Text AI)

```mermaid
sequenceDiagram
    participant App as Aplikasi Android (Kotlin/Compose)
    participant BE as Backend (FastAPI)
    participant AI as Layanan AI (Text-Only LLM)

    App->>BE: POST /encounter/start (encounterId, placeId)
    BE->>AI: prompt narasi lokasi + lembar referensi tokoh
    AI-->>BE: narasi pengantar (JSON terstruktur)
    BE-->>App: encounterId + chapterId + narration

    Note over App: Tahap OBSERVE (100% On-Device, 0 Token AI):<br/>1. CameraX ambil foto -> Cek Kecerahan & Blur<br/>2. ML Kit OCR (Jalur Aksara) / Sobel Edge (Jalur Bentuk)<br/>3. Hapus EXIF & compress (watermark belum ditempel)

    App->>BE: POST /encounter/observe (encounterId, path, qualityTier, detectedSignal)
    BE->>AI: buat 1 kalimat catatan arsip dari sinyal teks/bentuk (Text-Only!)
    AI-->>BE: catatan arsip singkat (JSON)
    BE-->>App: pass + diceBonus (0 atau +1) + comment

    App->>BE: POST /encounter/roll (encounterId)
    BE-->>App: baseRoll + bonus + roll (1..6) + rollOrigin="server"

    Note over App: Tahap CARD: render kartu 320x200 + watermark Tilas + cap hasil undian, compress <= 50KB

    App->>BE: POST /encounter/resolve (encounterId, shareToArchive, watermarkedCardImage?)
    BE-->>App: card (id, chapterId, path, stampVariant, rarityTier, evidenceKind, archiveUrl?)

    App->>BE: GET /places/{placeId}/archive?limit=20
    BE-->>App: daftar kartu pos ber-watermark dari Lelana lain di titik tersebut
```

- **Deployment Demo & Live:** Backend berjalan dalam dua mode yang ditentukan deployment (`TILAS_MODE=demo|live`). Deployment demo menyajikan titik Demo agar seluruh endpoint bisa diuji sebelum survei selesai. Deployment live hanya menerima titik dari `surabaya-live.json` yang sudah lolos survei.
- **Kamera bergantian:** ARCore (fase `ENVELOPE`) dan CameraX (fase `OBSERVE`) tidak memakai kamera bersamaan. Adegan AR wajib menutup sesinya saat keluar dari layar. Fallback 2D memakai latar ilustrasi sehingga tidak membutuhkan pemilik kamera kedua.
- **Prinsip Hemat Token & Keamanan:** Foto tidak pernah dikirim ke LLM Vision. AI hanya memproses teks pendek (narasi pembuka & 1 kalimat catatan arsip), dengan fallback teks lokal dari fixture bila AI lambat/offline. Kunci API AI hanya disimpan di server backend, tidak pernah di dalam APK.
- Detail payload setiap endpoint dan skema tabel Room didokumentasikan secara lengkap di [data-contract.md](data-contract.md).

---

## 6. Spesifikasi Visual & Aset

| Paket Aset | Spesifikasi Produksi | Syarat Diterima |
|---|---|---|
| **Karakter AR/2D** | Burung Pos `32×32 px` (3 frame); Bung Tomo & komposit Sura–Baya masing-masing `64×64 px` (2 frame diam + 1 reaksi). | PNG transparan, filter *nearest-neighbor* (`FilterQuality.None`), kaki pada baseline yang konsisten, siluet terbaca di luar ruangan. |
| **Halimun & Bayangan** | Sprite kabut `32×32 px` (3 frame) + 1 bidang bayangan elips semi-transparan di lantai. | Dapat dipakai ulang di kedua bab tanpa menutupi keterbacaan teks UI. |
| **UI & Cap Pos** | Amplop tertutup/terbuka, dadu 6 sisi, 2 pin peta, 4 motif cap (*Aksara, Pilar, Arus, Sosok*) × 3 tier kelangkaan (*Perunggu/Terbalik, Perak/Rapi, Emas/Sayap*). | Status dibedakan dengan warna, bentuk, dan label teks Compose yang mendukung penskalaan ukuran huruf. |
| **Kartu Pos & Watermark** | Bingkai kartu pos `320×200 px` (rasio `8:5`), 4 sketsa fallback, template overlay watermark `TILAS · KANTOR POS HALIMUN`, dan 1 komposisi panorama gabungan 2 kartu. | Kompresi akhir kartu pos foto `≤ 50 KB` (WebP/JPEG) dengan watermark dan cap terbaca jelas. |

Aset lapisan Jelajah & Tangkap (sprite landmark per kategori, Penjaga, kabut peta): [design/exploration-and-capture.md](design/exploration-and-capture.md#aset-visual).

- **Palet warna:** lihat [PRODUCT.md](../PRODUCT.md#brand-commitments).
- Semua sumber dan lisensi aset wajib dicatat di [../art/credits.csv](../art/credits.csv).

---

## 7. Pembagian Tugas (Tim 2 Orang) & Milestone

| Peran | Anggota |
|---|---|
| **Anggota A**: Perangkat, Kamera & AR | **Rayka** |
| **Anggota B**: Backend, Konten & Visual | **Ardhan** |

Setiap anggota memiliki file secara utuh, sehingga keduanya hanya bergantung satu sama lain lewat 4 sambungan (*seam*) yang dibekukan di awal.

### Anggota A (Rayka): Perangkat, Kamera & AR
- **Data lokal:** Room schema v2 + migrasi non-destruktif, `GameRepository`/`GameDao` multi-bab, sakelar mode Demo/live. Hanya A yang mengubah `Database.kt`, `GameRepository.kt`, `GameViewModel.kt`, dan navigasi `MainActivity.kt` (termasuk titik panggil layar milik B).
- **Pengamatan:** layar `CameraX` (`OBSERVE`), alur izin kamera, fallback sketsa.
- **Verifikasi on-device** sebagai fungsi murni dengan TDD: kecerahan, Laplacian (blur), Sobel edge density (+ rasio tepi vertikal opsional); ML Kit OCR (model bundled) untuk jalur Aksara; hapus EXIF dan kompresi foto.
- **Adegan AR/2D** (paket `ar/`): sprite billboard SceneView + bayangan lantai, mode 2D bawaan + switch AR + screenshot, animasi flipbook yang membaca sprite sheet dari B.
- **Interaksi Kartu Pos:** long-press *Haptic Stamp*, balik kartu 2 sisi, Album, panorama 2 kartu (gambar kartu dari renderer B).
- **Lapangan & perangkat:** survei lapangan (pengukuran GPS dan titik berdiri), tuning ambang kocokan, uji `ArrivalGate`, uji AR dan kamera di HP fisik bernama, smoke test force-stop, pindai APK untuk kunci API.

### Anggota B (Ardhan): Backend, Konten & Visual
- **Backend FastAPI:** `/encounter/start|observe|roll|resolve`, `/places/{id}/archive`, dadu server idempoten, kode error sesuai kontrak, penyimpanan gambar, alias acak + rate limit, endpoint admin sembunyikan kartu, deployment demo/live, pemilihan hosting. Narator AI text-only dengan guardrail dan fallback; kunci API hanya di server.
- **Lapisan jaringan Android** (paket `net/`): interface `EncounterApi` + DTO, `FakeEncounterApi`, implementasi Retrofit, layar galeri **Papan Arsip Bersama**.
- **Renderer gambar kartu** (paket `card/`): fungsi murni bingkai + watermark + cap → gambar `≤ 50 KB`.
- **Seluruh aset visual:** sprite Burung Pos, Bung Tomo, Sura–Baya, Halimun (sprite sheet + manifest); 4 motif cap × 3 tier; bingkai kartu & template watermark; amplop, dadu, pin peta; 4 sketsa fallback; ilustrasi panorama. Semua dicatat di `art/credits.csv`.
- **Konten:** schema konten v2 (array bab), teks Bab 2, audit sumber kedua bab, data alias dan poligon batas kota untuk `surabaya-live.json`.

### Empat Sambungan (disepakati bersama hari ke-1–2, lalu dibekukan)

| Sambungan | Pemilik | Bentuk |
|---|---|---|
| **S1 Jaringan** | B | `interface EncounterApi { suspend fun start/observe/roll/resolve/archive }` + DTO sesuai [data-contract.md](data-contract.md) v2. B mengirim `FakeEncounterApi` di minggu pertama agar A tidak menunggu backend. |
| **S2 Sprite** | B | Sprite sheet PNG + manifest JSON (ukuran frame, jumlah frame per animasi, fps, baseline kaki). B mengirim sheet placeholder di minggu pertama; adegan AR dan fallback 2D milik A hanya membaca manifest ini. |
| **S3 Gambar Kartu** | B | Fungsi murni `renderCard(evidence, placeName, path, stampVariant): ByteArray` (WebP/JPEG, `≤ 50 KB`, tanpa EXIF). A memanggilnya setelah undian dan mengirim hasilnya ke `resolve(..., cardImage)`. |
| **S4 Konten** | B | Schema JSON konten v2. A hanya membacanya melalui `Content.kt`. |

**Kerja bersama hanya:** pembekuan sambungan (hari ke-1–2), checkpoint integrasi di akhir minggu ke-2 dan ke-3, satu hari survei lapangan (A mengukur GPS dan menguji perangkat; B menyiapkan data alias, batas kota, dan sumber), dan video demo akhir.

### Jadwal (5 minggu, minggu terakhir sebagai cadangan)

| Minggu | Anggota A (Rayka) | Anggota B (Ardhan) |
|---|---|---|
| 1 | Room v2 + migrasi, fungsi verifikasi (TDD) | Sambungan S1–S4 (fake API, sprite sheet placeholder, stub renderer), kerangka FastAPI + deployment demo, pilih hosting & penyedia AI |
| 2 | `CameraX` OBSERVE + OCR, adegan AR Bab 1, **survei lapangan** | Endpoint + narator AI, renderer kartu + bingkai/watermark, sprite Bab 1 → **checkpoint: Bab 1 berjalan live dari awal sampai akhir** |
| 3 | Mode live tersambung, haptic stamp, balik kartu, Album | Implementasi Retrofit, endpoint + galeri arsip, konten + sprite Bab 2, data katalog live → **checkpoint** |
| 4 | Panorama, uji perangkat di lapangan, smoke test v2, pindai APK | Aset 4 motif cap × 3 tier, moderasi & rate limit, finalisasi sumber |
| 5 | Cadangan bersama: polish, laporan uji, video demo, rilis APK | |

### Status Milestone (M1–M5)

| Milestone | Target & Gerbang Selesai | Status |
|---|---|---|
| **M1. Fondasi & Putaran Offline** | Instalasi bersih → alur surat Demo offline dari `MAP` sampai `CARD` & `Album` tersimpan di Room dan tahan *force-stop* / restart. | **SELESAI** ([test-results.md](test-results.md)) |
| **M2. Peta OSM Gratis, GPS & Sensor Kocok** | Peta MapLibre OSM, lokasi foreground `LocationManager`, `ArrivalGate` (2 pembacaan valid), `ShakeDetector` (3 puncak), validator `SurveyCatalog` & `AliasMatcher`, CI GitHub Actions. | **SELESAI** ([design/m2-foundation.md](design/m2-foundation.md)) |
| **M3. Jelajah, Kamera On-Device, AR/2D, Arsip & Survei** | Selesai: Room v5 per landmark (catatan kartu, lokasi bukti), layar Pengaturan + panduan 3 langkah, konten v2, lapisan Jelajah & Tangkap (44 landmark, kabut, dialog VN, Album #01–#44), backend FastAPI lokal + narator opsional, `CameraX` + verifikasi on-device + bonus dadu + kartu foto ber-watermark. adegan amplop 2D dengan sakelar AR opsional (SceneView 2.3.3) dan tinjau foto. Ditunda: Papan Arsip Bersama (belum ada kode Worker). Belum: klien Retrofit/mode live, survei lapangan. | **AKTIF** |
| **M4. Bab Kedua, Haptic Stamp, Panorama & Katalog Live** | Konten Bab 2 (*Sura & Baya*), 4 motif cap × 3 tier rarity, *long-press haptic stamp*, panorama 2 kartu, penerbitan koordinat hasil survei Surabaya/ITS di `surabaya-live.json`. | Direncanakan |
| **M5. Pengujian Perangkat Fisik & Penyerahan FP** | Uji lapangan di HP fisik, verifikasi keamanan APK (0 kunci API di APK), video demo 3 menit, laporan uji akhir, dan rilis APK. | Direncanakan |

---

## 8. Matriks Uji & Definisi Selesai

| Skenario Uji | Hasil yang Diharapkan |
|---|---|
| Posisi di luar radius, lokasi kedaluwarsa, atau akurasi `> 25 m` | Surat belum terbuka; panel menjelaskan status (`Menunggu posisi lebih akurat` / `Di luar radius`); Demo & Album tetap bisa diakses. |
| Dua pembacaan GPS valid di dalam radius `≤ 50 m` | Fase berpindah ke `ARRIVED` dan tersimpan di Room; goyangan sinyal berikutnya tidak mengunci ulang surat. |
| Berjalan biasa, satu benturan, atau kocokan terus-menerus vs 3 kocokan terpisah pada fase `STAMP` | Jalan diabaikan; kocokan terus-menerus = 1 kocokan; 3 kocokan terpisah (atau 3 ketukan) memicu tepat 1 lemparan dadu idempoten. |
| Foto gelap/blur vs foto tajam sesuai jalur (*Aksara* OCR / *Bentuk* Edge) | Foto gelap/blur diminta ambil ulang atau fallback sketsa; foto tajam memberi bonus +1 dadu dan dihapus EXIF-nya. Kartu akhir dirender dengan watermark Tilas + cap dan dikompresi `≤ 50 KB`. |
| Mode live tanpa koneksi di fase `STAMP` | Aplikasi tetap di `STAMP` dengan pesan butuh koneksi dan tombol coba lagi; tidak ada angka dadu lokal ([ADR-0002](adr/0002-live-outcomes-require-network.md)). |
| AR tidak mendeteksi lantai atau izin kamera ditolak | Tombol fallback 2D / jalur sketsa berfungsi mulus tanpa crash. |
| Aplikasi di-*force-stop* di tengah fase atau setelah kartu selesai | Membuka ulang aplikasi melanjutkan fase terakhir; kartu, cap, dan angka dadu tetap utuh dan tidak tergandakan. |
| Mengunggah kartu ke Papan Arsip Bersama & membuka titik di peta | Kartu pos ber-watermark (`≤ 50 KB`) tampil di galeri arsip lokasi tersebut. |
