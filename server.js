import http from "node:http";
import { readFile, stat } from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";

const root = path.dirname(fileURLToPath(import.meta.url));
const port = Number(process.env.PORT || 4173);
const openaiKey = process.env.OPENAI_API_KEY;
const openaiModel = process.env.OPENAI_MODEL || "gpt-4o-mini";

const mimeTypes = {
  ".html": "text/html; charset=utf-8",
  ".css": "text/css; charset=utf-8",
  ".js": "text/javascript; charset=utf-8",
  ".json": "application/json; charset=utf-8",
  ".webmanifest": "application/manifest+json; charset=utf-8",
  ".svg": "image/svg+xml",
  ".png": "image/png",
};

async function readJson(request) {
  let body = "";
  for await (const chunk of request) {
    body += chunk;
    if (body.length > 100_000) throw new Error("Request is too large");
  }
  return JSON.parse(body || "{}");
}

function sendJson(response, status, payload) {
  response.writeHead(status, {
    "content-type": "application/json; charset=utf-8",
    "cache-control": "no-store",
  });
  response.end(JSON.stringify(payload));
}

async function handleChat(request, response) {
  if (!openaiKey) {
    sendJson(response, 503, {
      error: "Chat is not configured. Set OPENAI_API_KEY on the server.",
    });
    return;
  }

  try {
    const body = await readJson(request);
    if (!Array.isArray(body.messages)) {
      sendJson(response, 400, { error: "Messages array is required." });
      return;
    }

    const messages = body.messages
      .filter(
        (message) =>
          message &&
          (message.role === "user" || message.role === "assistant") &&
          typeof message.content === "string",
      )
      .slice(-30)
      .map((message) => ({
        role: message.role,
        content: message.content.slice(0, 4000),
      }));

    if (messages.length === 0) {
      sendJson(response, 400, { error: "A message is required." });
      return;
    }

    const upstream = await fetch("https://api.openai.com/v1/chat/completions", {
      method: "POST",
      headers: {
        authorization: `Bearer ${openaiKey}`,
        "content-type": "application/json",
      },
      body: JSON.stringify({
        model: openaiModel,
        messages: [
          {
            role: "system",
            content:
              "You are Hashline's mining assistant. Give concise, practical help about mining operations, dashboards, Bitcoin market context, and wallet analytics. Clearly state that wallet balances and mining rewards are simulated unless the user provides a real integration.",
          },
          ...messages,
        ],
      }),
    });

    const payload = await upstream.json();
    if (!upstream.ok) {
      const detail =
        payload?.error?.message || "The ChatGPT service rejected the request.";
      sendJson(response, upstream.status, { error: detail });
      return;
    }

    const message = payload?.choices?.[0]?.message?.content;
    if (!message) {
      sendJson(response, 502, { error: "ChatGPT returned no response." });
      return;
    }

    sendJson(response, 200, { message });
  } catch (error) {
    sendJson(response, 400, {
      error: error instanceof SyntaxError ? "Invalid JSON." : error.message,
    });
  }
}

async function serveStatic(request, response) {
  const requestUrl = new URL(request.url, `http://${request.headers.host}`);
  let pathname = decodeURIComponent(requestUrl.pathname);
  if (pathname === "/") pathname = "/index.html";

  const filePath = path.resolve(root, `.${pathname}`);
  if (!filePath.startsWith(root)) {
    response.writeHead(403);
    response.end("Forbidden");
    return;
  }

  try {
    const fileStats = await stat(filePath);
    if (!fileStats.isFile()) throw new Error("Not a file");
    const content = await readFile(filePath);
    response.writeHead(200, {
      "content-type":
        mimeTypes[path.extname(filePath).toLowerCase()] ||
        "application/octet-stream",
      "cache-control":
        pathname === "/index.html"
          ? "no-cache"
          : "public, max-age=300",
    });
    response.end(content);
  } catch {
    response.writeHead(404);
    response.end("Not found");
  }
}

const server = http.createServer(async (request, response) => {
  const requestUrl = new URL(request.url, `http://${request.headers.host}`);
  if (requestUrl.pathname === "/api/chat") {
    if (request.method !== "POST") {
      sendJson(response, 405, { error: "Method not allowed." });
      return;
    }
    await handleChat(request, response);
    return;
  }
  if (request.method !== "GET" && request.method !== "HEAD") {
    response.writeHead(405);
    response.end("Method not allowed");
    return;
  }
  await serveStatic(request, response);
});

server.listen(port, "0.0.0.0", () => {
  console.log(`Hashline listening on http://0.0.0.0:${port}`);
});
