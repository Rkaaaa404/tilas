# Worker Tanya Penjaga

Cloudflare Worker `tilas-ask` yang menjawab pertanyaan pemain di Dialog VN lewat Gemini dengan Google Search ([ADR-0007](../docs/adr/0007-tanya-penjaga-ai-worker.md), kontrak di [data-contract](../docs/data-contract.md)). Hanya Worker ini yang memegang key Gemini; APK cukup tahu URL-nya (`ASK_URL` di `android/app/build.gradle.kts`).

```bash
cd worker
npm ci
npm test               # vitest: validasi, prompt, parser, handler dengan fetch tiruan
npm run typecheck
npx wrangler login     # sekali per mesin
npx wrangler secret put GEMINI_API_KEY   # ketik key AI Studio di prompt, jangan di file
npx wrangler deploy    # https://tilas-ask.tilas-ask.workers.dev
```

Uji lokal: simpan `GEMINI_API_KEY=...` di `worker/.dev.vars` (diabaikan git), lalu `npx wrangler dev`. Model diatur lewat `GEMINI_MODEL` di `wrangler.jsonc`. Katalog landmark dibaca langsung dari `content/places/surabaya-landmarks.json` saat bundle, jadi deploy ulang setelah katalog berubah.
