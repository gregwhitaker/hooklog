import type { CapturedRequest, Endpoint, Replay, RequestListResponse } from "../types/api";

export const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "";

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      "Content-Type": "application/json",
      ...(init?.headers ?? {})
    },
    ...init
  });
  if (!response.ok) {
    const body = await response.json().catch(() => ({ message: response.statusText }));
    throw new Error(body.message ?? "Request failed");
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return response.json() as Promise<T>;
}

export const api = {
  endpoints: {
    list: () => request<Endpoint[]>("/api/v1/endpoints"),
    create: (name: string) => request<Endpoint>("/api/v1/endpoints", {
      method: "POST",
      body: JSON.stringify({ name: name || null })
    }),
    get: (publicId: string) => request<Endpoint>(`/api/v1/endpoints/${encodeURIComponent(publicId)}`),
    update: (publicId: string, name: string) => request<Endpoint>(`/api/v1/endpoints/${encodeURIComponent(publicId)}`, {
      method: "PATCH",
      body: JSON.stringify({ name: name || null })
    }),
    delete: (publicId: string) => request<void>(`/api/v1/endpoints/${encodeURIComponent(publicId)}`, { method: "DELETE" })
  },
  requests: {
    list: (publicId: string, filters: { method?: string; q?: string }) => {
      const params = new URLSearchParams({ limit: "50" });
      if (filters.method) params.set("method", filters.method);
      if (filters.q) params.set("q", filters.q);
      return request<RequestListResponse>(`/api/v1/endpoints/${encodeURIComponent(publicId)}/requests?${params}`);
    },
    get: (requestId: string) => request<CapturedRequest>(`/api/v1/requests/${encodeURIComponent(requestId)}`),
    replay: (requestId: string, targetUrl: string, includeOriginalHeaders: boolean) => request<Replay>(`/api/v1/requests/${encodeURIComponent(requestId)}/replays`, {
      method: "POST",
      body: JSON.stringify({ targetUrl, includeOriginalHeaders })
    })
  },
  replays: {
    get: (replayId: string) => request<Replay>(`/api/v1/replays/${encodeURIComponent(replayId)}`)
  }
};
