import { handleIntro } from "./handler.ts";

const settings = { enabled: true, key: "fake", url: "https://test.invalid", anonKey: "fake" };
const answers = {
  games: ["Minecraft"], platform: "PC", style: "Co-op", skill: "Beginner",
  goal: "Just have fun", chat: "Pings or text", tone: "Relaxed",
};
function request(data: unknown = answers) {
  return new Request("https://test.invalid/profile-intro", {
    method: "POST", body: JSON.stringify(data),
    headers: { "Content-Type": "application/json", Authorization: "Bearer test" },
  });
}
function check(value: boolean) {
  if (!value) throw new Error("Unexpected profile assistant behavior");
}
function completion(text: string, finishReason = "STOP") {
  return Response.json({ candidates: [{ finishReason, content: { parts: [{ text }] } }] });
}

Deno.test("disabled, missing configuration and non-preset fields make no requests", async () => {
  let calls = 0;
  const send = () => {
    calls++;
    return Promise.resolve(new Response());
  };
  check((await handleIntro(request(), { ...settings, enabled: false }, send)).status === 503);
  check((await handleIntro(request(), { ...settings, key: undefined }, send)).status === 503);
  for (const change of [{ username: "private" }, { games: ["Custom"] }, { tone: "unknown" }, { goal: null }]) {
    check((await handleIntro(request({ ...answers, ...change }), settings, send)).status === 400);
  }
  check(calls === 0);
});

Deno.test("session is checked before generation and only the preset answers reach the model", async () => {
  let calls = 0;
  const response = await handleIntro(request(), settings, (url, init) => {
    calls++;
    if (calls === 1) {
      check(String(url) === settings.url + "/auth/v1/user");
      return Promise.resolve(Response.json({ id: "test-user" }));
    }
    check(!new Headers(init?.headers).has("Authorization"));
    const payload = JSON.parse(String(init?.body));
    check(payload.contents[0].parts[0].text === JSON.stringify(answers));
    return Promise.resolve(completion("Let's play Minecraft!"));
  });
  check(calls === 2 && response.ok && (await response.json()).introduction === "Let's play Minecraft!");
});

Deno.test("signed-out requests never reach the model", async () => {
  let calls = 0;
  const response = await handleIntro(request(), settings, () => {
    calls++;
    return Promise.resolve(new Response(null, { status: 401 }));
  });
  check(response.status === 401 && calls === 1);
});

Deno.test("unavailable, blocked, truncated and unsuitable replies trigger fallback", async () => {
  for (const reply of [
    new Response(null, { status: 429 }), Response.json({}), completion("", "SAFETY"),
    completion("cut off", "MAX_TOKENS"), completion("x".repeat(281)), completion("@contact"),
  ]) {
    const response = await handleIntro(request(), settings, (url) =>
      Promise.resolve(String(url).startsWith(settings.url) ? Response.json({ id: "test" }) : reply)
    );
    check(response.status === 502 && (await response.text()) === "");
  }
});
