# Konten & Katalog Lokasi (`content/`)

Folder `content/` dimasukkan langsung oleh Gradle (`android/app/build.gradle.kts`) ke dalam `assets` APK Android sekaligus menjadi sumber konten untuk backend. Jangan membuat duplikat file ini di dalam `android/app/src/main/assets/`.

Lihat **[../docs/data-contract.md](../docs/data-contract.md)** dan **[../docs/BLUEPRINT.md](../docs/BLUEPRINT.md)** untuk spesifikasi skema JSON.

- `fixtures/surabaya-demo.json`: Konten bab surat Demo (*Suara yang Tertinggal*) dengan `mode = "demo"` dan `publishedLive = false`.
- `fixtures/geofence-demo.json`: Koordinat sintetis untuk simulator lokasi (`ArrivalGate`) pada mode Demo di build debug.
- `fixtures/surabaya-demo-v2.json`: Dua bab template Demo (sejarah: Aksara/Pilar, legenda: Arus/Tepian) yang dipakai bersama oleh landmark.
- `places/surabaya-landmarks.json`: 12 landmark Demo dari snapshot OSM (belum disurvei, khusus build debug, ADR-0003).
- `maps/surabaya-kecamatan.geojson`: Batas 31 kecamatan Surabaya, snapshot OSM disederhanakan (ODbL) untuk Kabut Halimun dan Menu Wilayah.
- `maps/tilas-postal.json`: Style vektor OpenFreeMap bergaya diorama kertas (gedung diekstrusi) untuk peta beranda.
- `dialogue/*.json`: Graf dialog VN (Burung Pos per bab, 3 Penjaga orisinal).
- `maps/osm-raster.json`: Style raster OpenStreetMap lama (tidak dipakai peta beranda).
- `places/surabaya-live.json`: Katalog titik lokasi `live` Kota Surabaya (termasuk area kampus ITS Sukolilo) yang divalidasi oleh `SurveyCatalog.kt`. Tetap kosong (`"places": []`) hingga koordinat survei lapangan dan poligon batas kota dimasukkan.
