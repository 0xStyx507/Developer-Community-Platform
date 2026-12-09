import Link from "next/link";
import type { Post } from "../lib/types";

export function PostCard({ post }: { post: Post }) {
  return (
    <article className="post-card">
      <div className="post-meta">
        <span>{post.authorEmail}</span>
        <time dateTime={post.createdAt}>{new Date(post.createdAt).toLocaleDateString("es-PA")}</time>
      </div>
      <h2><Link href={`/posts/${post.id}`}>{post.title}</Link></h2>
      <p>{post.content}</p>
      <div className="tags">
        {post.tags.map((tag) => <span className="tag" key={tag}>#{tag}</span>)}
      </div>
      <footer>{post.replies.length} {post.replies.length === 1 ? "respuesta" : "respuestas"}</footer>
    </article>
  );
}
