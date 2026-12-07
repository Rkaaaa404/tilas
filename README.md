<p align="center">
  <img src="docs/readme/hero.png" alt="Tilas · Kantor Pos Halimun: Burung Pos di samping deretan landmark Surabaya yang mulai tertutup kabut" width="100%">
</p>

<p align="center">
  <b>Game penjelajahan Surabaya berbasis lokasi untuk Android.</b><br>
  Kotlin · Jetpack Compose · MapLibre · CameraX · ARCore · Room<br>
  Proyek akhir mata kuliah Pemrograman Mobile · <a href="https://github.com/Rkaaaa404/tilas">github.com/Rkaaaa404/tilas</a>
</p>

---

Surabaya sedang lupa pada dirinya sendiri. Sesuatu bernama *Sang Lupa* meniupkan **Halimun**, kabut pelupa yang menutup kota satu kecamatan demi satu kecamatan, sampai tugu, jembatan, dan pasar yang dulu dikenal semua orang perlahan menjadi siluet abu-abu. Satu-satunya yang masih ingat adalah **Kantor Pos Halimun**, dan kantor pos itu butuh seorang **Lelana**: pejalan yang mau datang sendiri ke tempat-tempat itu, mendengar ceritanya, lalu mengirim pulang sebuah kartu pos sebagai bukti bahwa tempat itu masih ada.

Itulah Tilas. Peta di layar adalah Surabaya sungguhan, dan landmark-nya adalah tempat nyata yang harus kamu datangi dengan kaki sendiri. GPS memastikan kamu benar-benar tiba, kamera merekam satu detail yang kamu amati, dan kocokan HP menentukan cap yang tertera di kartu posmu. Setiap kartu yang tersimpan menyibak kabut di kecamatannya, sehingga semakin jauh kamu berjalan, semakin terang kota itu kembali.

## Surat dari kota yang lupa

<img src="docs/readme/burung-pos.gif" alt="Burung Pos, maskot pixel art bertopi pos dan membawa tas surat" width="132" align="right">

Pemandumu adalah **Burung Pos**, tukang pos kecil bertopi yang cerewet dan selalu membawa tas surat. Dialah yang menyerahkan surat di setiap landmark dan sesekali melucu. Di beberapa tempat, surat itu justru datang dari **Penjaga**, roh orisinal penunggu tempat tersebut. Penjaga bukan tokoh sejarah; mereka karakter ciptaan kami sendiri yang mengenal sudut kotanya. Lawan dalam cerita ini sengaja dibuat abstrak (Sang Lupa dan Halimun), tidak pernah bangsa, suku, atau orang sungguhan. Tokoh pahlawan nyata hanya dihadirkan dengan hormat dan dengan sumber, dan legenda daerah diceritakan sebagai adaptasi yang diberi label jelas.

Peta tampil sebagai diorama kertas yang dimiringkan. Gedung-gedung OpenStreetMap berdiri seperti balok kertas krem, kabut menutup kecamatan yang belum kamu sentuh, dan **44 landmark** dari **31 kecamatan** berdiri sebagai standee pixel art di atas peta. Tiap kecamatan punya setidaknya satu landmark, dan semuanya digambar tangan oleh tim.

<p align="center">
  <img src="art/qa/landmarks-sheet.png" alt="Lembar 44 sprite pixel landmark Surabaya, dari #01 Tugu Pahlawan sampai #44 BRILiaN Stadium" width="560">
</p>

## Satu landmark, satu kartu pos

Setiap landmark ditangkap lewat enam tahap yang mengalir menjadi satu cerita pendek. Semuanya dimulai dari **peta**: kamu memilih landmark lalu berjalan ke sana. Begitu kamu masuk radiusnya, `ArrivalGate` meminta dua bacaan GPS segar dengan akurasi 25 meter atau lebih baik. Kedatangan itu lalu dikunci di database, sehingga GPS yang melompat atau aplikasi yang tertutup tidak akan mengunci suratmu lagi.

