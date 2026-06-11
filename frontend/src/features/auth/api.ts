import { apiRequest } from "../../shared/api/client";
import type {
  AuthResponse,
  CurrentUser,
  LoginRequest,
  RegisterRequest,
} from "./types";

export function login(request: LoginRequest) {
  return apiRequest<AuthResponse>("/api/v1/auth/login", {
    body: request,
    method: "POST",
  });
}

export function register(request: RegisterRequest) {
  return apiRequest<AuthResponse>("/api/v1/auth/register", {
    body: request,
    method: "POST",
  });
}

export function getCurrentUser() {
  return apiRequest<CurrentUser>("/api/v1/users/me");
}

export function logout(refreshToken: string) {
  return apiRequest<void>("/api/v1/auth/logout", {
    body: { refreshToken },
    method: "POST",
  });
}
