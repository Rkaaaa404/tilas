# Kontrak data v1 · M1

Status: kontrak bersama, bukan backend yang sudah berjalan. Android M1 hanya memakai Room dan asset lokal; tidak membuat request HTTP, tidak meminta izin, tidak memerlukan API key.

## Konten

Fixture `content/fixtures/surabaya-demo.json` memiliki `schemaVersion`, `mode`, `place`, `chapter`, dan `sources`. Place: id, name, osmId nullable, aliases[], lat/lon nullable (Demo), radiusM, surveyedAt nullable, publishedLive, chapterId, relation, accessNote. Chapter: id, kind, title, figure, sourceIds[], localNarration, story, sprite, prompts[]. Prompt: id, label, stamp, instruction, observation, sketch. Source: id, label, url nullable, status.

## Progres lokal

Room schema diekspor pada `android/app/schemas`. Encounter: id UUID, mode, placeId, chapterId, phase, path nullable, evidenceKind nullable, roll nullable, rollOrigin nullable, resolvedAt nullable. Card: id, encounterId, mode, chapterId, path, stampVariant, evidenceKind, observation, createdAt (epoch milidetik).

Urutan aksi: belum mulai → MAP (ambil surat) → ENVELOPE (buka) → OBSERVE (pilih/ganti jalur) → STAMP (kirim sketsa) → STAMP dengan roll tersimpan (lempar) → CARD (cap & kirim). Setiap aksi selesai setelah transaksi Room; UI baru bergerak mengikuti Flow database. `rollOrigin=local`, `evidenceKind=sketch`.

`resolve` menambahkan kartu dan menandai encounter selesai dalam transaksi yang sama. Unique encounterId pada kartu, unique (mode, chapterId, path) pada kartu, foreign key encounter, dan satu encounter per (mode, chapterId) pada M1. Repeated start/roll/resolve idempoten. Ketukan saat write berjalan dinonaktifkan. Angka random hanya diambil jika belum ada hasil. Nilai 1–2 → Terbalik + panah, 3–4 → Rapi, 5–6 → Sayap.

M1 sengaja tidak mendukung replay untuk cap jalur kedua. Perlu migrasi schema dan aturan encounter kunjungan ulang sebelum fitur itu ditambahkan. Tidak memakai destructive migration.

## Rancangan HTTP untuk M3

Semua JSON UTF-8, versi kontrak 1. `encounterId` UUID dari klien. Backend harus menolak place yang belum diterbitkan/live tidak valid; jangan percaya phase, hadiah, atau angka dadu kiriman klien. `mode` server ditentukan dari katalog/deployment, bukan klaim pengguna.

| Endpoint | Request | Respons sukses |
|---|---|---|
| POST /encounter/start | `{encounterId, placeId}` | `{encounterId, chapterId, narration}` |
| POST /encounter/observe | `{encounterId, path, qualityTier, detectedSignal}` (verifikasi foto on-device: OCR/ketajaman/kontras; AI backend hanya merespons teks dialog/catatan singkat agar hemat token) | `{encounterId, pass, diceBonus, comment}` |
| POST /encounter/roll | `{encounterId}` | `{encounterId, baseRoll: 1..6, bonus: 0..1, roll: 1..6, rollOrigin: "server"}` |
| POST /encounter/resolve | multipart/JSON `{encounterId, shareToArchive, watermarkedCardImage?}` (gambar kartu pos ≤50 KB WebP/JPEG ber-watermark Tilas tanpa EXIF) | `{encounterId, card: {id, chapterId, path, stampVariant, rarityTier, evidenceKind, archiveUrl?}}` |
| GET /places/{placeId}/archive | query `limit=20` | `{placeId, cards: [{id, senderAlias, path, stampVariant, rarityTier, comment, watermarkedImageUrl, createdAt}]}` |

400 untuk payload salah, 404 untuk identitas tidak dikenal, 409 untuk urutan salah/identitas dipakai dengan input berbeda, 422 untuk data tidak valid. Respons error `{code, message}`. Retry start, roll, resolve memakai identitas sama dan menghasilkan data stabil. Foto hanya sesudah consent pratinjau; hapus EXIF dan file sementara, default simpan jenis jejak saja. Kunci AI hanya di server.

Jika roll request timeout, retry ID sama untuk membaca hasil. Bila pemain memilih menyelesaikan lokal, album lokal tetap sumber tampilan dan tidak boleh ditimpa server. Kontrak pembatalan/rekonsiliasi server masih harus dirancang dan diuji pada M3; tidak diklaim tersedia M1.

M2 menambah fase ARRIVED sebelum ENVELOPE, tanpa perubahan struktur tabel Room. Kedatangan tersimpan setelah dua pembacaan valid. Hasil lokal dibatasi build debug. Peta/GPS nyata terpisah dari progres Demo; backend produksi belum diimplementasikan.
