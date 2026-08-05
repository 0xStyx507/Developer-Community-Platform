"use client";

import Link from "next/link";
import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";
import { login } from "../../lib/api";
import { setAccessToken } from "../../lib/session";

export default function LoginPage() {
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    try {
      const session = await login(email, password);
      setAccessToken(session.accessToken);
      router.push("/dashboard");
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : "No fue posible iniciar sesión");
    }
  }

  return <main className="shell"><section className="form-card"><h1>Iniciar sesión</h1><p className="muted">Vuelve a tus conversaciones y publicaciones.</p>{error && <p className="error">{error}</p>}<form onSubmit={submit}><label>Email<input type="email" required value={email} onChange={(event) => setEmail(event.target.value)} /></label><label>Contraseña<input type="password" required minLength={8} value={password} onChange={(event) => setPassword(event.target.value)} /></label><button className="button" type="submit">Entrar</button></form><p className="muted">¿Aún no tienes cuenta? <Link href="/register">Regístrate</Link></p></section></main>;
}
