# Komponen tanpa API key atau langganan

| Kebutuhan | Pilihan | Batas |
|---|---|---|
| UI dan data lokal | Kotlin, Compose, Room | Data Demo lokal; uninstall menghapusnya |
| Peta | MapLibre Native + style vektor OpenFreeMap (`content/maps/tilas-postal.json`) | Layanan komunitas best-effort. Atribusi tampil di peta, tanpa bulk/offline download |
| GPS | Android `LocationManager` GPS/network | Akurasi tergantung HP; tanpa Google Maps billing atau Play Services |
| Kocokan | Android `SensorManager` | Ambang harus dikalibrasi di HP fisik |
| Build | Gradle + GitHub Actions | CI membangun APK debug; uji hardware tetap terpisah |
| Verifikasi foto | CameraX + ML Kit Text Recognition **model bundled** + analisis piksel sendiri | Tanpa Play Services dan tanpa biaya; APK bertambah beberapa MB |
| AR | ARCore lewat SceneView | Butuh "Google Play Services for AR" dan HP yang didukung; fallback 2D selalu tersedia |
| Encounter dan narator | FastAPI lokal; Ollama lokal opsional | Belum di-hosting. Detail narator: [backend/README.md](../backend/README.md) |
| Papan Arsip Bersama | Cloudflare Workers + D1 + R2 (tier gratis) | Kuota harian tier gratis; tanpa kunci di APK (secret moderasi hanya di Worker) |

Aturan yang berlaku:
- Foto tidak pernah dikirim ke layanan vision. AI hanya memproses teks, dan bila gagal memakai fallback lokal.
- Tidak ada rahasia, token, koordinat GPS pengguna, atau `local.properties` yang disimpan di Git.
- Permintaan tile menunjukkan area peta yang dilihat ke penyedia tile. Tidak ada koordinat pemain yang dikirim ke backend.
