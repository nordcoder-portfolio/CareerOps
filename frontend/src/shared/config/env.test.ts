import { describe, expect, it } from "vitest";
import { readApiBaseUrl } from "./env";

describe("readApiBaseUrl", () => {
  it("trims trailing slash", () => {
    expect(readApiBaseUrl("http://localhost:8080/")).toBe("http://localhost:8080");
  });

  it("rejects missing value", () => {
    expect(() => readApiBaseUrl("")).toThrow("VITE_API_BASE_URL is required.");
  });
});
