# Konten & Katalog Lokasi (`content/`)

Folder `content/` dimasukkan langsung oleh Gradle (`android/app/build.gradle.kts`) ke dalam `assets` APK Android sekaligus menjadi sumber konten untuk backend. Jangan membuat duplikat file ini di dalam `android/app/src/main/assets/`.

Lihat **[../docs/data-contract.md](../docs/data-contract.md)** dan **[../docs/BLUEPRINT.md](../docs/BLUEPRINT.md)** untuk spesifikasi skema JSON.

- `fixtures/surabaya-demo.json`: Konten bab surat Demo (*Suara yang Tertinggal*) dengan `mode = "demo"` dan `publishedLive = false`.
- `fixtures/geofence-demo.json`: Koordinat sintetis untuk simulator lokasi (`ArrivalGate`) pada mode Demo di build debug.
- `maps/osm-raster.json`: Konfigurasi style raster OpenStreetMap untuk MapLibre Native.
- `places/surabaya-live.json`: Katalog titik lokasi `live` Kota Surabaya (termasuk area kampus ITS Sukolilo) yang divalidasi oleh `SurveyCatalog.kt`. Tetap kosong (`"places": []`) hingga koordinat survei lapangan dan poligon batas kota dimasukkan.
