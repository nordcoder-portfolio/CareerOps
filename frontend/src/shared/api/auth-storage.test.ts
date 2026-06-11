import { beforeEach, describe, expect, it } from "vitest";
import {
  clearStoredAuthTokens,
  getStoredAccessToken,
  getStoredRefreshToken,
  hasStoredAccessToken,
  setStoredAuthTokens,
} from "./auth-storage";

describe("auth storage", () => {
  beforeEach(() => {
    window.localStorage.clear();
  });

  it("stores and clears auth tokens", () => {
    setStoredAuthTokens({
      accessToken: "access-token",
      refreshToken: "refresh-token",
    });

    expect(hasStoredAccessToken()).toBe(true);
    expect(getStoredAccessToken()).toBe("access-token");
    expect(getStoredRefreshToken()).toBe("refresh-token");

    clearStoredAuthTokens();

    expect(hasStoredAccessToken()).toBe(false);
    expect(getStoredAccessToken()).toBeNull();
    expect(getStoredRefreshToken()).toBeNull();
  });
});
