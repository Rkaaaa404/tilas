# Narator dan world Demo — 29 November 2026

Scope B: Halimun 32×32 tiga frame, bayangan elips native dan reveal motif cap pada meja cap; adapter narator server text-only. Scene AR, Room dan kamera A tidak diubah.

Pilihan desain narator:

1. Memanggil provider di transaksi SQLite: sedikit kode, tetapi model lambat menahan transaksi dan menghambat roll surat lain.
2. Membuat kandidat narasi di luar transaksi, lalu membaca ulang state sebelum menyimpan: dipilih. Retry memakai narasi yang sudah tersimpan; konflik identitas/observasi tetap diperiksa setelah await. Hanya teks boleh datang dari provider, tidak ada bonus atau hasil undian dari model.

Provider opsional Ollama loopback, JSON `{text: string}`, timeout total dua detik termasuk HTTP. Default tanpa model adalah fixture lokal. Prompt memuat konteks Demo, nama tempat, sinyal terverifikasi, referensi fixture dan guardrail budaya. Tidak menerima foto, identitas perangkat, koordinat pemain atau angka dadu. JSON tak sesuai/berlebihan, respons kosong, timeout dan kegagalan layanan memakai fallback. Prompt/validasi bentuk bukan bukti sempurna keamanan semantik; sebelum live tetap perlu kurasi referensi serta evaluasi keluaran model sebenarnya.

Sambungan pengujian tetap S1 yang telah disepakati: start/observe/roll/resolve. Provider diganti di test agar timeout, malformed JSON dan upaya mengubah hasil dapat diuji deterministik. Aplikasi Android belum memakai endpoint ini; hasil model lokal nyata tidak diklaim tanpa model terpasang.

Halimun dibuat dengan imagegen dari referensi postal_courtyard, lalu dinormalisasi nearest-neighbor, alpha cutout dan palet ≤16 warna. Sheet dan manifest tetap mengikuti S2. Bayangan pada Compose adalah ellipse native, bukan tekstur AR yang sudah terintegrasi. Semua masih berlabel Demo.
