import { ApiError, BACKEND_URL, getCsrfToken } from "./client";

export const authApi = {
  /** GET /auth/controller */
  isLoggedIn: async () => {
    const res = await fetch(`${BACKEND_URL}/auth/controller`, {
      credentials: "include",
    });
    return res.status === 200;
  },
  /** Leaves the page and opens /auth/login, which ends at the dashboard */
  login: () => window.location.replace(`${BACKEND_URL}/auth/login`),
  /** POST /logout */
  logout: async () => {
    const res = await fetch(`${BACKEND_URL}/logout`, {
      method: "POST",
      credentials: "include",
      headers: { "X-CSRF-TOKEN": await getCsrfToken() },
    });
    if (!res.ok) throw new ApiError(res.status, "Log out failed");
  },
};
