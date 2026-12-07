import catalog from "../../content/places/surabaya-landmarks.json";
import { geminiBody, parseAsk, parseGemini, type Place } from "./ask";

export interface Env {
  GEMINI_API_KEY: string;
  GEMINI_MODEL: string;
  ASK_LIMIT: RateLimit;
}

const PLACES: ReadonlyMap<string, Place> = new Map((catalog.landmarks as Place[]).map((p) => [p.id, p]));
const BODY_MAX = 4096;
const GEMINI_TIMEOUT_MS = 8000;
const DEVICE_ID = /^[0-9a-f-]{36}$/i;

const json = (status: number, body: unknown) =>
  new Response(JSON.stringify(body), { status, headers: { "content-type": "application/json; charset=utf-8" } });

export async function handle(request: Request, env: Env, fetcher: typeof fetch = fetch): Promise<Response> {
  const url = new URL(request.url);
  if (url.pathname === "/health" && request.method === "GET") return json(200, { ok: true });
  if (url.pathname !== "/ask") return json(404, { code: "not_found" });
  if (request.method !== "POST") return json(405, { code: "method_not_allowed" });

  const device = request.headers.get("x-device-id") ?? "";
  if (!DEVICE_ID.test(device)) return json(400, { code: "device_id_missing" });
  if (!(await env.ASK_LIMIT.limit({ key: device })).success) return json(429, { code: "rate_limited" });

  const raw = await request.text();
  if (raw.length > BODY_MAX) return json(413, { code: "body_too_large" });
  let body: unknown;
  try { body = JSON.parse(raw); } catch { return json(400, { code: "invalid_json" }); }
  const ask = parseAsk(body, PLACES);
  if ("code" in ask) return json(400, ask);

  let upstream: Response;
  try {
    upstream = await fetcher(`https://generativelanguage.googleapis.com/v1beta/models/${env.GEMINI_MODEL}:generateContent`, {
      method: "POST",
      headers: { "content-type": "application/json", "x-goog-api-key": env.GEMINI_API_KEY },
      body: JSON.stringify(geminiBody(ask)),
      signal: AbortSignal.timeout(GEMINI_TIMEOUT_MS),
    });
  } catch {
    return json(504, { code: "upstream_timeout" });
  }
  if (!upstream.ok) {
    console.warn("gemini status", upstream.status);
    return json(502, { code: upstream.status === 429 ? "upstream_quota" : "upstream_error" });
  }
  const reply = parseGemini(await upstream.json().catch(() => null), ask.place);
  return reply ? json(200, reply) : json(502, { code: "unusable_reply" });
}

export default { fetch: (request: Request, env: Env) => handle(request, env) } satisfies ExportedHandler<Env>;
