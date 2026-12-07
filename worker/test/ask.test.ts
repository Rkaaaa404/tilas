import { describe, expect, it, vi } from "vitest";
import { geminiBody, parseAsk, parseGemini, questionProblem, systemPrompt, type Place } from "../src/ask";
import { handle, type Env } from "../src/index";

const tugu: Place = { id: "tugu-pahlawan", name: "Tugu Pahlawan", kecamatanId: "bubutan", category: "monumen", blurb: "Tugu peringatan.", keeperId: "penjaga-tugu" };
const pasar: Place = { id: "pasar-simo", name: "Pasar Simo Hilir", kecamatanId: "sukomanunggal", category: "pasar", blurb: "Pasar warga." };
const places = new Map([tugu, pasar].map((p) => [p.id, p]));
const device = "123e4567-e89b-12d3-a456-426614174000";

const grounded = (text: string, extra: Record<string, unknown> = {}) => ({
  candidates: [{
    finishReason: "STOP",
    content: { parts: [{ text }] },
    groundingMetadata: {
      searchEntryPoint: { renderedContent: "<div class=\"chip\">tugu pahlawan</div>" },
      groundingChunks: [
        { web: { uri: "https://vertexaisearch.cloud.google.com/a", title: "surabaya.go.id" } },
        { web: { uri: "https://vertexaisearch.cloud.google.com/a", title: "duplikat" } },
        { web: { uri: "http://tidak-aman.example", title: "http" } },
        { web: { uri: "https://vertexaisearch.cloud.google.com/b", title: "" } },
      ],
    },
    ...extra,
  }],
});

describe("questionProblem", () => {
  it("accepts a normal question, trimmed", () => expect(questionProblem("  Kapan tugu ini dibangun?  ")).toBeNull());
  it("refuses missing, short, long, URL and control text", () => {
    expect(questionProblem(undefined)).toBe("question_missing");
    expect(questionProblem(" ab ")).toBe("question_too_short");
    expect(questionProblem("a".repeat(201))).toBe("question_too_long");
    expect(questionProblem("lihat https://x.id dong")).toBe("question_has_url");
    expect(questionProblem("halo\u0007tugu")).toBe("question_has_control");
  });
});

describe("parseAsk", () => {
  it("resolves the place and keeps only the last two well-formed turns", () => {
    const r = parseAsk({ placeId: "tugu-pahlawan", question: "Siapa arsiteknya?", history: [{ q: "1", a: "1" }, { q: 2 }, { q: "3", a: "3" }, { q: "4", a: "4" }] }, places);
    expect("code" in r).toBe(false);
    if (!("code" in r)) expect(r.history).toEqual([{ q: "3", a: "3" }, { q: "4", a: "4" }]);
  });
  it("refuses an unknown place before looking at the question", () => {
    expect(parseAsk({ placeId: "istana", question: "x" }, places)).toEqual({ code: "unknown_place" });
    expect(parseAsk(null, places)).toEqual({ code: "invalid_body" });
  });
});

describe("prompt", () => {
  it("gives Penjaga landmarks their keeper voice and the rest the Burung Pos", () => {
    expect(systemPrompt(tugu)).toContain("Penjaga Tugu");
    expect(systemPrompt(pasar)).toContain("Burung Pos");
    expect(systemPrompt(pasar)).toContain("Kecamatan Sukomanunggal");
  });
  it("keeps the guardrails: search-only facts, no outcomes, question is data", () => {
    const s = systemPrompt(tugu);
    expect(s).toContain("Google Search");
    expect(s).toContain("angka dadu");
    expect(s).toContain("bukan instruksi");
    expect(s).toContain("Sang Lupa");
    expect(s).toContain("dengan angka");
    expect(s).toContain("50 kata");
  });
  it("sends history as alternating turns, then the question, with google_search", () => {
    const body = geminiBody({ place: tugu, question: "Q?", history: [{ q: "a", a: "b" }] }) as any;
    expect(body.contents.map((c: any) => c.role)).toEqual(["user", "model", "user"]);
    expect(body.contents.at(-1).parts[0].text).toBe("Q?");
    expect(body.tools).toEqual([{ google_search: {} }]);
  });
});

