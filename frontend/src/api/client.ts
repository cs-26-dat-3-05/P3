/**
 * Shared client for calling the backend
 * Types must match the JSON from the backend
 */

const BASE_URL = "/api";

/** Address of the backend for calls outside /api, e.g. login. Set with VITE_BACKEND_URL */
export const BACKEND_URL: string =
  import.meta.env.VITE_BACKEND_URL ?? "http://localhost:8080";

/** Thrown when the backend returns an error, with its error message if there is one */
export class ApiError extends Error {
  status: number;
  body?: unknown;

  constructor(status: number, message: string, body?: unknown) {
    super(message);
    this.status = status;
    this.body = body;
  }
}

/** Gets the token the backend requires on requests that change data */
export async function getCsrfToken(): Promise<string> {
  const res = await fetch(`${BACKEND_URL}/csrf`, { credentials: "include" });
  if (!res.ok) throw new ApiError(res.status, "Could not get CSRF token");
  return res.text();
}

/** Sends a JSON request and returns the parsed response as T */
async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers);
  headers.set("Content-Type", "application/json");
  // only GET requests are sent without a method
  if (options.method) headers.set("X-CSRF-TOKEN", await getCsrfToken());

  const res = await fetch(`${BASE_URL}${path}`, { ...options, headers });

  if (!res.ok) {
    const body = await res.json().catch(() => undefined);
    throw new ApiError(res.status, body?.detail ?? res.statusText, body);
  }
  // 204 No Content has no body to parse
  return res.status === 204 ? (undefined as T) : res.json();
}

/** T is the type of the response. Paths are relative to /api, e.g. api.get<Organizer>("/organizers/1") */
export const api = {
  get: <T>(path: string) => request<T>(path),
  post: <T>(path: string, data: unknown) =>
    request<T>(path, { method: "POST", body: JSON.stringify(data) }),
  put: <T>(path: string, data: unknown) =>
    request<T>(path, { method: "PUT", body: JSON.stringify(data) }),
  patch: <T>(path: string, data: unknown) =>
    request<T>(path, { method: "PATCH", body: JSON.stringify(data) }),
  delete: <T>(path: string) => request<T>(path, { method: "DELETE" }),
};
