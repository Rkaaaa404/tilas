# Tilas · Kantor Pos Halimun
## Blueprint produksi Android | Edisi Surabaya | 2 pengembang · 4 minggu

### 1. Apa yang dibangun
Lelana mengantar dua surat yang kehilangan sebagian ceritanya. Satu surat membawa ingatan sejarah, satu lagi membawa legenda kota. Setiap surat meminta pemain memperhatikan sesuatu di tempat nyata. Yang dibawa pulang adalah kartu pos dengan cap, detail pengamatan, dan sumber cerita. Target satu pertemuan 2–4 menit setelah tiba. Pemain bebas memilih urutan dan kembali lain hari. Tamat ketika dua surat berbeda telah terkirim. Album tetap bisa dibuka; kunjungan ulang membuka cap pengamatan kedua.

Dokumen ini menerjemahkan idea-id (1).md dan tilas-scope-flow-jobdesc.md ke edisi Surabaya. Scope dua orang berlaku. Perubahan kreatif: sesaji menjadi bukti pengamatan, inventaris berisi cap, hasil dadu menjadi variasi visual, dan dua halaman album menggantikan slot tokoh kosong. Angka radius dan ambang sensor adalah nilai awal eksperimen. Belum ada koordinat live atau hasil uji perangkat.

### 2. Fitur mata kuliah dan bukti yang harus terlihat
| Fitur | Tindakan → akibat dalam game | Bukti saat penilaian |
|---|---|---|
| GPS, peta OSM, geofence | Datang ke titik Surabaya membuka surat terkunci | Rekam posisi di luar, masuk radius, buka surat; tampilkan jarak dan akurasi di panel debug |
| Kamera / CameraX | Foto objek publik sesuai jalur → verifikasi kualitas on-device (OCR/ketajaman/kontras, 0 token AI), kompresi + watermark kartu pos Tilas, dan bonus dadu (+1 bila jelas) | Preview, ambil ulang, indikator kualitas pengamatan, watermark pada kartu pos, dan galeri arsip bersama |
| Akselerometer | Kocokan saat fase cap memicu tepat satu lemparan | Tampilkan event sensor dan angka stabil; tombol aksesibel memperoleh aturan yang sama |
| Penyimpanan Room | Surat yang sudah dibuka, pilihan, dan cap bertahan | Matikan proses dan buka lagi, termasuk saat offline |
| AR dan AI (Text-only) | Sprite berdiri di bidang nyata; AI khusus untuk narasi & dialog interaktif (hemat token, tanpa mengirim foto ke LLM Vision) | Demo live satu kali; jalur 2D, teks lokal, dan sketsa tersedia |
| API, data lokasi, dan Papan Arsip | Retrofit menghubungkan aplikasi dengan backend; nama OSM/alias dicocokkan; kartu pos terkompresi ber-watermark dibagikan ke Papan Arsip Bersama titik tersebut | Perlihatkan respons narasi, alias yang cocok, dan galeri kartu pos ber-watermark dari pemain lain di titik lokasi |

GPS, kamera, dan akselerometer mengikuti penghitungan tiga sensor di dokumen tim. Cocokkan redaksi rubrik pada hari pertama. Jika GPS/peta dihitung terpisah dan dosen meminta tiga sensor lain, usulkan sensor cahaya untuk mengganti kontras pratinjau cap lalu verifikasi ketersediaan perangkat. Tambahkan hanya jika rubrik menuntutnya.

