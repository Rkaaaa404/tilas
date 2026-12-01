# 09: Perjalanan Pengamatan kamera (Demo)

**What to build:** Di fase `OBSERVE` pemain memotret objek dengan CameraX dan melihat hasil pemeriksaan (ambil ulang bila gelap/blur). Jalur Aksara memakai OCR ML Kit bundled. Foto yang lulus dihapus EXIF-nya dan disimpan, `qualityTier` dan bonus +1 tersimpan di Room, dan undian Demo memakai bonus itu. Bila izin kamera ditolak, jalur sketsa tetap bisa dipakai tanpa bonus.

**Blocked by:** 03 (fungsi verifikasi foto), 04 (Room v2)

**Status:** done

**Owner:** Anggota A (Rayka)

- [ ] Izin kamera diminta saat dibutuhkan; menolak tidak memblokir surat
- [ ] Foto gelap/blur menampilkan alasan dan tombol ambil ulang; foto tajam menampilkan `Jejak Sangat Jelas ★`
- [ ] OCR memakai model bundled (tanpa Play Services)
- [ ] File sementara dihapus; foto tersimpan tanpa EXIF
- [ ] Bonus +1 tersimpan dan undian Demo maksimal 6; force-stop di tengah fase melanjutkan dengan benar
- [ ] Diuji di HP fisik bernama (siang hari dan ruang gelap)

## Comments

- 2026-12-01: Mulai dikerjakan. Bonus dan foto disimpan di Room v3.
- 2026-12-01: `ui/CameraObserve.kt` (CameraX + OCR ML Kit bundled), Room v3, `usePhoto`, bonus maks 6. Diuji di HP 25069PTEBG (lihat test-results).
