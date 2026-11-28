# Hasil live membutuhkan jaringan; yang diantrekan hanya unggahan arsip

Blueprint lama menyebut "sinkronisasi offline-first Room" dan kontrak data mengizinkan pemain "menyelesaikan lokal". Itu bertentangan dengan aturan `tilas` nomor 1 dan [ADR-0001](0001-debug-demo-and-live-boundary.md): hasil lokal hanya boleh ada di build debug Demo.

Keputusan untuk mode `live`:

- `MAP`, `ARRIVED`, `ENVELOPE`, dan `OBSERVE` boleh berjalan offline. Kedatangan tetap dikunci di Room, narasi memakai fallback lokal, dan verifikasi foto berjalan di HP.
- `STAMP` dan `CARD` membutuhkan backend. Bila offline, aplikasi tetap di `STAMP` dengan pesan "Butuh koneksi untuk Tera Cap" dan tombol coba lagi. Retry memakai `encounterId` yang sama sehingga hasil server stabil.
- Room menyimpan hasil server (roll, bonus, kartu) setelah respons diterima. Klien tidak pernah membuat angka dadu live sendiri.
- Satu-satunya hal yang diantrekan offline adalah unggahan gambar kartu ke Papan Arsip Bersama, dan hanya setelah server sudah menyelesaikan kartunya (`/encounter/resolve` berhasil tanpa gambar, lalu gambar diunggah ulang saat online). Album lokal tidak pernah ditimpa oleh antrean ini.

Mode Demo pada build debug tetap mengikuti ADR-0001 (dadu lokal, `tilas-demo.db`).

Konsekuensi: demo kelas tanpa internet memakai mode Demo. Uji lapangan live memerlukan data seluler, dan ini dicatat di laporan uji.
