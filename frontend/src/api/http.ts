import axios, {
  AxiosError,
  AxiosHeaders,
  AxiosInstance,
  InternalAxiosRequestConfig
} from "axios";
import { authService } from "@/api/authService";

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api";

export const api: AxiosInstance = axios.create({
  baseURL: API_BASE,
  withCredentials: true,
  headers: { "Content-Type": "application/json" },
});

function setAuthHeader(cfg: InternalAxiosRequestConfig, token: string) {
  if (!cfg.headers) cfg.headers = new AxiosHeaders();
  cfg.headers.set("Authorization", `Bearer ${token}`);
}

// Attach Authorization
api.interceptors.request.use(
  (cfg: InternalAxiosRequestConfig) => {
  const token = authService.getAccessToken();
  if (token) setAuthHeader(cfg, token);
  return cfg;
});

// Single-flight refresh queue
let isRefreshing = false;
type QueueItem = { resolve: (v: unknown) => void; reject: (r?: any) => void; };
let queue: QueueItem[] = [];

// On refresh resolved/rejected, call all queued promises
const flush = (err: any, token: string | null) => {
  queue.forEach(({ resolve, reject }) => (err ? reject(err) : resolve(token)));
  queue = [];
};

api.interceptors.response.use(
  (res) => res, // onFulfilled: just pass the response through
  async (error: AxiosError) => {
    const status = error.response?.status;
    const original = error.config as (InternalAxiosRequestConfig & { _retry?: boolean }) | undefined;

    if (!original || status !== 401 || original._retry) return Promise.reject(error);

    // Never refresh while calling auth endpoints
    const url = original.url ?? "";
    if (url.includes("/auth/login") || url.includes("/auth/logout") || url.includes("/auth/refresh")) {
      return Promise.reject(error);
    }

    original._retry = true;

    // If refresh is in progress, wait for it to complete
    if (isRefreshing) {
      return new Promise((resolve, reject) => {
        queue.push({
          resolve: (token: string) => {
            setAuthHeader(original, token);
            resolve(api(original));
          },
          reject,
        });
      });
    }

    // No refresh in progress, start one
    isRefreshing = true;
    try {
      const newToken = await authService.refresh();
      flush(null, newToken);
      setAuthHeader(original, newToken);
      return api(original);
    } catch (e) {
      flush(e, null);
      await authService.logout();
      return Promise.reject(e);
    } finally {
      isRefreshing = false;
    }
  }
);
