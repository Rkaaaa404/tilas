# 13: Narator AI text-only

**What to build:** `start` mengembalikan narasi pengantar dan `observe` mengembalikan satu kalimat catatan arsip yang dibuat AI teks dari lembar referensi tokoh, nama tempat, dan `detectedSignal`. Bila AI lambat atau gagal, server mengembalikan narasi fallback dari fixture. Foto tidak pernah dikirim ke AI.

**Blocked by:** 08 (alur inti FastAPI)

**Status:** claimed: Ardhan (B)

**Owner:** Anggota B (Ardhan)

- [x] Penyedia AI dipilih dan dicatat di `docs/free-stack.md`
- [ ] Prompt memuat lembar referensi dan guardrail budaya skill `tilas`; keluaran JSON terstruktur, pendek, tanpa kekerasan grafis
- [x] Batas waktu jelas; melewati batas → fallback tanpa error ke klien
- [x] Kunci API hanya di environment server, tidak di git dan tidak di APK
- [x] AI tidak memengaruhi bonus, roll, atau hasil kartu (diuji)

## Comments

2026-11-29 — Adaptor Ollama lokal opsional, tanpa API key, default fixture. Prompt berisi referensi dan guardrail; keluaran JSON dibatasi 360 karakter. Test memakai provider terkontrol dan HTTP MockTransport untuk invalid JSON, timeout, retry dan race dengan roll. Smoke model qwen2.5-coder:7b yang sudah terpasang menghasilkan fallback sekitar 2 detik. Kecepatan dan kualitas keluaran model nyata belum lolos, jadi tiket belum dianggap selesai; deployment serta integrasi aplikasi juga belum tersedia.

- 2026-12-01: Adaptor Ollama lokal + fallback selesai di backend. Sisa: kualitas model nyata dan pemanggilan dari app (butuh tiket 15).