Surat kemudian dibuka di **adegan amplop**. Pengirimnya berdiri di adegan pixel 2D, dan kalau HP-mu mendukung ARCore, tombol pil **AR** di pojok kanan atas akan menempatkan dia di lantai sungguhan lewat kamera. Ketuk **Terima surat** dan obrolan bergaya visual novel pun dimulai. Di akhir obrolan kamu memilih satu dari empat **jalur pengamatan**: *Aksara* (tulisan atau papan nama), *Pilar* (tiang, pilar, atau tugu), *Arus* (ukiran atau pola melengkung), atau *Sosok* (seluruh landmark dari jauh, misalnya seluruh gedungnya, bukan pintunya saja).

Sebelum memilih jalur, kamu juga boleh **bertanya** langsung kepada pengirim surat. Ketuk **Tanya Penjaga** (atau **Tanya Burung Pos**), lalu ketik apa pun yang ingin kamu ketahui tentang tempat itu, misalnya "Kapan tugu ini dibangun?". Jawabannya datang dalam karakter tokohnya, disusun oleh Gemini dari hasil Google Search, dan selalu disertai rujukan yang bisa kamu buka. Kabut hanya mengizinkan tiga pertanyaan per kunjungan, dan kalau sinyal sedang hilang, tokohnya tetap menjawab dengan apa yang tercatat di arsip Tilas.

Tahap berikutnya adalah **pengamatan**, dan kamu harus melakukannya di tempat. Kamu memotret satu detail nyata sesuai jalur yang dipilih, lalu `PhotoCheck` memeriksa fotonya langsung di HP: membaca teks dengan ML Kit untuk jalur Aksara, atau mengukur ketajaman dan arah tepi untuk jalur lain. Foto tajam yang cocok dengan jalurnya memberi bonus +1 pada dadu. `EvidenceGate` memastikan foto benar-benar diambil di lokasi ([ADR-0006](docs/adr/0006-evidence-at-location.md)). Kalau kamera ditolak atau fotonya tidak membantu, kamu tetap bisa memakai sketsa sebagai gantinya.

Setelah itu tibalah **Tera Cap**. Kocok HP tiga kali secara terpisah (`ShakeDetector` meminta jeda tenang di antara tiap kocokan), atau ketuk tombolnya tiga kali, dan dadu enam sisi pun berputar. Hasil dadunya menentukan tier cap: **Perunggu** untuk 1–2, **Perak** untuk 3–4, dan **Emas** untuk 5–6. Capnya berupa perangko bergerigi berisi sprite landmark itu sendiri, dengan bingkai foil, bintang sebanyak tier-nya, dan cap tanggal TILAS di sudutnya.

<p align="center">
  <img src="docs/readme/stamps.png" alt="Enam cap pos Tilas dalam tiga tier: Perunggu (Tugu Pahlawan, House of Sampoerna), Perak (Titik Nol ITS, Kebun Binatang), Emas (Monumen Kapal Selam, Taman Pelangi)" width="100%">
</p>

Terakhir, kamu menera cap itu dan landmark-nya **tertangkap** sebagai Kartu Pos dua sisi. Bagian depannya menampilkan fotomu apa adanya di dalam bingkai: kartu Perak berkilau metalik dan kartu Emas berpendar pelangi saat dimiringkan, tetapi efeknya hanya mengenai bingkai sehingga warna fotomu tidak pernah berubah. Bagian belakangnya berisi cerita singkat, ruang untuk catatanmu sendiri, cap pos, alamat "Arsip Kota", dan koordinat tempat foto itu diambil. Kartu bisa diputar bebas dengan jari, dan kabut di kecamatannya tersobek begitu kartu tersimpan.

<p align="center">
  <img src="docs/readme/card-front.png" alt="Sisi depan kartu pos #15 Monumen Titik Nol ITS dengan sketsa papan nama, tier Perunggu" width="49%">
  <img src="docs/readme/card-back.png" alt="Sisi belakang kartu pos #15 dengan cerita, ruang catatan, cap pos, dan alamat" width="49%">
</p>
<p align="center"><sub>Kartu #15 dari HP uji. Kartu ini memakai sketsa cadangan, dan baris koordinat di sisi belakang sengaja dikosongkan untuk README.</sub></p>

## Album: Surabaya yang pelan-pelan tersibak

<img src="docs/readme/album.png" alt="Layar Album: kartu kecamatan Sukolilo dan Tegalsari terbuka dengan motif toga dan ubin tegel, kecamatan lain masih berkabut" width="260" align="right">