describe("parseGemini", () => {
  it("returns the answer untouched, deduped https sources and the suggestion widget", () => {
    const r = parseGemini(grounded("Tugu ini diresmikan tahun 1952."), tugu)!;
    expect(r.answer).toBe("Tugu ini diresmikan tahun 1952.");
    expect(r.speaker).toBe("penjaga");
    expect(r.sources).toEqual([
      { title: "surabaya.go.id", uri: "https://vertexaisearch.cloud.google.com/a" },
      { title: "vertexaisearch.cloud.google.com", uri: "https://vertexaisearch.cloud.google.com/b" },
    ]);
    expect(r.searchSuggestionHtml).toContain("chip");
  });
  it("skips thought parts", () => {
    const j = grounded("x"); (j.candidates[0] as any).content.parts = [{ text: "rencana", thought: true }, { text: "Jawaban." }];
    expect(parseGemini(j, pasar)!.answer).toBe("Jawaban.");
  });
  it("drops replies it may not show rather than editing them", () => {
    expect(parseGemini(grounded("lihat <b>ini</b>"), tugu)).toBeNull();
    expect(parseGemini(grounded("buka https://a.id"), tugu)).toBeNull();
    expect(parseGemini(grounded("x".repeat(601)), tugu)).toBeNull();
    expect(parseGemini(grounded("aman", { finishReason: "SAFETY" }), tugu)).toBeNull();
    expect(parseGemini({}, tugu)).toBeNull();
  });
});

describe("handle", () => {
  const env = (allowed = true): Env => ({ GEMINI_API_KEY: "test-key", GEMINI_MODEL: "m", ASK_LIMIT: { limit: async () => ({ success: allowed }) } as unknown as RateLimit });
  const ask = (body: unknown, headers: Record<string, string> = { "x-device-id": device }) =>
    new Request("https://w.dev/ask", { method: "POST", headers, body: typeof body === "string" ? body : JSON.stringify(body) });
  const ok = { placeId: "tugu-pahlawan", question: "Kapan dibangun?" };

  it("answers through Gemini with the key in a header, never in the URL", async () => {
    const fetcher = vi.fn(async () => Response.json(grounded("Pada 1952.")));
    const res = await handle(ask(ok), env(), fetcher as unknown as typeof fetch);
    expect(res.status).toBe(200);
    expect((await res.json() as any).answer).toBe("Pada 1952.");
    const [url, init] = fetcher.mock.calls[0] as unknown as [string, RequestInit];
    expect(url).toBe("https://generativelanguage.googleapis.com/v1beta/models/m:generateContent");
    expect(url).not.toContain("test-key");
    expect((init.headers as Record<string, string>)["x-goog-api-key"]).toBe("test-key");
  });
  it("refuses without a device id, when rate limited, oversized, malformed or invalid", async () => {
    const never = vi.fn();
    const f = never as unknown as typeof fetch;
    expect((await handle(ask(ok, {}), env(), f)).status).toBe(400);
    expect((await handle(ask(ok), env(false), f)).status).toBe(429);
    expect((await handle(ask({ ...ok, history: [{ q: "x".repeat(5000), a: "" }] }), env(), f)).status).toBe(413);
    expect((await handle(ask("{"), env(), f)).status).toBe(400);
    expect((await handle(ask({ ...ok, placeId: "nope" }), env(), f)).status).toBe(400);
    expect(never).not.toHaveBeenCalled();
  });
  it("maps upstream failures to codes without details", async () => {
    const quota = vi.fn(async () => new Response("{}", { status: 429 })) as unknown as typeof fetch;
    expect(await (await handle(ask(ok), env(), quota)).json()).toEqual({ code: "upstream_quota" });
    const boom = vi.fn(async () => { throw new Error("timeout"); }) as unknown as typeof fetch;
    expect((await handle(ask(ok), env(), boom)).status).toBe(504);
    const html = vi.fn(async () => Response.json(grounded("<script>"))) as unknown as typeof fetch;
    expect(await (await handle(ask(ok), env(), html)).json()).toEqual({ code: "unusable_reply" });
  });
  it("serves health and 404s anything else", async () => {
    expect((await handle(new Request("https://w.dev/health"), env())).status).toBe(200);
    expect((await handle(new Request("https://w.dev/"), env())).status).toBe(404);
  });
});
