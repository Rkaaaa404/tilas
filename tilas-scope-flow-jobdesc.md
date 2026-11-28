# Tilas: Scope, Flow, dan Pembagian Tugas (Tim 2 Orang)

Dokumen kerja untuk diskusi tim, proyek akhir Pemrograman Mobile. Dasarnya adalah proposal Tilas, dipangkas agar muat untuk 2 orang dalam ±4 minggu.

**Prinsip:** pastikan syarat tugas (GPS + peta + minimal 3 sensor) terpenuhi dengan satu alur main yang utuh dan mulus. Sisanya bonus.

---

## 1. Syarat tugas dan pemenuhannya

| Syarat | Dipenuhi oleh |
|---|---|
| GPS dan peta | Peta OSM (MapLibre), posisi pemain, geofence (`ArrivalGate`) ke titik surat/cerita |
| Sensor 1: GPS | Membuka amplop surat saat pemain berada ±30–50 m dari titik (2 pembacaan akurat) |
| Sensor 2: Kamera | **Pengamatan & Arsip Kartu Pos**: foto objek sesuai jalur (*Aksara/Bentuk*), diverifikasi **on-device** (ML Kit OCR + analisis ketajaman/kecerahan, **0 token AI**), memberi bonus dadu (+1), lalu di-compress & diberi **Watermark Tilas** untuk Papan Arsip Bersama |
| Sensor 3: Akselerometer | **Duel Cap Dadu (`ShakeDetector`)**: kocok ponsel untuk melempar dadu penentu *rarity* Cap Pos (Perunggu/Perak/Emas) |
| Nilai tambah: AR dan AI | Sprite tokoh & Burung Pos di lantai nyata (ARCore) dan **Narator/Dialog AI (Text Generation hemat token)** |

---

## 2. Scope (Edisi "Tilas · Kantor Pos Halimun")

### Wajib (harus jalan dan mulus saat demo — M1 & M2 sudah selesai di branch `main`)
1. Peta MapLibre OSM dengan posisi pemain, katalog titik tervalidasi, dan pencocokan alias (`AliasMatcher`).
2. Geofence (`ArrivalGate`): interaksi terbuka hanya setelah 2 pembacaan GPS valid dalam radius ≤50 m (akurasi ≤25 m), ditambah simulator lokasi debug.
3. Pertemuan AR dengan **2 bab surat Surabaya** (1 sejarah: **Bung Tomo**, 1 legenda: **Sura & Baya**) berupa sprite 2D, 2–3 frame, dan maskot Burung Pos.
4. **Narator & Dialog AI (Text-only di backend)**: membawakan cerita tempat nyata dan mengomentari pilihan pengamatan pemain berdasarkan lembar referensi tokoh (hemat token, tidak mengirim gambar ke LLM).
5. **Pengamatan Kamera (`CameraX` + On-Device Verification)**:
   - Jalur *Kata/Aksara*: dicek di HP dengan **ML Kit Text Recognition (OCR)** + ketajaman/kecerahan gambar.
   - Jalur *Bentuk/Pilar/Arus*: dicek di HP dengan **analisis kepadatan garis tepi (edge density)** + ketajaman/kecerahan gambar.
   - Foto yang tajam & sesuai jalur memberi **bonus +1 dadu**. Foto otomatis dihapus EXIF-nya, di-compress (`≤50 KB`), dan ditempel **Watermark Bingkai Kartu Pos Tilas**.
6. **Duel Cap Dadu (`ShakeDetector` akselerometer) + Haptic Stamp + Rarity**:
   - Mengocok ponsel melempar dadu dari server (+ bonus pengamatan) yang menentukan **Rarity Cap Pos**: 🎲1–2 *Perunggu (Terbalik)*, 🎲3–4 *Perak (Rapi)*, 🎲5–6 *Emas (Sayap Keramat)*.
   - Pemain menekan-tahan (*long-press*) layar untuk mengecap kartu pos dengan getaran *haptic feedback* dan membalik kartu 2 sisi.
7. **Album Lokal (Room) & Papan Arsip Bersama (Backend)**:
   - Kartu pos tersimpan permanen di Room (tahan *force-stop* / offline).
   - Saat online, kartu pos terkompresi ber-watermark diunggah ke **Papan Arsip Bersama (`GET /places/{placeId}/archive`)** sehingga pemain bisa melihat galeri kartu pos pemain lain di titik tersebut.

