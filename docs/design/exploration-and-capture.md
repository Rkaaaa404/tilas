# Jelajah & Tangkap Landmark — GDD

> Status: **Demo berjalan** (1 Desember 2026): peta diorama miring, kabut 31 kecamatan, 44 landmark (minimal satu per kecamatan, termasuk landmark sehari-hari), dialog VN (3 Penjaga), momen tangkap layar penuh dengan kartu 3D, Album ala Pokédex (gabungan Wilayah + Album, 3 Desember 2026), kamera `OBSERVE`, amplop 2D dengan sakelar AR. Arah gambar: pixel art ([ADR-0004](../adr/0004-pixel-art-direction.md)). Desain visual: [`design/tilas-wireframe.figcraft`](../../design/tilas-wireframe.figcraft). Belum: Papan Arsip, AI line, mode live.
> Terkait: [BLUEPRINT](../BLUEPRINT.md) · [ADR-0003](../adr/0003-landmark-catalog-and-regions.md) · [GLOSSARY](../../GLOSSARY.md) · [data-contract](../data-contract.md#jelajah--tangkap-landmark-demo-sudah-berjalan)

## Satu kalimat

Lelana menjelajahi peta Surabaya yang tertutup **Kabut Halimun**, berjalan ke landmark nyata, berbincang dengan penjaganya dalam **dialog bergaya visual novel**, lalu **menangkap** landmark itu lewat loop surat yang sudah ada. Setiap tangkapan menyibak kabut di kecamatan tersebut dan memunculkan bangunan pixel-art berwarna di peta.

## Masalah yang dijawab

- Narator saat ini hanya satu paragraf statis di layar amplop dan nyaris tidak terasa.
- Peta OSM belum menjadi bagian permainan. Alurnya satu surat linear, jadi tidak ada alasan untuk menjelajah.
- Pemain belum punya rasa "koleksi" atau kemajuan yang terlihat di dunia.

## Loop inti

```mermaid
flowchart LR
    A["Peta (beranda)<br/>kabut abu-abu + landmark terkunci"] --> B["Berjalan ke landmark<br/>ArrivalGate: 2 fix ≤50 m"]
    B --> C["Dialog VN otomatis<br/>Penjaga / Burung Pos"]
    C --> D["OBSERVE<br/>foto / sketsa"]
    D --> E["STAMP<br/>kocok dadu cap"]
    E --> F["CARD<br/>kartu pos = bukti tangkap"]
    F --> R["Layar penuh tangkap<br/>kabut tersobek + kartu 3D"]
    R --> G["Kembali ke peta<br/>kabut kecamatan tersibak,<br/>sprite landmark berwarna"]
    G --> A
```

- **Tangkap = loop lama.** Fase `MAP → ARRIVED → ENVELOPE → OBSERVE → STAMP → CARD` dan aturan dadu (`GameRules.variant`) tidak berubah. Yang berubah adalah bungkusnya: satu surat per landmark, dan `ENVELOPE` disajikan sebagai dialog VN.
- **Kartu pos adalah bukti tangkap.** Landmark dianggap tertangkap bila kartu pos untuk landmark itu ada di Album. Tidak ada flag terpisah, jadi sumber kebenarannya satu ([ADR-0003](../adr/0003-landmark-catalog-and-regions.md)).
- Rarity cap (Perunggu/Perak/Emas) menjadi nilai koleksi per landmark dan tampil di Album.

## Peta sebagai beranda

- Peta MapLibre OSM layar penuh menggantikan layar sambutan. Posisi pemain diambil dari GPS nyata. Pada build debug ada tombol *Teleport ke sini* untuk demo di dalam ruangan (lewat `ArrivalGate` dengan fix tiruan, sesuai ADR-0001).
- **Landmark** tampil sebagai sprite pixel-art di koordinatnya: siluet abu-abu saat terkunci, berwarna dan sedikit bergerak setelah tertangkap.
- Mengetuk landmark membuka lembar bawah berisi nama, kecamatan, jarak, status (terkunci / dalam jangkauan / tertangkap + cap), dan catatan akses.

### Gaya visual peta: diorama kertas + pixel (semi-3D)

Diputuskan 1 Desember 2026. Mockup arah gaya: [Figma · Arah Gaya 01](https://www.figma.com/design/mi8GfILWWu4y4j9CuKCkLO).

- **Semi-3D, bukan peta datar:** kamera MapLibre dimiringkan sekitar 60° dengan horizon berkabut, mirip *Pokémon GO* / *Monster Hunter Now*. Ini dipilih karena memakai stack yang sudah ada, dan peta OpenFreeMap miring pernah dibuat di commit lama (4be1992, tersedia di bundle cadangan). Scene 3D penuh (Filament) ditunda.
- **Gedung OSM = balok kertas** krem/pastel (fill-extrusion), seperti maket karton. **Tanah = kertas peta**, dan jalan digambar seperti garis tinta.
- **Landmark = standee kertas:** potongan kertas putih berisi sprite pixel art, dengan bayangan di tanah. Landmark terkunci berupa siluet abu-abu dengan tanda "?". Aset pixel yang ada tetap dipakai, jadi pixel art terlihat "dicetak di kertas".
- **Pemain = standee Burung Pos** di tengah layar dengan cincin radius hijau.
- **Kabut Halimun = lembar kertas vellum buram.** Saat tangkap, kertasnya terangkat atau tersobek dan landmark *pop up* seperti buku pop-up.
- **UI peta** memakai tema pos: chip kertas krem bertinta, tombol bergaya prangko dengan garis perforasi, palet BLUEPRINT §6, dan Fraunces untuk judul.
- Origami 3D (model low-poly per landmark) hanya jadi aksen animasi bila sempat, bukan gaya utama.

## Kabut Halimun (peta abu-abu)

- Setiap **kecamatan** ditutup lapisan kabut Halimun (abu-abu berkabut) di atas peta.
- Kabut kecamatan **tersibak** begitu minimal satu landmark di dalamnya tertangkap. Selanjutnya kabut menipis mengikuti persentase landmark yang tertangkap, dan hilang total pada 100%.
- Setiap kecamatan punya minimal satu landmark (dijaga oleh `LandmarksTest`), jadi semua kabut bisa disibak.
- Kabut adalah wujud *Halimun* dari lore: Lelana memulihkan ingatan kota, jadi peta benar-benar "pulih" secara visual. Antagonisnya tetap abstrak.
- *Juice* saat kembali ke peta setelah tangkapan: kabut memudar, sprite muncul dengan efek *pop*, Burung Pos berkomentar singkat (`game-feel`).

## Momen tangkap layar penuh

Tangkapan adalah puncak kepuasan, jadi tampil sebagai layar penuh bergaya "item unlocked", bukan kartu kecil di atas peta. Storyboard: Figma frame *Arah Gaya · 04a–04c*.

1. **Kabut tersobek (04a):** lembar vellum Halimun robek dari tengah, cahaya hangat muncul dari baliknya, serpihan kertas beterbangan, standee landmark *pop up* lalu muncul teks "Halimun tersibak!" dan nama kecamatan. Haptic kuat.
2. **Kartu terungkap (04b):** latar tinta dengan sinar emas berputar. Kartu pos terbang masuk lalu berhenti miring 3D, kemudian cap dihentakkan dengan warna sesuai rarity (Perunggu/Perak/Emas). Tampil nama landmark, kecamatan, banner rarity, dan rincian dadu (mis. 5 + bonus foto 1 = 6).
3. **Inspeksi kartu 3D (04c):** kartu bisa diputar dengan seret, horizontal, vertikal, atau diagonal. Kilau kertas dan cap mengikuti sudut, dan kartu punya ketebalan tipis. Ketuk dua kali membalik ke sisi belakang (catatan pengamatan dan sumber). Aksi: *Simpan ke Album* / *Lanjut jelajah*, plus progres kecamatan.

Kartu 3D yang sama dipakai ulang saat membuka kartu dari Album. Sisi belakang memuat catatan pemain (Room v4). Animasi dan tingkat haptic disetel di HP fisik; ada pilihan "kurangi gerak" untuk aksesibilitas.

## Album (Pokédex per kecamatan)

Menu Wilayah digabung ke Album pada 3 Desember 2026. Konsep wilayah tetap (kecamatan sebagai unit koleksi, lihat GLOSSARY).

- **Daftar kecamatan:** 31 kartu dengan nama, progres `x/y landmark`, dan sprite landmark (tertangkap = berwarna + cap, belum = siluet). Kartu membuka grid bersambung #01–#44 (nomor = urutan katalog), dengan judul kecamatan yang ikut menggulir.
- Mengetuk landmark yang sudah tertangkap membuka kartu posnya (memakai ulang tampilan Album/kartu).
- **Gaya (terinspirasi Pokédex Pokémon GO, diterjemahkan ke tema pos):**
  - Kartu kertas besar per kecamatan. Panel diagonal di kanan berpola titik, dengan garis amplop pos udara (merah-biru) di tepinya.
  - Standee pixel landmark menyembul di sisi kanan: berwarna bila tertangkap, siluet dengan "?" bila belum.
  - Kecamatan berkabut tampil gelap (vellum) dengan ikon gembok.
  - Di kiri: nama kecamatan (Fraunces), bar progres, `x / y`, dan chip cap terbaik.
  - Tombol cari dan tutup.
- Isi Demo: 44 landmark, minimal satu di setiap 31 kecamatan. Kecamatan tanpa situs bersejarah memakai landmark sehari-hari dengan bab netral `sudut-kota` ([ADR-0003](../adr/0003-landmark-catalog-and-regions.md)).

## Dialog VN dan narator

- Begitu `ArrivalGate` membuka landmark, **dialog VN muncul otomatis**: potret karakter besar, kotak nama, teks bergaya mesin ketik (bisa diketuk untuk mempercepat), dan 1–3 pilihan.
- Pilihan terakhir mengarah ke dua jalur pengamatan bab (mis. Aksara / Pilar), jadi dialog VN menggantikan layar amplop yang sekarang.
- **Peran karakter:**

| Karakter | Muncul di | Peran |
|---|---|---|
| **Burung Pos** | Semua landmark | Narator tetap dan pemandu jenaka. Membuka dan menutup dialog. |
| **Penjaga** | 2–3 landmark unggulan (mis. Tugu Pahlawan, Taman Sejarah) | Karakter pixel orisinal yang mempersonifikasikan *tempat*, bukan tokoh nyata. Bercerita tentang sejarah tempatnya berdasarkan sumber terverifikasi dan memberi *shock value*. |

- Alasan pembagian: membuat karakter berkualitas dan konsisten untuk setiap landmark belum realistis. Penjaga di landmark unggulan memberi nilai lebih, sedangkan Burung Pos menjaga kualitas di sisa landmark. Penjaga untuk landmark lain ditambahkan bertahap.
- **Isi dialog** berasal dari berkas lokal per landmark (graf JSON kecil; skema di [data-contract](../data-contract.md#jelajah--tangkap-landmark-demo-sudah-berjalan)). AI text-only dari backend **opsional** menambah satu kalimat kontekstual dengan batas waktu singkat dan fallback ke teks lokal. AI tidak pernah menentukan hasil.
- Pedoman budaya tetap berlaku: Penjaga tidak berbicara sebagai pahlawan nyata, tidak ada tokoh religius, dan humor datang dari Burung Pos, bukan dari tokoh sejarah.

## Aset visual

| Aset | Wujud sekarang | Catatan |
|---|---|---|
| Sprite landmark | Grid pixel di kode (`ui/Paper.kt` `SPRITES`): satu per kategori (`monumen`, `museum`, `gedung`, `jembatan`, `taman`, `kapal`, `stasiun`, `stadion`, `pasar`, `air`, `menara`) + `garuda`; siluet abu-abu bila belum tertangkap | Landmark memilih sprite lewat `spriteId` |
| Penjaga | Grid pixel di kode (`penjagaGrid`), 3 karakter, ekspresi lewat baris wajah | Sprite final hasil imagegen dapat menggantikannya tanpa ubah konten |
| Kabut | Lapisan MapLibre `fog-fill`/`fog-edge` per kecamatan | Tidak menutupi label |

**Tempat ibadah tidak dijadikan landmark** pada tahap ini (pedoman budaya).

## Visi jangka panjang: kembaran digital (*digital twin*)

Bukan untuk dibangun semester ini, tetapi menjadi alasan utama mengapa ide ini relevan. Setiap tangkapan menghasilkan foto landmark dari sudut berbeda, lengkap dengan titik posisi pemain saat memotret. Bila dikumpulkan dari banyak Lelana, arsip foto multi-sudut ini dapat direkonstruksi menjadi **model 3D bangunan bersejarah** (fotogrametri). Hasilnya bisa membantu pemerintah atau kementerian dalam **konservasi dan pengarsipan cagar budaya**: bangunan nyata "diabadikan" di dunia digital. Pengembangan nyata memerlukan persetujuan pemain, kebijakan privasi foto (tanpa wajah), dan kerja sama dengan pemegang data cagar budaya.

## Belum sekarang

- Kamera `OBSERVE` (tiket M3 03/09), adegan AR `ENVELOPE` (tiket 10), dan Papan Arsip Bersama (tiket 14–16) sedang dibangun. Sampai selesai, fallback sketsa menjaga loop tetap lengkap.
- Mode live dengan hasil dari server, survei lapangan landmark, dan rekonstruksi 3D.

## Pertanyaan terbuka

- Siapa yang memverifikasi sumber tiap landmark sebelum mode live.
- Apakah satu landmark boleh ditangkap ulang untuk mengejar cap Emas (saat ini satu kartu per landmark).
- Seberapa tebal kabut boleh menutupi peta tanpa mengganggu navigasi.
