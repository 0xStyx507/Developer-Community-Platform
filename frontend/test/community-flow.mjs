import assert from "node:assert/strict";
import { randomBytes } from "node:crypto";
import { chromium } from "playwright";

const origin = "http://localhost:3000";
const suffix = randomBytes(5).toString("hex");
const title = `Cómo reproducir un entorno ${suffix}`;
const answer = `Usa un entorno desechable para las pruebas ${suffix}.`;
const browser = await chromium.launch({ executablePath: process.env.DCP_CHROMIUM_EXECUTABLE });

async function register(label) {
  const page = await browser.newPage();
  page.setDefaultTimeout(20000);
  await page.goto(origin + "/register");
  const email = `${label}-${suffix}@example.com`;
  await page.getByLabel("Email").fill(email);
  await page.getByLabel("Contraseña").fill(`Demo!${randomBytes(16).toString("hex")}`);
  await page.getByRole("button", { name: "Crear cuenta" }).click();
  await page.getByText(`Sesión activa: ${email}`, { exact: true }).waitFor();
  return page;
}

try {
  const author = await register("author");
  await author.getByLabel("Título").fill(title);
  await author.getByLabel("Contenido").fill("Caso ficticio creado por la prueba del navegador.");
  await author.getByLabel("Etiquetas").fill("spring, postgres");
  await author.getByRole("button", { name: "Publicar", exact: true }).click();
  await author.getByRole("link", { name: title, exact: true }).waitFor();

  const responder = await register("reader");
  await responder.getByRole("link", { name: "Explorar", exact: true }).click();
  await responder.getByRole("link", { name: title, exact: true }).click();
  await responder.getByRole("heading", { name: title, exact: true }).waitFor();
  await responder.getByLabel("Tu respuesta").fill(answer);
  await responder.getByRole("button", { name: "Enviar respuesta" }).click();
  await responder.getByText(answer, { exact: true }).waitFor();

  const guest = await browser.newPage();
  await guest.goto(responder.url());
  await guest.getByText(answer, { exact: true }).waitFor();
  await guest.getByRole("link", { name: "Inicia sesión para responder" }).waitFor();
  assert.equal(await guest.getByRole("button", { name: "Enviar respuesta" }).count(), 0);
  console.log("PASS registration, publishing, reply, persistence, and guest access");
} finally {
  await browser.close();
}
