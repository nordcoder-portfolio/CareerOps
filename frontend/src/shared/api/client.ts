import {
  clearStoredAuthTokens,
  getStoredAccessToken,
  getStoredRefreshToken,
  setStoredAuthTokens,
} from "./auth-storage";
import { buildApiClientError, createApiClientError } from "./errors";
import { env } from "../config/env";

export const AUTH_SESSION_CLEARED_EVENT = "careerops:auth-session-cleared";

type HttpMethod = "DELETE" | "GET" | "PATCH" | "POST" | "PUT";

interface ApiRequestOptions {
  body?: unknown;
  headers?: HeadersInit;
  method?: HttpMethod;
  query?: Record<string, boolean | number | string | undefined>;
  signal?: AbortSignal;
}

interface RefreshResponse {
  accessToken: string;
  refreshToken: string;
}

export async function apiRequest<T>(
  path: string,
  options: ApiRequestOptions = {},
): Promise<T> {
  const response = await sendRequest(path, options);

  if (shouldRefreshSession(path, response.status)) {
    return retryWithRefreshedSession<T>(path, options);
  }

  return parseResponse<T>(response);
}

async function retryWithRefreshedSession<T>(
  path: string,
  options: ApiRequestOptions,
): Promise<T> {
  const refreshToken = getStoredRefreshToken();
  if (!refreshToken) {
    notifySessionCleared();
    throw createApiClientError(null, 401, "Session refresh failed.");
  }

  await refreshSession(refreshToken);
  const retriedResponse = await sendRequest(path, options);
  return parseResponse<T>(retriedResponse);
}

async function refreshSession(refreshToken: string) {
  const response = await sendRequest("/api/v1/auth/refresh", {
    body: { refreshToken },
    method: "POST",
  });

  if (!response.ok) {
    notifySessionCleared();
    throw await buildApiClientError(response, "Session refresh failed.");
  }

  const tokens = (await response.json()) as RefreshResponse;
  setStoredAuthTokens(tokens);
}

async function parseResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    throw await buildApiClientError(response);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return (await response.json()) as T;
}

function shouldRefreshSession(path: string, status: number) {
  return status === 401 && !isAuthPath(path) && getStoredRefreshToken() !== null;
}

function isAuthPath(path: string) {
  return path.startsWith("/api/v1/auth/");
}

function sendRequest(path: string, options: ApiRequestOptions) {
  return fetch(createUrl(path, options.query), {
    body: options.body ? JSON.stringify(options.body) : undefined,
    headers: createHeaders(options.headers),
    method: options.method ?? "GET",
    signal: options.signal,
  });
}

function createUrl(
  path: string,
  query: Record<string, boolean | number | string | undefined> = {},
) {
  const url = new URL(path, env.apiBaseUrl);

  for (const [key, value] of Object.entries(query)) {
    if (value !== undefined) {
      url.searchParams.set(key, String(value));
    }
  }

  return url.toString();
}

function createHeaders(headers: HeadersInit | undefined) {
  const requestHeaders = new Headers(headers);
  requestHeaders.set("Content-Type", "application/json");

  const accessToken = getStoredAccessToken();
  if (accessToken) {
    requestHeaders.set("Authorization", `Bearer ${accessToken}`);
  }

  return requestHeaders;
}

function notifySessionCleared() {
  clearStoredAuthTokens();

  if (typeof window !== "undefined") {
    window.dispatchEvent(new Event(AUTH_SESSION_CLEARED_EVENT));
  }
}
