# 03: Fungsi verifikasi foto on-device

**What to build:** Fungsi murni yang menilai sebuah foto: kecerahan rata-rata, ketajaman (variansi Laplacian), kepadatan tepi (Sobel), dan rasio tepi vertikal opsional untuk jalur Pilar, lalu menggabungkannya menjadi `qualityTier` dan alasan penolakan yang bisa ditampilkan ("terlalu gelap", "goyang").

**Blocked by:** None (can start immediately)

**Status:** done

**Owner:** Anggota A (Rayka)

- [ ] Ditulis test-first (`tdd`) dengan gambar contoh kecil: gelap, overexposed, blur, tajam bertekstur, polos
- [ ] Ambang batas berupa konstanta bernama yang mudah dituning di perangkat
- [ ] Bekerja pada array piksel sehingga bisa diuji di unit test JVM tanpa perangkat
- [ ] Waktu proses satu foto ukuran kerja (mis. sisi panjang 640 px) diukur dan dicatat

## Comments

- 2026-12-01: Mulai dikerjakan bersama tiket 09.
- 2026-12-01: `PhotoCheck.kt` + `PhotoCheckTest` (9 tes, citra sintetis). Ambang konstanta bernama; kalibrasi luar ruangan masih terbuka di tiket 07.