Semua kartu pos berkumpul di **Album**, yang disusun seperti buku koleksi. Halaman pertamanya berisi daftar kecamatan. Tiap kartu kecamatan memuat progres tangkapan, tier cap terbaik yang pernah kamu dapat, dan standee landmark-nya. Landmark yang belum tertangkap tetap berupa siluet abu-abu, bahkan setelah kabut kecamatannya tersibak, sehingga kamu selalu tahu masih ada yang tersisa.

Panel di sisi kanan kartu kecamatan diisi motif pixel yang menggambarkan karakter wilayahnya. Ada tujuh keluarga motif: jangkar untuk kawasan **pelabuhan**, ubin tegel kolonial untuk **kota lama**, perahu dan ombak untuk **pesisir dan mangrove**, topi toga untuk **kawasan kampus**, cerobong pabrik dan rel untuk **wilayah barat**, pepohonan untuk kecamatan **hijau**, serta atap kampung dan gelombang sungai untuk **sungai dan kampung**. Kecamatan yang masih berkabut menampilkan motif yang sama dengan tinta gelap, seolah sedang menunggu dibuka.

Dari daftar itu, kamu bisa masuk ke grid **#01–#44** bergaya Pokédex dan membuka kartu mana pun untuk diputar, dibalik, atau diberi catatan.

<br clear="right">

## Di balik layar

Tilas dibangun dengan beberapa aturan yang tidak bisa ditawar. Yang pertama, **hasil permainan di mode live diputuskan oleh server**. Dadu, hasil encounter, dan kelangkaan cap dihitung di backend; pemeriksaan foto di HP hanya mengirim tier kualitas sebagai masukan (paling banyak +1, maksimal 6), dan intensitas kocokan hanya menggerakkan animasi dan getaran. Satu-satunya pengecualian adalah build Demo yang sedang berjalan sekarang, yang menghitung semuanya secara lokal dan terisolasi di database-nya sendiri ([ADR-0001](docs/adr/0001-debug-demo-and-live-boundary.md), [ADR-0005](docs/adr/0005-optimized-demo-build.md)).

Aturan kedua soal privasi dan kejujuran data. Tidak ada rahasia atau API key di dalam APK. Foto disimpan ulang dari pikselnya sehingga data EXIF (waktu, GPS, perangkat) tidak pernah ikut, dan foto bersihnya hanya tinggal di HP. Yang kelak dikirim ke Papan Arsip hanyalah kartu ber-watermark berukuran paling besar 50 KB. Lokasi hanya dibaca selama aplikasi terbuka dan tidak dikirim ke server. Titik landmark saat ini berasal dari snapshot OpenStreetMap yang **belum disurvei**, jadi aplikasi tidak pernah menampilkannya sebagai petunjuk navigasi ([ADR-0003](docs/adr/0003-landmark-catalog-and-regions.md)).

AI di Tilas hanya menulis teks. Pertanyaan pemain dikirim ke Cloudflare Worker kecil (`worker/`), satu-satunya tempat API key Gemini disimpan, lalu Worker meminta Gemini menjawab dengan grounding Google Search dan pagar budaya yang sama dengan narator kami. AI tidak pernah menyentuh dadu, cap, atau kartu, dan yang dikirim hanya teks pertanyaan, tanpa lokasi maupun foto ([ADR-0007](docs/adr/0007-tanya-penjaga-ai-worker.md)).

Aturan ketiga, setiap sensor harus mengubah jalannya permainan, bukan sekadar hiasan, dan setiap sensor punya jalan keluar. GPS menentukan kedatangan dan keabsahan bukti, kamera menghasilkan bukti pengamatan sekaligus adegan AR, dan akselerometer melempar dadu. Kalau salah satunya tidak tersedia, mode 2D, sketsa, dan tombol ketuk siap menggantikan. Logika murni seperti `GameRules`, `PhotoCheck`, `ArrivalGate`, `EvidenceGate`, dan `ShakeDetector` dipisahkan dari lapisan Android dan diuji dengan unit test. Perilaku sensor, kamera, dan AR diuji di HP fisik, bukan emulator.

