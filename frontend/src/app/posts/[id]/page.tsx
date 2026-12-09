"use client";

import Link from "next/link";
import { type FormEvent, useEffect, useState } from "react";
import { createReply, getPost } from "../../../lib/api";
import { getAccessToken } from "../../../lib/session";
import type { Post } from "../../../lib/types";

type ReadState = { post: Post } | { error: string };

export default function PostPage({ params }: { params: { id: string } }) {
  return <PostThread key={params.id} id={params.id} />;
}

function PostThread({ id }: { id: string }) {
  const [state, setState] = useState<ReadState>();
  const [signedIn, setSignedIn] = useState(false);
  const [body, setBody] = useState("");
  const [saving, setSaving] = useState(false);
  const [submitError, setSubmitError] = useState("");
  const [attempt, setAttempt] = useState(0);
  const postId = Number(id);

  useEffect(() => {
    let active = true;
    setSignedIn(Boolean(getAccessToken()));
    if (!/^\d+$/.test(id) || !Number.isSafeInteger(postId) || postId < 1) {
      setState({ error: "La publicación no existe." });
      return;
    }
    void getPost(postId).then(
      (post) => { if (active) setState({ post }); },
      (cause: unknown) => {
        if (active) setState({ error: cause instanceof Error ? cause.message : "No se pudo cargar la publicación." });
      },
    );
    return () => { active = false; };
  }, [id, postId, attempt]);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const token = getAccessToken();
    if (!token) { setSignedIn(false); return; }
    const content = body.trim();
    if (!content || saving) return;
    setSubmitError("");
    setSaving(true);
    try {
      const reply = await createReply(token, postId, content);
      setState((current) => current && "post" in current
        ? { post: { ...current.post, replies: [...current.post.replies, reply] } }
        : current);
      setBody("");
    } catch (cause) {
      setSubmitError(cause instanceof Error ? cause.message : "No se pudo guardar la respuesta.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <main className="shell">
      <Link href="/">Volver a Explorar</Link>
      {!state && <p role="status">Cargando publicación…</p>}
      {state && "error" in state && (
        <div role="alert">
          <p>{state.error}</p>
          <button className="button" onClick={() => { setState(undefined); setAttempt((value) => value + 1); }}>
            Reintentar
          </button>
        </div>
      )}
      {state && "post" in state && (
        <>
          <article className="post-card">
            <h1>{state.post.title}</h1>
            <p>{state.post.content}</p>
            <div className="tags">
              {state.post.tags.map((tag) => <span className="tag" key={tag}>#{tag}</span>)}
            </div>
          </article>
          <section aria-labelledby="thread-heading" className="post-list">
            <h2 id="thread-heading">Respuestas</h2>
            {state.post.replies.length === 0 && <p>Todavía no hay respuestas.</p>}
            {state.post.replies.map((reply) => (
              <article className="post-card" key={reply.id}><p>{reply.content}</p></article>
            ))}
            {state.post.status === "ARCHIVED" ? <p>Esta publicación está archivada.</p> : signedIn ? (
              <form className="form-card" onSubmit={submit}>
                <label>Tu respuesta
                  <textarea required maxLength={10000} rows={4} disabled={saving} value={body} onChange={(event) => setBody(event.target.value)} />
                </label>
                <button className="button" disabled={saving || !body.trim()} type="submit">Enviar respuesta</button>
                {submitError && <p role="alert" className="error">{submitError}</p>}
              </form>
            ) : <p><Link href="/login">Inicia sesión para responder</Link></p>}
          </section>
        </>
      )}
    </main>
  );
}
