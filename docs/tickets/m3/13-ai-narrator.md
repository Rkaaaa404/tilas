# 13: Narator AI text-only

**What to build:** `start` mengembalikan narasi pengantar dan `observe` mengembalikan satu kalimat catatan arsip yang dibuat AI teks dari lembar referensi tokoh, nama tempat, dan `detectedSignal`. Bila AI lambat atau gagal, server mengembalikan narasi fallback dari fixture. Foto tidak pernah dikirim ke AI.

**Blocked by:** 08 (alur inti FastAPI)

**Status:** ready-for-agent

**Owner:** Anggota B (Ardhan)

- [ ] Penyedia AI dipilih dan dicatat di `docs/free-stack.md`
- [ ] Prompt memuat lembar referensi dan guardrail budaya skill `tilas`; keluaran JSON terstruktur, pendek, tanpa kekerasan grafis
- [ ] Batas waktu jelas; melewati batas → fallback tanpa error ke klien
- [ ] Kunci API hanya di environment server, tidak di git dan tidak di APK
- [ ] AI tidak memengaruhi bonus, roll, atau hasil kartu (diuji)

## Comments