### 3. Dua surat untuk Surabaya
| Bab dan kandidat survei | Pilihan yang harus menghasilkan kartu berbeda | Penyelesaian |
|---|---|---|
| **Suara yang Tertinggal**. Bung Tomo sebagai tokoh kurasi; area pejalan kaki kompleks Tugu Pahlawan sebagai kandidat titik. Hubungan bab adalah tema peringatan perjuangan Surabaya. | “Simpan kata” mencari tulisan publik pada penanda; “Simpan bentuk” mencari garis tegak yang mengingatkan pada monumen. Tetapkan target final sesuai hasil survei. | Kartu berlatar siluet monumen dengan cap Aksara atau Pilar. Baliknya memisahkan fakta tokoh dan alasan monumen didirikan. Verifikasi sumber khusus tokoh sebelum rilis. |
| **Dua Bayang di Satu Kota**. Sura dan Baya sebagai satu pertemuan legenda dengan satu sprite komposit; calon titik Taman Sejarah. | “Ikuti arus” mencari pola melengkung; “Cari tepian” mencari batas antara dua permukaan. Gunakan objek yang terlihat dari titik aman. | Garis yang ditemukan menjadi motif ombak atau tepian pada kartu. Label “Adaptasi legenda di lokasi ini”. |

Pembuka bab pertama: burung pos mematuk kolom penerima yang luntur. “Alamatnya Surabaya. Yang hilang justru pesan yang mau kita titipkan.” Pemain memilih kata atau bentuk sebelum kamera terbuka. Sesudah pengantaran pertama, burung menyelipkan surat kedua di peta. Sesudah kedua, dua kartu disandingkan; garis tinta dari kartu sejarah menyambung ke ekor Baya. Gunakan satu komposisi akhir statis. Narasi fiksi milik maskot. Fakta dan kutipan tokoh perlu sumber tersendiri.

**Survei hari 1–2.** Datangi kedua kandidat, tentukan titik diam yang memang dapat diakses, periksa jam akses, batas masuk, dua objek permanen dari posisi tersebut, kondisi cahaya, dan kualitas sinyal. Simpan koordinat GPS terukur, ID OSM bila ada, nama resmi dan alias, dua prompt, tanggal survei, serta catatan akses. Jika satu target hanya bisa dilihat dari seberang jalan atau ruang tertutup, pindahkan pusat interaksi atau ganti prompt. Jangan menyebut keduanya rute jalan kaki singkat sebelum jarak dan lintasannya diperiksa. Bila akses salah satu tempat sulit, pilih titik publik lain di Surabaya dengan hubungan cerita terdokumentasi. Simpan sumber legenda beserta versi adaptasinya.

**Batas area.** Hanya titik dalam katalog terkurasi Kota Surabaya yang bisa memulai pertemuan live. Validasi koordinat titik terhadap batas administratif kota pada tahap impor; tinjau juga lingkaran interaksi untuk titik dekat perbatasan. Tidak ada titik buatan otomatis di luar kota. Dari luar kota album tetap terbaca. Lokasi simulasi memakai fixture Surabaya di mode berlabel Demo dan basis data progres terpisah.

### 4. Layar dan aturan main
1. **Meja pos.** Satu tombol “Ambil surat pertama”. Jelaskan izin lokasi ketika pemain membuka peta. Bila ditolak, beri pilihan lihat album atau coba Demo.
2. **Peta.** Dua pin berlabel dan daftar pengganti bila tile gagal. Kartu tujuan berisi alamat singkat, jarak, tujuan pengamatan, dan akses hasil survei. Aksi “Buka surat” muncul setelah kedatangan tervalidasi.
3. **Amplop dan pertemuan.** Setelah pemain berhenti, buka amplop. Minta izin kamera saat diperlukan. Tempatkan sprite billboard dengan bayangan; bila bidang sulit ditemukan, beri tombol “Lanjut 2D”. Izin kamera ditolak → ilustrasi statis.
4. **Pilih sudut pandang.** Dua tombol dengan pratinjau cap. Satu kalimat arahan tiap pilihan. Boleh berganti pilihan sebelum mengirim bukti.
5. **Pengamatan (On-Device Verification + Watermark, 0 Token AI).** Foto objek dan tinjau secara lokal di HP tanpa mengirim gambar ke LLM Vision (hemat token & cepat):
   - **Jalur Kata/Aksara:** dievaluasi dengan On-Device OCR (ML Kit Text Recognition) + cek kecerahan & ketajaman (Laplacian edge variance).
   - **Jalur Bentuk/Pilar/Arus:** dievaluasi dengan kepadatan kontur/tepi (Sobel edge density), kecerahan, dan ketajaman.
   - Bila foto terlalu gelap/terang/blur atau tidak sesuai jalur → beri petunjuk konkret dan pengambilan ulang. Tetap gagal, offline, atau kamera ditolak → pilih ilustrasi sketsa objek dari bab itu.
   - Bila lulus dengan kualitas tajam (`Jejak Sangat Jelas ★`) → pemain mendapat **bonus +1 pada lemparan dadu cap**. Foto yang lulus otomatis dipangkas metadata EXIF-nya, di-compress (`≤50 KB` WebP/JPEG), dan ditempel **Watermark bingkai Kartu Pos Tilas** (`TILAS · KANTOR POS HALIMUN · Lokasi · Cap`).
