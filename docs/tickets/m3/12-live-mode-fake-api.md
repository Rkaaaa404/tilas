# 12: Mode live tersambung ke EncounterApi (palsu)

**What to build:** Pada mode live, aplikasi menjalankan start/observe/roll/resolve lewat `EncounterApi` dan menyimpan hasil server ke Room; aplikasi tidak pernah mengundi sendiri. Bila offline di `STAMP`, aplikasi menampilkan "Butuh koneksi untuk Tera Cap" dengan tombol coba lagi memakai `encounterId` yang sama (ADR-0002). Dibuktikan dengan `FakeEncounterApi`.

**Blocked by:** 04 (Room v2), 05 (EncounterApi dan fake)

**Status:** ready-for-agent

**Owner:** Anggota A (Rayka)

- [ ] Mode Demo pada build debug tetap memakai dadu lokal; build release tanpa server menampilkan status belum tersedia
- [ ] Timeout lalu retry menghasilkan roll yang sama dan tidak menggandakan kartu
- [ ] Narasi server ditampilkan; bila gagal, narasi fallback lokal
- [ ] Unggahan arsip yang gagal ditandai tertunda tanpa menimpa Album
- [ ] Tes dengan fake: alur sukses, offline di STAMP, 409, timeout

## Comments
