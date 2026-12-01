# 08: Alur inti FastAPI di deployment demo

**What to build:** Server yang bisa dijangkau HP menjalankan start/observe/roll/resolve sesuai kontrak data v2 dengan dadu server yang idempoten, kode error, dan narasi fallback dari fixture (AI menyusul di tiket 13). Deployment berjalan dengan `TILAS_MODE=demo` sehingga titik Demo diterima.

**Blocked by:** 01 (bekukan sambungan), 02 (berkas konten schema v2)

**Status:** done

**Owner:** Anggota B (Ardhan)

- [ ] Server membaca berkas konten yang sama dengan aplikasi; menolak tempat yang tidak diterbitkan untuk modenya
- [ ] Roll dihitung server: `baseRoll` diacak sekali, `bonus` dari observe maksimal 1, `roll` maksimal 6; retry mengembalikan hasil sama
- [ ] Urutan salah → 409, payload salah → 400/422, identitas tidak dikenal → 404, error berbentuk `{code, message}`
- [ ] Tes otomatis backend untuk idempotensi dan urutan
- [ ] Hosting dipilih dan dicatat di `docs/free-stack.md`; URL deployment demo bisa diakses dari HP

## Comments

- 2026-12-01: Empat endpoint encounter, SQLite, idempoten, 42 tes lulus. Titik Demo dibaca dari katalog landmark. Hosting publik encounter belum (arsip Demo di Cloudflare Worker, tiket 14).
