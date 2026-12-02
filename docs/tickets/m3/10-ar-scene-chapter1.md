# 10: Adegan AR Bab 1

**What to build:** Di fase `ENVELOPE` pemain melihat sprite tokoh dan Burung Pos berdiri di lantai nyata dengan bayangan elips (ARCore/SceneView), atau menekan "Lanjut 2D" untuk melihat sprite yang sama di atas latar ilustrasi. Sprite dibaca dari sprite sheet + manifest (sambungan S2); memakai sheet placeholder sampai tiket 06 selesai.

**Blocked by:** 01 (bekukan sambungan)

**Status:** done

**Owner:** Anggota A (Rayka)

- [x] Kode berada di paket AR baru (`ui/ar/EnvelopeScene.kt`); sprite dibaca dari `penjagaGrid` / `sprites/postbird.png`
- [x] Sprite tajam (nearest-neighbor), billboard hanya pada sumbu vertikal, bayangan di lantai
- [x] Bila ARCore tidak didukung, belum terpasang, atau izin kamera ditolak, fallback 2D tersedia tanpa crash
- [x] Sesi AR ditutup saat keluar layar; CameraX di fase `OBSERVE` bisa langsung membuka kamera
- [ ] Diuji di HP fisik bernama: yang mendukung ARCore sudah (25069PTEBG); HP tanpa ARCore belum ada

## Comments

- 2026-12-02: Selesai di 25069PTEBG. Lantai yang mengilap butuh beberapa detik untuk terdeteksi. Fallback 2D hanya diuji lewat tombol, belum di HP tanpa ARCore.
- 2026-12-01: Mulai dikerjakan untuk semua landmark (Penjaga atau Burung Pos), bukan hanya Bab 1.
