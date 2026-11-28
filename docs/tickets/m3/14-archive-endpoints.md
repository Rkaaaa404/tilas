# 14: Endpoint Papan Arsip Bersama

**What to build:** Kartu pos ber-watermark bisa dibagikan dan dilihat per lokasi: `resolve` menerima `cardImage` opsional, endpoint unggahan tertunda menerima gambar setelah resolve, dan `GET /places/{placeId}/archive` mengembalikan kartu terbaru dengan `senderAlias` acak dari `X-Device-Id`. Rate limit dan penyembunyian oleh admin ada di M4.

**Blocked by:** 08 (alur inti FastAPI)

**Status:** ready-for-agent

**Owner:** Anggota B (Ardhan)

- [ ] Gambar > 50 KB ditolak 413; gambar disimpan tanpa EXIF
- [ ] Gambar hanya disimpan bila `shareToArchive = true`
- [ ] Alias stabil per perangkat dan tidak memuat data pribadi
- [ ] Unggahan tertunda hanya untuk kartu yang sudah resolve, dan idempoten
- [ ] Tes backend untuk alur di atas

## Comments
