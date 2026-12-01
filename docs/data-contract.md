# Kontrak data v2 · M3

Status: kontrak bersama untuk M3–M4. Bagian "v1 (M1–M2, sudah berjalan)" menjelaskan kode saat ini; bagian v2 adalah target yang dibekukan pada sambungan S1–S4 ([BLUEPRINT §7](BLUEPRINT.md#7-pembagian-tugas-tim-2-orang--milestone)). Backend produksi belum diimplementasikan.

## Konten

### v1 (sudah berjalan)
Fixture `content/fixtures/surabaya-demo.json` memiliki `schemaVersion`, `mode`, `place`, `chapter`, dan `sources`. Place: id, name, osmId nullable, aliases[], lat/lon nullable (Demo), radiusM, surveyedAt nullable, publishedLive, chapterId, relation, accessNote. Chapter: id, kind, title, figure, sourceIds[], localNarration, story, sprite, prompts[]. Prompt: id, label, stamp, instruction, observation, sketch. Source: id, label, url nullable, status.

### v2 (sambungan S4, pemilik Anggota B)
`schemaVersion: 2`, dengan `places[]`, `chapters[]`, dan `sources[]` sebagai array agar Bab 1 dan Bab 2 berada dalam satu berkas. Field per item sama dengan v1. Setiap place menunjuk tepat satu `chapterId`. Aplikasi hanya membaca konten melalui `Content.kt` (pemilik Anggota A); backend membaca berkas yang sama.

## Progres lokal (Room)

### v1 (sudah berjalan)
Room schema diekspor pada `android/app/schemas`. Encounter: id UUID, mode, placeId, chapterId, phase, path nullable, evidenceKind nullable, roll nullable, rollOrigin nullable, resolvedAt nullable. Card: id, encounterId, mode, chapterId, path, stampVariant, evidenceKind, observation, createdAt (epoch milidetik). DAO saat ini hanya membaca satu encounter Demo (`WHERE mode = 'demo' LIMIT 1`).

Urutan aksi: belum mulai → MAP (ambil surat) → ARRIVED (dua bacaan valid) → ENVELOPE (buka) → OBSERVE (pilih/ganti jalur) → STAMP (kirim sketsa) → STAMP dengan roll tersimpan (lempar) → CARD (cap & kirim). Setiap aksi selesai setelah transaksi Room; UI baru bergerak mengikuti Flow database. Pada Demo: `rollOrigin=local`, `evidenceKind=sketch`.

`resolve` menambahkan kartu dan menandai encounter selesai dalam transaksi yang sama. Unique encounterId pada kartu, unique (mode, chapterId, path) pada kartu, foreign key encounter, dan satu encounter per (mode, chapterId). Repeated start/roll/resolve idempoten. Ketukan saat write berjalan dinonaktifkan. Angka random hanya diambil jika belum ada hasil.

### v2 (pemilik Anggota A)
Migrasi `1 → 2` non-destruktif (tanpa destructive migration). Perubahan:

- Encounter: tambah `qualityTier` nullable, `diceBonus` nullable (`0..1`), `baseRoll` nullable (`1..6`), `narration` nullable (teks dari server atau fallback lokal).
- Card: tambah `imagePath` nullable (file lokal gambar kartu ≤50 KB), `archiveUrl` nullable, `archiveUploadPending` (boolean, default false).
- DAO membaca encounter dan kartu berdasarkan `(mode, chapterId)`, bukan `LIMIT 1`, dan mendukung `mode = "live"`.
- `rarityTier` tidak disimpan; diturunkan dari `stampVariant` melalui `GameRules` (satu tabel: 1–2 Perunggu `Terbalik + panah`, 3–4 Perak `Rapi`, 5–6 Emas `Sayap`). Backend memakai tabel yang sama.
- Satu encounter per (mode, chapterId) tetap berlaku. Replay jalur kedua tetap di luar cakupan.

## HTTP API (sambungan S1, pemilik Anggota B)

Semua JSON UTF-8, versi kontrak 2. `encounterId` UUID dari klien. Backend menolak place yang belum diterbitkan; jangan percaya phase, hadiah, atau angka dadu kiriman klien. `mode` server ditentukan dari deployment (`TILAS_MODE=demo|live`), bukan klaim pengguna. Deployment demo menyajikan titik Demo agar endpoint bisa diuji sebelum survei; deployment live hanya menerima titik dari `surabaya-live.json`.

Setiap request menyertakan header `X-Device-Id` (UUID acak per instalasi, tidak terkait identitas pengguna). Server memakainya untuk `senderAlias` (alias acak yang dibuat server, mis. "Lelana-4F2A") dan rate limit unggahan.

| Endpoint | Request | Respons sukses |
|---|---|---|
| POST /encounter/start | `{encounterId, placeId}` | `{encounterId, chapterId, narration}` |
| POST /encounter/observe | `{encounterId, path, qualityTier, detectedSignal}` | `{encounterId, pass, diceBonus, comment}` |
| POST /encounter/roll | `{encounterId}` | `{encounterId, baseRoll: 1..6, bonus: 0..1, roll: 1..6, rollOrigin: "server"}` |
| POST /encounter/resolve | multipart `{encounterId, shareToArchive, cardImage?}` | `{encounterId, card: {id, chapterId, path, stampVariant, rarityTier, evidenceKind, archiveUrl?}}` |
| POST /encounter/{encounterId}/archive-image | multipart `{cardImage}` (unggahan tertunda setelah resolve) | `{archiveUrl}` |
| GET /places/{placeId}/archive | query `limit=20` | `{placeId, cards: [{id, senderAlias, path, stampVariant, rarityTier, comment, watermarkedImageUrl, createdAt}]}` |
| POST /admin/archive/{cardId}/hide | header token admin (hanya di server/env) | `{cardId, hidden: true}` |

- `qualityTier` dan `detectedSignal` dihasilkan HP. Server memvalidasi bentuk data, memberi `diceBonus` maksimal 1, dan membatasi `roll` maksimal 6. Server tidak dapat memverifikasi foto; bonus tidak diklaim anti-curang.
- `cardImage` (sambungan S3, dihasilkan Anggota A) adalah gambar kartu akhir yang dirender **setelah** undian di fase `CARD`: WebP/JPEG `≤ 50 KB`, tanpa EXIF, sudah berisi watermark Tilas dan cap. Foto mentah tidak pernah dikirim.
- AI di backend hanya menerima teks (lembar referensi tokoh, nama tempat, `detectedSignal`) dan mengembalikan narasi/catatan singkat. Bila AI gagal atau lambat, server mengembalikan narasi fallback dari fixture.

400 untuk payload salah, 404 untuk identitas tidak dikenal, 409 untuk urutan salah/identitas dipakai dengan input berbeda, 413 untuk gambar > 50 KB, 422 untuk data tidak valid, 429 untuk rate limit. Respons error `{code, message}`. Retry start, roll, resolve memakai identitas sama dan menghasilkan data stabil. Foto hanya dikirim sesudah consent pratinjau (dengan peringatan agar tidak memotret wajah orang); hapus EXIF dan file sementara. Kunci AI dan token admin hanya di server.

## Jelajah & Tangkap Landmark (Demo, sudah berjalan)

Bagian ini mengikuti [design/exploration-and-capture.md](design/exploration-and-capture.md) dan [ADR-0003](adr/0003-landmark-catalog-and-regions.md). Dibaca oleh `DemoContent.load` (`Content.kt`), divalidasi oleh `LandmarkCatalog.parse`, `Regions.parse` (`Landmarks.kt`) dan `DialogueGraph.validate` (`Dialogue.kt`); `LandmarksTest` memuat berkas asli sehingga konten rusak menggagalkan build. Bab template dibaca dari `fixtures/surabaya-demo-v2.json` (`suara-tertinggal`: Aksara/Pilar, `dua-bayang`: Arus/Tepian); beberapa landmark berbagi satu bab.

### Katalog landmark Demo: `content/places/surabaya-landmarks.json`
`schemaVersion: 1`, `mode: "demo"`, `snapshot: {source, fetchedAt, license: "ODbL"}`, `landmarks[]`. Landmark: `id`, `name`, `osmId`, `aliases[]`, `lat`, `lon`, `radiusM` (default 50), `kecamatanId`, `category` (`monumen` \| `museum` \| `gedung` \| `jembatan` \| `taman` \| `kapal`), `spriteId`, `keeperId` nullable (Penjaga; null = Burung Pos saja), `dialogueId`, `chapterId` (bab template), `blurb` (satu kalimat netral), `accessNote`, `surveyed: false`, `sources[]` (minimal URL objek OSM). Validator menolak koordinat di luar kecamatan yang disebut, `id` ganda, `surveyed: true`, dan mode selain `demo`. Isi saat ini: 12 landmark di 5 kecamatan, 3 dengan Penjaga.

### Batas kecamatan: `content/maps/surabaya-kecamatan.geojson`
FeatureCollection Polygon/MultiPolygon yang disederhanakan, properti `id`, `name`, `osmRelationId`; plus `metadata: {source, fetchedAt, license: "ODbL"}`. Diambil sekali (1 Desember 2026) lewat Nominatim (relasi administratif kecamatan, `polygon_threshold` 0.00025, koordinat dibulatkan 5 desimal; sekitar 52 KB untuk 31 kecamatan), tidak pernah dari Overpass/Nominatim saat bermain.

### Dialog VN: `content/dialogue/<dialogueId>.json`
`schemaVersion: 1`, `id`, `start` (id node), `nodes{}`. Teks dan label boleh memakai `{place}` (diisi nama landmark). Node: `speaker` (`burung-pos` \| `penjaga`), `portrait` (id ekspresi), `text`, lalu `next` (id node) atau `choices[]: {label, next}`, atau `path` (id jalur pengamatan, mengakhiri dialog dan memanggil `choose(path)`). Opsional `aiLine: true` di satu node: backend boleh mengganti teks node itu dengan satu kalimat AI text-only; teks lokal tetap fallback. Validator menolak node tak terjangkau, `next` yang hilang, dan dialog tanpa akhir `path`.

### Room v2 (Demo, sudah berjalan)
- Encounter: unik per `(mode, placeId)`, bukan `(mode, chapterId)`. `GameDao.encounter(placeId)`; landmark aktif dipilih pemain di peta (`GameViewModel.selected`).
- Card: unik per `encounterId`; indeks `(mode, chapterId, path)` dihapus karena dua landmark boleh memakai bab dan jalur yang sama. "Tertangkap" = ada kartu untuk `placeId` (`GameDao.observeCaptured`, join kartu ↔ encounter); progres kecamatan dan kabut dihitung oleh `Progress.of`, tanpa kolom status baru.
- `MIGRATION_1_2` non-destruktif: memetakan `demo-tugu-pahlawan` v1 ke `tugu-pahlawan` dan mengganti indeks. Diuji oleh `MigrationTest` (skema `android/app/schemas/.../2.json`).

## Offline pada mode live

Mengikuti [ADR-0002](adr/0002-live-outcomes-require-network.md): `STAMP` dan `CARD` membutuhkan backend. Jika roll request timeout, retry dengan ID sama untuk membaca hasil. Tidak ada penyelesaian lokal di mode live. Yang boleh diantrekan hanya unggahan gambar arsip setelah resolve berhasil (`archiveUploadPending = true`), dan Album lokal tidak pernah ditimpa oleh antrean ini. Mode Demo di build debug tetap memakai dadu lokal sesuai [ADR-0001](adr/0001-debug-demo-and-live-boundary.md).
