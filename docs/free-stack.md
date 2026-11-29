# Komponen tanpa API key atau langganan

| Kebutuhan | Pilihan saat ini | Batas |
|---|---|---|
| UI/data lokal | Kotlin, Compose, Room | Data Demo lokal; uninstall menghapusnya |
| Peta | MapLibre Native + tile OSM HTTPS | Server komunitas best-effort; bukan layanan tile tanpa batas. Tidak ada bulk/offline download |
| GPS | Android LocationManager GPS/network | Provider/akurasi tergantung HP; tidak memerlukan Google Maps billing atau Play Services |
| Kocokan | Android SensorManager | Kalibrasi sensor harus dilakukan di HP fisik |
| Build | Gradle lokal + workflow GitHub Actions | Workflow membangun APK debug; pengujian hardware tetap terpisah |
| Verifikasi foto (M3) | CameraX + ML Kit Text Recognition **model bundled** (`com.google.mlkit:text-recognition`) + analisis piksel sendiri | Tanpa Play Services dan tanpa biaya; APK bertambah sekitar 4 MB |
| AR (M3) | ARCore via SceneView | Membutuhkan "Google Play Services for AR" dan HP yang didukung; fallback 2D selalu tersedia |
| Backend & AI (M3) | FastAPI lokal; adaptor Ollama lokal opsional, default narasi fixture | Tanpa API key; membutuhkan model lokal dan sumber daya laptop. Hosting live belum dipilih. Batas total 2 detik lalu fallback |

Sebelum M3, pertahankan jalur sketsa/2D/narasi lokal agar demo tidak bergantung kredit AI. CameraX dan ARCore/SceneView adalah kandidat implementasi berikut; kemampuan AR tergantung perangkat. Backend FastAPI lokal dan model lokal dapat dievaluasi sebelum memilih penyedia AI. Tidak menjanjikan cloud vision gratis tanpa batas atau menganggap model lokal sudah berjalan.

Tidak ada rahasia, token GitHub, koordinat GPS pengguna, atau local.properties yang disimpan di Git. OSM hanya dimuat ketika pengguna memilih “Muat peta OSM”. Panel memberi penjelasan bahwa permintaan tile menunjukkan area peta pada penyedia. Atribusi dan kebijakan cache dijelaskan di [desain M2](design/m2-foundation.md).

## Narator lokal opsional

Implementasi B memakai [Ollama generate](https://docs.ollama.com/api/generate) dengan [structured output](https://docs.ollama.com/capabilities/structured-outputs), JSON satu field `text`, tanpa foto dan tanpa data dadu. Gunakan model **lokal** yang sudah terpasang, bukan varian cloud. Adaptor hanya menerima URL loopback; tidak memasang atau mengunduh model otomatis.

Environment **server**, bukan APK: `TILAS_OLLAMA_MODEL=qwen2.5-coder:7b` untuk model yang sudah tersedia pada laptop ini; URL default `http://127.0.0.1:11434`. Kosongkan model untuk mode fixture tanpa AI. Uji dengan `py -X utf8 scripts/narrator_smoke.py --model qwen2.5-coder:7b`. Model ini dipakai untuk smoke kemampuan adaptor, belum dinyatakan pilihan narator produksi. Dua detik adalah deadline keseluruhan; startup/inference lambat memakai fallback. Provider failure tidak mengubah status, bonus, roll atau kartu.

29 November: smoke model nyata pada laptop mengembalikan fallback sekitar 2,04 detik. Adaptor, timeout dan fallback bekerja; keberhasilan narasi generatif dalam batas waktu serta kualitas budaya belum dinyatakan lolos. Endpoint belum dihubungkan ke aplikasi oleh A dan tidak mengaktifkan mode live.
