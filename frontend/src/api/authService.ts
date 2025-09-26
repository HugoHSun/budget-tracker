import type {LoginReq, LoginRes, UserRes, RefreshRes, RegisterReq, RegisterRes} from "@/api/types";
import { api } from "@/api/http";

const ACCESS_TOKEN_KEY = "accessToken";

function setAccessToken(token: string | null) {
  if (token) {
    sessionStorage.setItem(ACCESS_TOKEN_KEY, token);
  } else {
    sessionStorage.removeItem(ACCESS_TOKEN_KEY);
  }
}

export const authService = {
  async bootstrap(): Promise<UserRes | null> {
    try {
      // Will 401 if token is expired → api interceptor handles refresh
      const { data } = await api.get<UserRes>("/auth/me");
      return data;
    } catch {
      return null;
    }
  },

  async register(req: RegisterReq): Promise<RegisterRes> {
    const { data } = await api.post<RegisterRes>("/auth/register", req);
    return data;
  },

  async login(req: LoginReq): Promise<UserRes> {
    const { data } = await api.post<LoginRes>("/auth/login", req);
    setAccessToken(data.accessToken);
    return data.user;
  },

  async logout(): Promise<void> {
    try {
      console.log("Logging out");
      // await api.post("/auth/logout");
    } finally {
      setAccessToken(null);
    }
  },

  async refresh(): Promise<string> {
    const { data } = await api.post<RefreshRes>("/auth/refresh", {});
    setAccessToken(data.accessToken);
    return data.accessToken;
  },

  getAccessToken(): string | null {
    return sessionStorage.getItem(ACCESS_TOKEN_KEY);
  },
};
