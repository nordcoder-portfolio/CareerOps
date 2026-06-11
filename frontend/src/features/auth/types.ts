export type UserRole = "ADMIN" | "USER";

export interface CurrentUser {
  createdAt: string;
  displayName: string;
  email: string;
  id: string;
  role: UserRole;
  updatedAt: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  user: CurrentUser;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  displayName: string;
  email: string;
  password: string;
}
