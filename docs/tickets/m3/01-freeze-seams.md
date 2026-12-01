# 01: Bekukan empat sambungan (S1–S4)

**What to build:** Kedua anggota menyepakati dan menuliskan bentuk akhir empat sambungan di BLUEPRINT §7 agar setelah ini masing-masing bisa bekerja tanpa menunggu: interface `EncounterApi` + DTO (S1), format sprite sheet + manifest (S2), signature fungsi `renderCard` (S3), dan schema konten v2 (S4). Anggota B mengirim versi placeholder S1–S3 (fake API, sprite sheet placeholder, stub renderer) di minggu pertama.

**Blocked by:** None (can start immediately)

**Status:** done

**Owner:** Anggota A (Rayka) + Anggota B (Ardhan)

- [ ] Nama fungsi, parameter, dan DTO `EncounterApi` cocok dengan tabel HTTP di kontrak data v2 (termasuk `X-Device-Id` dan kode error)
- [ ] Format manifest sprite disepakati (ukuran frame, jumlah frame per animasi, fps, baseline kaki) dan satu sheet placeholder tersedia
- [ ] Signature `renderCard(evidence, placeName, path, stampVariant): ByteArray` ditulis; hasil WebP/JPEG, `≤ 50 KB`, tanpa EXIF, dipanggil setelah undian; stub tersedia
- [ ] Contoh JSON schema konten v2 (array `places`, `chapters`, `sources`) disepakati
- [ ] Perubahan setelah tanggal pembekuan memerlukan persetujuan kedua anggota (dicatat di Comments)

## Comments

2026-11-28 — Pengguna mengonfirmasi bahwa Ardhan (B) dan Rayka (A) sudah menyepakati kontrak: "Sudah; gunakan kontrak yang ada". Persetujuan tidak lagi menghalangi implementasi. Deliverable fondasi dan batas integrasi dicatat di ../../design/b-foundation.md; checklist tetap terbuka sampai semua sambungan termasuk S2 tersedia.

- 2026-12-01: Pembekuan S1–S4 dikonfirmasi pengguna 28 November 2026; S1 interface/fake, S2 sheet+manifest, S3 renderCard, S4 fixture v2 tersedia.
