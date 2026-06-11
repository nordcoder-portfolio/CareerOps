import { render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { AuthProvider } from "../features/auth/auth-provider";
import { setStoredAuthTokens } from "../shared/api/auth-storage";
import { ProtectedRoute, PublicOnlyRoute } from "./route-guards";

describe("route guards", () => {
  beforeEach(() => {
    window.localStorage.clear();
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("redirects anonymous users away from protected routes", async () => {
    render(
      <AuthProvider>
        <MemoryRouter initialEntries={["/dashboard"]}>
          <Routes>
            <Route
              element={
                <ProtectedRoute>
                  <div>Dashboard page</div>
                </ProtectedRoute>
              }
              path="/dashboard"
            />
            <Route path="/login" element={<div>Login page</div>} />
          </Routes>
        </MemoryRouter>
      </AuthProvider>,
    );

    expect(await screen.findByText("Login page")).toBeInTheDocument();
  });

  it("redirects authenticated users away from public auth routes after bootstrap", async () => {
    setStoredAuthTokens({
      accessToken: "access-token",
      refreshToken: "refresh-token",
    });
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(
        new Response(
          JSON.stringify({
            createdAt: "2026-06-11T12:00:00Z",
            displayName: "Anna",
            email: "anna@example.com",
            id: "1",
            role: "USER",
            updatedAt: "2026-06-11T12:00:00Z",
          }),
          {
            headers: { "Content-Type": "application/json" },
            status: 200,
          },
        ),
      ),
    );

    render(
      <AuthProvider>
        <MemoryRouter initialEntries={["/login"]}>
          <Routes>
            <Route
              element={
                <PublicOnlyRoute>
                  <div>Login page</div>
                </PublicOnlyRoute>
              }
              path="/login"
            />
            <Route path="/dashboard" element={<div>Dashboard page</div>} />
          </Routes>
        </MemoryRouter>
      </AuthProvider>,
    );

    expect(await screen.findByText("Dashboard page")).toBeInTheDocument();
  });

  it("shows a loading state while restoring an existing session", async () => {
    setStoredAuthTokens({
      accessToken: "access-token",
      refreshToken: "refresh-token",
    });
    let resolveFetch: ((response: Response) => void) | undefined;

    vi.stubGlobal(
      "fetch",
      vi.fn(
        () =>
          new Promise<Response>((resolve) => {
            resolveFetch = resolve;
          }),
      ),
    );

    render(
      <AuthProvider>
        <MemoryRouter initialEntries={["/dashboard"]}>
          <Routes>
            <Route
              element={
                <ProtectedRoute>
                  <div>Dashboard page</div>
                </ProtectedRoute>
              }
              path="/dashboard"
            />
            <Route path="/login" element={<div>Login page</div>} />
          </Routes>
        </MemoryRouter>
      </AuthProvider>,
    );

    expect(screen.getByText("Restoring session")).toBeInTheDocument();

    resolveFetch?.(
      new Response(
        JSON.stringify({
          createdAt: "2026-06-11T12:00:00Z",
          displayName: "Anna",
          email: "anna@example.com",
          id: "1",
          role: "USER",
          updatedAt: "2026-06-11T12:00:00Z",
        }),
        {
          headers: { "Content-Type": "application/json" },
          status: 200,
        },
      ),
    );

    await waitFor(() => {
      expect(screen.getByText("Dashboard page")).toBeInTheDocument();
    });
  });
});
