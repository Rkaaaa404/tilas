# 18: Jelajah & Tangkap Landmark (Demo)

**What to build:** Peta diorama sebagai beranda, Kabut Halimun per kecamatan, katalog landmark Demo dengan minimal satu landmark per kecamatan, dialog VN (Burung Pos + Penjaga), momen tangkap layar penuh dengan kartu 3D, Menu Wilayah, dan Album. Desain: docs/design/exploration-and-capture.md, ADR-0003.

**Blocked by:** 02, 04

**Status:** done

**Owner:** Anggota A (Rayka)

- [x] 31 kecamatan dari snapshot OSM; kabut tersibak saat landmark pertama tertangkap
- [x] 44 landmark, minimal satu per kecamatan, divalidasi `LandmarkCatalog` dan `LandmarksTest`
- [x] Dialog VN dengan 3 Penjaga orisinal dan bab netral `sudut-kota`
- [x] Room v2 per landmark, tahan recreate dan tutup/buka database
- [x] Diuji di HP fisik 25069PTEBG (21 instrumented test, termasuk katalog 44 landmark)

## Comments

- 2026-12-01: Ditulis setelah pekerjaan selesai agar riwayat tiket lengkap. Diuji ulang di HP dengan 44 landmark (OK 21 tests).
