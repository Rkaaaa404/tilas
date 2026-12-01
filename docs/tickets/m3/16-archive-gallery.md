# 16: Layar galeri Papan Arsip Bersama

**What to build:** Dari peta atau kartu, pemain membuka Papan Arsip Bersama suatu titik dan melihat kartu ber-watermark kiriman Lelana lain (alias, jalur, cap, tanggal), dengan keadaan kosong dan offline yang jelas.

**Blocked by:** 14 (endpoint arsip), 15 (klien Retrofit)

**Status:** claimed: Rayka (A)

**Owner:** Anggota B (Ardhan) (titik panggil navigasi: Anggota A (Rayka))

- [ ] Gambar dimuat dengan filter yang menjaga pixel art; daftar tidak tersendat
- [ ] Keadaan kosong, memuat, dan offline punya teks Indonesia sesuai GLOSSARY
- [ ] Target sentuh 48 dp dan teks mengikuti ukuran huruf sistem
- [ ] Layar berada di file baru; navigasi ditambahkan lewat satu titik panggil yang dipasang Anggota A

## Comments

- 2026-12-01: Dikerjakan Anggota A atas permintaan pengguna. Arsip Demo dipindah ke Cloudflare Worker + D1 + R2 (deploy publik), dengan persetujuan unggah per kartu, opsi "ingat pilihanku", dan pilihan yang bisa diubah di Pengaturan/Album.
