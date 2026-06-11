const ACCESS_TOKEN_STORAGE_KEY = "careerops.accessToken";
const REFRESH_TOKEN_STORAGE_KEY = "careerops.refreshToken";

export interface StoredAuthTokens {
  accessToken: string;
  refreshToken: string;
}

export function getStoredAccessToken() {
  return getStorage().getItem(ACCESS_TOKEN_STORAGE_KEY);
}

export function getStoredRefreshToken() {
  return getStorage().getItem(REFRESH_TOKEN_STORAGE_KEY);
}

export function hasStoredAccessToken() {
  return getStoredAccessToken() !== null;
}

export function setStoredAuthTokens(tokens: StoredAuthTokens) {
  const storage = getStorage();

  storage.setItem(ACCESS_TOKEN_STORAGE_KEY, tokens.accessToken);
  storage.setItem(REFRESH_TOKEN_STORAGE_KEY, tokens.refreshToken);
}

export function clearStoredAuthTokens() {
  const storage = getStorage();

  storage.removeItem(ACCESS_TOKEN_STORAGE_KEY);
  storage.removeItem(REFRESH_TOKEN_STORAGE_KEY);
}

function getStorage(): Storage {
  if (typeof window === "undefined") {
    return createMemoryStorage();
  }

  return window.localStorage;
}

function createMemoryStorage(): Storage {
  const values = new Map<string, string>();

  return {
    clear() {
      values.clear();
    },
    getItem(key) {
      return values.get(key) ?? null;
    },
    key(index) {
      return Array.from(values.keys())[index] ?? null;
    },
    get length() {
      return values.size;
    },
    removeItem(key) {
      values.delete(key);
    },
    setItem(key, value) {
      values.set(key, value);
    },
  };
}
