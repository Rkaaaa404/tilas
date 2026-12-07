<p align="center">
  <img src="docs/readme/hero.png" alt="Tilas · Kantor Pos Halimun: Burung Pos di samping deretan landmark Surabaya yang mulai tertutup kabut" width="100%">
</p>

<p align="center">
  <b>Game penjelajahan Surabaya berbasis lokasi untuk Android.</b><br>
  Kotlin · Jetpack Compose · MapLibre · CameraX · ARCore · Room<br>
  Proyek akhir mata kuliah Pemrograman Mobile · <a href="https://github.com/Rkaaaa404/tilas">github.com/Rkaaaa404/tilas</a>
</p>

---

Surabaya sedang lupa pada dirinya sendiri. Sesuatu bernama *Sang Lupa* meniupkan **Halimun**, kabut pelupa yang menutup kota satu kecamatan demi satu kecamatan, sampai tugu, jembatan, dan gedung bersejarah yang dulu akrab di ingatan perlahan memudar menjadi siluet batu. Satu-satunya yang masih ingat adalah **Kantor Pos Halimun**, dan kantor pos itu butuh seorang **Lelana**: pejalan yang mau mendatangi tempat-tempat ikonik Surabaya, merawat sejarah dan ingatannya, lalu mengirim pulang sebuah kartu pos sebagai bukti bahwa tempat itu masih ada.

Itulah Tilas. Peta di layar adalah Surabaya sungguhan, dan setiap landmark-nya adalah bangunan atau ruang nyata yang harus kamu datangi dengan kaki sendiri. GPS memastikan kamu benar-benar tiba, kamera merekam satu detail yang kamu amati, dan kocokan HP menentukan cap di kartu posmu. Setiap kartu yang tersimpan menyibak kabut di kecamatannya, sehingga semakin jauh kamu berjalan, semakin utuh ingatan kota ini kembali.

## Surat dari kota yang lupa

<img src="docs/readme/burung-pos.gif" alt="Burung Pos, maskot pixel art bertopi pos dan membawa tas surat" width="132" align="right">

Untuk memulai perjalanan itu, kamu tidak berjalan sendirian. Pemandumu adalah **Burung Pos**, tukang pos kecil bertopi yang cerewet, selalu membawa tas surat, dan juga menjadi ikon aplikasi Tilas di layar HP-mu. Dialah yang menyambutmu di hampir setiap landmark dan sesekali melucu. Di tiga landmark unggulan, surat justru datang dari **Penjaga**, roh orisinal penunggu tempat tersebut yang digambar sebagai sosok pria Surabaya berbeskap putih, berblangkon batik, dan berkain jarik. Penjaga bukan tokoh sejarah atau orang sungguhan. Seperti Burung Pos, ia hidup di layar: berkedip, menggerakkan mulut saat berbicara, dan mengangguk setiap kali kalimat baru muncul.

Sosok-sosok itu hadir karena Tilas berfokus merawat ingatan dan sejarah bangunan ikonik Surabaya. Karena itu, lawan dalam cerita ini sengaja dibuat abstrak (*Sang Lupa* dan *Halimun*), tidak pernah bangsa, suku, atau orang sungguhan. Tokoh pahlawan nyata hanya dihadirkan dengan hormat dan sumber yang jelas.

Semua surat dari Burung Pos dan Penjaga itu tersebar di atas peta Surabaya yang tampil sebagai diorama kertas miring. Gedung-gedung OpenStreetMap berdiri seperti balok kertas krem, kabut menutup kecamatan yang belum kamu sentuh, dan **44 landmark** dari **31 kecamatan** hadir sebagai standee pixel art buatan tangan tim, minimal satu di setiap kecamatan. Selama belum tertangkap, sebuah landmark tetap berdiri sebagai siluet batu di peta, bahkan setelah kabut kecamatannya tersibak; warnanya baru menyala begitu kamu berhasil membawa pulang kartu posnya.

<p align="center">
  <img src="art/qa/landmarks-sheet.png" alt="Lembar 44 sprite pixel landmark Surabaya, dari #01 Tugu Pahlawan sampai #44 BRILiaN Stadium" width="560">
</p>

## Satu landmark, satu kartu pos

