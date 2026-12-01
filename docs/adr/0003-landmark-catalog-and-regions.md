# Katalog landmark Demo dan wilayah kecamatan

Status: diterima (30 November 2026), diimplementasikan untuk Demo (1 Desember 2026). Desain: [design/exploration-and-capture.md](../design/exploration-and-capture.md).

Gamifikasi jelajah dan tangkap membutuhkan banyak landmark dengan koordinat nyata agar pemain bisa berjalan ke sana. Di sisi lain, katalog live (`content/places/surabaya-live.json` lewat `SurveyCatalog`) masih kosong sampai survei lapangan selesai. Koordinat Demo saat ini sengaja `null`.

Keputusan:

1. **Katalog landmark khusus Demo** (`content/places/surabaya-landmarks.json`, `mode = "demo"`) boleh memuat koordinat landmark publik dari **snapshot OpenStreetMap** yang belum disurvei lapangan. Katalog ini hanya dibaca APK debug ([ADR-0001](0001-debug-demo-and-live-boundary.md)). Setiap landmark ditampilkan dengan label *"belum disurvei, bukan petunjuk navigasi"* beserta catatan akses. Katalog live tetap memakai gerbang `SurveyCatalog` dan tidak diisi dari berkas ini.
2. **Batas wilayah = kecamatan** (31 kecamatan Kota Surabaya, OSM `admin_level=6`). Batasnya diambil **satu kali** sebagai snapshot GeoJSON yang disederhanakan (`content/maps/surabaya-kecamatan.geojson`) beserta atribusi ODbL, tanggal ambil, dan sumber. Aplikasi tidak pernah memanggil Overpass atau Nominatim publik saat bermain. (Snapshot 1 Desember 2026 diambil lewat Nominatim karena Overpass publik sedang penuh; hasilnya relasi kecamatan yang sama.)
3. **"Tertangkap" diturunkan dari kartu pos.** Landmark tertangkap bila kartu pos untuk `placeId` itu ada di Room. Tidak ada kolom status terpisah. Progres kecamatan dan keadaan kabut dihitung dari data yang sama.
4. **Satu encounter per landmark.** Kunci encounter berpindah dari `(mode, chapterId)` ke `(mode, placeId)`, dengan migrasi Room non-destruktif.
5. Tempat ibadah, dan tempat yang dinamai atau berpusat pada makam tokoh religius (misalnya Taman Bungkul), tidak dimasukkan sebagai landmark pada tahap ini.
6. **Landmark tidak harus bersejarah.** Agar setiap kecamatan punya minimal satu landmark (1 Desember 2026), katalog boleh memuat tempat publik sehari-hari yang khas: kampus, taman, pasar tradisional, stasiun, stadion, waduk, mangrove, menara suar. Landmark seperti ini memakai bab template netral `sudut-kota` ("Jejak Sudut Kota"), tanpa tokoh dan tanpa klaim sejarah.
7. **Patung Garuda Mukti (Kampus C Unair)** dimuat sebagai lambang universitas. Teks, sprite (`garuda`) dan dialog hanya membicarakan garuda, kampus, dan ilmu; figur dewa yang menungganginya tidak disebut dan tidak diperankan, sesuai pedoman budaya.
8. **InfinITS Park** adalah revitalisasi Danau 8 ITS (dikonfirmasi tim, 1 Desember 2026). Namanya belum ada di OSM, jadi titiknya diambil dari objek Danau 8 ITS (`way/437398538`).

Konsekuensi: demo bisa berjalan di banyak tempat sebelum survei selesai. Risikonya, pemain bisa mengira koordinat Demo aman untuk dikunjungi; label dan catatan akses wajib tampil. Penerbitan live dan otoritas server ([ADR-0002](0002-live-outcomes-require-network.md)) tidak berubah.