| Lapisan | Teknologi |
|---|---|
| UI | Kotlin, Jetpack Compose, Material 3, Fraunces |
| Peta | MapLibre Android 13.7.1 dengan tile OpenFreeMap; GeoJSON 31 kecamatan dari OpenStreetMap |
| Data lokal | Room 2.7.2 (skema v5) di `tilas-demo.db`, terpisah dari data live kelak |
| Kamera & pemeriksaan foto | CameraX 1.4.2, ML Kit Text Recognition |
| AR | ARCore lewat SceneView 2.3.3, dengan fallback 2D |
| Sensor | Fused location (`ArrivalGate`, `EvidenceGate`), akselerometer (`ShakeDetector`) |
| AI | Gemini dengan Grounding with Google Search, lewat Cloudflare Worker (TypeScript, Wrangler) |
| Backend | FastAPI (Demo) dengan tes kontrak; Papan Arsip direncanakan sebagai Cloudflare Worker |
| Target | Android 8.0 (API 26) sampai API 36 |

## Status

Build `debug` dan build Demo teroptimasi (`demo`) sudah memuat seluruh alur di atas: peta diorama dan kabut 31 kecamatan, 44 landmark, `ArrivalGate` dengan Teleport di mode debug rahasia, adegan amplop 2D/AR, dialog VN dengan Burung Pos dan tiga Penjaga, pengamatan kamera dengan pemeriksaan di HP dan cadangan sketsa, Tanya Penjaga berbasis AI, Tera Cap tiga kocokan, kartu pos dua sisi dengan foil per tier, serta Album dengan motif per kecamatan. Semua itu tersimpan di Room, dan backend FastAPI lokal sudah tersedia.

Yang belum ada adalah **Papan Arsip Bersama**, tempat kartu ber-watermark dibagikan ke pemain lain di landmark yang sama. Fitur ini ditunda ke milestone M3 dan belum ada kode Worker-nya. **Mode live**, yaitu klien HTTP yang membiarkan server memutuskan hasil, juga belum dibangun, begitu pula **katalog titik hasil survei lapangan**. Rincian milestone ada di [docs/BLUEPRINT.md](docs/BLUEPRINT.md), dan semua yang benar-benar sudah diuji, berikut nama perangkatnya, tercatat di [docs/test-results.md](docs/test-results.md).

## Mencoba di HP

1. Siapkan HP Android 8.0 (API 26) atau lebih baru. Aktifkan *Developer options* dan *USB debugging*, sambungkan kabel, lalu terima dialog sidik jari komputer.
2. Pasang APK debug: tekan **Run** di Android Studio (lihat di bawah), atau unduh artifact `tilas-debug-apk` dari workflow *Android debug* lalu jalankan `adb install -r app-debug.apk`.
3. Ketuk **Mulai menjelajah**, lalu ketuk satu landmark di peta. Bisa juga lewat **Album**: pilih kecamatan, lalu ketuk landmark di grid.
4. Di lembar landmark, ketuk **Aktifkan lokasi** untuk memakai GPS sungguhan. Di build `debug`, mode debug sudah aktif sehingga tombol **Teleport · debug** tersedia untuk mensimulasikan kedatangan. Mode debug bisa dinyalakan atau dimatikan dengan mengetuk tiga kali bagian tengah atas peta; di build `demo`, mode ini tersembunyi secara bawaan.
5. Ketuk **Buka surat**. Adegan amplop terbuka dalam mode 2D. Untuk AR, ketuk pil **AR** di kanan atas (butuh *Google Play Services for AR* dan izin kamera), arahkan kamera ke lantai, lalu ketuk lantai bertitik. Tombol kamera di tengah atas menyimpan screenshot ke `Pictures/Tilas`. Ketuk tombol bulat **Terima surat**.
6. Ikuti dialognya sampai memilih jalur. Ketuk **Ambil foto** (atau **Pakai sketsa saja**), lalu kocok HP tiga kali atau ketuk **Lempar dadu**.
7. Ketuk **Cap & simpan kartu**. Kabut tersobek dan kartu muncul. Putar kartunya, tulis catatan bila mau, lalu pilih **Lihat di Album** atau **Lanjut jelajah**.

Untuk mempertahankan koleksi kartu, pasang versi baru sebagai update dengan signing key yang sama, dan jangan uninstall atau menghapus data aplikasi. Tes instrumented `OfflineJourneyTest` menghapus database Demo, jadi jangan jalankan suite lengkap di HP yang menyimpan koleksi penting. Tes lain bisa dijalankan per kelas.