Membawa pulang satu kartu pos berarti melewati enam tahap yang mengalir menjadi satu cerita pendek. Semuanya dimulai dari **peta**: kamu memilih landmark lalu berjalan ke sana. Begitu kamu masuk radiusnya, `ArrivalGate` meminta dua bacaan GPS segar dengan akurasi 25 meter atau lebih baik. Kedatangan itu lalu dikunci di database, sehingga GPS yang melompat atau aplikasi yang tertutup tidak akan mengunci suratmu lagi.

Setelah kedatangan terkunci, surat terbuka di **adegan amplop**. Pengirimnya berdiri di adegan pixel 2D, dan kalau HP-mu mendukung ARCore, tombol pil **AR** di pojok kanan atas akan menempatkannya di lantai sungguhan lewat kamera. Saat kamu mengetuk **Terima surat**, Burung Pos atau Penjaga menyerahkan amplop pixel yang meluncur keluar, mendarat dengan sedikit pantulan, lalu membuka diri bersama percikan pixel. Setelah itu, barulah dialog bergaya visual novel dimulai. Di akhir obrolan, kamu memilih satu dari dua **jalur pengamatan** yang tersedia di setiap landmark: **Aksara** (foto plakat, papan nama, atau tulisan di tempat itu) atau **Sosok** (foto keseluruhan landmark dari jauh, yaitu seluruh bangunannya, bukan pintunya saja).

Namun sebelum memilih jalur, kamu boleh **bertanya** langsung kepada pengirim surat. Ketuk **Tanya Penjaga** (atau **Tanya Burung Pos**), lalu ketik apa pun yang ingin kamu ketahui tentang tempat itu, misalnya "Kapan tugu ini dibangun?". Jawabannya datang dalam karakter tokohnya, disusun oleh Gemini dari hasil Google Search, dan selalu disertai rujukan yang bisa kamu buka. Agar nyaman dibaca, jawaban tampil satu kalimat per halaman. Kamu cukup mengetuk layar untuk lanjut, dan kalimat yang sangat panjang dipenggal di tanda koma supaya satu gagasan tidak terpotong di tengah jalan. Kabut hanya mengizinkan tiga pertanyaan per kunjungan, dan kalau sinyal sedang hilang, tokohnya tetap menjawab dari catatan arsip Tilas.

Begitu jalur pengamatan dipilih, masuklah tahap **pengamatan** yang harus kamu lakukan langsung di tempat. Kamu memotret satu detail nyata sesuai pilihanmu tadi, lalu `PhotoCheck` memeriksa fotonya di HP: foto yang terlalu gelap, terlalu terang, atau buram harus diambil ulang sampai jelas, tanpa pernah memengaruhi dadu. Sementara itu, `EvidenceGate` memastikan foto benar-benar diambil saat kamu berada di lokasi. Kalau izin kamera ditolak atau kondisi tidak memungkinkan, kamu tetap bisa memakai sketsa sebagai gantinya.

Setelah bukti pengamatan lolos, tibalah tahap **Tera Cap**. Kocok HP tiga kali secara terpisah (`ShakeDetector` meminta jeda tenang di antara tiap kocokan), atau ketuk tombolnya tiga kali, dan dadu enam sisi pun berputar. Hasil dadunya menentukan tier cap: **Perunggu** untuk 1–2, **Perak** untuk 3–4, dan **Emas** untuk 5–6. Capnya berupa perangko bergerigi berisi sprite landmark itu sendiri, lengkap dengan bingkai foil, bintang sebanyak tier-nya, dan cap tanggal TILAS di sudutnya.

<p align="center">
  <img src="docs/readme/stamps.png" alt="Enam cap pos Tilas dalam tiga tier: Perunggu (Tugu Pahlawan, House of Sampoerna), Perak (Titik Nol ITS, Kebun Binatang), Emas (Monumen Kapal Selam, Taman Pelangi)" width="100%">
</p>

Terakhir, kamu menera cap itu dan landmark-nya pun tertangkap sebagai **Kartu Pos** dua sisi. Bagian depannya menampilkan fotomu apa adanya di dalam bingkai: kartu Perak berkilau metalik dan kartu Emas berpendar pelangi saat dimiringkan, tetapi efeknya hanya mengenai bingkai sehingga warna fotomu tidak pernah berubah. Bagian belakangnya berisi cerita singkat, ruang untuk catatanmu sendiri, cap pos, alamat "Arsip Kota", dan koordinat tempat foto itu diambil. Kartu bisa diputar bebas dengan jari; begitu tersimpan, kabut di kecamatannya tersobek dan kartu barumu langsung menghuni Album.

