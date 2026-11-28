# Backend (Rencana Implementasi M3)

Pada M1 dan M2, aplikasi berjalan offline menggunakan fixture lokal (`../content/fixtures/surabaya-demo.json` dan `geofence-demo.json`).
Spesifikasi lengkap kontrak data dan endpoint HTTP M3 berada di **[../docs/data-contract.md](../docs/data-contract.md)** dan **[../docs/BLUEPRINT.md](../docs/BLUEPRINT.md)**.

Lingkup implementasi FastAPI pada M3:
- `POST /encounter/start`: memulai sesi surat dan menghasilkan narasi pengantar via **Text-Only AI** (berdasarkan lembar referensi tokoh & lokasi).
- `POST /encounter/observe`: menerima hasil verifikasi foto *on-device* (`qualityTier`, `detectedSignal`) dan mengembalikan 1 kalimat catatan arsip via **Text-Only AI** (tanpa mengirim file gambar ke LLM untuk menghemat token) beserta bonus dadu (`+1` bila tajam & sesuai jalur).
- `POST /encounter/roll`: mengundi angka dadu **Tera Cap** (`1..6`) di server secara idempoten ditambah bonus pengamatan.
- `POST /encounter/resolve`: menyelesaikan surat menjadi Kartu Pos dan opsional menerima gambar kartu pos terkompresi (`≤ 50 KB`) ber-watermark Tilas (tanpa EXIF) untuk disimpan ke Papan Arsip Bersama.
- `GET /places/{placeId}/archive`: menampilkan galeri kartu pos ber-watermark dari pemain lain di titik lokasi tersebut.

**Aturan keamanan:** Kunci API AI hanya boleh berada di environment server backend, tidak boleh masuk ke dalam APK atau commit Git.
