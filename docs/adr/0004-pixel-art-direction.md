# Kembali ke arah gaya pixel art

Status: diterima (3 Desember 2026). Menggantikan arah "pastel stylized 3D" (catatan desainnya, `pastel-3d-direction.md`, `fantasy-postal-beacon.md`, `illustrated-keeper.md`, dan `world-miniature-family.md`, dihapus pada rapi-rapi; isinya ada di riwayat git sampai commit `39a9774`). Mockup: halaman 01–02 `design/tilas-wireframe.figcraft`.

Arah "pastel stylized 3D" (PR tim, 2 Desember 2026) menghasilkan beacon pos, empat miniatur dunia, dan Penjaga ilustrasi. Hasilnya tidak menyatu dengan UI kertas dan sprite pixel lainnya. Pemilik produk memilih kembali ke pixel art penuh.

Keputusan:

1. **Semua aset dunia adalah pixel art** dalam palet Tilas (tinta `#20333D`, krem, merah pos, hijau, emas). UI, kartu pos, dan teks tetap 2D kertas.
2. **Tiap landmark punya sprite sendiri**, seperti tiap Pokémon punya bentuk sendiri: `content/sprites/landmarks/<id>.png` (≤ 42×38 px, latar transparan). Sprite digambar ulang dari siluet publik tempatnya, bukan dijiplak dari foto, oleh `scripts/draw_landmark_sprites.py`. Skrip yang sama membuat lembar QA `art/qa/landmarks-sheet.png`. Tugu Pahlawan, Jembatan Merah, dan Balai Pemuda memakai grid yang disetujui di mockup.
3. **Satu ikon dipakai di mana-mana** (`landmarkIcon`): sprite di atas bayangan kertas, lencana progres (centang hijau = tertangkap, amplop merah = belum). Landmark yang belum tertangkap di kecamatan berkabut tampil sebagai siluet batu. Ikon ini dipakai di pin peta, tray jelajah, lembar landmark, dan Album.
4. **Penjaga adalah sprite pixel** (`penjagaGrid`, roh lentera kertas orisinal, ekspresi mengikuti potret dialog), di dialog, pengantaran surat, dan adegan AR/2D.
5. Kode dari PR tim tetap dipakai (`ExploreTray`, `LetterDelivery`, `DeliveryAudio`); hanya asetnya yang diganti. `postal_beacon`, `world_*`, dan `keeper_halimun` dihapus, beserta skrip normalisasi dan gambar sumbernya.
6. Sprite kategori di `Paper.kt` (`SPRITES`) tetap ada sebagai cadangan bila PNG landmark hilang.

Konsekuensi: gaya visual konsisten dan aset bisa dibuat ulang dari kode. Menambah landmark berarti menambah satu fungsi gambar di skrip; tes instrumentasi `LandmarkSpritesTest` memastikan tiap landmark di katalog punya sprite yang berbeda.