<p align="center">
  <img src="docs/readme/card-front.png" alt="Sisi depan kartu pos #15 Monumen Titik Nol ITS dengan sketsa papan nama, tier Perunggu" width="49%">
  <img src="docs/readme/card-back.png" alt="Sisi belakang kartu pos #15 dengan cerita, ruang catatan, cap pos, dan alamat" width="49%">
</p>
<p align="center"><sub>Kartu #15 dari HP uji. Kartu ini memakai sketsa cadangan, dan baris koordinat di sisi belakang sengaja dikosongkan untuk README.</sub></p>

## Album: Surabaya yang pelan-pelan tersibak

<img src="docs/readme/album.png" alt="Layar Album: kartu kecamatan Sukolilo dan Tegalsari terbuka dengan motif toga dan ubin tegel, kecamatan lain masih berkabut" width="260" align="right">

Semua kartu pos yang kamu bawa pulang tersimpan di **Album**, yang disusun seperti buku koleksi. Halaman pertamanya berisi daftar kecamatan, dan tiap kartu kecamatan memuat progres tangkapan, tier cap terbaik yang pernah kamu dapat, serta standee landmark-nya. Sama seperti di peta, landmark yang belum tertangkap tetap bertahan sebagai siluet batu bahkan setelah kabut kecamatannya tersibak, dan baru berubah berwarna setelah kamu menangkapnya, jadi kamu selalu tahu sudut mana yang masih menunggu.

Untuk memberi rasa tempat pada tiap halaman, panel di sisi kanan kartu kecamatan diisi motif pixel yang menggambarkan karakter wilayahnya. Ada tujuh keluarga motif: jangkar untuk kawasan **pelabuhan**, ubin tegel kolonial untuk **kota lama**, perahu dan ombak untuk **pesisir dan mangrove**, topi toga untuk **kawasan kampus**, cerobong pabrik dan rel untuk **wilayah barat**, pepohonan untuk kecamatan **hijau**, serta atap kampung dan gelombang sungai untuk **sungai dan kampung**. Kecamatan yang masih berkabut menampilkan motif yang sama dengan tinta gelap, seolah sedang menunggu dibuka.

Dari daftar kecamatan itu, kamu bisa masuk ke grid **#01–#44** bergaya Pokédex dan membuka kartu mana pun untuk diputar, dibalik, atau ditambahi catatan.

<br clear="right">

## Di balik layar

Di balik alur yang terasa ringan itu, Tilas dibangun dengan beberapa aturan yang tidak bisa ditawar. Yang pertama, **hasil permainan di mode live diputuskan oleh server**. Dadu, hasil encounter, dan kelangkaan cap dihitung di backend; `PhotoCheck` di HP hanya memastikan foto cukup terang dan tidak buram tanpa memengaruhi dadu, dan intensitas kocokan hanya menggerakkan animasi serta getaran. Satu-satunya pengecualian adalah build Demo yang berjalan sekarang, yang menghitung semuanya secara lokal dan terisolasi di database-nya sendiri.

Aturan kedua menyangkut privasi dan kejujuran data. Tidak ada rahasia atau API key di dalam APK. Foto disimpan ulang dari pikselnya sehingga data EXIF (waktu, GPS, perangkat) tidak pernah ikut, dan foto bersihnya hanya tinggal di HP; yang kelak dikirim ke Papan Arsip hanyalah kartu ber-watermark berukuran paling besar 50 KB. Lokasi hanya dibaca selama aplikasi terbuka dan tidak dikirim ke server. Sementara itu, titik landmark saat ini berasal dari snapshot OpenStreetMap yang **belum disurvei lapangan**, sehingga aplikasi tidak pernah menampilkannya sebagai petunjuk navigasi.