### Android Studio

Buka folder `android/` (yang berisi `settings.gradle.kts`), lalu atur Gradle JDK ke 21 di *Settings → Build Tools → Gradle*. Pasang Android SDK Platform 36 dan Build Tools 36.0.0, pilih variant **debug**, lalu tekan **Run**. Jika `adb devices -l` menampilkan `unauthorized`, artinya dialog izin di HP belum diterima. Di Windows mungkin perlu driver USB dari vendor HP.

## Build dan pengujian

Semua pemeriksaan Android dijalankan dari folder `android/`:

```powershell
cd android
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest
.\gradlew.bat assembleDemo   # APK Demo teroptimasi di app/build/outputs/apk/demo/
```

Tes instrumented di HP uji dijalankan dari root repo (Git Bash) dengan `bash scripts/device_acceptance.sh`. Tes backend dijalankan dengan `py -m pytest -c backend/pytest.ini backend/tests -q`, dan cara menyalakan servernya ada di [backend/README.md](backend/README.md). Worker Tanya Penjaga diuji dengan `npm test` dari folder `worker/`; cara deploy dan memasang key ada di [worker/README.md](worker/README.md).

CI di `.github/workflows/` menjalankan build, unit test, lint, tes kontrak backend, dan tes Worker di setiap pull request dan push ke `main`. *Device acceptance* di emulator dijalankan manual atau saat push ke `main`, tetapi emulator tidak menggantikan uji sensor di HP fisik.

## Dokumen dan struktur repo

Setiap topik punya satu sumber tunggal, jadi README ini cukup menjadi pintu masuk.

| Topik | Sumber tunggal |
|---|---|
| Lingkup, alur 6 fase, pembagian tim, milestone | [docs/BLUEPRINT.md](docs/BLUEPRINT.md) |
| Istilah dan pemetaan ke kode | [GLOSSARY.md](GLOSSARY.md) |
| Skema konten, Room, HTTP API | [docs/data-contract.md](docs/data-contract.md) |
| Lapisan Jelajah & Tangkap | [docs/design/exploration-and-capture.md](docs/design/exploration-and-capture.md) |
| Keputusan arsitektur | [docs/adr/](docs/adr/) |
| Arah visual, palet, aksesibilitas | [PRODUCT.md](PRODUCT.md) |
| Komponen gratis tanpa API key | [docs/free-stack.md](docs/free-stack.md) |
| Hasil pengujian per perangkat | [docs/test-results.md](docs/test-results.md) |
| Tiket kerja | [docs/tickets/](docs/tickets/) |
| Proposal akademik dan kajian HKI | [idea-id.md](idea-id.md) / [idea-en.md](idea-en.md) |

| Folder | Isi |
|---|---|
| `android/` | Aplikasi dan tesnya (satu modul) |
| `content/` | Konten yang dibundel ke APK dan dibaca backend: landmark, kecamatan, dialog, sprite ([content/README.md](content/README.md)) |
| `backend/` | FastAPI Demo dan tes kontrak |
| `worker/` | Cloudflare Worker Tanya Penjaga (pemegang key Gemini) dan tesnya |
| `art/` | Sumber aset, prompt, QA, dan [kredit](art/credits.csv) |
| `design/` | File FigCraft: wireframe, arah gaya, serta mockup cap pos, kartu pos, dan motif Album |
| `scripts/` | Penggambar sprite landmark, normalisasi aset, smoke narator, device acceptance |
| `docs/` | Dokumen di atas, termasuk gambar README di `docs/readme/` |

## Kredit

Data peta © kontributor [OpenStreetMap](https://www.openstreetmap.org/copyright) (ODbL), dengan tile dari OpenFreeMap dan OpenMapTiles. Huruf judul memakai Fraunces (SIL Open Font License). Sprite landmark digambar oleh tim; asal setiap aset lainnya, termasuk ilustrasi yang dibuat dengan bantuan AI, tercatat di [art/credits.csv](art/credits.csv). Cerita rakyat yang diadaptasi adalah milik bersama (UU 28/2014 Pasal 38); yang menjadi milik kami hanyalah gambar dan tulisan kami sendiri.