### Tambahan (kalau waktu longgar, urut prioritas)
1. Tokoh ke-3 dan ke-4.
2. QTE sebagai overlay 2D (ketuk target) di atas tampilan AR, tanpa penempatan 3D.
3. Pusaka sederhana sebagai hadiah hasil duel (tanpa pengambilan di AR).

### Dibuang
Pusaka yang diambil di AR, level dan statistik rumit, papan peringkat, tokoh per daerah, Codex 15–20 tokoh (cukup 4–5), serta urusan HKI dan merek (itu urusan dokumen).

---

## 3. Flow permainan (dari sisi pemain)

```mermaid
flowchart TD
    A[Buka aplikasi: Meja Pos] --> B[Peta OSM: posisi pemain & pin surat]
    B --> C{ArrivalGate: 2 fix <= 50 m?}
    C -- Belum --> B
    C -- Ya --> D[ARRIVED -> ENVELOPE: Buka amplop di AR & Narasi AI]
    D --> E["OBSERVE (Kamera): Pilih jalur (Aksara / Bentuk) & foto objek nyata"]
    E --> F["Verifikasi On-Device (OCR / Edge + Ketajaman): +1 Bonus Dadu & Watermark Tilas"]
    F --> G["STAMP (Akselerometer): Kocok HP untuk lempar dadu Cap Pos"]
    G --> H["Server hitung dadu + bonus -> Rarity Cap (Perunggu / Perak / Emas)"]
    H --> I["CARD: Long-press Haptic Stamp, balik kartu 2 sisi, simpan ke Album Room"]
    I --> J["Unggah kartu terkompresi (<=50KB) ber-Watermark ke Papan Arsip Bersama"]
    J --> B
```

**Cadangan saat gagal:** ARCore tidak ada → mode kamera 2D; kamera gagal/offline → pilih Sketsa bab; AI mati → narasi lokal dari fixture; server dadu mati (debug) → RNG lokal; demo di dalam kelas → simulator lokasi debug.

---

## 4. Flow data (aplikasi, backend, AI)

```mermaid
sequenceDiagram
    participant App as Aplikasi Android
    participant BE as Backend
    participant AI as Layanan AI (Text-Only)

    App->>BE: POST /encounter/start (encounterId, placeId)
    BE->>AI: prompt narasi + lembar referensi tokoh
    AI-->>BE: narasi (JSON)
    BE-->>App: encounterId + chapterId + narasi

    Note over App: Kamera memotret objek -> Verifikasi On-Device (OCR / Edge / Blur)<br/>Kompresi <= 50KB + Tempel Watermark Kartu Pos Tilas

    App->>BE: POST /encounter/observe (encounterId, path, qualityTier, detectedSignal)
    BE->>AI: buat 1 kalimat catatan arsip dari sinyal objek (Text-Only, hemat token!)
    AI-->>BE: komentar arsip singkat
    BE-->>App: pass + diceBonus (+1) + komentar arsip

    App->>BE: POST /encounter/roll (encounterId)
    BE-->>App: baseRoll + bonus + totalRoll (1..6)

    App->>BE: POST /encounter/resolve (encounterId, watermarkedCardImage)
    BE-->>App: kartu final (stampVariant, rarityTier, archiveUrl)

    App->>BE: GET /places/{placeId}/archive
    BE-->>App: galeri kartu pos ber-watermark dari pemain lain
```

Aturan: **AI hanya menghasilkan teks narasi/catatan (tidak menerima gambar sehingga sangat hemat token). Verifikasi foto dilakukan on-device (OCR & analisis ketajaman/tepi gambar). Angka dadu dan hasil akhir dihitung server.** Kunci API hanya ada di backend, tidak ada di APK.

### Kontrak data awal (dibahas dan dikunci di hari pertama)

```json
// Place
{ "id": "osm-123", "name": "Jalan Doktor Insinyur Haji Soekarno", "lat": -7.28, "lon": 112.78,
  "type": "hero | legend | relic", "heroId": "soekarno" }

// Hero
{ "id": "soekarno", "name": "Ir. Soekarno", "kind": "hero | legend",
  "region": "Jawa Timur", "story": "...", "sprite": "soekarno.png", "source": "..." }

// Encounter response
{ "encounterId": "e1", "narration": "...", "targetRoll": 4 }

// Forge (Kamera + AI Vision) response
{ "encounterId": "e1", "detectedObject": "cangkir kopi",
  "itemName": "Tirta Amerta Penawar Kantuk", "diceBonus": 2,
  "comment": "Aroma kopi ini menyibak kabut Halimun! (+2 Dadu)" }

// Dice response
{ "encounterId": "e1", "baseDice": 3, "bonus": 2, "totalDice": 5 }

// Resolve response
{ "outcome": "restored | partial | failed", "reward": "keris-001 | null" }
```