6. **Duel cap & Rarity.** Halimun menempel di amplop. Aktifkan sensor hanya saat layar siap. Tiga puncak yang cukup terpisah dalam sekitar satu detik menjadi titik awal kalibrasi. Abaikan gerak setelah event pertama. Angka dadu server (ditambah bonus +1 dari pengamatan tajam, maks 6) menentukan tingkat kelangkaan (*rarity*) cap: **1–2 = Perunggu (Cap Terbalik + panah)**; **3–4 = Perak (Cap Rapi)**; **5–6 = Emas (Cap Sayap Keramat)**. Ketuk sebagai alternatif. Kekuatan kocokan hanya mengubah animasi.
7. **Kartu pos & Haptic Stamp.** Pemain **menekan-tahan (*long-press*) area prangko untuk mengecap sendiri dengan umpan balik getar (*haptic feedback*)** dan membalik kartu (animasi 3D flip). Depan: foto ber-watermark / sketsa, lokasi, motif pilihan, dan tier rarity cap. Belakang: catatan dialog/narasi AI, jenis jejak, fakta/legenda, dan sumber ringkas. Setelah dua bab, tampilkan adegan penutup (dua kartu menyambung jadi panorama) dan album.
8. **Album, Inventaris, dan Papan Arsip Bersama.** Dua entri utama; satu cap unik per bab dan jalur. Jika mengulang jalur yang sama, pertahankan kartu awal dan cegah hadiah ganda. Kunjungan yang disengaja ke jalur lain dapat menambah cap. Saat online, kartu pos terkompresi yang sudah diberi watermark Tilas dapat diunggah ke **Papan Arsip Bersama (`GET /places/{placeId}/archive`)** sehingga pemain lain yang mengunjungi titik tersebut dapat melihat galeri kartu pos ber-watermark yang ditinggalkan Lelana sebelumnya.

### 5. Brief aset dan urutan pembuatannya
| Paket | Spesifikasi produksi awal | Syarat diterima |
|---|---|---|
| Karakter | Burung pos 32×32 px, 3 frame; Bung Tomo dan pasangan Sura–Baya masing-masing kanvas 64×64 px, 2 frame diam + 1 reaksi | PNG transparan, kaki konsisten pada baseline yang sama, tanpa jitter, siluet terbaca di luar ruangan; rujukan tokoh ditinjau |
| Halimun | Satu sprite kabut 32×32, 3 frame; satu bayangan elips | Dapat dipakai ulang di dua bab; teks tetap jelas |
| UI permainan | Amplop tertutup/terbuka, dadu enam sisi, 2 pin beserta status, 4 motif cap, 3 variasi cetak | Status dibedakan juga dengan bentuk dan label; teks UI dibuat di Compose agar dapat membesar |
| Kartu dan ilustrasi | Dua dasar kartu 320×200 px; empat sketsa target; satu ilustrasi penutup dengan dua kartu | Motif dan efek cap berupa lapisan, sehingga tidak perlu menggambar semua kombinasi |
| Suara dan sentuhan | Kertas dibuka, ketuk cap, surat terkirim; satu pola getar pendek | Buat atau ambil aset berlisensi jelas; seluruh informasi tetap tersedia saat senyap |

