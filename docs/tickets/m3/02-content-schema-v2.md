# 02: Berkas konten schema v2

**What to build:** Konten kedua bab tersedia dalam satu berkas schema v2 (array tempat, bab, dan sumber) di samping berkas v1, sehingga aplikasi lama tetap berjalan sampai pembacanya beralih (tiket 04). Bab 2 boleh berisi teks Demo berlabel jelas sampai audit sumber selesai.

**Blocked by:** 01 (bekukan sambungan)

**Status:** done

**Owner:** Anggota B (Ardhan)

- [ ] Berkas v2 memuat tempat dan bab *Suara yang Tertinggal* dan *Dua Bayang di Satu Kota*, masing-masing dengan dua jalur pengamatan
- [ ] Setiap tempat menunjuk tepat satu `chapterId`; setiap `sourceIds` menunjuk sumber yang ada
- [ ] Teks yang belum diverifikasi berlabel Demo/fiksi; legenda berlabel adaptasi
- [ ] Berkas v1 tidak diubah; build Android dan tes yang ada tetap lulus

## Comments

- 2026-12-01: Fixture v2 dipakai app dan backend. Fixture v1 dan `places[]` dihapus; titik Demo kini dari content/places/surabaya-landmarks.json (ADR-0003), bab template bertambah `sudut-kota`.
