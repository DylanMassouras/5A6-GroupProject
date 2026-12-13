const responseHeaders = {
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Headers":
        "authorization, x-client-info, apikey, content-type",
    "Access-Control-Allow-Methods": "POST, OPTIONS",
    "Content-Type": "application/json"
};

function jsonResponse(data: unknown, status: number): Response {
    return new Response(JSON.stringify(data), {
        status: status,
        headers: responseHeaders
    });
}

Deno.serve(async (request: Request): Promise<Response> => {
    if (request.method === "OPTIONS") {
        return new Response(null, {
            status: 204,
            headers: responseHeaders
        });
    }

    if (request.method !== "POST") {
        return jsonResponse({ error: "Use POST to search games." }, 405);
    }

    let body;

    try {
        body = await request.json();
    } catch {
        return jsonResponse({ error: "Invalid JSON request." }, 400);
    }

    if (typeof body?.query !== "string") {
        return jsonResponse({ error: "A search query is required." }, 400);
    }

    const query = body.query.trim();

    if (query.length === 0) {
        return jsonResponse([], 200);
    }

    if (query.length > 200) {
        return jsonResponse({ error: "Search query is too long." }, 400);
    }

    const apiKey = Deno.env.get("RAWG_API_KEY");

    if (!apiKey) {
        return jsonResponse({ error: "Game search is not configured." }, 503);
    }

    const url = new URL("https://api.rawg.io/api/games");
    url.searchParams.set("key", apiKey);
    url.searchParams.set("search", query);
    url.searchParams.set("page_size", "10");

    try {
        const response = await fetch(url, {
            signal: AbortSignal.timeout(10000)
        });

        if (!response.ok) {
            return jsonResponse({ error: "Game search is unavailable." }, 502);
        }

        const data = await response.json();

        if (!Array.isArray(data.results)) {
            return jsonResponse({ error: "Invalid game search response." }, 502);
        }

        const games = [];

        for (const game of data.results.slice(0, 10)) {
            if (!Number.isInteger(game.id) || typeof game.name !== "string") {
                return jsonResponse(
                    { error: "Invalid game search response." },
                    502
                );
            }

            let imageUrl = null;

            if (typeof game.background_image === "string") {
                imageUrl = game.background_image;
            }

            games.push({
                id: game.id,
                name: game.name,
                imageUrl: imageUrl
            });
        }

        return jsonResponse(games, 200);
    } catch {
        return jsonResponse({ error: "Game search is unavailable." }, 502);
    }
});