Batasan data yang sama berlaku untuk AI di Tilas: AI hanya menulis teks. Pertanyaan pemain dikirim ke Cloudflare Worker kecil (`worker/`), satu-satunya tempat API key Gemini disimpan, lalu Worker meminta Gemini menjawab dengan grounding Google Search dan pagar budaya yang sama dengan narator kami. AI tidak pernah menyentuh dadu, cap, atau kartu, dan yang dikirim hanyalah teks pertanyaan, tanpa lokasi maupun foto.

Aturan ketiga, setiap sensor harus mengubah jalannya permainan, bukan sekadar hiasan, dan setiap sensor punya jalan keluar. GPS menentukan kedatangan dan keabsahan bukti, kamera menghasilkan bukti pengamatan sekaligus adegan AR, dan akselerometer melempar dadu; kalau salah satunya tidak tersedia, mode 2D, sketsa, dan tombol ketuk siap menggantikan. Logika murni seperti `GameRules`, `PhotoCheck`, `ArrivalGate`, `EvidenceGate`, dan `ShakeDetector` dipisahkan dari lapisan Android dan diuji lewat unit test, sementara perilaku sensor, kamera, dan AR diuji langsung di HP fisik, bukan emulator. Seluruh arsitektur itu berdiri di atas tumpukan teknologi berikut:

| Lapisan | Teknologi |
|---|---|
| UI | Kotlin, Jetpack Compose, Material 3, Fraunces |
| Peta | MapLibre Android 13.7.1 dengan tile OpenFreeMap; GeoJSON 31 kecamatan dari OpenStreetMap |
| Data lokal | Room 2.7.2 (skema v5) di `tilas-demo.db`, terpisah dari data live kelak |
| Kamera & pemeriksaan foto | CameraX 1.4.2, `PhotoCheck` (pencahayaan + buram, tanpa library) |
| AR | ARCore lewat SceneView 2.3.3, dengan fallback 2D |
| Sensor | Fused location (`ArrivalGate`, `EvidenceGate`), akselerometer (`ShakeDetector`) |
| AI | Gemini dengan Grounding with Google Search, lewat Cloudflare Worker (TypeScript, Wrangler) |
| Backend | FastAPI (Demo) dengan tes kontrak; Papan Arsip direncanakan sebagai Cloudflare Worker |
| Target | Android 8.0 (API 26) sampai API 36 |

## Status

Dari seluruh rancangan di atas, build `debug` dan build Demo teroptimasi (`demo`) sudah memuat keseluruhan alur utama: peta diorama dan kabut 31 kecamatan, 44 landmark, `ArrivalGate` dengan Teleport di mode debug rahasia, adegan amplop 2D/AR, dialog VN dengan Burung Pos dan tiga Penjaga, pengamatan kamera dua jalur dengan pemeriksaan di HP dan cadangan sketsa, Tanya Penjaga berbasis AI, Tera Cap tiga kocokan, kartu pos dua sisi dengan foil per tier, serta Album dengan motif per kecamatan. Semua itu tersimpan di Room, dan backend FastAPI lokal sudah tersedia.

Yang belum ada saat ini adalah **Papan Arsip Bersama**, tempat kartu ber-watermark dibagikan ke pemain lain di landmark yang sama (belum ada kode Worker-nya). **Mode live**, yaitu klien HTTP yang membiarkan server memutuskan hasil, juga belum dibangun, begitu pula **katalog titik hasil survei lapangan**. Meski begitu, seluruh alur Demo sudah bisa langsung kamu coba sendiri di HP Android.

## Mencoba di HP

1. Siapkan HP Android 8.0 (API 26) atau lebih baru. Aktifkan *Developer options* dan *USB debugging*, sambungkan kabel, lalu terima dialog sidik jari komputer.
2. Pasang APK debug: tekan **Run** di Android Studio (lihat di bawah), atau unduh artifact `tilas-debug-apk` dari workflow *Android debug* lalu jalankan `adb install -r app-debug.apk`.
3. Ketuk **Mulai menjelajah**, lalu ketuk satu landmark di peta. Bisa juga lewat **Album**: pilih kecamatan, lalu ketuk landmark di grid.
4. Di lembar landmark, ketuk **Aktifkan lokasi** untuk memakai GPS sungguhan. Di build `debug`, mode debug sudah aktif sehingga tombol **Teleport · debug** tersedia untuk mensimulasikan kedatangan. Mode debug bisa dinyalakan atau dimatikan dengan mengetuk tiga kali bagian tengah atas peta; di build `demo`, mode ini tersembunyi secara bawaan.
5. Ketuk **Buka surat**. Adegan amplop terbuka dalam mode 2D. Untuk AR, ketuk pil **AR** di kanan atas (butuh *Google Play Services for AR* dan izin kamera), arahkan kamera ke lantai, lalu ketuk lantai bertitik. Tombol kamera di tengah atas menyimpan screenshot ke `Pictures/Tilas`. Ketuk tombol bulat **Terima surat**.
6. Ikuti dialognya sampai memilih jalur (Aksara atau Sosok). Ketuk **Ambil foto** (atau **Pakai sketsa saja**), lalu kocok HP tiga kali atau ketuk **Lempar dadu**.
7. Ketuk **Cap & simpan kartu**. Kabut tersobek dan kartu muncul. Putar kartunya, tulis catatan bila mau, lalu pilih **Lihat di Album** atau **Lanjut jelajah**.

