# Hasil pengujian M1 + fondasi M2

Tanggal: 28 November 2026. Branch: codex/m2-free-sensors, repo Rkaaaa404/tilas. Build debug 0.2.0-m2, applicationId id.tilas.demo. Ini bukti software Demo/fondasi, bukan pengesahan seluruh fitur FP atau survei lapangan.

## Build dan aturan murni

Windows, Java 21.0.11, Gradle 9.6.0, AGP 9.4.1, SDK 36. Perintah dari android/: `gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --no-daemon` (heap lokal 1024 MB, 2 workers).

17 unit test lulus (3 GameRules + 14 SensorRules). Regresi akurasi 20 m pada radius 10 m gagal sebelum perbaikan, kemudian lulus setelah ambang menjadi min(25 m, radius). Pengujian sensor mencakup raw accelerometer dengan filter gravitasi dan linear acceleration, noise/berjalan, benturan tunggal, interval terlalu cepat, rearm, serta hanya satu event.

APK lokal: android/app/build/outputs/apk/debug/app-debug.apk, 61,900,417 bytes. SHA-256: `457E12D3F0A943C04738B49D2569C979CEBCB580ECA6C06E5DF06BFA2DBDD6D2`. APK berisi native library beberapa ABI MapLibre; hash CI berbeda karena debug signing/environment.

## Batas bukti

Belum ada pengujian HP fisik, survei titik, kalibrasi goyangan, drift GPS, atau playtest lima orang. Kamera/AR, backend/AI dan aset final belum diimplementasikan. Live catalog sengaja kosong. Tes sintetis tidak membuktikan keberhasilan kunjungan nyata.

Lihat docs/evidence-m2 untuk bukti run baru; docs/evidence tetap arsip M1. Review kode berada di docs/review-m2.md dan pekerjaan lapangan di docs/tickets/m2/02-field-validation.md.

## Build dan CI aktual

Build lokal akhir berhasil; lint 0 error dan 14 warning (terutama versi dependency/target, opsi KSP, dan API deprecated). Tidak ada klaim warning-free. CI run https://github.com/Rkaaaa404/tilas/actions/runs/46096919128 berhasil membangun APK dan APK test, menjalankan unit test dan lint. Artifact tilas-debug-apk tersedia pada run tersebut.

Run CI pertama gagal pada paket SDK legacy `tools`; workflow diperbaiki menjadi `platform-tools`. Satu run paralel sempat gagal resolve plugin Compose dari repository publik; run lain pada commit yang sama berhasil, dan run gagal dijalankan ulang.

Emulator awal kekurangan ruang untuk memasang APK universal. Ambang ruang minimum emulator sementara diturunkan untuk instalasi x86_64 lalu dikembalikan ke nilai semula; aplikasi lain tidak dihapus. Percobaan instrumentasi yang terlanjur memakai APK M1 lama tercatat sebagai install-mismatch, bukan bukti M2. Setelah versionCode 2 terverifikasi, 11/12 tes lulus; satu assertion UI terlalu cepat membaca sebelum Flow Room tampil. Tes diperbaiki untuk menunggu state tersimpan.

## Sinkronisasi dengan pekerjaan tim

Setelah build di atas, origin/main dipull fast-forward sampai c1c5590. Tim sudah menggabungkan PR #1 dan menetapkan BLUEPRINT.md/GLOSSARY.md sebagai SSOT, kamera/AR untuk A serta backend/konten/visual untuk B. Satu perubahan fixture hanya mengganti label sumber blueprint; APK/hash dan bukti build di laporan ini berlaku untuk kode dfd71b6 sebelum pull tersebut, bukan klaim build ulang seluruh HEAD baru. Narasi vision pada dokumen M2 lama adalah rencana historis; rencana terbaru memakai verifikasi foto on-device dan AI teks saja.

## Hasil perangkat dan pemeriksaan yang belum selesai

Emulator Medium_Phone_API_36.1 (Android 16/API 36, x86_64): run dengan APK M2 yang benar menghasilkan 11/12 lulus (4 katalog, 6 persistensi, 1 layar tanpa izin). Tes perjalanan gagal pada assertion sebelum emisi Room; perbaikan penantian sudah dibangun dan lolos CI. Pengulangan sesudah perbaikan terhenti dengan INSTRUMENTATION_ABORTED: System has crashed; percobaan berikutnya tidak menghasilkan progres dan emulator dihentikan. Karena itu tidak ada klaim 12/12 lulus pada M2.

Bukti force-stop M1 tetap ada di docs/evidence dan enam tes Room M2 lulus, termasuk ARRIVED bertahan, dadu stabil, satu kartu dan rollback saat gagal. Smoke force-stop serta screenshot OSM versi M2 belum berhasil dijalankan dalam sesi ini. Skrip map_smoke.py belum tervalidasi dan tidak dihitung sebagai bukti peta ter-render. Perubahan sementara ambang storage dan ukuran/density layar emulator telah dikembalikan; aplikasi lain tidak dihapus.