Arah seni: kertas krem #F4E8CE, tinta #20333D, merah cap #A23A35, hijau peta #49766B. Gambar aset dari referensi lokal milik tim atau referensi berizin. Mulai dari siluet monokrom, uji satu karakter di kamera terang dan gelap, baru animasikan. Simpan master berlapis di art/source, ekspor sprite di Android drawable-nodpi, rekam pembuat/sumber/lisensi di art/credits.csv. Gunakan nearest-neighbor untuk sprite dan penskalaan seragam. Jika memakai generator gambar, pakai untuk eksplorasi konsep lalu rapikan per frame; catat pemakaian sesuai aturan kelas. Aset sementara harus diberi nama placeholder dan diganti sebelum video final.

### 6. Implementasi untuk Codex
**Struktur sederhana:** android/ (Kotlin, Compose, ViewModel, Room, Retrofit, CameraX, SensorManager, Fused Location, MapLibre dengan sumber peta beratribusi, ARCore/SceneView); backend/ (FastAPI); content/ (places, chapters, sources, fixtures); art/; docs/ (survei, uji, panduan demo). Pakai modul Android tunggal hingga ada kebutuhan nyata untuk memisah. Rilis pertama single-player tanpa akun.

**Geofence.** Default FP: hitung jarak posisi aktual ke pusat titik saat layar peta aktif. Mulai uji dengan radius 50 m; gunakan dua pembacaan segar berurutan di dalam radius dan akurasi awal ≤25 m. Saat akurasi buruk tampilkan “Menunggu posisi lebih akurat”. Hentikan update ketika layar peta ditinggalkan. Pertemuan yang terbuka tetap tersimpan meski posisi bergeser. Jika rubrik mewajibkan Android GeofencingClient, implementasikan ENTER sebagai deteksi area lebih luas (uji 100–150 m), lalu validasi jarak foreground untuk membuka surat. Putuskan ini sejak minggu pertama. Sumber: https://developer.android.com/develop/sensors-and-location/location/geofencing

**OSM dan kurasi.** Impor snapshot dua area. Normalisasi kapitalisasi, tanda baca, awalan jalan/monumen dan alias; simpan nama asli untuk UI. Pisahkan heroId hasil pencocokan nama dari chapterId yang dikurasi tematis, seperti Tugu Pahlawan. Bila nama ambigu, tampilkan hanya setelah tinjauan. Peta menampilkan atribusi penyedia data/tile; paket demo bisa memakai diagram lokal jika tile tidak tersedia.

**Model minimum.** Place(id, osmId?, alias, lat, lon, radiusM, surveyedAt, chapterId, relation, accessNote). Chapter(id, kind, title, figure, sourceIds, prompts[2], localNarration, sprite). Encounter(id, mode, placeId, chapterId, phase, path?, evidenceKind?, roll?, rollOrigin?, resolvedAt?). Card(id, encounterId, chapterId, path, stampVariant, evidenceKind). Simpan fase setiap selesai satu aksi. Unique encounterId pada hadiah, dan unique (mode, chapterId, path) pada cap album. Dalam transaksi Room yang sama simpan kartu dan tandai selesai. Siapkan fixture demo terpisah dari titik live. Titik yang belum disurvei tidak dapat diterbitkan.

