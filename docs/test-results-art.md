# Validasi aset · 29 November 2026

Tujuan: menyelaraskan aset Demo yang dimainkan dengan ilustrasi kantor pos yang dipilih pengguna. Scope B; tidak mengubah Room, GameRepository, GameViewModel, GPS atau protokol HTTP.

## Perubahan yang diverifikasi

- Sheet Burung Pos: 96×32, tiga frame 32×32, tepat 32 warna termasuk transparansi, alpha 0/255, kaki pada baseline 30. Posisi gambar asli antarcell tidak sejajar; normalisasi menyelaraskan kaki tanpa mengganti identitas. Manifest dan PNG dipakai langsung oleh Compose.
- Empat ilustrasi pengamatan: masing-masing 640×320, pixel-style dan berlabel Demo. Native text SURABAYA menggantikan lettering raster. Ilustrasi bukan foto atau representasi geografis tervalidasi.
- Cap Aksara/Pilar/Arus/Tepian × Terbalik/Rapi/Sayap berasal dari satu fungsi gambar untuk UI dan JPEG. Gambar yang ditampilkan kartu kini keluaran renderer 320×200 yang sama; metadata Album tetap di Room.
- Aset pindah ke drawable-nodpi supaya Android tidak mengalikan ukuran bitmap mengikuti density layar. Tidak menambah layanan berbayar.
- Teks hijau diperkuat menjadi #376357. Rasio hijau di atas krem 5.60:1; merah 5.41:1; ink 10.78:1. Lihat art/qa/text-contrast.json. Warna dan bentuk cap dilengkapi label native.
- Animasi sprite mengikuti lifecycle dan pengaturan animator Android. Adegan AR dan uji kelancaran animasi pada HP fisik tetap tugas terpisah.

## Bukti

- Local build: assembleDebug, testDebugUnitTest, lintDebug, assembleDebugAndroidTest BERHASIL; 18 unit test lulus. Lint 0 error / 16 warning (versi SDK/dependensi dan saran KTX). APK lokal dibangun ulang setelah perubahan komposisi kartu terakhir.
- Backend/konten/aset: 12 tes lokal lulus; [CI Backend contract 46174267250](https://github.com/Rkaaaa404/tilas/actions/runs/46174267250) lulus.
- Source aplikasi yang diverifikasi: `4534591`. [CI Android debug 46174267272](https://github.com/Rkaaaa404/tilas/actions/runs/46174267272) lulus.
- asset_report.py: sheet lolos dimensi/alpha/palet dan empat ilustrasi lolos dimensi; laporan tersimpan di art/qa/. Dua contact sheet sudah diperiksa.
- [Uji perangkat 46174267303](https://github.com/Rkaaaa404/tilas/actions/runs/46174267303) lulus pada emulator Android 15 / API 35: 15 instrumentation tests, termasuk 12 JPEG kartu dan safe inset landscape. Bukti: `docs/evidence-art/verified/`.
- Dua perjalanan penuh dengan force-stop PASS: portrait (dadu tetap 6) dan landscape font 150% (dadu tetap 3). Setelah resolve dan proses dibuka ulang, tepat satu kartu tetap berada di Album beserta pengamatan yang dipilih.
- Pemeriksaan visual final menemukan perbaikan sebelumnya sudah berlaku: karakter pemisah UTF-8 bersih, label Demo aman dari bilah navigasi landscape, ilustrasi monumen tidak terpotong. Seluruh 12 JPEG diperiksa melalui `art/cards-preview.png`. Ini bukti emulator, bukan uji HP fisik.

## Handoff dan batas

S2 kini memiliki sheet+manifest konkret di content/sprites. S3 tetap kompatibel: IllustratedSketch adalah input tambahan, Sketch dan Photo tetap tersedia. Rayka dapat memakai sheet yang sama pada AR/2D. Artwork preview bukan bukti AR tracking.

Fixture lama masih menggunakan ID `placeholder-postbird`; integrasi A perlu memetakan ID itu ke manifest Postbird atau memigrasikan konten secara eksplisit. UI saat ini memuat manifest Postbird secara langsung. Kontrak yang disepakati tidak mengartikan seluruh parser/scene sudah terhubung.

Skill `opengame-playability` ditambahkan sebagai adaptasi lokal dari protokol OpenGame, dengan atribusi dan commit sumber di `.claude/skills/SOURCES.md`; tanpa runtime web, API key, atau layanan berbayar baru.

Masih diperlukan: sprite Bung Tomo dan Sura–Baya setelah kurasi sumber, kabut/bayangan lantai untuk integrasi AR, CameraX/verifier, integrasi backend/Room v2, publikasi live/arsip, serta survei koordinat aman/akses/objek dan playtest perangkat fisik. Jangan menyatakan seluruh M3 atau seluruh aset produksi selesai.

APK lokal: android/app/build/outputs/apk/debug/app-debug.apk. Instal sebagai update dengan signing key yang sama agar Album bertahan; jangan uninstall/clear data. Alur Demo tetap Ambil surat → Kontrol Demo → dua bacaan dalam → buka → jalur → sketsa → dadu → kirim → Album.
