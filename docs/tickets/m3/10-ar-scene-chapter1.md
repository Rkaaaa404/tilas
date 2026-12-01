# 10: Adegan AR Bab 1

**What to build:** Di fase `ENVELOPE` pemain melihat sprite tokoh dan Burung Pos berdiri di lantai nyata dengan bayangan elips (ARCore/SceneView), atau menekan "Lanjut 2D" untuk melihat sprite yang sama di atas latar ilustrasi. Sprite dibaca dari sprite sheet + manifest (sambungan S2); memakai sheet placeholder sampai tiket 06 selesai.

**Blocked by:** 01 (bekukan sambungan)

**Status:** claimed: Rayka (A)

**Owner:** Anggota A (Rayka)

- [ ] Kode berada di paket AR baru; mengganti sheet placeholder dengan sprite final tidak memerlukan perubahan kode
- [ ] Sprite tajam (nearest-neighbor), billboard hanya pada sumbu vertikal, bayangan di lantai
- [ ] Bila ARCore tidak didukung atau lantai tidak terdeteksi, fallback 2D tersedia tanpa crash
- [ ] Sesi AR ditutup saat keluar layar; CameraX di fase `OBSERVE` bisa langsung membuka kamera
- [ ] Diuji di HP fisik bernama (yang mendukung ARCore dan, bila ada, yang tidak)

## Comments

- 2026-12-01: Mulai dikerjakan untuk semua landmark (Penjaga atau Burung Pos), bukan hanya Bab 1.
