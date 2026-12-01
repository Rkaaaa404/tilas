# 06: Sprite Bab 1

**What to build:** Sprite final Burung Pos (`32×32`, 3 frame), Bung Tomo (`64×64`, 2 frame diam + 1 reaksi), dan Halimun (`32×32`, 3 frame) sesuai spesifikasi aset BLUEPRINT §6, menggantikan placeholder di adegan AR (tiket 10 tidak menunggu tiket ini).

**Blocked by:** None (can start immediately)

**Status:** claimed: Ardhan (B)

**Owner:** Anggota B (Ardhan)

- [ ] PNG transparan, palet BLUEPRINT, kaki pada baseline yang sama
- [ ] Dikirim sebagai sprite sheet + manifest sesuai sambungan S2, sehingga bisa menggantikan placeholder tanpa perubahan kode
- [ ] Bung Tomo digambarkan hormat sesuai lembar referensi; humor hanya dari Burung Pos
- [ ] Siluet terbaca di luar ruangan (dicek pada tangkapan layar perangkat)
- [ ] Sumber dan lisensi dicatat di `art/credits.csv`; lolos skrip validasi `create-game-assets`

## Comments

2026-11-29 — Burung Pos dan Halimun sudah dikirim sebagai sheet 96×32 + manifest S2; Halimun tampil pada meja cap dan hilang sesudah roll. Sumber/prompt/QA ada di art/. Bung Tomo belum final, referensi dan uji outdoor masih terbuka; tiket belum selesai.

- 2026-12-01: Sprite landmark per kategori dan 3 Penjaga orisinal dibuat sebagai grid pixel di kode (ui/Paper.kt) untuk lapisan Jelajah. Sprite tokoh Bab 1 final tetap terbuka.
