import { render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { AuthProvider, useAuth } from "./auth-provider";
import { setStoredAuthTokens } from "../../shared/api/auth-storage";

describe("AuthProvider", () => {
  beforeEach(() => {
    window.localStorage.clear();
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("bootstraps the current user from /users/me", async () => {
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
        <AuthProbe />
      </AuthProvider>,
    );

    await waitFor(() => {
      expect(screen.getByText("Anna")).toBeInTheDocument();
    });
  });
});

function AuthProbe() {
  const { currentUser, isAuthenticated, isLoading } = useAuth();

  return (
    <div>
      <span>{isLoading ? "loading" : "ready"}</span>
      <span>{isAuthenticated ? "authenticated" : "unauthenticated"}</span>
      <span>{currentUser?.displayName ?? "anonymous"}</span>
    </div>
  );
}
