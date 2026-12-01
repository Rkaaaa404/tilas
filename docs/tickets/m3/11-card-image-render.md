# 11: Render gambar Kartu Pos

**What to build:** Setelah undian, aplikasi merender gambar kartu `320×200` berisi foto bersih atau sketsa, Watermark Kartu Pos Tilas (`TILAS · KANTOR POS HALIMUN · [Nama Lokasi] · [Jalur]`), dan cap hasil undian, dikompresi `≤ 50 KB`, lalu menampilkannya di sisi depan kartu dan di Album. Anggota B membuat fungsi murni `renderCard` (sambungan S3) beserta bingkai kartu dan template watermark; cap boleh placeholder sampai aset 4 motif × 3 tier selesai di M4. Anggota A memanggilnya setelah undian dan menampilkan hasilnya.

**Blocked by:** 01 (bekukan sambungan). Pemasangan di kartu oleh Anggota A dilakukan setelah 09 (perjalanan Pengamatan kamera).

**Status:** done

**Owner:** Anggota B (Ardhan) (pemasangan di kartu: Anggota A (Rayka))

- [ ] Renderer berada di paket kartu baru dan bisa diuji tanpa perangkat (unit test dengan foto padat detail dan sketsa)
- [ ] Ukuran hasil selalu `≤ 50 KB`; watermark dan cap terbaca jelas; tidak ada EXIF pada hasil
- [ ] Bingkai kartu dan template watermark dicatat di `art/credits.csv`
- [ ] Anggota A: gambar dirender sekali per kartu, tampil di sisi depan kartu dan Album, dan bertahan setelah force-stop
- [ ] Byte gambar tersedia untuk dikirim ke `resolve` sesuai S3

## Comments

- 2026-12-01: Renderer (bagian B) selesai dan dipakai untuk kartu sketsa. Kartu foto dan penyimpanan imagePath dikerjakan bersama tiket 09.
- 2026-12-01: Kartu foto/sketsa dirender setelah resolve ke filesDir/cards (≤50 KB, tanpa EXIF) dan ditampilkan di tangkap/Album.
