# M2: peta dan sensor tanpa layanan berbayar

Dipilih bentuk satu modul Android dengan aturan murni (`ArrivalGate`, `ShakeDetector`, `AliasMatcher`, `SurveyBoundary`), adapter Android yang hanya hidup pada layar aktif, ViewModel untuk intent permainan, dan repository Room untuk persistensi. Alternatifnya modul fitur terpisah serta Hilt untuk semua adapter; belum dipilih karena proyek satu pemain dan satu bab Demo belum membutuhkan struktur itu. Pola M1 dipertahankan saat diintegrasikan ke repo tim.

Aliran Demo: MAP → dua posisi valid → ARRIVED (tersimpan) → ENVELOPE → OBSERVE → STAMP → CARD. Satu posisi baru tidak cukup. Akurasi buruk atau posisi kedaluwarsa mengulang validasi sebelum unlock. Sesudah ARRIVED, keluar radius atau restart tidak mengunci ulang. Kontrol simulator hanya dalam debug.

Peta nyata: izin lokasi foreground → LocationManager GPS/network → posisi segar pada panel dan peta MapLibre. Tidak memakai Google Maps, billing project, Fused Play Services, Overpass saat bermain, atau geofence background. Katalog live masih kosong. Fungsi penerbitan cerita live belum dihubungkan karena konten survei/produksi belum ada.

Kocokan: linear acceleration jika tersedia; fallback accelerometer dengan filter gravitasi α=0.8. Tiga puncak ≥14 m/s², lembah <7 m/s², jarak puncak ≥180 ms, jendela 1.2 detik memicu satu intent. Angka ini parameter awal, bukan hasil kalibrasi HP. Tombol lempar menuju intent dan transaksi yang sama. Input berhenti di luar fase cap, setelah hasil tersimpan, dan saat aplikasi pause.

Seam pengujian mengikuti permintaan pengguna untuk build dan test: aturan lokasi/sensor murni (menangkap urutan/noise, bukan perilaku hardware), repository Room (transaksi dan persistensi), UI perjalanan (urutan layar), parser katalog (menolak titik belum disurvei), dan pemeriksaan emulator (peta/GPS/mock/izin). Kalibrasi HP fisik tetap tugas manusia. Tidak menambah Hilt/Robolectric/Dropshots hanya untuk mengganti test stack yang sudah berfungsi.

Layanan gratis: MapLibre Native, OpenStreetMap tiles, Android LocationManager/SensorManager, Compose, Room. Tile server publik OSM bersifat best-effort: atribusi terlihat, User-Agent aplikasi dengan URL repo, cache HTTP 32 MB, hormati cache header (fallback 7 hari jika tidak ada), tidak ada bulk download/prefetch. Mode Demo tidak perlu tile. Lihat [kebijakan OSM](https://operations.osmfoundation.org/policies/tiles/) dan [MapLibre](https://maplibre.org/maplibre-native/android/examples/getting-started/).
