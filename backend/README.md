# Backend Demo (encounter + narator)

Jalankan dari root repo (Python 3.13):

```powershell
py -m pip install -r backend/requirements.txt
py -m pytest -c backend/pytest.ini backend/tests -q
cd backend
py -m uvicorn tilas.app:create_app --factory --host 127.0.0.1 --port 8000
```

Buka http://127.0.0.1:8000/docs untuk mencoba empat endpoint encounter.
`X-Device-Id` dan `encounterId` harus UUID. Mulai dengan `tugu-pahlawan` (id dari `content/places/surabaya-landmarks.json`), lalu observe → roll → resolve (`shareToArchive=false`).
SQLite menyimpan hasil lintas restart; set `TILAS_DB` untuk lokasi file dan `TILAS_MODE=demo|live`. Mode live menolak semua titik karena katalog belum disurvei. Jangan memakai file database Demo untuk deployment lain.

Tersedia: start/observe/roll/resolve idempoten, transaksi SQLite, isolasi perangkat, validasi urutan, bonus 0/1, hasil maksimal 6, fallback narasi lokal, batas unggahan 50 KB. Tidak ada API berbayar atau kunci di APK.

Belum tersedia: klien Android, deployment publik HTTPS, AI eksternal, rate limiting produksi. `shareToArchive=true` menghasilkan 409 `archive_unavailable`; Papan Arsip (rencana: Cloudflare Worker terpisah) ditunda dan belum ada kodenya. Android Demo tetap memakai Room offline. Ini fondasi integrasi, bukan backend live siap rilis.

Konvensi input awal B: `qualityTier=sketch|standard|sharp`, `detectedSignal=aksara|pilar|arus|tepian|none`. Bonus hanya untuk sharp dengan signal sesuai path. A harus memakai nilai tersebut pada adapter verifikasi. Hasil verifikasi dari HP bukan bukti anti-curang.

Narator lokal opsional: set `TILAS_OLLAMA_MODEL` ke model lokal yang sudah terpasang sebelum menjalankan server. Kosongkan untuk fixture murni. `TILAS_OLLAMA_URL` default `http://127.0.0.1:11434` dan hanya loopback diterima. Provider menghasilkan JSON satu field `text`; timeout total dua detik, error atau JSON tidak sesuai memakai fallback. `start` dan `observe` menyimpan teks sehingga retry tidak mengulang narasi yang sudah diterima. Foto, device ID dan angka dadu tidak dikirim ke model. Smoke model nyata: `py -X utf8 scripts/narrator_smoke.py --model <model>`. Hasil terakhir di [test-results.md](../docs/test-results.md).
