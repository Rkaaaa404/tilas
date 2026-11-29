# Pemeriksaan B · 28 November 2026

Scope: Ardhan/B; Rayka/A. Kontrak S1–S4 telah disetujui pengguna. MainActivity hanya menerima perubahan pemanggilan komponen tampilan. Database, repository, ViewModel, adaptor GPS dan sensor tidak diubah pada pekerjaan B.

## Hasil dan bukti

- Backend lokal: 9 tes lulus; CI Backend contract 46140778529 lulus. Mencakup retry sesudah proses server baru, urutan aksi, isolasi perangkat, validasi input, bonus, 12 request roll bersamaan (satu undian), batas gambar, dan referensi fixture v2.
- Source yang diuji: `2547a7e`. Build lokal `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` berhasil. 18 unit test Android lulus; lint 0 error, 16 warning (saran versi dependensi/SDK, lokasi bitmap dan KTX). CI [Android debug](https://github.com/Rkaaaa404/tilas/actions/runs/46140778494) juga lulus.
- [Device acceptance](https://github.com/Rkaaaa404/tilas/actions/runs/46140778646): 13/13 instrumentation lulus di emulator Pixel 2 API 35 / Android 15, termasuk JPEG renderer. Smoke force-stop PASS: dadu 2 sebelum/sesudah, tepat satu kartu, sisi belakang mempertahankan pengamatan. Bukti ada di [evidence-b/verified](evidence-b/verified/).
- Screenshot welcome, arrival, stamp, postcard dan sisi belakang setelah restart telah diperiksa secara visual. Ini bukan pengujian font besar/landscape atau perangkat fisik.
- Percobaan UI awal: 12/12 instrumentation lulus pada API 35; smoke force-stop menemukan posisi gulir sisi belakang kartu tidak direset. Perbaikan mengaitkan scroll dengan sisi kartu, tanpa mengubah penyimpanan.
- Lint lokal pertama gagal ketika berkas renderer baru masuk selama build berjalan. Tidak ada aturan lint yang dinonaktifkan; build lengkap diulang pada source final.

## Batas handoff

S1 interface/fake debug dan empat endpoint backend tersedia. S3 renderer JPEG 320×200 tersedia terpisah. S4 fixture v2 dua bab Demo tersedia, v1 tetap identik. A masih perlu menyambungkan API/renderer dan parser v2. S2 sprite sheet/manifest AR belum tersedia. Landing illustration bukan sprite AR.

Belum selesai: CameraX/verifier, ARCore/fallback sprite, Retrofit live, Room v2, deployment publik HTTPS, AI eksternal, galeri/moderasi/unggahan tertunda, dan konten sejarah final. Tidak ada klaim semua M3 selesai. Demo Android masih offline dan satu bab; backend ini fondasi integrasi B, bukan mode live yang sudah dapat dimainkan.

## Cara mencoba di HP

Android 8.0/API 26+. Instal APK debug dari artifact workflow Android debug yang lulus, atau hasil build lokal. Buka **Ambil surat pertama → Kontrol Demo → Bacaan di dalam (Demo)** dua kali, lalu **Buka surat → pilih jalur → Gunakan sketsa ini → Lempar dadu → Cap & kirim surat**. Buka Album, paksa berhenti melalui Pengaturan Android, buka kembali, baca kedua sisi kartu. Jangan clear data/uninstall.

Tab Peta menampilkan fondasi MapLibre/OSM dan izin GPS; katalog live masih kosong. Tidak perlu Google Maps key, penyedia AI berbayar atau server untuk menyelesaikan Demo.

## Survei dan perangkat fisik

Tugu Pahlawan dan Taman Sejarah masih kandidat. Ukur titik berdiri aman, koordinat/akurasi GPS, radius, akses/jam/biaya/izin foto, ID OSM/alias, dua objek publik yang benar-benar terlihat, cahaya/sinyal dan batas administratif. Audit sumber sejarah/legenda dan versi adaptasi. Catat perangkat, tanggal, surveyor dan bukti; jangan mengisi data terkaan.

Emulator tidak membuktikan AR tracking, kualitas OCR/foto, GPS drift, rasa kocokan/haptic, konsumsi baterai, reboot HP atau kenyamanan luar ruangan. Uji perangkat fisik dan playtest lima orang tetap diperlukan; daftar rinci ada di field-survey.md.
