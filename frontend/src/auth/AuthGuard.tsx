import React, {JSX} from "react";
import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "./AuthProvider";

/** Protects private routes. Renders nothing (or a spinner) while bootstrapping. */
export function AuthGuard({ children }: { children: JSX.Element }) {
  const { status } = useAuth();
  const loc = useLocation();

  if (status === "idle" || status === "loading") {
    // Optional: replace with a centered spinner component
    return null;
  }

  if (status === "anonymous") {
    // Preserve where the user wanted to go so we can send them back after login
    return <Navigate to="/login" replace state={{ from: loc }} />;
  }

  return children;
}

export function PublicOnly({ children }: { children: JSX.Element }) {
  const { status } = useAuth();

  if (status === "idle" || status === "loading") return <h1>Loading...</h1>;
  if (status === "authenticated") return <Navigate to="/dashboard" replace />;

  return children;
}
