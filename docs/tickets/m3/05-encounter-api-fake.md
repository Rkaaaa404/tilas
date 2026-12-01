# 05: Interface EncounterApi dan implementasi palsu

**What to build:** Sambungan S1 dalam bentuk kode: interface `EncounterApi`, DTO, dan `FakeEncounterApi` yang mengembalikan hasil tetap dan stabil, sehingga Anggota A bisa menyambungkan mode live (tiket 12) sebelum server ada.

**Blocked by:** 01 (bekukan sambungan)

**Status:** done

**Owner:** Anggota B (Ardhan)

- [ ] Kode berada di paket jaringan baru; tidak mengubah file milik Anggota A
- [ ] Fake mensimulasikan: retry dengan `encounterId` sama menghasilkan data sama, urutan salah → 409, gambar > 50 KB → 413, serta offline/timeout
- [ ] Unit test untuk perilaku di atas
- [ ] Tidak ada URL server atau kunci di kode

## Comments

- 2026-12-01: `EncounterApi` + `FakeEncounterApi` (debug) + `FakeEncounterApiTest` tersedia. Endpoint arsip dipindah ke `ArchiveApi` terpisah (tiket 15/16).
