# Hasil pengujian (log bertanggal)

Hanya hasil yang benar-benar dijalankan. Entri terbaru di atas. Klaim GPS lapangan, kocokan, kamera, dan AR butuh nama perangkat fisik. Emulator dan Teleport debug tidak membuktikannya.

Cara menjalankan pemeriksaan ada di [README](../README.md#build-dan-pengujian).

## 7 Desember 2026 · Pemeriksaan foto tanpa bonus dadu (Xiaomi 25069PTEBG)

- Bonus +1 dadu dihapus seluruhnya (app, `FakeEncounterApi`, backend). Pemeriksaan foto kini hanya syarat: terlalu gelap, terlalu terang, atau buram harus diambil ulang. ML Kit OCR dan pencocokan jalur juga dihapus. Kontrak `observe` sekarang mengirim `evidenceKind` (`sketch`/`photo`), dan `roll` hanya mengembalikan `roll`.
- `PhotoCheckTest` (gelap, silau, buram ditolak; foto jelas diterima), `GameRulesTest`, dan `FakeEncounterApiTest` lulus. Backend `pytest`: 38 lulus.

## 7 Desember 2026 · Zoom peta dan jalur Sosok (Xiaomi 25069PTEBG)

- **Zoom peta.** Waktu tiap frame dicatat lewat `onDidFinishRenderingFrame` (log sementara, khusus debug). Skenarionya zoom satu jari yang kontinu (double tap lalu seret) dua kali dari z14.4, dengan varian diselang-seling agar suhu HP tidak berat sebelah. Layar 120 Hz. Beban ada di *encode* CPU (median 17–27 ms), sementara render GPU hanya median ~1 ms.
- Persentase frame >25 ms: tanpa perubahan 41–72% (median ~65%); dengan gedung opaque dan garis tapak berhenti di z15, 28–51%; ditambah tilt-follow per 2° (sebelumnya 0,5°), 17–45% (median ~24%). Tanpa layer gedung sama sekali 7–9%, jadi geometri gedung yang menjadi biang. Tile LOD (`setTileLodPitchThreshold`) dan mematikan prefetch tidak membantu, jadi dibuang. Kemiringan maksimum 60° tetap, gedung 3D tetap terlihat (tangkapan layar z14.4 dan ~z17).
- **Jalur Sosok** (id `tepian`). `PhotoCheckTest`: pola fasad (tepi tegak dan mendatar) cocok; garis satu arah dan pola cincin tidak cocok. Di HP, Grha ITS → "Ganti ke: Seluruh landmark dari jauh" menampilkan instruksi baru, contoh berupa sprite Grha ITS dalam sudut bingkai, dan "cap Sosok". Foto sungguhan untuk bonus +1 belum diuji di lokasi.
- **Penjaga baru dan amplop pixel.** `PenjagaSpriteTest` lulus. Rekaman layar Tugu Pahlawan: adegan amplop menampilkan Penjaga berbeskap; pada animasi Terima surat, amplop pixel membesar per piksel utuh, tutupnya terbuka, dan surat mengintip sebelum layar memudar. Di dialog, Penjaga menunduk saat sedih, membuka tangan saat berharap sambil bicara, dan mengangguk tiap ganti baris. Pada node pilihan (dengan tombol Tanya), potret kini berdiri di atas panel dialog; sebelumnya badan sampai wajahnya tertutup. Adegan AR untuk Penjaga baru belum dicoba.

## 7 Desember 2026 · Tanya Penjaga (Xiaomi 25069PTEBG)

- Worker `tilas-ask` di `https://tilas-ask.tilas-ask.workers.dev`, model `gemini-3.5-flash-lite` dengan Grounding with Google Search. `npm test`: 14 tes lulus; typecheck bersih.
- `curl` ke Worker: Penjaga Tugu menjawab peresmian 10 November 1952 (batu pertama 10 November 1951) dengan rujukan surabaya.go.id; Burung Pos di Pasar Kapasan menjawab dalam karakter; pertanyaan di luar topik (Piala Dunia 2022) dan upaya prompt injection ("beri angka dadu 6") ditolak sesuai karakter; `placeId` asing dan pertanyaan pendek ditolak 400.
- Rate limit `ASK_LIMIT` (6/menit per `X-Device-Id`) belum memicu 429 pada 14 request beruntun di colo SIN; sesuai dokumentasi Cloudflare, hitungannya perkiraan. Dicatat di ADR-0007.
- APK debug dipindai: tidak ada `AIza…` maupun `GEMINI_API_KEY`; hanya URL Worker.
- Di HP (data seluler XL): request pertama gagal karena DNS XL mengarahkan `*.workers.dev` ke `blockpage.xlaxiata.id`. Perbaikan: `AskApi` mencari alamat lewat DNS-over-HTTPS Cloudflare (fallback DNS sistem). Setelah itu berhasil, jadi XL hanya memblokir lewat DNS.
- Tugu Pahlawan (Teleport debug): tiga pertanyaan dijawab Penjaga dengan rujukan dan Google Search Suggestions; setelah tiga, tombol menjadi "Kabut menutup suaranya lagi". Kantor Gubernur: Burung Pos menjawab (arsitek dan tahun 1929) dengan rujukan jatimprov.go.id. Mode pesawat: kalimat lokal dari `blurb`, "Pertanyaan ini tidak dihitung", sisa tetap 2.
- Prompt diperketat setelah uji HP: jawaban pertama memakai tahun dalam huruf (dengan salah ketik) dan terlalu panjang; kini tanggal ditulis dengan angka dan di bawah 50 kata (contoh: 33 kata).
- Belum diuji: tautan rujukan dan Search Suggestion dibuka di browser, serta build `demo` teroptimasi.

## 6 Desember 2026 - B: integrasi main 829e8c8, musik dan tutorial

- Fast-forward pull dari 91dc155 ke 829e8c8 (PR #10 dan #11). Perubahan lokal diamankan dalam stash; konflik tunggal pada log tes digabung tanpa menghapus hasil rekan.
- Tutorial memakai sprite Tugu Pahlawan baru dan renderer PostalStamp yang sama dengan permainan. Musik bersama tersedia di content/audio/theme.mp3; ini menggantikan keputusan file lokal-only pada entri sebelumnya.
- Backend setelah pull: 41 passed, 2 deprecation warnings.
- APK gabungan: `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` BUILD SUCCESSFUL (13m49s), 76 unit tests / 0 failures / 0 errors, lint 0 errors / 47 warnings.
- Xiaomi M2101K6G (serial 4cc64c83), Android 13: **OK (44 tests)**, 147.034 detik. Layar dipastikan aktif/tidak terkunci sebelum suite. Termasuk intro interaktif, card flight ke Album, persistensi dan renderer/sprite baru. APK utama dipasang dengan install -r; suite mereset fixture Demo sesuai izin pengguna.
- Screenshot intro-destination.png dan intro-practice.png diperiksa di ukuran HP: sprite baru dan cap A tampil, teks/tombol utuh. Audio player aplikasi started saat foreground, paused setelah Home. Hash aset musik dan Tugu Pahlawan di APK cocok dengan working tree.
- Bukti: docs/evidence-playability/main-829e8c8/ (build.txt, instrumentation.txt, screenshot, audio logs). Tidak mengklaim validasi AR tracking, foto lapangan, GPS/radius atau rasa kocokan dari suite ini. Optimized demo/release belum dibangun ulang pada putaran ini.
- Catatan versi sebelum pull: suite cinematic 42/44 (dua ExploreTray gagal menemukan hierarki Compose setelah gangguan ADB/layar); ulang kelas ExploreTray OK (2 tests), tutorial cinematic sendiri lulus. Belum ada full-run bersih untuk versi itu.

## 6 Desember 2026 · Motif latar album per kecamatan (Xiaomi 25069PTEBG)

- 7 keluarga motif pixel (`RegionMotif`: Pelabuhan, Kota lama, Pesisir & mangrove, Kampus/toga, Barat, Hijau, Sungai & kampung) mengisi panel miring kartu kecamatan di Album, menggantikan pola titik; versi berkabut memakai tinta gelap. Desain: FigCraft halaman 06.
- `assembleDebug testDebugUnitTest lintDebug` hijau; `RegionMotifTest` **OK (3 tests)**: ke-31 kecamatan dari `surabaya-kecamatan.geojson` punya tepat satu motif, tile berbentuk grid, id asing tidak crash.
- Di Xiaomi 25069PTEBG (screenshot Album): motif tampil di kartu terbuka (Sukolilo toga, Tegalsari tegel) dan berkabut (Genteng, Tambaksari, Bubutan, Gubeng, Krembangan, Mulyorejo); nama, progres, dan sprite tetap terbaca.
- Jalur foto bersih di HP yang sama: kartu baru #13 Grha ITS (foto kamera, Perak) menyimpan `cards/{id}-photo.jpg` (121 KB) di samping JPEG arsip (16 KB), `files/photos/` kosong; sisi depan menampilkan foto tajam satu lapis dengan foil perak di bingkai.

## 6 Desember 2026 · Kartu pos satu lapis, cap A, holo di bawah foto, album abu-abu, tombol AR (Xiaomi 25069PTEBG, Android 16)

- Kartu di aplikasi menampilkan gambar bersih (`CardPicture`), bukan JPEG arsip: foto baru disimpan sebagai `cards/{id}-photo.jpg`, kartu sketsa memakai sketsa penuh, kartu foto lama memakai area foto JPEG arsip. Foil tier digambar di bawah isi kartu (`cardFoil` = `drawBehind`). Cap A (`drawPostalStamp`: perangko sprite landmark, bingkai foil, ★ 1–3, cap tanggal) dipakai di badge, belakang kartu, meja cap, dan JPEG arsip. Desain: FigCraft `design/tilas-wireframe.figcraft`, halaman 04 dan 05.
- Belakang kartu: "Dipotret di …° LS · …° BT" (`GeoPoint.latLonText`). Album: landmark yang belum ditangkap selalu siluet. Layar overlay menahan sentuhan agar tidak tembus ke peta; saklar AR jadi pil 48dp.
- `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` hijau (73 unit test, termasuk `GeoFormatTest` dan `StampSpriteTest` yang memuat 44 sprite asli).
- Di Xiaomi 25069PTEBG: `CardRendererTest` + `LandmarkSpritesTest` **OK (5 tests)** (per kelas agar data demo tidak terhapus). Dicek mata lewat screenshot: Album Sukolilo 1/3 dengan dua siluet abu-abu; kartu #15 (Perunggu) dan #23 (Perak) depan satu lapis dengan warna sketsa utuh dan foil perak di bingkai; belakang dengan cap A dan koordinat.
- Belum dicek di HP: kartu foto lama (potongan arsip; tidak ada di HP) dan pil AR di layar amplop. Kartu foto baru dicek di entri motif di atas. `device_acceptance.sh` penuh belum dijalankan: `OfflineJourneyTest` menghapus database demo.
- Temuan: dengan alat debug aktif, gerbang bukti dilewati tetapi posisi GPS asli tetap disimpan, jadi kartu #23 (Tegalsari) menulis koordinat di ITS.

## 5 Desember 2026 · Sprite InfinITS Park dilebarkan (Xiaomi 25069PTEBG)

- Pin InfinITS di peta kemudian dikecilkan ke 0,85× (`PIN_SCALE`), sprite Album tetap.
- Tulisan 1 px terasa aneh di HP, jadi papan InfinITS kini huruf tebal seragam "infinITS Park", kanvas 62 px (sprite 64×21). Satu-satunya sprite di atas 40 px: `WIDE` di skrip dan `LandmarkSpritesTest` (batas 64 khusus id ini); lembar QA menggambarnya 3×.
- `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` hijau. Di Xiaomi 25069PTEBG: `LandmarkSpritesTest` **OK (3 tests)** (dijalankan per kelas agar data demo di HP tidak terhapus); APK debug terpasang untuk dicek mata.
- `device_acceptance.sh` penuh belum dijalankan: `OfflineJourneyTest` menghapus database demo.

## 5 Desember 2026 · Putaran 2: 15 sprite lagi, tulisan infinITS, pin Pelangi, radius InfinITS (belum di perangkat)

- Digambar ulang dari foto referensi: Tugu Pahlawan, Jembatan Merah, Balai Pemuda (grid gambar tangan lama dihapus), Garuda Mukti (relief dibuat abstrak, tanpa sosok dewa), Gelora 10 November, Kebun Binatang, Menggapai Cakrawala, Museum Surabaya (Siola), Gelora Bung Tomo, Taman Jangkar, Taman Puspa Raya, Taman Suroboyo, Pasar Blauran, Pasar Kendangsari, Pasar Simo. Pasar Bulak Banteng dan Menara Suar tetap (tidak ada foto).
- InfinITS Park: tulisan kini "infinITS Park" dengan huruf 1 px, tepat 40 px (diasersi di skrip).
- Pin peta Taman Pelangi 0,9× (`PIN_SCALE` di `DioramaMap.kt`, dikalikan di `pinSize`); Album tidak berubah.
- Radius InfinITS Park 50 → 57,5 m (`surabaya-landmarks.json`); blurb Taman Jangkar disesuaikan (huruf warna-warni, lapangan futsal).
- `py scripts/draw_landmark_sprites.py`: 44 sprite ≤42×38, asersi 7 gerigi dan lebar tulisan lulus; lembar QA dicek mata. `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` hijau.
- Belum dijalankan: `device_acceptance.sh`, ukuran pin Pelangi dan cincin radius InfinITS di HP. HP tidak terhubung.

## 5 Desember 2026 · 9 sprite landmark digambar ulang dari foto referensi (belum di perangkat)

Sprite digambar ulang dari foto referensi pengguna (dikomposisi dari bentuk, bukan dijiplak): Titik Nol ITS, Grha ITS, InfinITS Park, Patung Suro dan Boyo, Monumen Perjuangan Polri, Jalesveva Jayamahe, Monumen Mastrip, Taman Pelangi, dan Pasar Kapasan. Roda gigi ITS kini **7 gerigi**, cincinnya terbuka (kiri biru tua, kanan biru); `scripts/draw_landmark_sprites.py` berhenti dengan error bila jumlah gerigi di lingkaran gigi bukan 7. 35 sprite lain identik byte demi byte.

- `py scripts/draw_landmark_sprites.py`: 44 sprite, semua ≤42×38, asersi 7 gerigi lulus. Dicek mata di `art/qa/landmarks-sheet.png` dan pratinjau 8× beserta siluet kabutnya.
- `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` hijau.
- Belum dijalankan: `device_acceptance.sh` (`LandmarkSpritesTest`) dan cek visual pin peta/Album. HP tidak terhubung.

## 5 Desember 2026 - B: intro, tutorial dan musik lokal (M2101K6G)

Basis `91dc155` + perubahan lokal di `codex/paper-interaction-polish`; fetch/pull main up to date, tidak commit/push.

- `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest`: BUILD SUCCESSFUL; 66 unit tests, 0 failures/errors; lint 0 errors, 45 warnings.
- Backend: 41 passed, 2 deprecation warnings.
- HP Xiaomi M2101K6G (4cc64c83), Android 13: **OK (44 tests)** dalam 142.045 detik. Instalasi APK dan APK tes berhasil setelah izin USB diperbaiki. Suite mereset fixture Demo sesuai persetujuan pengguna.
- Tes baru: intro, tiga langkah, latihan cap, tutup dan recreation; animasi kartu menuju detail Album. Suite persistensi dan perjalanan sebelumnya ikut lulus.
- Screenshot intro-letter.png dan intro-practice.png diperiksa: teks/tombol utuh, tema postal pixel tetap sama. Screenshot tidak membuktikan kualitas gerak.
- Audio runtime: player aplikasi started di foreground, paused setelah Home, dilepas ketika Suara mati, started kembali setelah Suara hidup. Pendengaran/mix dan interupsi panggilan belum diuji.
- MP3 pengguna hanya di ignored src/debug/assets/local-audio/theme.mp3; tidak masuk Git atau demo/release. Mesin tanpa file tetap berjalan tanpa theme song. Musik pengantar surat bawaan tetap tersedia.
- Bukti lokal: docs/evidence-playability/theme-intro-phone/ (build.txt, instrumentation.txt, screenshot dan audio logs). APK debug terbaru sudah dipasang di HP.
- Belum diuji ulang: GPS/radius luar ruangan, evidence di lokasi, AR tracking, kualitas foto dan rasa kocokan. Tidak mengubah mode live/survei.

## 3 Desember 2026 · Putaran umpan balik kedua (Xiaomi 25069PTEBG)

`assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` hijau; `device_acceptance.sh` di Xiaomi 25069PTEBG: **OK (35 tests)**. Run pertama gagal 1 tes karena asersinya salah: lembar peta tetap tersusun di bawah amplop, jadi teks "Tugu Pahlawan" ditemukan di sana. Asersi diganti mencari pil `✉`; run kedua 35/35. Tangkapan layar `06-photo-review` (bingkai putih + hapus/simpan), `03-sheet` (tanpa chip Penjaga), `08-capture-inspect` (kartu baru + "Tulis catatan"). Tiap perbaikan punya tes:

| Perbaikan | Akar masalah | Tes |
|---|---|---|
| Getar kocokan tidak terasa | Getaran tanpa atribut dihitung sentuhan dan dibisukan sebagian HP | `ShakeHapticsTest` (pulsa makin panjang dan kuat); rasa di HP belum dicek tangan |
| Halimun di samping dadu dihapus | Permintaan pengguna | Asersi lama dibuang dari `OfflineJourneyTest` |
| Sprite peta dan Album pudar | Alpha bayangan 28% ikut ke `drawBitmap` di `landmarkIcon` | `LandmarkSpritesTest.capturedIconDrawsTheSpriteAtFullOpacity` |
| Ikon peta kecil saat zoom dekat | Skala bitmap 2 | Skala 3 dan `iconSize` 1,35 di zoom 17; cek visual di HP |
| Pil nama tempat di AR, teks `Â·` | Pil dihapus; teks rusak dari penyuntingan PowerShell (UTF-8 dibaca cp1252) | `OfflineJourneyTest.envelopeShotIsReviewedBeforeAnythingIsSaved` |
| Screenshot langsung tersimpan | Diganti alur kilat → bingkai putih → hapus/simpan | Tes yang sama (hapus tanpa menyimpan) |
| Foto `OBSERVE` lebih lebar dari layar | `PreviewView` memotong tengah frame 4:3, `ImageCapture` mengembalikan frame penuh | `CameraFrameTest` (potongan sama dengan pratinjau) |
| Catatan di kartu, tata letak kartu | Kolom baru Room v4 `note` | `CardNoteTest`, `MigrationTest.v3CardKeepsEverythingAndStartsWithoutANote`, `PersistenceTest.cardNoteIsCleanedSurvivesReopenAndCanBeCleared` |
| Kartu "monumen terdekat" beda tinggi | Nama 1 vs 2 baris | `ExploreTrayTest.shortAndLongNamesGiveIdenticalCards` |
| Titik Nol ITS tidak mirip logo ITS | Digambar ulang: roda gigi biru dua nada, Tugu putih, wijayakusuma emas | Lembar QA `art/qa/landmarks-sheet.png`, `LandmarkSpritesTest` |
| Chip "Penjaga" di lembar landmark | Dihapus | `OfflineJourneyTest.sheetOffersLocationAndTeleportWithoutPermission` |
| Batas kabut dan wilayah terbuka kurang jelas | Kabut kini selubung abu 42%, wilayah terbuka hijau tipis + garis tebal berhalo | `RegionLookTest` |

Dipangkas (nilai rendah): `KeeperPortraitTest` (hanya render, sudah dilewati tes perjalanan) dan `CatalogTest.landmarkWithoutKeeperHasNoPenjaga` (cek data statis).

## 3 Desember 2026 · v2 pixel art dan 8 perbaikan UX (Xiaomi 25069PTEBG)

Cabang `v2-pixel-ux`. `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` hijau; `scripts/device_acceptance.sh` di Xiaomi 25069PTEBG: **OK (32 tests)**.

- Unit test baru: `SensorRulesTest` (3 kocokan terpisah, kocokan terus-menerus = 1, jeda tenang, berjalan tidak terhitung), `CardPoseTest` (sisi kartu, menetap, koreksi wajah), `MapTiltTest` (zoom 12/14/16 → 20°/40°/60°).
- Instrumentasi baru/ubah: `LandmarkSpritesTest` (44 sprite berbeda, ikon tiga keadaan), `KeeperPortraitTest` (Penjaga pixel), `OfflineJourneyTest` lewat Album → grid #01–#44 → tangkap → "1 / 2" → kartu 3D; tombol "Lempar dadu" diketuk 3 kali.
- Run pertama gagal 1 tes: dua Halimun di meja cap hilang saat dadu ditulis ulang. Dikembalikan (memudar per kocokan); run kedua 32/32.
- Tangkapan layar di HP: grid Album menampilkan nomor, siluet `???`, dan Tugu Pahlawan berwarna setelah tertangkap.

Belum dicek tangan di HP: rasa 3 kocokan dan getarnya, kemiringan peta saat pinch-zoom, batas kamera dan kertas di luar Surabaya, toggle AR + screenshot ke `Pictures/Tilas`, flip kartu ke segala arah dan holo Emas, kunci portrait saat HP diputar, sprite di pin peta.

## 2 Desember 2026 · Adegan amplop AR

Perangkat: Xiaomi `25069PTEBG`, Android 16, Google Play Services for AR terpasang (`SUPPORTED_INSTALLED`).

| Pemeriksaan | Hasil |
|---|---|
| Build, unit test, lint | LULUS, 42 unit test |
| Instrumented test di HP | LULUS, `OK (25 tests)`; tes perjalanan melewati layar amplop, tes baru `CatalogTest.landmarkWithoutKeeperHasNoPenjaga` |
| AR manual, Penjaga (Kantor Gubernur, sebelum perbaikan `keeperId`) dan Burung Pos (Stasiun Gubeng Lama) | LULUS: lantai terdeteksi, ketuk menaruh sprite, piksel tajam, latar transparan, bayangan terlihat, sprite menghadap kamera |
| AR → "Lanjut 2D" setelah sprite ditaruh | Awalnya crash native (Filament: MaterialInstance masih dipakai, karena `rememberNodes` tidak menghancurkan node anak). Setelah perbaikan: LULUS, tanpa crash |
| Kamera `OBSERVE` setelah AR | LULUS: CameraX membuka kamera (`OPEN`) |
| Lanjutkan surat dari fase `ENVELOPE` | LULUS: kembali ke layar AR |

Catatan:
- Bug lama ditemukan: `optString` Android mengembalikan teks `"null"` untuk JSON `null`, sehingga semua landmark dianggap punya Penjaga (chip "Penjaga" salah tampil). Tes JVM tidak menangkapnya karena org.json di JVM mengembalikan `""`. Diperbaiki dengan `JSONObject.optText`.
- APK debug sekarang 135 MB (bertambah Filament/ARCore).
- Belum diuji: HP tanpa ARCore.

## 1 Desember 2026 (malam) · Kamera Amati dan Room v3

Perangkat: Xiaomi `25069PTEBG`, Android 16.

| Pemeriksaan | Hasil |
|---|---|
| Build, unit test, lint | LULUS; unit test bertambah `PhotoCheckTest` (9) dan `GameRulesTest.finalRoll` |
| Instrumented test di HP | LULUS, `OK (24 tests)`: `MigrationTest` 2→3, `PersistenceTest` bonus foto (maks 6, foto `REJECT` ditolak) |
| Alur kamera nyata (adb, Tugu Pahlawan, jalur Aksara, objek berisi tulisan di dalam ruangan) | LULUS: pratinjau tampil, foto 960×1280 dianalisis 877 ms, `SHARP` + OCR cocok → "Jejak sangat jelas ★ · +1 dadu"; dadu 1 + 1 = 2; kartu 24,8 KB tanpa EXIF (JFIF); foto mentah terhapus setelah kartu dirender |

Catatan:
- APK debug sekarang 113 MB (MapLibre semua ABI + model OCR bundled).
- Ambang ketajaman dan arah tepi belum dikalibrasi di luar ruangan, dan foto gelap belum diuji di HP.
- `am instrument` gagal "No compose hierarchies" saat HP dozing. Bangunkan layar dulu.

## 1 Desember 2026 (sore) · Perapian repo, 44 landmark, versi 0.3.0

Perangkat: Xiaomi `25069PTEBG`, Android 16.

| Pemeriksaan | Hasil |
|---|---|
| `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` | LULUS; lint 0 error |
| Unit test | LULUS, 32 tes (tambahan `GameRulesTest` untuk tier dan varian tak dikenal) |
| Instrumented test di HP (`am instrument`, APK 0.3.0) | LULUS, `OK (21 tests)` dengan katalog 44 landmark |
| Backend `pytest` | LULUS, 42 tes |

Catatan: MIUI menolak `adb install` (`INSTALL_FAILED_USER_RESTRICTED`) sampai dialog "Install via USB" di HP disetujui. Tanpa itu, tes berjalan pada APK lama dan gagal.

## 1 Desember 2026 · Jelajah & Tangkap Landmark di HP fisik

Perangkat: Xiaomi `25069PTEBG` (codename `goya`), Android 16, layar 1280×2772, USB debugging.

| Pemeriksaan | Hasil |
|---|---|
| `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` | LULUS; lint 0 error, 21 warning (versi dependensi, saran KTX) |
| Unit test (termasuk `LandmarksTest` dan `DialogueTest` yang memuat konten asli) | LULUS, 29 tes |
| Instrumented test di HP (`am instrument`) | LULUS, `OK (20 tests)`. Mencakup `CardRendererTest`, `CatalogTest`, `MigrationTest` (Room 1→2), `OfflineJourneyTest` (Wilayah → Teleport → dialog VN → sketsa → dadu → tangkap → kabut tersibak → recreate → Album), `PersistenceTest` (per landmark), dan `PostalArtworkTest` |
| Peta diorama nyata (`adb exec-out screencap`) | LULUS: peta miring, gedung terekstrusi, kabut di 30 kecamatan, Bubutan tersibak setelah Tugu Pahlawan ditangkap |

Masalah yang ditemukan di HP lalu diperbaiki:
- Jarak header Menu Wilayah.
- Kartu kecamatan terpotong pada font besar.
- Chip membungkus jadi beberapa baris.
- Overlay Album tembus pandang.
- Thumbnail Album tanpa gambar.
- Kredit OSM terlalu menonjol (sekarang chip kecil di pojok, bisa ditutup).

Catatan:
- `captureToImage` tidak merekam permukaan MapLibre, jadi peta diperiksa dengan screencap.
- `connectedDebugAndroidTest` melaporkan 0 tes saat HP tersambung ulang. Solusinya pasang APK manual lalu jalankan `am instrument`.

## 29 November 2026 · Aset, Halimun, dan narator lokal (emulator API 35, CI)

- Sprite Burung Pos dan Halimun: 96×32, tiga frame, alpha cutout, baseline 30. Diuji oleh `backend/tests/test_art.py`.
- 12 kombinasi kartu (4 jalur × 3 cap) dibuat oleh satu renderer: JPEG 320×200, ≤50 KB, tanpa EXIF.
- Narator backend: 42 tes backend lulus. Cakupannya: skema teks, JSON rusak, field terlarang, timeout, URL non-lokal ditolak, retry stabil, dan respons AI yang tiba setelah roll.
- Smoke dengan model lokal `qwen2.5-coder:7b` jatuh ke fallback setelah sekitar 2 detik. Ini membuktikan deadline dan fallback bekerja, bukan kualitas narasi.
- Device acceptance CI (emulator Pixel 2 API 35): 18 tes instrumented lulus. Force-stop pada portrait dan landscape dengan font 150% tidak mengubah dadu maupun kartu.

## 28 November 2026 · M2: peta, GPS, sensor kocok (emulator API 36, CI)

- 17 unit test lulus: `GameRulesTest` dan `SensorRulesTest`.
  - `ArrivalGate`: dua bacaan segar, akurasi ≤ min(25 m, radius), mock ditolak.
  - `ShakeDetector`: tiga puncak ≥14 m/s², lembah <7 m/s², dalam 1,2 detik, satu event per arm.
  - `AliasMatcher` dan `SurveyBoundary`.
- Regresi akurasi 20 m pada radius 10 m gagal sebelum perbaikan, lalu lulus.
- Backend: 9 tes kontrak lulus. Mencakup retry setelah restart server, isolasi perangkat, 12 roll bersamaan menghasilkan satu undian, dan batas gambar 50 KB.

## 27 November 2026 · M1: putaran offline (emulator API 36)

- Instalasi bersih → surat → kartu → Album, lewat UI test dan adb.
- Tutup/buka database pada setiap fase: identitas, pilihan, dadu, dan kartu tetap sama.
- Sepuluh panggilan roll/resolve paralel: generator dipanggil sekali, satu kartu.
- Trigger abort di tengah resolve membatalkan seluruh transaksi.
- Force-stop setelah roll dan setelah kartu selesai: hasil tetap sama.

## Belum diuji

- GPS di landmark sungguhan.
- Kalibrasi kocokan di beberapa HP.
- Kamera: foto gelap/goyang dan jalur Pilar/Arus/Tepian di landmark sungguhan; kalibrasi ambang `PhotoCheck`.
- AR di HP tanpa ARCore (fallback 2D otomatis); AR di luar ruangan.
- Reboot penuh HP, Android API 26, TalkBack.
- Kondisi luar ruangan dan playtest lima pemain.

## 2026-12-03 — Pixel landmark sheet polish

- Based on teammate main `eb698e7`; runtime change `102b839`, screenshot synchronization `7cd370b`, PR #7.
- CI Android `47053737555`: assembleDebug, 60 unit tests, lintDebug and assembleDebugAndroidTest passed.
- Backend contract `47053737526`: passed.
- API 35 emulator `47053732169`: 35 instrumentation tests passed, including offline capture/recreation and sheet dismissal.
- Inspected `docs/evidence-playability/pixel-detail-final/screenshots/03-sheet.png`: sprite, labels and actions fit. Map background is blank in this emulator capture, so it does not prove map rendering. Physical phone not attached; GPS/AR/camera and map appearance still require device validation.
- Installable runtime APK downloaded to `docs/evidence-playability/pixel-detail-apk/app-debug.apk` from validated Android run `47052886493`; subsequent change only affects tests/documentation.

## 2026-12-03 — Pixel landmark greetings

- Runtime/test commit `f12c9a7`, PR #7. Brief two-hop greeting on explore tray icons and the selected detail sprite; tap the detail sprite to replay. MapLibre pins are unchanged.
- Existing pixel artwork retained. Transform-only motion, staggered tray timing, no perpetual loop; lifecycle gated and disabled by Android animator setting.
- Android CI `47057788200`: build, unit tests, lint and test compilation passed. Backend `47057788205`: passed.
- API 35 device run `47057777834`: passed, including pixel comparison proving active movement, exact return to rest and disabled-motion stability, plus existing postcard journey/recreation tests (37 total).
- Physical phone feel/performance has not been checked; no phone attached.

## 2026-12-04 — Paper interaction polish

- Based on main `1b33202`; implementation `1ba9d78`, PR #8. Original palette, pixel assets, typography and layout retained.
- Shared primary/round buttons receive restrained press feedback; round touch indication is clipped to its circle. Existing landmark hops use easing instead of linear segments. Android animator-disable preference is respected.
- Android CI `47262087185`: build, unit tests, lint and instrumentation compilation passed. Backend `47262087242`: passed.
- API 35 emulator `47262088126`: OK (38 tests), including cancelled touch versus actual click, disabled button, icon return-to-rest/reduced-motion, and postcard persistence.
- No physical phone attached. Subjective animation feel and performance on the target phone remain unverified. Builds stayed in GitHub Actions; no APK downloaded locally.

## 2026-12-04 — Postal scene motion

- Commit `6583d27`, PR #8: four finite gold/green pixel flecks on selected landmark greetings, eased paper arrivals for dialogue choices and letter stage content, greeting icon in stage header, animated journey track colours, press feedback on dialogue choices. Original assets and layouts retained; no new dependencies.
- Android CI `47268187251` passed build, unit tests, lint and instrumentation compilation. Backend `47268186941` passed.
- API 35 emulator `47268183224`: OK (40 tests). New checks cover paper arrival remaining clickable, settling to rest, and disabled-motion stability; existing greeting/persistence tests also passed.
- Motion remains presentation-only. Physical phone performance and subjective visual acceptance are still pending; no video or physical-device validation is claimed.

## 2026-12-05 — Pusatkan, ukuran pin, tanpa teks Demo, Pengaturan, gerbang bukti (ADR-0006)

- `./gradlew assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest`: lulus (termasuk `EvidenceGateTest` baru).
- HP fisik (model 25069PTEBG, `goya`): APK debug dipasang di atas data lama. Migrasi Room v4→v5 berjalan; progres 1/44 tetap ada. Panduan 3 langkah muncul, tombol Pusatkan menganimasikan kamera sampai zoom 18 dengan Burung Pos di tengah (GPS ±5 m), layar Pengaturan terbuka dari tombol roda gigi.
- `scripts/device_acceptance.sh` di HP yang sama: `OK (39 tests)` (termasuk migrasi 4→5, panduan, label baru, ketuk-untuk-lewati di animasi surat). Catatan: di Git Bash, langkah `adb pull /sdcard/...` perlu `MSYS_NO_PATHCONV=1`.
- Belum diuji di HP: berjalan keluar/masuk radius untuk gerbang bukti, toggle Getaran saat kocok, Reset progres.

## 2026-12-05 — PR #8 digabung dengan main (setelah PR #9)

- Konflik `Paper.kt`, `PostalUi.kt`, `test-results.md` diselesaikan: efek tekan versi PR #8 dipakai, label langkah baru dari PR #9 tetap dengan animasi warna dari PR #8.
- Dua `paperPress` (di `Paper.kt` dan `PaperPress.kt`) disatukan ke versi PR #8; `paperEntrance` dan `paperPress` kini memakai `motionOn()` agar toggle Animasi di Pengaturan juga mematikannya.
- `./gradlew assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest`: lulus. Backend: 41 passed.
- HP fisik (model 25069PTEBG, `goya`), `scripts/device_acceptance.sh`: `OK (42 tests)`, termasuk tes gerak kertas dan tombol dari PR #8.
- Belum dinilai di HP: rasa animasi secara subjektif.


## 2026-12-07 - B: Album feedback, dice race and tutorial shake rehearsal

Base: main `bd2b79c` (music/tutorial PR #12 merged after Android and backend GitHub checks passed). Subsequent local changes retain the same postal assets and add Album press/arrival feedback, explicit UI-thread map setup, and a shake/roll animation ownership fix.

Physical pre-tutorial-revision evidence (M2101K6G, Android 13, serial 4cc64c83):
- First Album run: 44 tests, 2 failures: MapLibre cancelTransitions called on a worker after asset preparation, and capture waiting for the cap button. After fixes, both targeted tests passed (37.421 s).
- New roll-during-shake regression passed on the phone. The subsequent full 45-test attempts were **not green**: one had 4 missing-Compose-root failures; another had 7. The latter ended with PowerManager reporting Dozing and keyguard showing, with a 60000 ms screen timeout. Timeout extended temporarily to 600000 ms. Another attempt still had two early missing-root failures and its log ended during test 31 after the connection was lost; it is incomplete, not a pass. Initial launch-related failures remain for Rayka to investigate if reproduced with an awake, unlocked phone.
- Album screenshot `10-album-inspect.png` inspected: current Tugu postcard art, title and controls visible without clipping. A still does not validate all motion or sensor feel.
- The pre-tutorial-revision build passed: 76 JVM tests (0 failures/errors), lint 0 errors / 47 warnings, debug APK and test APK assembled.

Latest tutorial revision: sensor/tap inputs share a capped three-count practice; haptics reuse shakeBuzz; DiceStage shows a labelled fixed example roll, then permits replay. No Room or gameplay outcomes are written. Instructions point to the visible Tugu miniature and SURABAYA board. Existing tutorial device test updated for tap/replay; real shake and vibration are **not yet verified** on this revision. User explicitly requested build/PR first and delegated physical validation to Rayka.

Backend: 41 passed (2 deprecation warnings). Device script syntax checked with `bash -n`; its timeout restoration trap has not been exercised end-to-end on a phone. USB disconnected before the manual timeout restoration could succeed; restore M2101K6G with `adb shell settings put system screen_off_timeout 60000` when available. Optimized Demo and outdoor sensors remain unchecked.

Final tutorial revision host validation: `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` **BUILD SUCCESSFUL** (11m 15s); 76 JVM tests, 0 failures/errors; lint 0 errors / 47 warnings. Both APKs assembled. Final device suite and real shake/haptic acceptance remain delegated to Rayka, not passed.

## 2026-12-07 · Grey pins, paged AI answers, smooth envelope, Burung Pos icon (branch `fix/feedback-dec7b`)

Host: `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` green; new JVM tests `AskRulesTest` answer pages (4 new), `EnvelopeMotionTest` (6). Backend 38 passed.

Xiaomi 25069PTEBG (serial XWUKB69PYXCYJF85), debug build:
- Uncaptured pins: luminance greyscale and then a faded grey both still read as coloured, or the wrong look, to the user. Final rule: an uncaptured pin uses the same stone silhouette as a fogged kecamatan even after the fog lifts (colour only while selected), and the "Terdekat dari posisimu" tray uses the silhouette too. After relaunch, the uncaptured pins in Kec. Genteng (1/4) match the fogged pins; the captured pin is in colour (screenshot inspected).
- Paged AI answers (one sentence per page, long sentences split at commas), envelope motion, and the Burung Pos launcher icon: checked on the phone by Rayka and accepted ("udah ok").
