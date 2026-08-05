"use client";

import { FormEvent, useCallback, useEffect, useState } from "react";
import { PostCard } from "../components/post-card";
import { getPosts } from "../lib/api";
import type { Post } from "../lib/types";

export default function HomePage() {
  const [posts, setPosts] = useState<Post[]>([]);
  const [query, setQuery] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadPosts = useCallback(async (search: string) => {
    setLoading(true);
    setError("");
    try {
      const page = await getPosts(search);
      setPosts(page.content);
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : "No fue posible cargar las publicaciones");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void loadPosts(""); }, [loadPosts]);

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    void loadPosts(query);
  }

  return <main className="shell">
    <section className="hero">
      <div>
        <p className="muted">Una comunidad para aprender en público</p>
        <h1>Las mejores preguntas abren mejores conversaciones.</h1>
        <p>Comparte experiencias, resuelve problemas reales y encuentra personas que construyen con la misma curiosidad.</p>
        <a className="button" href="/register">Empieza a participar</a>
      </div>
      <aside className="hero-panel"><strong>01</strong><span className="muted">Publicaciones con contexto, respuestas útiles y etiquetas que ayudan a encontrar conocimiento.</span></aside>
    </section>
    <section>
      <form className="toolbar" onSubmit={submit}>
        <input aria-label="Buscar publicaciones" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar por título o contenido" />
        <button className="button" type="submit">Buscar</button>
      </form>
      {loading && <p className="muted">Cargando publicaciones...</p>}
      {error && <p className="error">{error}</p>}
      {!loading && !error && <div className="post-list">{posts.map((post) => <PostCard key={post.id} post={post} />)}{posts.length === 0 && <p className="muted">Todavía no hay publicaciones.</p>}</div>}
    </section>
  </main>;
}
