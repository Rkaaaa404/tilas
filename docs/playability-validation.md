# Validasi pengalaman Demo — 29 November 2026

Kelanjutan bagian Ardhan/B setelah PR #2 digabung ke main (`215e210`). Mengikuti aturan Tilas dan skill opengame-playability. Room, GameRepository, GameViewModel, sensor dan kontrak A tidak diubah.

## Perbaikan

Preview kartu sebelumnya melakukan decode gambar, render, kompresi JPEG dan decode hasil di thread UI saat komposisi. Sekarang pekerjaan itu berjalan di Dispatchers.Default. Bingkai mempertahankan rasio 8:5 ketika menyiapkan gambar sehingga tata letak tidak meloncat. State gambar mengikuti identitas jalur/cap/tempat; pergantian membatalkan producer lama dan tidak memberi label kartu baru pada gambar lama.

Ini menghapus pekerjaan bitmap dari thread UI, bukan klaim 60 fps: frame timing, panas dan daya tetap perlu profiling pada HP fisik. Tidak menambahkan efek berat, layanan atau dependensi.

## Cakupan yang diperiksa

| Fitur | Bukti / batas |
|---|---|
| Aksara dan Pilar | Perjalanan UI masing-masing sampai kartu/Album; recreation dan kembali membaca kartu |
| Empat ilustrasi × tiga cap | Uji UI membandingkan fingerprint piksel dari 12 gambar yang tampil; perubahan pilihan cepat harus menghasilkan kartu terakhir |
| Renderer ekspor | Uji dimensi 320×200, JPEG ≤50 KB, tanpa EXIF, 12 kombinasi berbeda |
| Backend empat jalur × tiga cap | Start → observe → roll → resolve, lalu buka ulang database: identitas kartu, jalur, tier dan hasil tetap sama |
| Dadu sekali dan kartu tahan restart | Smoke force-stop setelah roll dan setelah resolve; Album tepat satu kartu, portrait dan landscape font 150% |
| Sprite Postbird | Palet, alpha, dimensi, indeks frame dan baseline diuji; lifecycle animation tersedia, kelancaran gerak belum diukur di HP |
| Peta/GPS | Fallback tanpa izin dan katalog live kosong diuji; koordinat nyata dan tile online belum dibuktikan pada HP |
| Kamera, AR, narator AI, arsip | Belum terintegrasi; tidak dinyatakan berfungsi |

Arus/Tepian merupakan variasi aset dan backend yang tervalidasi, belum bab playable pada aplikasi v1. Tidak ada penambahan surat atau pengacakan narasi terselubung. A tetap perlu menghubungkan parser konten v2 dan memetakan ID sprite fixture lama.

## Hasil

- Local Gradle assembleDebug, testDebugUnitTest, lintDebug, assembleDebugAndroidTest: berhasil; 18 unit test; lint 0 error / 16 warning.
- Backend/konten/aset: 24 tes lokal lulus, termasuk 12 kasus jalur/cap dan persistensi baru. Dua warning deprecation dari dependency lokal, tanpa kegagalan.
- [CI Android e0e16d2](https://github.com/Rkaaaa404/tilas/actions/runs/46218070487) berhasil.
- [Device acceptance e0e16d2](https://github.com/Rkaaaa404/tilas/actions/runs/46218070538): **17 instrumentation tests lulus**; termasuk 12 fingerprint kartu dan perjalanan Aksara baru. Kedua smoke melaporkan PASS, tetapi pemeriksaan screenshot menemukan mode yang meminta landscape ternyata portrait sesudah restart. Bukti itu hanya membuktikan restart dan font 150%, bukan landscape. Script kini mengunci orientasi lewat WindowManager dan menguji lebar PNG > tingginya pada setiap snapshot; hasil final dicatat di bawah.
- Pemeriksaan visual juga menemukan header terlalu rapat pada font 150%. Label kini mendapat ruang terukur dan dapat membungkus; regression test memakai lebar 360 dp dan font 150%.
- Tambahan 12 kasus backend tersimpan pada commit `61a7313`; tidak mengubah kode APK yang diuji pada e0e16d2.

### Hasil final — source 67601fe

- [Android build](https://github.com/Rkaaaa404/tilas/actions/runs/46221025577) dan [backend 24 tes](https://github.com/Rkaaaa404/tilas/actions/runs/46221025589) lulus.
- [Device acceptance](https://github.com/Rkaaaa404/tilas/actions/runs/46221025574): **18 instrumentation tests lulus**, termasuk regresi header pada font besar.
- Portrait PASS (dadu 2 sebelum/sesudah restart); landscape font 150% PASS (dadu 3). Setiap screenshot landscape harus memiliki lebar lebih besar dari tinggi; tes gagal bila orientasi kembali ke portrait. Album tetap tepat satu kartu dan catatan Aksara tetap terbaca.
- Screenshot final diperiksa: landscape 1920×1080 tetap mendatar sesudah restart, header tidak berdesakan, dan kartu Aksara sesuai catatan tersimpan. Bukti ringkas: `docs/evidence-playability-verified/` (log, hasil JSON, portrait Aksara dan landscape). Isi panjang tetap digulir; screenshot bukan klaim seluruh cerita muat dalam satu layar.

## Mencoba di HP

Instal APK debug sebagai update dengan signing key yang sama; jangan uninstall atau clear data bila ingin mempertahankan Album. Untuk instalasi baru: Ambil surat pertama → Kontrol Demo → dua Bacaan di dalam → Buka surat → pilih Simpan kata atau Simpan bentuk → Gunakan sketsa → Lempar dadu → Cap & kirim → Album → Baca kartu → Balik kartu. Tutup paksa dan buka ulang untuk memastikan kartu tetap tersedia. Instalasi yang sudah menyelesaikan surat tetap menyimpan surat itu; belum ada fitur reset atau multi-surat.

Survei tersisa: koordinat dan akurasi GPS, titik berhenti aman dan akses, objek observasi/OCR, shake serta haptics, AR tracking dan fallback pada perangkat pendukung/tidak pendukung. Gambar Demo bukan bukti kondisi lokasi nyata.
