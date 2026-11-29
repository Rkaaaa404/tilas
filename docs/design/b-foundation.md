# Postal UI and member B foundation

User confirmed 28 November 2026: Ardhan=B, Rayka=A, use the existing S1–S4 contract. No contract changes are required. UI improvement is explicitly requested. MainActivity receives presentation call-site changes only; Room, repository, ViewModel and sensor adapters remain A-owned and unchanged.

Two shapes considered: (1) rewrite state/navigation with a new framework; (2) keep the current state machine and callbacks, move presentation into ui/, add independent net/ and card/ seams. Choose (2): one owner for persisted state, no new navigation/DI dependencies, narrow integration diff for A.

Visual direction preserves PRODUCT.md's postal/pixel palette. Fixed app chrome, readable display typography, pixel illustration as the landing focal point, one primary action per stage, compact step indicator, collapsible Demo controls, collectible postcard composition. Text is live Compose text, not painted into an image. Illustration is explicitly imagined, not a geographic rendering.

Test seams authorized by the task and existing tickets: public EncounterApi retry/order/errors; backend HTTP request → persisted response; renderer output decode/size/EXIF; existing Room persistence and complete UI flow. Physical GPS/shake/AR remains separate and cannot be certified by these tests. CI gets a clean emulator to avoid the existing local AVD's storage/system crashes.

## Implementasi fondasi B · 28 November 2026

Persetujuan pengguna: "Sudah; gunakan kontrak yang ada". Kepemilikan tetap Ardhan=B, Rayka=A.
- S1: `net/EncounterApi.kt` menyediakan DTO dan lima fungsi. `src/debug/.../FakeEncounterApi.kt` hanya fake integrasi dalam memori; sengaja tidak masuk release. Empat endpoint FastAPI memakai SQLite; galeri belum tersedia (409), Retrofit menyusul.
- S3: `card/CardRenderer.kt` menyediakan `renderCard(CardEvidence, String, String, String): ByteArray`, JPEG opaque 320×200, ≤50 KB. Renderer tidak menyimpan file; A mengelola file lokal/penghapusan foto sementara setelah undian. Uji bitmap berjalan pada Android instrumentation.
- S4: `content/fixtures/surabaya-demo-v2.json` berisi dua bab Demo; v1 tidak diubah. A belum mengganti Content.kt untuk membaca v2.
- S2: sheet sprite/manifest AR masih belum dikirim. Ilustrasi landing bukan sprite AR.

Konvensi nilai input baru untuk implementasi B (field tetap sesuai kontrak): qualityTier=sketch|standard|sharp; detectedSignal=aksara|pilar|arus|tepian|none. Server hanya memberi bonus untuk sharp dan signal sama dengan path. A perlu memakai konvensi ini saat menyambungkan verifier.

Update 29 November: S2 sekarang tersedia melalui content/sprites/postbird.json dan PNG 96×32 (3 frame). Tampilan Demo memakai keluarga ilustrasi dan cap bersama; lihat asset-alignment.md. Status sebelumnya di atas adalah catatan historis.
