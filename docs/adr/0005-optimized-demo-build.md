# Build Demo teroptimasi dan mode debug rahasia

Status: diterima (4 Desember 2026). Mengubah [ADR-0001](0001-debug-demo-and-live-boundary.md) pada satu hal: Demo tidak lagi hanya ada di APK debug.

APK debug berjalan dengan `debuggable=true`, sehingga ART mematikan sebagian besar optimasi dan Compose terasa lambat di HP. Pemilik produk ingin APK yang dibagikan untuk presentasi terasa seperti aplikasi jadi, dengan alat debug yang tersembunyi.

Keputusan:
- Demo (hasil lokal, Teleport, `tilas-demo.db`) berjalan di dua build type: `debug` dan `demo`. Penanda di kode adalah `BuildConfig.DEMO`, bukan lagi `BuildConfig.DEBUG`.
- `demo` adalah build `release` yang dioptimasi (R8, shrink resource, `debuggable=false`, profileinstaller) dan ditandatangani dengan kunci debug untuk dipasang langsung. Build ini tidak diunggah ke toko aplikasi.
- `release` (mode live) tetap `DEMO=false`. Build ini tidak membuka repository hasil lokal dan tidak menampilkan Teleport. Aturan server-authoritative untuk hasil live tidak berubah.
- **Mode debug** (Teleport dan pembacaan sensor goyang) hanya ada saat `DEMO=true`. Mode ini aktif bawaan di `debug` dan tersembunyi di `demo`. Ketuk tiga kali area kosong di tengah atas peta untuk menyalakan atau mematikannya. Statusnya disimpan di SharedPreferences `tilas-demo`.
- Fallback (sketsa, ketuk untuk melempar dadu, 2D) bukan alat debug dan selalu tampil.

Akibatnya: Teleport tidak lagi berarti "APK debug", tetapi "mode debug di build Demo". Titik Demo tetap tidak pernah ditampilkan sebagai navigasi atau titik survei.
