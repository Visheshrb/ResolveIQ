const TOKEN_KEY = "resolveiq_token";

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string | null) {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers);
  if (!headers.has("Content-Type") && options.body) {
    headers.set("Content-Type", "application/json");
  }
  const token = getToken();
  if (token) headers.set("Authorization", `Bearer ${token}`);

  const response = await fetch(path, { ...options, headers });
  if (response.status === 204) return undefined as T;
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(data.message || "Request failed");
  }
  return data as T;
}

export const api = {
  login: (email: string, password: string) =>
    request<{ token: string; user: import("../types").User }>("/api/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, password }),
    }),
  register: (payload: { companyName: string; fullName: string; email: string; password: string }) =>
    request<{ token: string; user: import("../types").User }>("/api/auth/register", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  me: () => request<import("../types").User>("/api/auth/me"),
  dashboard: () => request<import("../types").DashboardData>("/api/dashboard"),
  tickets: (params: Record<string, string>) => {
    const query = new URLSearchParams(params).toString();
    return request<import("../types").PageResponse<import("../types").TicketSummary>>(`/api/tickets?${query}`);
  },
  ticket: (id: number) => request<import("../types").TicketDetail>(`/api/tickets/${id}`),
  createTicket: (payload: unknown) =>
    request<import("../types").TicketDetail>("/api/tickets", { method: "POST", body: JSON.stringify(payload) }),
  updateTicket: (id: number, payload: unknown) =>
    request<import("../types").TicketDetail>(`/api/tickets/${id}`, { method: "PATCH", body: JSON.stringify(payload) }),
  comment: (id: number, body: string) =>
    request(`/api/tickets/${id}/comments`, { method: "POST", body: JSON.stringify({ body }) }),
  users: () => request<import("../types").User[]>("/api/users"),
  agents: () => request<import("../types").User[]>("/api/users/agents"),
  createUser: (payload: unknown) => request("/api/users", { method: "POST", body: JSON.stringify(payload) }),
  updateUser: (id: number, payload: unknown) =>
    request(`/api/users/${id}`, { method: "PATCH", body: JSON.stringify(payload) }),
  knowledge: () => request<import("../types").KnowledgeArticle[]>("/api/knowledge"),
  createKnowledge: (payload: unknown) =>
    request("/api/knowledge", { method: "POST", body: JSON.stringify(payload) }),
  deleteKnowledge: (id: number) => request(`/api/knowledge/${id}`, { method: "DELETE" }),
  summarize: (id: number) =>
    request<import("../types").AiResult>(`/api/ai/tickets/${id}/summarize`, { method: "POST" }),
  suggest: (id: number) =>
    request<import("../types").AiResult>(`/api/ai/tickets/${id}/suggest`, { method: "POST" }),
  similar: (id: number) =>
    request<import("../types").AiResult>(`/api/ai/tickets/${id}/similar`, { method: "POST" }),
};
