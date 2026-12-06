# Bukti diambil di lokasi

Status: diterima (5 Desember 2026). Mengubah aturan 4 (kedatangan dikunci) pada satu hal: kunci kedatangan menyimpan progres, tetapi tidak lagi membuka langkah foto dari mana saja.

Masalahnya: setelah `ARRIVED` tersimpan di Room, pemain bisa pergi, menekan "Lanjutkan surat", lalu memotret di tempat lain. Foto kehilangan realismenya, dan kita tidak tahu di mana foto diambil.

Keputusan:
- Kunci kedatangan tetap ada. Dialog, jalur yang dipilih, dan dadu bertahan saat GPS meleset atau app ditutup.
- Langkah `OBSERVE` (foto atau sketsa) membutuhkan `EvidenceGate`: bacaan GPS berumur ≤30 detik, akurasi ≤25 m, dan jarak ≤ `radiusM + accuracyM` (toleransi drift). Lokasi simulasi ditolak. Aturan ini fungsi murni dengan tes (`EvidenceGateTest`).
- Tombol "Ambil foto" dan "Pakai sketsa saja" terkunci dengan pesan jarak di luar gerbang. `GameViewModel` memeriksa ulang sebelum menyimpan, jadi UI bukan satu-satunya penjaga.
- Lokasi saat bukti diambil (`evidenceLat`, `evidenceLon`, `evidenceAccuracyM`) disimpan di `encounters` (Room v5) dan ditampilkan di belakang kartu sebagai koordinat foto, misalnya "Dipotret di 7.24580° LS · 112.73780° BT" (`GeoPoint.latLonText`); kartu tanpa lokasi menulis "Titik foto tidak tercatat". Foto tetap disimpan ulang tanpa EXIF.
- Mode debug rahasia (ADR-0005) melewati gerbang ini, sama seperti Teleport melewati perjalanan.

Akibatnya: kartu lama (sebelum v5) dan kartu dari mode debug tanpa lokasi tidak menampilkan baris jarak. Lokasi bukti hanya tersimpan di HP; dalam mode live, ini menjadi masukan bagi server, bukan hasil yang diputuskan klien.
