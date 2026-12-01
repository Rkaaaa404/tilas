# 15: Klien Retrofit ke server demo

**What to build:** Implementasi nyata `EncounterApi` dengan Retrofit menggantikan fake, sehingga alur live di HP berjalan melawan deployment demo dari awal sampai kartu.

**Blocked by:** 08 (alur inti FastAPI), 12 (mode live tersambung ke fake)

**Status:** ready-for-agent

**Owner:** Anggota B (Ardhan)

- [ ] Kode berada di paket jaringan; pemilihan fake vs nyata lewat satu titik konfigurasi build; URL bukan rahasia
- [ ] Mengirim `X-Device-Id` acak per instalasi
- [ ] Error HTTP dipetakan ke error domain yang sama dengan fake
- [ ] Alur live lengkap diuji di emulator melawan server demo; uji di HP fisik dilakukan di tiket 17
- [ ] APK di-grep: tidak ada kunci API

## Comments

- 2026-12-01: Klien arsip memakai OkHttp langsung (`ArchiveApi`), tanpa Retrofit. Klien encounter live tetap terbuka.
