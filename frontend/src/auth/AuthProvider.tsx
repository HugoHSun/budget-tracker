import React, { createContext, useContext, useEffect, useMemo, useReducer } from "react";
import type { UserRes, LoginReq, RegisterReq } from "@/api/types";
import { authService } from "@/api/authService";

const LOGOUT_GUARD_KEY = "auth.loggedOut"

type Status = "idle" | "loading" | "authenticated" | "anonymous";

type State = {
  status: Status;
  user: UserRes | null;
};

type Action =
  | { type: "BOOTSTRAP_START" }
  | { type: "BOOTSTRAP_DONE"; user: UserRes | null }
  | { type: "LOGIN_SUCCESS"; user: UserRes }
  | { type: "LOGOUT" };

const initial: State = { status: "idle", user: null };

function reducer(state: State, action: Action): State {
  switch (action.type) {
    case "BOOTSTRAP_START":
      return { ...state, status: "loading" };
    case "BOOTSTRAP_DONE":
      return action.user
        ? { status: "authenticated", user: action.user }
        : { status: "anonymous", user: null };
    case "LOGIN_SUCCESS":
      return { status: "authenticated", user: action.user };
    case "LOGOUT":
      return { status: "anonymous", user: null };
    default:
      return state;
  }
}

type Ctx = {
  status: Status;
  user: UserRes | null;
  login: (req: LoginReq) => Promise<void>;
  logout: () => Promise<void>;
  register: (req: RegisterReq) => Promise<void>;
};

const AuthCtx = createContext<Ctx | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [state, dispatch] = useReducer(reducer, initial);

  // Bootstrap once on mount
  useEffect(() => {
    let cancelled = false;
    (async () => {
      dispatch({ type: "BOOTSTRAP_START" });
      if (sessionStorage.getItem(LOGOUT_GUARD_KEY) === "1") {
        // User has logged out in another tab
        if (!cancelled) dispatch({ type: "BOOTSTRAP_DONE", user: null });
        return;
      }
      const user = await authService.bootstrap(); // interceptor handles refresh
      if (!cancelled) dispatch({ type: "BOOTSTRAP_DONE", user });
    })();
    return () => { cancelled = true; };
  }, []);

  const value = useMemo<Ctx>(() => ({
    status: state.status,
    user: state.user,

    // Delegate to authService and update state
    async login(req: LoginReq) {
      const u = await authService.login(req);
      sessionStorage.removeItem(LOGOUT_GUARD_KEY);
      dispatch({ type: "LOGIN_SUCCESS", user: u });
    },

    async logout() {
      await authService.logout();
      sessionStorage.setItem(LOGOUT_GUARD_KEY, "1");
      dispatch({ type: "LOGOUT" });
    },

    async register(req: RegisterReq) {
      await authService.register(req);
      // Strategy A: after register, navigate users to /login
      // Strategy B: auto-login by calling login({ email, password })
      // Keep simple here: let the page decide navigation.
    },
  }), [state.status, state.user]);

  return <AuthCtx.Provider value={value}>{children}</AuthCtx.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthCtx);
  if (!ctx) throw new Error("useAuthContext must be used within <AuthProvider>");
  return ctx;
}
