"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { logout } from "../lib/api";
import { clearAccessToken, getAccessToken } from "../lib/session";

export function Navbar() {
  const router = useRouter();
  const [isLoggedIn, setIsLoggedIn] = useState(() => Boolean(getAccessToken()));

  async function signOut() {
    await logout().catch(() => undefined);
    clearAccessToken();
    setIsLoggedIn(false);
    router.push("/");
  }

  return (
    <header className="navbar">
      <Link className="brand" href="/">Dev Community</Link>
      <nav>
        <Link href="/">Explorar</Link>
        {isLoggedIn ? (
          <>
            <Link href="/dashboard">Mi espacio</Link>
            <button className="link-button" onClick={signOut}>Salir</button>
          </>
        ) : (
          <>
            <Link href="/login">Iniciar sesión</Link>
            <Link className="button small" href="/register">Crear cuenta</Link>
          </>
        )}
      </nav>
    </header>
  );
}
