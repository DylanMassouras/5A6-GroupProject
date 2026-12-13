// Supabase Edge Function: words a group's best play times as a short proposal using Gemini.
// Setup: supabase secrets set GEMINI_API_KEY=<key>; supabase functions deploy schedule-assistant
const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

type Slot = { when: string; everyone: boolean; players: string };

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });

  try {
    const key = Deno.env.get("GEMINI_API_KEY");
    if (!key) throw new Error("GEMINI_API_KEY is not set");

    const { groupName, slots } = (await req.json()) as { groupName: string; slots: Slot[] };
    if (!Array.isArray(slots) || slots.length === 0) throw new Error("No slots");

    const list = slots
      .slice(0, 5)
      .map((s, i) => `${i + 1}. ${s.when} (${s.everyone ? "everyone" : s.players})`)
      .join("\n");
    const prompt =
      `You are a gaming team scheduling assistant. Group: "${String(groupName).slice(0, 60)}".\n` +
      `These time slots are when members are free together, best first:\n${list}\n` +
      `Write a friendly proposal under 60 words recommending the best slot and mentioning one backup. ` +
      `Use only the slots above. Plain text, no markdown.`;

    const response = await fetch(
      "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent",
      {
        method: "POST",
        headers: { "Content-Type": "application/json", "x-goog-api-key": key },
        body: JSON.stringify({ contents: [{ parts: [{ text: prompt }] }] }),
      },
    );
    if (!response.ok) throw new Error(`Gemini ${response.status}`);
    const data = await response.json();
    const message = data?.candidates?.[0]?.content?.parts?.[0]?.text?.trim();
    if (!message) throw new Error("Empty response");

    return new Response(JSON.stringify({ message }), {
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  } catch (error) {
    return new Response(JSON.stringify({ error: String(error) }), {
      status: 502,
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  }
});