Untuk mempertahankan koleksi kartu, pasang versi baru sebagai update dengan signing key yang sama, dan jangan uninstall atau menghapus data aplikasi. Tes instrumented `OfflineJourneyTest` menghapus database Demo, jadi jangan jalankan suite lengkap di HP yang menyimpan koleksi penting. Tes lain bisa dijalankan per kelas.

### Android Studio

Buka folder `android/` (yang berisi `settings.gradle.kts`), lalu atur Gradle JDK ke 21 di *Settings → Build Tools → Gradle*. Pasang Android SDK Platform 36 dan Build Tools 36.0.0, pilih variant **debug**, lalu tekan **Run**. Jika `adb devices -l` menampilkan `unauthorized`, artinya dialog izin di HP belum diterima. Di Windows mungkin perlu driver USB dari vendor HP.

## Build dan pengujian

Jika kamu ingin membangun atau menguji lewat terminal, semua pemeriksaan Android dijalankan dari folder `android/`:

```powershell
cd android
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest
.\gradlew.bat assembleDemo   # APK Demo teroptimasi di app/build/outputs/apk/demo/
```

Tes instrumented di HP uji dijalankan dari root repo (Git Bash) dengan `bash scripts/device_acceptance.sh`. Tes backend dijalankan dengan `py -m pytest -c backend/pytest.ini backend/tests -q`, dan cara menyalakan servernya ada di [backend/README.md](backend/README.md). Worker Tanya Penjaga diuji dengan `npm test` dari folder `worker/`; cara deploy dan memasang key ada di [worker/README.md](worker/README.md).

CI di `.github/workflows/` menjalankan build, unit test, lint, tes kontrak backend, dan tes Worker di setiap pull request dan push ke `main`. *Device acceptance* di emulator dijalankan manual atau saat push ke `main`, tetapi emulator tidak menggantikan uji sensor di HP fisik.

## Struktur repo

Seluruh aplikasi, konten, backend, Worker, dan aset tersusun di folder-folder berikut:

| Folder | Isi |
|---|---|
| `android/` | Aplikasi dan tesnya (satu modul) |
| `content/` | Konten yang dibundel ke APK dan dibaca backend: landmark, kecamatan, dialog, sprite ([content/README.md](content/README.md)) |
| `backend/` | FastAPI Demo dan tes kontrak ([backend/README.md](backend/README.md)) |
| `worker/` | Cloudflare Worker Tanya Penjaga (pemegang key Gemini) dan tesnya ([worker/README.md](worker/README.md)) |
| `art/` | Sumber aset, QA, dan [kredit](art/credits.csv) |
| `scripts/` | Penggambar sprite (landmark, Penjaga, amplop) dan ikon aplikasi, audio surat, masker peta Surabaya, normalisasi aset, smoke narator, device acceptance |
| `docs/` | Gambar untuk README |

## Kredit

- Peta OpenFreeMap · OpenMapTiles
- © kontributor [OpenStreetMap](https://www.openstreetmap.org/copyright) (ODbL)
- Tim Tilas

Huruf judul memakai Fraunces (SIL Open Font License, [art/Fraunces-OFL.txt](art/Fraunces-OFL.txt)). Asal setiap aset lainnya, termasuk ilustrasi yang dibuat dengan bantuan AI, tercatat di [art/credits.csv](art/credits.csv).
