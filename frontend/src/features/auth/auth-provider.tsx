import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState,
  type PropsWithChildren,
} from "react";
import {
  clearStoredAuthTokens,
  getStoredRefreshToken,
  hasStoredAccessToken,
  setStoredAuthTokens,
} from "../../shared/api/auth-storage";
import { AUTH_SESSION_CLEARED_EVENT } from "../../shared/api/client";
import { getCurrentUser, login, logout, register } from "./api";
import type {
  AuthResponse,
  CurrentUser,
  LoginRequest,
  RegisterRequest,
} from "./types";

type AuthStatus = "authenticated" | "loading" | "unauthenticated";

interface AuthContextValue {
  currentUser: CurrentUser | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (request: LoginRequest) => Promise<void>;
  logout: () => Promise<void>;
  register: (request: RegisterRequest) => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: PropsWithChildren) {
  const [status, setStatus] = useState<AuthStatus>(
    hasStoredAccessToken() ? "loading" : "unauthenticated",
  );
  const [currentUser, setCurrentUser] = useState<CurrentUser | null>(null);

  useEffect(() => {
    let active = true;

    async function bootstrapSession() {
      if (!hasStoredAccessToken()) {
        if (active) {
          setCurrentUser(null);
          setStatus("unauthenticated");
        }
        return;
      }

      try {
        const user = await getCurrentUser();

        if (!active) {
          return;
        }

        setCurrentUser(user);
        setStatus("authenticated");
      } catch {
        if (!active) {
          return;
        }

        clearLocalSession();
      }
    }

    void bootstrapSession();

    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    if (typeof window === "undefined") {
      return undefined;
    }

    function handleSessionCleared() {
      clearLocalSession();
    }

    window.addEventListener(AUTH_SESSION_CLEARED_EVENT, handleSessionCleared);
    return () => {
      window.removeEventListener(
        AUTH_SESSION_CLEARED_EVENT,
        handleSessionCleared,
      );
    };
  }, []);

  function authenticateWithResponse(response: AuthResponse) {
    setStoredAuthTokens({
      accessToken: response.accessToken,
      refreshToken: response.refreshToken,
    });
    setCurrentUser(response.user);
    setStatus("authenticated");
  }

  async function handleLogin(request: LoginRequest) {
    const response = await login(request);
    authenticateWithResponse(response);
  }

  async function handleRegister(request: RegisterRequest) {
    const response = await register(request);
    authenticateWithResponse(response);
  }

  async function handleLogout() {
    const refreshToken = getStoredRefreshToken();

    if (refreshToken) {
      try {
        await logout(refreshToken);
      } catch {
        // Clearing local auth state is required even when logout transport fails.
      }
    }

    clearLocalSession();
  }

  function clearLocalSession() {
    clearStoredAuthTokens();
    setCurrentUser(null);
    setStatus("unauthenticated");
  }

  const value = useMemo<AuthContextValue>(
    () => ({
      currentUser,
      isAuthenticated: status === "authenticated",
      isLoading: status === "loading",
      login: handleLogin,
      logout: handleLogout,
      register: handleRegister,
    }),
    [currentUser, status],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === null) {
    throw new Error("useAuth must be used within AuthProvider.");
  }

  return context;
}
