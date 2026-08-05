"use client";

import { FormEvent, useEffect, useState } from "react";
import { createPost, getCurrentUser, getPosts } from "../../lib/api";
import { getAccessToken } from "../../lib/session";
import type { Post, User } from "../../lib/types";
import { PostCard } from "../../components/post-card";

export default function DashboardPage() {
  const [user, setUser] = useState<User | null>(null);
  const [posts, setPosts] = useState<Post[]>([]);
  const [title, setTitle] = useState("");
  const [content, setContent] = useState("");
  const [tags, setTags] = useState("");
  const [error, setError] = useState("");

  async function load() {
    const token = getAccessToken();
    if (!token) { setError("Debes iniciar sesión para acceder a tu espacio"); return; }
    try {
      const [currentUser, page] = await Promise.all([getCurrentUser(token), getPosts()]);
      setUser(currentUser); setPosts(page.content);
    } catch (cause) { setError(cause instanceof Error ? cause.message : "No fue posible cargar tu espacio"); }
  }

  useEffect(() => { void load(); }, []);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const token = getAccessToken();
    if (!token) return;
    try {
      await createPost(token, { title, content, tags: tags.split(",").map((tag) => tag.trim()).filter(Boolean) });
      setTitle(""); setContent(""); setTags(""); await load();
    } catch (cause) { setError(cause instanceof Error ? cause.message : "No fue posible crear la publicación"); }
  }

  return <main className="shell"><p className="muted">{user ? `Sesión activa: ${user.email}` : ""}</p><h1>Mi espacio</h1>{error && <p className="error">{error}</p>}<section className="form-card" style={{ maxWidth: "none" }}><h2>Nueva publicación</h2><form onSubmit={submit}><label>Título<input required maxLength={160} value={title} onChange={(event) => setTitle(event.target.value)} /></label><label>Contenido<textarea required rows={6} value={content} onChange={(event) => setContent(event.target.value)} /></label><label>Etiquetas <span className="muted">separadas por coma</span><input required value={tags} onChange={(event) => setTags(event.target.value)} /></label><button className="button" type="submit">Publicar</button></form></section><div className="post-list">{posts.map((post) => <PostCard key={post.id} post={post} />)}</div></main>;
}
