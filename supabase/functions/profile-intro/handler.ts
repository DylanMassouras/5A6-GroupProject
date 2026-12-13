interface Settings {
  enabled: boolean;
  key?: string;
  url?: string;
  anonKey?: string;
}

const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
  "Access-Control-Allow-Headers": "authorization, apikey, content-type, x-client-info, x-region",
};

const games = new Set([
  "Moon Quest", "Pixel Racer", "Forest Keeper", "Star Village", "Crystal Caverns", "Cloud Captain",
  "Valorant", "Overwatch", "Roblox", "League of Legends", "Apex Legends", "Minecraft", "CS:GO", "Fortnite",
]);
const choices = new Map([
  ["platform", ["PC", "PlayStation", "Xbox", "Nintendo Switch", "Mobile"]],
  ["style", ["Casual", "Competitive", "Co-op", "Casual co-op", "Ranked grind", "Story-driven", "Social / chill", "Speedrunning"]],
  ["skill", ["Beginner", "Intermediate", "Advanced"]],
  ["goal", ["A regular duo", "Improve together", "Just have fun"]],
  ["chat", ["Voice", "Pings or text", "Either"]],
  ["tone", ["Friendly", "Playful", "Relaxed", "Competitive"]],
]);

// Accept only the app's preset fields, even when called outside the app.
function validAnswers(data: unknown): boolean {
  if (!data || typeof data !== "object" || Array.isArray(data)) return false;
  const { games: titles, ...fields } = data as Record<string, unknown>;
  return Array.isArray(titles) && titles.length >= 1 && titles.length <= 2 &&
    titles.every((game) => games.has(game)) &&
    ["goal", "chat", "tone"].every((key) => Object.hasOwn(fields, key)) &&
    Object.entries(fields).every(([key, value]) =>
      typeof value === "string" && choices.get(key)?.includes(value)
    );
}

const endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-flash-lite:generateContent";
const instruction = [
  "Write a first-person English intro for a player looking for a gaming partner.",
  "Return one plain paragraph under 280 characters. Use the requested tone.",
  "Mention a selected game and the player's goal. Respect chat preferences.",
  "Use only supplied facts. Do not invent identity, availability, ranks, or experience.",
  "No contact details, links, handles, markdown, or surrounding quotes.",
].join(" ");

export async function handleIntro(
  request: Request, config: Settings, send: typeof fetch = fetch,
): Promise<Response> {
  const fail = (status: number) => new Response(null, { status, headers: cors });
  if (request.method === "OPTIONS") return fail(204);
  if (request.method !== "POST") return fail(405);
  if (!config.enabled || !config.key || !config.url || !config.anonKey) return fail(503);
  const authorization = request.headers.get("Authorization");
  if (!authorization?.startsWith("Bearer ")) return fail(401);
  if (!request.headers.get("Content-Type")?.startsWith("application/json")) return fail(415);
  if (Number(request.headers.get("Content-Length")) > 1024) return fail(413);

  const raw = await request.text();
  if (raw.length > 1024) return fail(413);
  let answers: unknown;
  try {
    answers = JSON.parse(raw);
  } catch {
    return fail(400);
  }
  if (!validAnswers(answers)) return fail(400);

  try {
    const signal = AbortSignal.timeout(8000);
    const auth = await send(config.url + "/auth/v1/user", {
      headers: { authorization, apikey: config.anonKey }, signal,
    });
    if (!auth.ok || !(await auth.json())?.id) return fail(401);
    const result = await send(endpoint, {
      method: "POST",
      headers: { "Content-Type": "application/json", "x-goog-api-key": config.key },
      body: JSON.stringify({
        systemInstruction: { parts: [{ text: instruction }] },
        contents: [{ role: "user", parts: [{ text: JSON.stringify(answers) }] }],
        generationConfig: { maxOutputTokens: 256, thinkingConfig: { thinkingLevel: "MINIMAL" } },
      }),
      signal,
    });
    if (!result.ok) return fail(502);
    const candidate = (await result.json())?.candidates?.[0];
    if (candidate?.finishReason !== "STOP") return fail(502);
    const intro = candidate.content?.parts?.filter((p: { thought?: boolean }) => !p.thought)
      .map((p: { text?: string }) => p.text).join("").trim();
    if (!intro || intro.length > 280 || /[\x00-\x1f\x7f]|https?:|www\.|@/i.test(intro)) return fail(502);
    return Response.json({ introduction: intro }, { headers: cors });
  } catch {
    // Don't expose upstream errors or request data.
    return fail(502);
  }
}
