# Tilas: Scope, Flow, dan Pembagian Tugas (Tim 2 Orang)

Dokumen kerja untuk diskusi tim, proyek akhir Pemrograman Mobile. Dasarnya adalah proposal Tilas, dipangkas agar muat untuk 2 orang dalam ±4 minggu.

**Prinsip:** pastikan syarat tugas (GPS + peta + minimal 3 sensor) terpenuhi dengan satu alur main yang utuh dan mulus. Sisanya bonus.

---

## 1. Syarat tugas dan pemenuhannya

| Syarat | Dipenuhi oleh |
|---|---|
| GPS dan peta | Peta OSM, posisi pemain, geofence ke titik cerita |
| Sensor 1: GPS | Membuka interaksi saat pemain berada ±30–50 m dari titik |
| Sensor 2: Kamera | **Tempa Bekal/Pusaka**: foto benda nyata di sekitar, diubah AI Vision menjadi item pemberi bonus dadu (+1/+2) |
| Sensor 3: Akselerometer | **Duel Dadu**: kocok ponsel secara interaktif untuk melempar dadu |
| Nilai tambah: AR dan AI | Sprite tokoh di lantai nyata (ARCore) dan narator AI |

---

## 2. Scope

### Wajib (harus jalan dan mulus saat demo)
1. Peta dengan posisi pemain dan titik cerita dari data OSM.
2. Pencocokan nama tempat ke tabel pahlawan (buang awalan "Jalan"/"Monumen" dan gelar "Dr."/"Ir."/"H.", cocokkan nama termasuk variasi ejaan & penanda seperti *Sepuluh Nopember* → Bung Tomo, ditambah *fallback* gedung kampus/perpustakaan di ITS ke pahlawan pendidikan/lokal agar mudah dites di area ITS).
3. Geofence: interaksi terbuka hanya saat pemain dekat titik.
4. Pertemuan AR dengan **2 tokoh** (1 pahlawan, 1 legenda) berupa sprite 2D, 2–3 frame (diam dan kena serangan).
5. Narator AI di backend, berdasarkan tempat nyata dan lembar referensi tokoh.
6. **Tempa Bekal/Pusaka dengan kamera (CameraX)**: memotret benda nyata di sekitar (kopi, botol, buku, alat tulis, tanaman) → AI Vision mengenali benda dan mengubahnya menjadi item bertema Nusantara dengan bonus dadu (+1/+2) + komentar jenaka.
7. **Duel Dadu dengan akselerometer**: mengocok ponsel menggerakkan/menggetarkan dadu secara interaktif, lalu saat berhenti server menentukan angka dadu (ditambah bonus dari item kamera). Tombol ketuk jadi cadangan.
8. Codex dan inventaris yang tersimpan permanen (Room).
9. Mode simulasi lokasi untuk demo di dalam ruangan.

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
    A[Buka aplikasi] --> B[Peta: posisi pemain dan titik cerita]
    B --> C{Dalam radius 30-50 m?}
    C -- Belum --> B
    C -- Ya --> D[Pertemuan AR: sprite tokoh di lantai nyata]
    D --> E[Narasi AI berdasarkan tempat dan tokoh]
    E --> F["Tempa Bekal/Pusaka (Kamera): foto benda nyata di sekitar"]
    F --> G["AI Vision mengubah benda jadi item Nusantara + bonus dadu (+1/+2)"]
    G --> H[Duel Dadu: kocok ponsel secara interaktif]
    H --> I[Server menentukan angka dadu + menerapkan bonus item]
    I --> J[Server menghitung hasil akhir]
    J --> K[Kabut terangkat: Codex dan inventaris tersimpan]
    K --> B
```

**Cadangan saat gagal:** ARCore tidak ada → mode kamera 2D; AI mati → narasi/item cadangan; server dadu mati → RNG lokal; demo di dalam kelas → mode simulasi lokasi.

---

## 4. Flow data (aplikasi, backend, AI)

```mermaid
sequenceDiagram
    participant App as Aplikasi Android
    participant BE as Backend
    participant AI as Layanan AI

    App->>BE: POST /encounter/start (placeId, heroId)
    BE->>AI: prompt narasi + lembar referensi tokoh
    AI-->>BE: narasi (JSON)
    BE-->>App: encounterId + narasi

    App->>BE: POST /encounter/forge (encounterId, foto benda sekitar)
    BE->>AI: foto benda + konteks tokoh
    AI-->>BE: nama item Nusantara + bonus dadu (+1/+2) + komentar
    BE-->>App: hasil tempa item (bonus dadu aktif)

    App->>BE: POST /encounter/roll (encounterId)
    BE-->>App: angka dadu dasar + bonus item + total

    App->>BE: POST /encounter/resolve (encounterId)
    BE-->>App: hasil akhir + hadiah
```

Aturan: **AI hanya menarasikan dan mengenali foto benda menjadi item bonus. Angka dadu dan hasil akhir dihitung server.** Kunci API hanya ada di backend, tidak ada di APK.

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