**Kontrak backend.** POST /encounter/start menerima encounterId buatan klien dan placeId; mengembalikan chapterId dan narasi AI (text generation). POST /encounter/observe menerima encounterId, path, dan hasil verifikasi foto on-device (`qualityScore`, `detectedTextOrEdge`, `diceBonus`); mengembalikan respons dialog/catatan singkat AI (text-only, tanpa mengirim file gambar ke LLM supaya hemat token). POST /encounter/roll menerima encounterId, mengembalikan angka dadu server ditambah bonus pengamatan (idempoten untuk retry). POST /encounter/resolve menerima encounterId (serta opsional gambar kartu pos yang sudah di-compress ≤50 KB dan diberi watermark Tilas setelah persetujuan pratinjau, tanpa metadata EXIF lokasi/wajah) untuk disimpan ke Papan Arsip Bersama, lalu mengembalikan kartu stabil. GET /places/{placeId}/archive mengembalikan daftar kartu pos terkompresi ber-watermark dari pemain lain di titik tersebut. Kunci AI hanya di backend.

**Koneksi putus.** Cache konten dua bab di APK. Jika offline sejak awal, buat pertemuan lokal dengan rollOrigin=local dan simpan sekali. Jika request roll telanjur dikirim lalu timeout, cek hasil server menggunakan ID sama; bila pemain memilih lanjut lokal, selesaikan sebagai kartu lokal dan jangan menimpa hasil atau menerbitkan hadiah server kedua untuk ID itu. Album lokal menjadi sumber kebenaran tampilan. Demo offline dapat diselesaikan dari peta ilustrasi sampai kredit.

### 7. Empat minggu dan instruksi Codex
| Minggu | Anggota A | Anggota B | Gerbang selesai |
|---|---|---|---|
| 1 | Proyek Android, kontrak data, Room, peta dan izin | Survei bersama A, kurasi dua bab, satu sprite, uji ARCore dan backend tiruan | Instal pada HP, buka titik fixture, hasilkan satu kartu sementara, tutup dan buka lagi |
| 2 | Geofence live, pencocokan alias, pilihan dan accelerometer | Adegan AR/2D, dadu idempoten, narator, kartu bab 1 | Satu pengantaran live dari posisi di luar radius sampai kartu tersimpan |
| 3 | CameraX, retry, pemulihan sesi, album/demo | Vision, bab 2, aset akhir, penutup, audit sumber | Dua bab lengkap, jalur sketsa bekerja, konten dan fitur dibekukan |
| 4 | Uji rute, izin, GPS, dua perangkat | Playtest, perbaikan alur, audio, kredit dan rekaman | APK terpasang dari awal, bukti tiap fitur, video lapangan, panduan dan tag versi demo |

**Prompt induk untuk ditempel di Codex**
> Baca TILAS_BLUEPRINT_CODEX.md dan inspeksi repo sebelum mengubahnya. Bangun Tilas untuk dua anggota sesuai milestone di bawah. Pertahankan pekerjaan yang sudah ada. Implementasikan satu milestone per iterasi, jalankan build/test yang tersedia, laporkan file yang berubah, cara mencoba, hasil nyata dan yang perlu HP fisik. Gunakan data fixture berlabel demo ketika koordinat hasil survei, kunci API atau perangkat belum tersedia. Jangan mengarang fakta sejarah, koordinat live atau hasil pengujian. Mulai dari M1.

| Perintah lanjutan | Hasil yang harus bisa dicoba sebelum maju |
|---|---|
| **M1. Bangun fondasi dan satu putaran offline.** | Dari instalasi bersih ke peta demo, buka surat, pilih jalur, gunakan sketsa dan tombol lempar, baca ulang kartu setelah restart. Buat kontrak data dan fixture bersama. |
| **M2. Hubungkan Surabaya dan sensor.** | Implementasikan katalog tervalidasi, peta live, radius foreground, izin dan akselerometer. Verifikasi urutan luar → dalam → keluar dan cegah lempar ganda. |
| **M3. Selesaikan satu bab produksi.** | Ganti placeholder utama, integrasikan AR/2D, CameraX, backend, narasi dan vision. Coba jaringan putus sesudah roll serta penolakan izin. |
| **M4. Lengkapi game.** | Tambah bab kedua melalui data, empat motif cap, sketsa berkelas visual setara, penutup, kredit, sumber dan album. Kedua urutan bab harus dapat tamat. |
| **M5. Siapkan penyerahan FP.** | Jalankan rakitan debug dan uji yang tersedia; perbaiki regresi, susun README instalasi Android/backend/konfigurasi contoh, checklist HP fisik, APK, naskah demo dan hasil uji aktual. |

