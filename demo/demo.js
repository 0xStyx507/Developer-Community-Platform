"use strict";

const byId = (id) => document.getElementById(id);
const initial = [
  { id: 1, title: "¿Cómo validar migraciones de Flyway antes de desplegar?", body: "Quiero probar una instalación limpia y una actualización que conserve los datos.", tags: ["flyway", "postgres"], replies: ["En CI, arranca PostgreSQL desechable y prueba los dos caminos con datos ficticios."] },
  { id: 2, title: "¿Qué debe verificar un health check?", body: "Quiero distinguir un proceso activo de una API lista para recibir tráfico.", tags: ["spring", "devops"], replies: ["Separa liveness de readiness: no todas las dependencias deberían reiniciar el proceso."] },
  { id: 3, title: "Del pull request a una prueba de navegador", body: "El build por sí solo no dice si se puede publicar y responder en la interfaz.", tags: ["nextjs", "ci"], replies: [] },
];
const role = byId("role");
const search = byId("search");
let posts = structuredClone(initial);
let selected;
let nextId = 4;

function node(tag, text, className) {
  const item = document.createElement(tag);
  item.textContent = text;
  if (className) item.className = className;
  return item;
}

function openThread(post) {
  selected = post.id;
  byId("reply-form").reset();
  renderThread();
  byId("thread-heading").focus();
}

function renderFeed() {
  const query = search.value.trim().toLowerCase();
  const visible = posts.filter((post) => [post.title, ...post.tags].join(" ").toLowerCase().includes(query));
  const cards = visible.map((post) => {
    const card = node("article", "", "card");
    const open = node("button", "Abrir conversación", "quiet");
    open.type = "button";
    open.setAttribute("aria-label", "Abrir conversación: " + post.title);
    open.addEventListener("click", () => openThread(post));
    card.append(
      node("h3", post.title),
      node("p", post.tags.map((tag) => "#" + tag).join("  "), "tags"),
      node("p", post.replies.length === 1 ? "1 respuesta" : post.replies.length + " respuestas"),
      open,
    );
    return card;
  });
  byId("feed").replaceChildren(...(cards.length ? cards : [node("p", "No hay conversaciones para esa búsqueda.")]));
}

function renderThread() {
  const post = posts.find((item) => item.id === selected);
  byId("thread").hidden = !post;
  if (!post) {
    byId("thread-heading").textContent = "";
    byId("thread-body").textContent = "";
    byId("replies").replaceChildren();
    return;
  }
  byId("thread-heading").textContent = post.title;
  byId("thread-body").textContent = post.body;
  byId("replies").replaceChildren(...(post.replies.length
    ? post.replies.map((reply) => node("li", reply))
    : [node("li", "Todavía no hay respuestas.")]));
  byId("reply-form").hidden = role.value === "guest";
  byId("guest-message").hidden = role.value !== "guest";
}

function render() {
  byId("compose").hidden = role.value !== "author";
  renderFeed();
  renderThread();
}

function announce(message) {
  byId("feedback").textContent = message;
}

byId("post-form").addEventListener("submit", (event) => {
  event.preventDefault();
  if (role.value !== "author") return;
  const title = byId("title").value.trim();
  const body = byId("body").value.trim();
  const tags = Array.from(new Set(byId("tags").value.split(",").map((tag) => tag.trim()).filter(Boolean))).slice(0, 6);
  if (!title || !body || !tags.length) { announce("Completa título, contenido y al menos una etiqueta."); return; }
  const post = { id: nextId++, title, body, tags, replies: [] };
  posts.unshift(post);
  search.value = "";
  event.currentTarget.reset();
  renderFeed();
  openThread(post);
  announce("Publicación agregada a esta sesión de demo.");
});

byId("reply-form").addEventListener("submit", (event) => {
  event.preventDefault();
  const body = byId("reply").value.trim();
  const post = posts.find((item) => item.id === selected);
  if (role.value === "guest" || !body || !post) return;
  post.replies.push(body);
  event.currentTarget.reset();
  render();
  announce("Respuesta agregada a esta sesión de demo.");
});

role.addEventListener("change", () => { render(); announce("Vista de " + role.selectedOptions[0].textContent.toLowerCase()); });
search.addEventListener("input", renderFeed);
byId("reset").addEventListener("click", () => {
  posts = structuredClone(initial);
  nextId = 4;
  selected = undefined;
  role.value = "guest";
  search.value = "";
  byId("post-form").reset();
  byId("reply-form").reset();
  render();
  announce("Demo reiniciada.");
});
role.value = "guest";
render();
