# Kontrak data

Sumber tunggal untuk skema konten, Room, dan HTTP. Bagian "sudah berjalan" menjelaskan kode di `main`. Bagian "target" adalah kontrak yang disepakati tetapi belum lengkap terimplementasi. Pembagian pemilik sambungan S1–S4 ada di [BLUEPRINT §7](BLUEPRINT.md#7-pembagian-tugas-tim-2-orang--milestone).

## Konten (S4, sudah berjalan)

Semua berkas di `content/` dibundel ke APK dan dibaca backend. App membacanya hanya melalui `DemoContent.load` (`Content.kt`). Validatornya:
- `LandmarkCatalog.parse` dan `Regions.parse` (`Landmarks.kt`)
- `DialogueGraph.validate` (`Dialogue.kt`)

`LandmarksTest` (Android) dan `backend/tests/test_content.py` memuat berkas asli, sehingga konten yang rusak menggagalkan build.

### Bab template: `content/fixtures/surabaya-demo-v2.json`

`schemaVersion: 2`, `mode: "demo"`, `chapters[]`, `sources[]`. Beberapa landmark boleh berbagi satu bab.

| Bagian | Field |
|---|---|
| Chapter | `id`, `kind` (`history` \| `legend` \| `landmark`), `title`, `figure`, `sourceIds[]`, `localNarration`, `story`, `prompts[]` |
| Prompt | `id` (jalur: `aksara` \| `pilar` \| `arus` \| `tepian`), `label`, `stamp`, `instruction`, `observation`, `sketch` |
| Source | `id`, `label`, `url` (nullable), `status` |

Bab saat ini:

| Bab | Isi | Jalur |
|---|---|---|
| `suara-tertinggal` | Sejarah perjuangan | Aksara/Pilar |
| `dua-bayang` | Legenda Sura & Baya | Arus/Tepian |
| `sudut-kota` | Landmark sehari-hari, cerita netral tanpa tokoh | Aksara/Tepian |

### Katalog landmark Demo: `content/places/surabaya-landmarks.json`

`schemaVersion: 1`, `mode: "demo"`, `snapshot: {source, fetchedAt, license: "ODbL"}`, `landmarks[]`.

| Field | Isi |
|---|---|
| `id`, `name`, `osmId`, `aliases[]` | Identitas; `id` dipakai sebagai `placeId` |
| `lat`, `lon`, `radiusM` | Titik dan radius (default 50, rentang 10–150) |
| `kecamatanId` | Kecamatan yang memuat titik |
| `category` | `monumen` \| `museum` \| `gedung` \| `jembatan` \| `taman` \| `kapal` \| `stasiun` \| `stadion` \| `pasar` \| `air` \| `menara` |
| `spriteId` | Kunci sprite kategori cadangan; kosong berarti kategori, mis. `garuda`. Sprite utama adalah `content/sprites/landmarks/<id>.png` ([ADR-0004](adr/0004-pixel-art-direction.md)) |
| `keeperId` | Penjaga (nullable; null berarti Burung Pos saja) |
| `dialogueId`, `chapterId` | Dialog VN dan bab template |
| `blurb` | Satu kalimat netral |
| `accessNote`, `sources[]` | Catatan akses dan sumber (minimal URL objek OSM) |
| `surveyed` | Selalu `false` di Demo |

Validator menolak koordinat di luar kecamatan yang disebut, `id` ganda, `surveyed: true`, dan mode selain `demo`.

Isi saat ini: 44 landmark, minimal satu di setiap 31 kecamatan, 3 dengan Penjaga ([ADR-0003](adr/0003-landmark-catalog-and-regions.md)). Backend memakai katalog yang sama sebagai daftar titik Demo.

### Batas kecamatan: `content/maps/surabaya-kecamatan.geojson`

FeatureCollection Polygon/MultiPolygon yang disederhanakan. Properti `id`, `name`, `osmRelationId`, plus `metadata: {source, fetchedAt, license: "ODbL"}`.

Diambil sekali (1 Desember 2026) lewat Nominatim, tidak pernah saat bermain. Parameternya: relasi administratif kecamatan, `polygon_threshold` 0.00025, koordinat 5 desimal.

### Dialog VN: `content/dialogue/<dialogueId>.json`

`schemaVersion: 1`, `id`, `start` (id node), `nodes{}`. Teks dan label boleh memakai `{place}`.

Field node:
- `speaker`: `burung-pos` \| `penjaga`.
- `portrait`: `idle`, `happy`, `hopeful`, `sad`, `surprised`, atau `worried`.
- `text`.
- Lalu salah satu dari:
  - `next`: id node berikutnya.
  - `choices[]`: `{label, next}`.
  - `path`: mengakhiri dialog dan memanggil `choose(path)`.

Opsional `aiLine: true`: backend boleh mengganti teks node itu dengan satu kalimat AI. Belum diimplementasikan.

Validator menolak node tak terjangkau, `next` yang hilang, dan dialog tanpa akhir `path`. App memuat setiap `dialogueId` yang disebut katalog.

### Sprite: `content/sprites/<id>.png|json`

Sheet 96×32 (tiga frame 32×32), alpha cutout, baseline 30, filter nearest. Manifest berisi `animations{name: {frames[], fps, loop}}`.

### Katalog live: `content/places/surabaya-live.json`

Kosong sampai survei. Divalidasi oleh `SurveyCatalog` (batas kota, metadata survei, alias tidak ambigu) sebelum titik boleh terbit.

## Progres lokal (Room v5, sudah berjalan)

Skema diekspor di `android/app/schemas`. Database Demo: `tilas-demo.db`, hanya untuk build debug.

**Encounter (satu per `(mode, placeId)`):**
- `id` (UUID), `mode`, `placeId`, `chapterId`, `phase`
- `path`, `evidenceKind` (`sketch` \| `photo`), `roll`, `rollOrigin`, `resolvedAt` (semua nullable)
- v3: `qualityTier`, `diceBonus`, `baseRoll` (kolom bonus foto; bonus dihapus 7 Desember 2026, kolom tetap ada tetapi tidak lagi ditulis), `photoPath` (foto JPEG ulang tanpa EXIF; setelah kartu dirender dipindah ke `filesDir/cards/{cardId}-photo.jpg` sebagai foto bersih yang tampil di kartu, hanya di HP dan tidak pernah diunggah. Kartu lama tanpa file ini memakai area foto dari JPEG kartu)

**Postcard (unik per `encounterId`, foreign key ke encounter):**
- `id`, `encounterId`, `mode`, `chapterId`, `path`
- `stampVariant`, `evidenceKind`, `observation`, `createdAt` (epoch ms)
- v3: `imagePath` (kartu JPEG ≤50 KB di `filesDir/cards`), `archiveState` (`NONE` \| `PENDING` \| `SHARED` \| `DECLINED`, default `NONE`), `archiveId`
- v4: `note` (TEXT, null = tanpa catatan): catatan pemain di sisi belakang kartu, dirapikan `CardNote.clean` (satu baris, ≤140 karakter, kosong menghapus)
- v5: `encounters.evidenceLat`, `evidenceLon`, `evidenceAccuracyM` (REAL, null untuk data lama atau mode debug tanpa lokasi): titik GPS saat foto/sketsa diambil, diizinkan oleh `EvidenceGate` ([ADR-0006](adr/0006-evidence-at-location.md))

"Tertangkap" berarti ada kartu untuk `placeId` (`GameDao.observeCaptured`). Progres kecamatan dan kabut dihitung oleh `Progress.of`, tanpa kolom status.

Urutan aksi (`GameRepository`), masing-masing dalam satu transaksi:
1. `arrive`: membuat encounter, `MAP → ARRIVED`.
2. `openLetter`: `→ ENVELOPE`.
3. `choose`: `→ OBSERVE`. Boleh ganti jalur sebelum bukti.
4. `useSketch` atau `usePhoto(PhotoVerdict)`: `→ STAMP`. Foto yang belum jelas (`PhotoVerdict.usable == false`) ditolak.
5. `roll`: sekali, idempoten. Menyimpan `roll` (1..6) apa adanya.
6. `resolve`: menambah kartu dan `→ CARD` dalam transaksi yang sama. Gambar kartu dirender sesudahnya (`EvidenceFiles.renderCardImage`) lalu `attachImage`; bila gagal, UI menggambar ulang dari sketsa.

UI mengikuti Flow database. Pada Demo: `rollOrigin = local`.

`rarityTier` tidak disimpan. Nilainya diturunkan dari `stampVariant` oleh `GameRules.tier`, satu tabel dengan backend:

| Dadu | Tier | `stampVariant` |
|---|---|---|
| 1–2 | Perunggu | `Terbalik + panah` |
| 3–4 | Perak | `Rapi` |
| 5–6 | Emas | `Sayap` |

`MIGRATION_1_2` bersifat non-destruktif: memetakan `demo-tugu-pahlawan` v1 ke `tugu-pahlawan` dan mengganti indeks. Diuji oleh `MigrationTest`.

`MIGRATION_2_3` hanya menambah kolom; kartu sketsa lama mendapat `qualityTier = sketch` dan `baseRoll = roll`. Diuji oleh `MigrationTest`.

### Pemeriksaan foto (`PhotoCheck`)

Fungsi murni atas piksel grayscale (sisi panjang 640). Ambang ada sebagai konstanta bernama di `PhotoCheck.kt`.

`PhotoVerdict.reasons` berisi alasan foto belum jelas; kosong berarti `usable`:

| Alasan | Syarat |
|---|---|
| `Terlalu gelap` / `Terlalu terang` | Rata-rata abu-abu di luar 45–225 |
| `Buram atau goyang` | Variansi Laplacian di bawah ambang |

Foto yang belum jelas harus diambil ulang (atau pemain memakai sketsa). Sejak 7 Desember 2026 pemeriksaan ini tidak memengaruhi dadu: pencocokan jalur (OCR, arah tepi) dan bonus +1 dihapus karena HP tidak bisa menilai apakah foto memotret detail yang benar. Bukan anti-curang.

## HTTP API mode live (S1, target)

Backend FastAPI (`backend/`) sudah mengimplementasikan empat endpoint encounter secara lokal. Android punya interface `EncounterApi` dan `FakeEncounterApi` (debug), tetapi belum punya klien Retrofit.

Aturan umum:
- Semua JSON UTF-8, versi kontrak 2.
- `encounterId` adalah UUID dari klien.
- Mode server ditentukan deployment (`TILAS_MODE=demo|live`), bukan klaim pengguna.
- Backend menolak titik yang belum diterbitkan dan tidak memercayai phase, hadiah, atau dadu kiriman klien.
- Setiap request menyertakan `X-Device-Id`: UUID acak per instalasi, tidak terkait identitas pengguna.

| Endpoint | Request | Respons sukses |
|---|---|---|
| POST /encounter/start | `{encounterId, placeId}` | `{encounterId, chapterId, narration}` |
| POST /encounter/observe | `{encounterId, path, evidenceKind}` | `{encounterId, pass, comment}` |
| POST /encounter/roll | `{encounterId}` | `{encounterId, roll, rollOrigin: "server"}` |
| POST /encounter/resolve | multipart `{encounterId, shareToArchive, cardImage?}` | `{encounterId, card: {id, chapterId, path, stampVariant, rarityTier, evidenceKind, archiveUrl?}}` |

Aturan endpoint:
- `evidenceKind` (`sketch` \| `photo`) dilaporkan HP; `photo` hanya dikirim setelah foto lolos pemeriksaan cahaya dan buram. Server memvalidasi bentuk data dan mengundi `roll` 1..6; jenis bukti tidak memengaruhi dadu.
- `cardImage` adalah kartu akhir yang dirender setelah undian (`renderCard`, S3): JPEG ≤50 KB, tanpa EXIF, sudah berwatermark. Foto mentah tidak pernah dikirim.
- AI hanya menerima teks (referensi bab, nama tempat, jalur). Bila AI gagal atau lambat, server memakai fallback dari fixture.

Kode error:

| Kode | Arti |
|---|---|
| 404 | Identitas tidak dikenal |
| 409 | Urutan salah, atau identitas dipakai dengan input berbeda |
| 413 | Gambar > 50 KB |
| 422 | Payload tidak valid |
| 429 | Rate limit |

Respons error berbentuk `{code, message}`. Retry dengan identitas sama menghasilkan data yang sama.

## Tanya Penjaga: `POST /ask` (Worker, sudah berjalan)

Cloudflare Worker `tilas-ask` (`worker/`, [ADR-0007](adr/0007-tanya-penjaga-ai-worker.md)), dipanggil app lewat `AskApi` ke `BuildConfig.ASK_URL`. Bukan bagian dari backend FastAPI.

| Bagian | Isi |
|---|---|
| Header | `X-Device-Id`: UUID per instalasi (wajib, dipakai rate limit) |
| Request | `{placeId, question, history?: [{q, a}]}`: `placeId` dari katalog Demo; `question` 3–200 huruf tanpa URL; `history` maks. 2 giliran |
| Respons 200 | `{answer, speaker: "penjaga"\|"burung-pos", sources: [{title, uri}], searchSuggestionHtml}` |
| Error | `{code}`: 400 (`device_id_missing`, `invalid_json`, `unknown_place`, `question_*`), 413 `body_too_large`, 429 `rate_limited`, 502 `upstream_error`/`upstream_quota`/`unusable_reply`, 504 `upstream_timeout` |

- `answer` ditampilkan apa adanya (ketentuan Gemini API untuk hasil grounding); Worker membuang jawaban berisi HTML/URL atau lebih dari 600 huruf.
- `sources[].uri` adalah tautan pengalihan Google, dibuka di browser. `searchSuggestionHtml` dirender tanpa diubah di WebView tanpa JavaScript.
- `GET /health` → `{ok: true}`.

## Papan Arsip Bersama (target M3)

Galeri kartu per landmark. Pemain memilih per kartu apakah kartunya dibagikan. Bentuk endpoint, penyimpanan, dan moderasi ditetapkan bersama implementasinya (tiket M3 14–16).

## Offline pada mode live

Mengikuti [ADR-0002](adr/0002-live-outcomes-require-network.md):
- `STAMP` dan `CARD` membutuhkan backend. Jika roll timeout, retry dengan ID sama untuk membaca hasil.
- Tidak ada penyelesaian lokal di mode live.
- Yang boleh diantrekan hanya unggahan gambar arsip setelah kartu selesai. Album lokal tidak pernah ditimpa antrean ini.
- Mode Demo di build debug tetap memakai dadu lokal ([ADR-0001](adr/0001-debug-demo-and-live-boundary.md)).