### 8. Matriks uji dan kriteria serah
| Uji | Hasil yang diharapkan |
|---|---|
| Di luar Surabaya, di kota namun jauh dari pin, atau lokasi kedaluwarsa | Tidak ada pertemuan live baru; album/demo tersedia |
| Masuk radius, sinyal melompat ketika membaca | Terbuka satu kali, fase tidak kembali ke peta |
| Izin lokasi kasar/ditolak, tile gagal | Status menjelaskan tindakan; daftar titik dan demo dapat diakses |
| AR tidak mendeteksi bidang, kamera ditolak, izin dicabut | Pilihan 2D atau sketsa sesuai keadaan; aplikasi tidak berhenti |
| Berjalan biasa, sekali bentur, kocok saat fase aktif, ketuk cepat dua kali | Dua kasus pertama tidak melempar; yang lain menyimpan satu hasil |
| Vision menerima, menolak dua kali, timeout | Foto atau sketsa menghasilkan kartu dengan label yang sesuai |
| Rotasi layar, aplikasi dihentikan setelah foto/dadu, resolve dikirim dua kali | Lanjut fase terakhir; hasil dan hadiah tetap tunggal |
| Jalur A/B tiap bab; dadu 1 dan 6; urutan bab dibalik | Motif dan cap benar; empat cap dapat dikoleksi; penutup tercapai dari kedua urutan |
| Demo lalu live di perangkat sama | Album dan progres terpisah; label demo tampak di rekaman |
| Lima pemain baru | Target awal 4/5 menyelesaikan surat pertama tanpa bantuan dan dapat menyebut detail nyata yang diperhatikan. Catat lokasi friksi, waktu, dan apakah mereka memilih surat kedua. |

**Demo kelas tiga menit:** 0:00–0:25 tampilkan masalah dan rekaman posisi nyata memasuki radius; 0:25–1:40 jalankan demo berlabel, pilih pengamatan, tampilkan sprite, foto dan hasil vision; 1:40–2:15 kocok dan perlihatkan kartu; 2:15–2:40 buka ulang album dan tunjukkan tamat dua bab dari progres demo yang sudah disiapkan; 2:40–3:00 tunjukkan kontribusi tiap anggota dan bukti uji lapangan. Catat hasil di format perangkat, versi APK, lokasi, kondisi, hasil harapan, hasil aktual, perbaikan.

**Definisi selesai.** Satu APK terinstal dari awal; dua bab Surabaya dapat tamat; tiga fitur inti masing-masing punya rekaman perangkat; satu perangkat menjalankan AR atau keterbatasannya dicatat; jalur tanpa AR dan tanpa API teruji; progres bertahan setelah restart; sumber dan kredit dapat dibaca; repo memuat README, konfigurasi contoh tanpa rahasia, laporan uji aktual, dan video demo. Jika jadwal tertekan, coret QTE, tokoh tambahan, dan variasi animasi terlebih dahulu.

**Rujukan lokasi untuk kurasi:** [Tugu Pahlawan dan Museum Sepuluh Nopember](https://tiketwisata.surabaya.go.id/destination/msntp-museum-sepuluh-nopember) · [Taman Sejarah menurut Pemkot Surabaya](https://surabaya.go.id/id/berita/50244/taman-sejarah-saksi-riwayat-surabaya) · [Inventaris cagar budaya Jembatan Merah](https://disbudporapar.surabaya.go.id/adinda/portaldata/cagarbudaya/detail/jembatan-merah). Lengkapi sumber biografi Bung Tomo dan versi legenda pilihan sebelum teks final diterbitkan.
