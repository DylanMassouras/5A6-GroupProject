import { handleIntro } from "./handler.ts";

Deno.serve((request) =>
  handleIntro(request, {
    enabled: Deno.env.get("PROFILE_GEMINI_ENABLED") === "true",
    key: Deno.env.get("GEMINI_API_KEY"),
    url: Deno.env.get("SUPABASE_URL"),
    anonKey: Deno.env.get("SUPABASE_ANON_KEY"),
  })
);
