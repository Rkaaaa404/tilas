# Konten M1

`fixtures/surabaya-demo.json` adalah sumber konten yang sama untuk Android dan kontrak backend. Gradle memasukkan folder `content` sebagai assets; jangan membuat salinan fixture di aplikasi.

- Mode selalu `demo`; database `tilas-demo.db` dan package `id.tilas.demo` khusus Demo.
- `lat`, `lon`, `osmId`, `surveyedAt` sengaja null. Posisi pada diagram bukan koordinat geografis.
- `radiusM=50` hanya rancangan awal, belum dipakai M1.
- `publishedLive=false`; tidak ada katalog live atau mekanisme penerbitan live pada M1.
- Narasi hanya fiksi maskot. Rujukan lokasi dari blueprint belum dijadikan dasar klaim sejarah.
- Dua prompt tersedia dalam satu bab. Satu instalasi M1 menghasilkan satu kartu; koleksi jalur alternatif dan bab kedua adalah pekerjaan lanjutan.

Sebelum M2, buat katalog live terpisah dengan koordinat survei, validasi batas kota, catatan akses, sumber yang diaudit, dan persetujuan tim. Jangan mengubah fixture Demo menjadi titik live.

M2: fixtures/geofence-demo.json berisi koordinat sintetis untuk simulasi berlabel Demo. places/surabaya-live.json tetap kosong sampai survei dan validasi batas kota. maps/osm-raster.json adalah style tile OSM; pusat viewport bukan titik interaksi terverifikasi.
