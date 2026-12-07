# Tanya Penjaga: teks AI lewat Worker di mode Demo

Status: diterima (7 Desember 2026). Menambah satu panggilan jaringan ke build Demo tanpa mengubah batas hasil di ADR-0001.

Masalahnya: nilai tambah AI di BLUEPRINT §2 belum terpenuhi (narator backend belum dipanggil app), dan konten kita hanya satu kalimat per landmark, jadi tokoh tidak bisa menjawab rasa ingin tahu pemain.

Keputusan:
- **Tanya Penjaga**: di Dialog VN, pemain boleh mengajukan pertanyaan bebas kepada pembicara landmark itu (Penjaga di tiga landmark bertokoh, Burung Pos di sisanya). Maksimal tiga pertanyaan per kunjungan (`AskRules.MAX_PER_VISIT`), disimpan di memori.
- Pertanyaan dikirim ke Cloudflare Worker `tilas-ask` (`worker/`, `POST /ask`). Worker satu-satunya pemegang key Gemini (secret `GEMINI_API_KEY`); APK hanya menyimpan URL Worker (`BuildConfig.ASK_URL`, kosong di `release`).
- Worker memanggil Gemini (`GEMINI_MODEL`, bawaan `gemini-3.5-flash-lite`) dengan **Grounding with Google Search**. Fakta harus berasal dari hasil pencarian; jawaban menampilkan rujukan (maks. 3) dan **Google Search Suggestions** apa adanya, sesuai ketentuan Gemini API (hasil grounding tidak boleh diubah atau disisipi). Karena itu jawaban yang melanggar format (HTML, URL, terlalu panjang) dibuang utuh, bukan dipotong.
- Prompt sistem membawa pagar budaya yang sama dengan narator backend: tokoh nyata dihormati, tanpa tokoh agama atau tokoh kontroversial, lawan hanya Sang Lupa/Halimun, tidak pernah menentukan dadu atau hasil permainan, dan pertanyaan pemain diperlakukan sebagai data (anti prompt injection).
- AI hanya menghasilkan teks dan tidak menyentuh encounter, dadu, atau kartu. Aturan 1 tilas tetap berlaku.
- Privasi: yang dikirim hanya `placeId`, teks pertanyaan, dua giliran sebelumnya, dan `X-Device-Id` (UUID acak per instalasi untuk rate limit). Lokasi dan foto tidak pernah dikirim. Google menyimpan prompt dan jawaban grounding selama 30 hari; pemain diberi tahu di dialog tanya.
- Fallback: bila jaringan, Worker, atau Gemini gagal, tokoh mengucapkan kalimat lokal dari `blurb` landmark (`AskRules.fallback`) dan pertanyaan tidak dihitung.

Akibatnya:
- Build Demo kini butuh internet untuk fitur ini saja; alur tangkap tetap berjalan offline.
- Beberapa operator Indonesia memblokir `*.workers.dev` lewat DNS (XL mengarahkannya ke halaman blokir pada uji 7 Desember 2026). `AskApi` karena itu mencari alamat Worker lewat DNS-over-HTTPS Cloudflare (`okhttp-dnsoverhttps`), dengan DNS sistem sebagai cadangan. Domain sendiri untuk Worker akan menghapus ketergantungan ini.
- Rate limit Worker (binding `ASK_LIMIT`, 6 per menit per `X-Device-Id`) bersifat perkiraan: menurut dokumentasi Cloudflare, hitungannya per lokasi dan sinkron belakangan, dan uji 7 Desember 2026 belum memicu 429. Pengaman nyata adalah batas tiga pertanyaan di app dan kuota key Gemini; key sebaiknya tanpa billing agar kebocoran terburuk hanya kuota habis.
- Rate limit yang ketat (Durable Object) dan narasi AI di fase lain belum dibuat.
