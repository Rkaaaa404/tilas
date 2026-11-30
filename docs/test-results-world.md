# Validasi Halimun dan narator lokal — 29 November 2026

Source implementasi: `e012edd`; penguatan tes/screenshot: `ba7cded`. Lanjutan B di PR #3; tidak mengganti Room, repository, ViewModel, kamera atau scene AR milik A.

## Aset dan UI

Halimun: sheet 96×32, tiga frame 32×32, 14 warna termasuk transparansi, alpha cutout, baseline 30, idle 4 fps. Sumber imagegen mengikuti postal_courtyard, kemudian dinormalisasi deterministik. Script asset_report lulus; laporan `art/qa/halimun.json`, prompt/provenance `art/halimun-prompt.md`.

Meja cap menampilkan dua kabut dekoratif di samping Burung Pos sebelum roll. Saat hasil tersimpan, kabut dilepas dari composition dan motif cap tampil dengan label. Bayangan ellipse native menempatkan maskot di lantai ilustratif. Tidak menutup teks, tidak memakai kamera, tidak mengklaim tracking AR. Animasi menggunakan lifecycle dan manifest yang sama dengan Postbird; mode animasi Android nonaktif tetap menampilkan frame statis.

## Narator

42 tes backend/aset lokal lulus: schema teks, JSON rusak/terlalu panjang, field bonus terlarang, timeout/cancellation, HTTP wire format, body terlalu besar/tidak selesai, URL nonlokal/berkredensial ditolak, retry stabil, serta race ketika respons AI tiba setelah roll. Tiga pemeriksaan URL ditambahkan sesudah commit implementasi; tidak mengubah APK. Kandidat teks dibuat di luar transaksi lalu state diperiksa ulang sebelum disimpan. Provider tidak menerima foto, device ID, encounter ID atau angka dadu.

[CI backend](https://github.com/Rkaaaa404/tilas/actions/runs/46253967558) lulus dengan 42 tes. Default tetap fixture tanpa model. Smoke menggunakan **model nyata yang sudah terpasang** `qwen2.5-coder:7b` dua kali menghasilkan fallback sekitar 2,04 dan 2,013 detik. Ini membuktikan deadline/fallback pada layanan lokal, bukan keberhasilan kualitas atau kecepatan generasi model. Tes generasi sukses memakai provider/HTTP terkontrol. Belum ada klaim narator AI live di aplikasi.

## Android

[CI Android](https://github.com/Rkaaaa404/tilas/actions/runs/46253967562) lulus; 18 unit test. Build lokal assembleDebug/testDebugUnitTest/lintDebug/assembleDebugAndroidTest juga berhasil. Lint: 0 error / 16 warning. [Device acceptance ba7cded](https://github.com/Rkaaaa404/tilas/actions/runs/46253967598): 18 instrumentation tests lulus; force-stop portrait PASS (dadu 5 tetap), landscape font 150% PASS (dadu 6 tetap), Album tepat satu kartu. Screenshot sebelum/sesudah cap diperiksa: dua Halimun sebelum roll, tanpa Halimun dan motif cap terlihat sesudahnya. Bukti tersimpan di `docs/evidence-world-verified/`. Screenshot awal e012edd tertinggal satu frame; helper diperbaiki memakai capture root Compose tersinkron, dan sebelum snapshot meja cap menunggu state hasil transaksi Room. Journey tetap mencakup Aksara/Pilar, 12 kombinasi kartu, header font besar, force-stop portrait dan landscape 150% dengan orientasi nyata diperiksa.

## Mencoba

Panduan Android Studio dan checklist HP: [android-hp-validation.md](android-hp-validation.md). Pada pemeriksaan 30 November 2026 belum ada HP terhubung ke ADB; validasi fisik belum dilakukan.

Instal APK debug terbaru sebagai update dengan kunci penandatanganan yang sama, tanpa uninstall/clear data. Pada instalasi yang belum menyelesaikan surat, pilih jalur sketsa dan masuk meja cap; kabut ada sebelum dadu, kemudian hilang dan motif cap muncul. Album lama tetap utuh; surat yang sudah selesai tidak direset untuk memperlihatkan efek.

Untuk server: jalankan langkah `backend/README.md`. Model opsional hanya lewat environment server; API key tidak diperlukan. Lihat `docs/free-stack.md` untuk smoke dan batas model lokal.

World lengkap belum selesai: lihat `docs/world-assets-status.md`. Bung Tomo/Sura–Baya, panorama dua kartu, paket UI akhir dan scene AR masih terbuka. Siluet outdoor, animasi/FPS pada HP, GPS, kamera, kocokan serta tracking AR memerlukan perangkat fisik dan survei.
