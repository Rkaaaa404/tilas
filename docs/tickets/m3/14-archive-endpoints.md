# 14: Endpoint Papan Arsip Bersama

**What to build:** Kartu pos ber-watermark bisa dibagikan dan dilihat per lokasi: `resolve` menerima `cardImage` opsional, endpoint unggahan tertunda menerima gambar setelah resolve, dan `GET /places/{placeId}/archive` mengembalikan kartu terbaru dengan `senderAlias` acak dari `X-Device-Id`. Rate limit dan penyembunyian oleh admin ada di M4.

**Blocked by:** 08 (alur inti FastAPI)

**Status:** claimed: Rayka (A)

**Owner:** Anggota B (Ardhan)

- [ ] Gambar > 50 KB ditolak 413; gambar disimpan tanpa EXIF
- [ ] Gambar hanya disimpan bila `shareToArchive = true`
- [ ] Alias stabil per perangkat dan tidak memuat data pribadi
- [ ] Unggahan tertunda hanya untuk kartu yang sudah resolve, dan idempoten
- [ ] Tes backend untuk alur di atas

## Comments

- 2026-12-01: Dikerjakan Anggota A atas permintaan pengguna. Arsip Demo dipindah ke Cloudflare Worker + D1 + R2 (deploy publik), dengan persetujuan unggah per kartu, opsi "ingat pilihanku", dan pilihan yang bisa diubah di Pengaturan/Album.
