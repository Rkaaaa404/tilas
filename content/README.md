# Konten & Katalog Lokasi (`content/`)

Folder `content/` dimasukkan langsung oleh Gradle (`android/app/build.gradle.kts`) ke dalam `assets` APK Android sekaligus menjadi sumber konten untuk backend. Jangan membuat duplikat file ini di dalam `android/app/src/main/assets/`. File `*.md` di sini tidak ikut masuk APK.

Lihat **[../docs/data-contract.md](../docs/data-contract.md)** dan **[../docs/BLUEPRINT.md](../docs/BLUEPRINT.md)** untuk spesifikasi skema JSON.

- `fixtures/surabaya-demo-v2.json`: Tiga bab template Demo yang dipakai bersama oleh landmark: sejarah (Aksara/Pilar), legenda (Arus/Sosok), dan Jejak Sudut Kota untuk landmark biasa (Aksara/Sosok). Jalur Sosok memakai id `tepian`.
- `places/surabaya-landmarks.json`: 44 landmark Demo dari snapshot OSM, minimal satu per kecamatan (belum disurvei, khusus build debug, ADR-0003).
- `maps/surabaya-kecamatan.geojson`: Batas 31 kecamatan Surabaya, snapshot OSM disederhanakan (ODbL) untuk Kabut Halimun dan Album per kecamatan.
- `maps/surabaya-mask.geojson`: Kertas penutup area di luar Kota Surabaya (persegi dikurangi gabungan 31 kecamatan), dibuat oleh `scripts/make_surabaya_mask.py` (ODbL).
- `maps/tilas-postal.json`: Style vektor OpenFreeMap bergaya diorama kertas (gedung diekstrusi) untuk peta beranda.
- `dialogue/*.json`: Graf dialog VN (Burung Pos per bab: `pos-history`, `pos-legend`, `pos-landmark`; 3 Penjaga orisinal). App memuat file yang disebut `dialogueId` di katalog.
- `sprites/*.png|json`: Sprite sheet Burung Pos dan Halimun beserta manifest (frame, fps, baseline).
- `places/surabaya-live.json`: Katalog titik lokasi `live` Kota Surabaya (termasuk area kampus ITS Sukolilo) yang divalidasi oleh `SurveyCatalog.kt`. Tetap kosong (`"places": []`) hingga koordinat survei lapangan dan poligon batas kota dimasukkan.
