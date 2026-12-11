import assert from "node:assert/strict";
import { randomBytes } from "node:crypto";

const [mode, marker, postId] = process.argv.slice(2);
const backend = "http://backend:8080";
const content = "Disposable CloudOps lab fixture.";

async function request(path, { method = "GET", body, token } = {}) {
  const headers = {};
  if (body) headers["Content-Type"] = "application/json";
  if (token) headers.Authorization = `Bearer ${token}`;
  const response = await fetch(backend + path, {
    method, headers, body: body && JSON.stringify(body),
    redirect: "error", signal: AbortSignal.timeout(5000),
  });
  assert.ok(response.ok, `${method} ${path}: HTTP ${response.status}`);
  return response.json();
}

async function ready() {
  const health = await request("/actuator/health");
  assert.equal(health.status, "UP", "Spring Boot health is not UP");
  const page = await fetch("http://127.0.0.1:3000/login", {
    redirect: "error", signal: AbortSignal.timeout(5000),
  });
  assert.ok(page.ok, `Next.js login page: HTTP ${page.status}`);
  assert.ok((await page.text()).includes("Iniciar sesión"), "Next.js did not render the login page");
}

async function checkPost(id) {
  assert.match(String(id), /^[1-9]\d*$/, "Expected a numeric post ID");
  const post = await request(`/api/v1/posts/${id}`);
  assert.equal(String(post.id), String(id), "Post ID changed");
  assert.equal(post.title, marker, "Post title changed");
  assert.equal(post.content, content, "Post content changed");
}

try {
  if (mode === "ready") {
    await ready();
  } else if (mode === "seed") {
    const credentials = {
      email: `${marker}@example.com`,
      password: `Lab!${randomBytes(24).toString("hex")}`,
    };
    // Registration creates the fixture; authenticate separately before the protected action.
    await request("/api/v1/auth/register", { method: "POST", body: credentials });
    const { accessToken } = await request("/api/v1/auth/login", { method: "POST", body: credentials });
    assert.ok(typeof accessToken === "string" && accessToken.length > 0, "Login did not yield a token");
    const { id } = await request("/api/v1/posts", {
      method: "POST",
      token: accessToken,
      body: { title: marker, content, tags: ["cloudops-lab"] },
    });
    await checkPost(id);
    console.log(id);
  } else if (mode === "verify") {
    await checkPost(postId);
  } else {
    throw new Error("Expected ready, seed or verify");
  }
} catch (error) {
  // Do not print assertion objects, request bodies, credentials or tokens.
  console.error(error.message);
  process.exitCode = 1;
}
