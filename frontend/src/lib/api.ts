import type { AuthResponse, Page, Post, Reply, User } from "./types";

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api/v1";

async function request<T>(path: string, init: RequestInit = {}, token?: string): Promise<T> {
  const headers = new Headers(init.headers);
  headers.set("Content-Type", "application/json");
  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  const response = await fetch(`${API_URL}${path}`, {
    ...init,
    headers,
    credentials: "include",
  });

  if (!response.ok) {
    const payload = (await response.json().catch(() => null)) as { message?: string } | null;
    throw new Error(payload?.message ?? "No fue posible completar la solicitud");
  }

  if (response.status === 204) {
    return undefined as T;
  }
  return response.json() as Promise<T>;
}

export function login(email: string, password: string) {
  return request<AuthResponse>("/auth/login", {
    method: "POST",
    body: JSON.stringify({ email, password }),
  });
}

export function register(email: string, password: string) {
  return request<AuthResponse>("/auth/register", {
    method: "POST",
    body: JSON.stringify({ email, password }),
  });
}

export function refreshSession() {
  return request<AuthResponse>("/auth/refresh", { method: "POST" });
}

export function logout() {
  return request<void>("/auth/logout", { method: "DELETE" });
}

export function getCurrentUser(token: string) {
  return request<User>("/users/me", {}, token);
}

export function getPosts(query = "", tag = "") {
  const params = new URLSearchParams({ size: "20", sort: "createdAt,desc" });
  if (query) params.set("query", query);
  if (tag) params.set("tag", tag);
  return request<Page<Post>>(`/posts?${params.toString()}`);
}

export function createPost(token: string, payload: { title: string; content: string; tags: string[] }) {
  return request<Post>("/posts", { method: "POST", body: JSON.stringify(payload) }, token);
}

export function getPost(id: number) {
  return request<Post>(`/posts/${id}`);
}

export function createReply(token: string, postId: number, content: string) {
  return request<Reply>(`/posts/${postId}/replies`, { method: "POST", body: JSON.stringify({ content }) }, token);
}
