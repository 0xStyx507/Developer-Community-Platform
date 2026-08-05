export type User = {
  id: number;
  email: string;
  role: "USER" | "MODERATOR" | "ADMIN";
};

export type AuthResponse = {
  accessToken: string;
  user: User;
};

export type Reply = {
  id: number;
  content: string;
  authorEmail: string;
  createdAt: string;
  updatedAt: string;
};

export type Post = {
  id: number;
  title: string;
  content: string;
  status: "PUBLISHED" | "ARCHIVED";
  authorEmail: string;
  tags: string[];
  replies: Reply[];
  createdAt: string;
  updatedAt: string;
};

export type Page<T> = {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
};
