# 04: Room v2 dan pembaca konten multi-bab

**What to build:** Aplikasi mendukung lebih dari satu bab dan mode live tanpa kehilangan data pemain: migrasi Room `1 → 2` non-destruktif menambah kolom sesuai kontrak data v2, DAO membaca per `(mode, chapterId)`, dan pembaca konten beralih ke schema v2 lalu berkas v1 dihapus.

**Blocked by:** 02 (berkas konten schema v2)

**Status:** done

**Owner:** Anggota A (Rayka)

- [ ] Tes migrasi: database v1 berisi kartu Demo dibuka sebagai v2, kartu dan dadu tetap utuh
- [ ] Encounter dan kartu dicari per bab; dua bab Demo bisa dimainkan berurutan
- [ ] `rarityTier` diturunkan dari `GameRules`, tidak disimpan sebagai kolom kedua
- [ ] Schema v2 diekspor; tidak ada destructive migration
- [ ] Tes instrumentasi perjalanan Demo dan smoke test force-stop tetap lulus

## Comments

- 2026-12-01: Room v2 dikunci per (mode, placeId), bukan (mode, chapterId), karena satu surat per landmark (ADR-0003). MIGRATION_1_2 diuji MigrationTest. Kolom kamera/arsip menyusul di v3.
