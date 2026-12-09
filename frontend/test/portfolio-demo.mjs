import assert from "node:assert/strict";
import { createServer } from "node:http";
import { readFile } from "node:fs/promises";
import { chromium } from "playwright";

const base = "/Developer-Community-Platform/";
const assets = new Map([
  [base, ["index.html", "text/html"]],
  [base + "style.css", ["style.css", "text/css"]],
  [base + "demo.js", ["demo.js", "text/javascript"]],
]);
const server = createServer(async (request, response) => {
  const asset = assets.get(request.url);
  if (request.method !== "GET" || !asset) {
    response.writeHead(404).end();
    return;
  }
  const [name, type] = asset;
  try {
    const body = await readFile(new URL("../../demo/" + name, import.meta.url));
    response.writeHead(200, { "Content-Type": type }).end(body);
  } catch {
    response.writeHead(500).end();
  }
});
await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
const origin = "http://127.0.0.1:" + server.address().port;
let browser;
const blocked = [];

try {
  browser = await chromium.launch({ executablePath: process.env.DCP_CHROMIUM_EXECUTABLE });
  const page = await browser.newPage({ viewport: { width: 390, height: 844 } });
  page.setDefaultTimeout(10000);
  await page.route("**/*", (route) => {
    const request = route.request();
    const url = new URL(request.url());
    if (url.origin === origin && request.method() === "GET" && assets.has(url.pathname)) return route.continue();
    blocked.push(request.url());
    return route.abort();
  });
  assert.equal((await page.goto(origin + base)).status(), 200);
  await page.getByLabel("Buscar por título o etiqueta").fill("flyway");
  assert.equal(await page.getByRole("button", { name: /^Abrir conversación:/ }).count(), 1);
  await page.getByRole("button", { name: /^Abrir conversación:/ }).click();
  await page.getByText("Cambia a un rol de demo para responder.").waitFor();
  assert.equal(await page.getByRole("button", { name: "Enviar respuesta" }).count(), 0);

  await page.getByLabel("Ver como").selectOption("author");
  await page.getByLabel("Título", { exact: true }).fill("¿Qué revisamos antes del merge?");
  await page.getByLabel("Contenido").fill("Creamos un caso ficticio para el portafolio.");
  await page.getByLabel("Etiquetas separadas por coma").fill("ci, java");
  await page.getByRole("button", { name: "Publicar", exact: true }).click();
  await page.getByRole("heading", { name: "¿Qué revisamos antes del merge?", exact: true }).first().waitFor();

  await page.getByLabel("Ver como").selectOption("reader");
  await page.getByLabel("Tu respuesta").fill("Revisamos el CI y el comportamiento del navegador.");
  await page.getByRole("button", { name: "Enviar respuesta" }).click();
  await page.getByRole("listitem").filter({ hasText: "Revisamos el CI" }).waitFor();

  await page.getByRole("button", { name: "Reiniciar demo" }).click();
  assert.equal(await page.getByText("¿Qué revisamos antes del merge?", { exact: true }).count(), 0);
  assert.equal(await page.getByLabel("Ver como").inputValue(), "guest");
  assert.deepEqual(blocked, []);
  console.log("PASS static portfolio demo: mobile, browsing, publishing, reply, reset, and no network calls");
} finally {
  await browser?.close();
  await new Promise((resolve) => server.close(resolve));
}