Kontrak ini bisa berubah. Yang penting disepakati berdua sejak awal supaya A dan B bisa jalan paralel dengan data tiruan.

---

## 5. Pembagian tugas

| | **Orang A: aplikasi Android** | **Orang B: AR + backend** |
|---|---|---|
| Inti | Kerangka Compose dan navigasi, peta, GPS, geofence | Adegan AR: sprite billboard, flipbook, bayangan, cadangan kamera 2D |
| Data | Unduh data OSM, pencocokan nama pahlawan, mode simulasi lokasi | Lembar referensi 4–5 tokoh, narasi cadangan |
| Sensor | Duel Dadu (akselerometer), layar Tempa Bekal/Pusaka (CameraX) | Endpoint dadu dan hasil, penilai foto benda jadi item bonus (AI vision) |
| Penyimpanan | Codex dan inventaris (Room) | Backend dan deploy |
| **Bersama** | Sprite pixel (AI generator, rapikan di Piskel), kontrak JSON, uji lapangan, presentasi | |

Catatan: sisi aplikasi memang lebih banyak, tapi AR dan backend adalah dua area paling berisiko sehingga B perlu fokus penuh. Pembagian ini bisa digeser bila salah satu lebih kuat di bidang tertentu.

---

## 6. Jadwal ±4 minggu

| Minggu | Orang A | Orang B | Target bersama |
|---|---|---|---|
| **1** | Proyek dasar, peta + GPS, unduh data OSM | Cek ARCore di ponsel berdua, backend dengan respons tiruan | Kontrak JSON terkunci, ARCore terkonfirmasi |
| **2** | Geofence, pencocokan pahlawan, prototipe kocokan | Satu tokoh sprite di AR, narator AI nyata | **Vertical slice kasar**: titik → AR → narasi → dadu |
| **3** | Tempa Bekal CameraX, Codex dan Room, simulasi lokasi | Penilai foto item (vision), tokoh kedua, hasil akhir | **Fitur dibekukan di akhir minggu 3** |
| **4** | Uji lapangan, perbaikan UI | Perbaikan backend, uji AR di ponsel | Video demo cadangan, persiapan presentasi |

---

## 7. Risiko utama

| Risiko | Mitigasi |
|---|---|
| ARCore tidak didukung ponsel | Cek hari pertama; mode kamera 2D dengan sprite yang sama |
| AI lambat atau gagal saat demo | Narasi cadangan; rekaman demo |
| Server dadu mati | RNG lokal sebagai cadangan |
| Kocokan salah terbaca (jalan atau saku) | Ambang plus jumlah puncak minimum; tombol ketuk |
| Demo di dalam kelas | Mode simulasi lokasi |
| Data peta publik lambat | Unduh sekali, simpan di backend sendiri |
| Lingkup membengkak | Patuhi daftar Wajib, Tambahan, dan Dibuang di atas |

---

## 8. Hal yang perlu disepakati berdua

- [ ] Siapa A dan siapa B.
- [ ] Apakah ada ponsel yang mendukung ARCore, dan siapa yang jadi perangkat demo.
- [ ] Backend yang dipakai: FastAPI, Supabase, atau Firebase Functions.
- [ ] Layanan AI dan kuota yang dipakai (teks + vision).
- [ ] Kota atau area uji lapangan: **Surabaya / Kampus ITS Sukolilo & sekitarnya** (danau/taman ITS untuk Legenda, Graha 10 Nopember / gedung kampus / Jl. Ir. Soekarno MERR untuk Pahlawan, kantin/minimarket Gebang untuk Pusaka).
- [ ] Tokoh yang dipilih untuk MVP (1 pahlawan dan 1 legenda, misal: **Bung Tomo / Ir. Soekarno / Ki Hajar Dewantara** & **Sura-Baya / Roro Jonggrang**).
- [ ] Peran tiap sensor saat ditanya dosen: **GPS** membuka titik geofence, **Kamera + AI Vision** memindai benda sekitar menjadi item pemberi bonus angka dadu (+1/+2), dan **Akselerometer** menjadi pemicu fisik interaktif untuk mengocok & melempar dadu.
- [ ] Aturan penggunaan AI dari dosen dan cara mencatatnya.
- [ ] Pembagian commit dan branch (agar kontribusi tiap anggota terlihat).
