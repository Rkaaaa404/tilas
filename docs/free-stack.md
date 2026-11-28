# Komponen tanpa API key atau langganan

| Kebutuhan | Pilihan saat ini | Batas |
|---|---|---|
| UI/data lokal | Kotlin, Compose, Room | Data Demo lokal; uninstall menghapusnya |
| Peta | MapLibre Native + tile OSM HTTPS | Server komunitas best-effort; bukan layanan tile tanpa batas. Tidak ada bulk/offline download |
| GPS | Android LocationManager GPS/network | Provider/akurasi tergantung HP; tidak memerlukan Google Maps billing atau Play Services |
| Kocokan | Android SensorManager | Kalibrasi sensor harus dilakukan di HP fisik |
| Build | Gradle lokal + workflow GitHub Actions | Workflow membangun APK debug; pengujian hardware tetap terpisah |
| Kamera/AR/backend/AI | Belum diintegrasikan pada M2 | Tidak ada endpoint AI berbayar atau API key yang dipasang |

Sebelum M3, pertahankan jalur sketsa/2D/narasi lokal agar demo tidak bergantung kredit AI. CameraX dan ARCore/SceneView adalah kandidat implementasi berikut; kemampuan AR tergantung perangkat. Backend FastAPI lokal dan model lokal dapat dievaluasi sebelum memilih penyedia AI. Tidak menjanjikan cloud vision gratis tanpa batas atau menganggap model lokal sudah berjalan.

Tidak ada rahasia, token GitHub, koordinat GPS pengguna, atau local.properties yang disimpan di Git. OSM hanya dimuat ketika pengguna memilih “Muat peta OSM”. Panel memberi penjelasan bahwa permintaan tile menunjukkan area peta pada penyedia. Atribusi dan kebijakan cache dijelaskan di [desain M2](design/m2-foundation.md).
