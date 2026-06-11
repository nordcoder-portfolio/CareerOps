import { describe, expect, it } from "vitest";
import { createApiClientError } from "./errors";

describe("createApiClientError", () => {
  it("normalizes field errors", () => {
    const error = createApiClientError(
      {
        code: "VALIDATION_FAILED",
        fields: [{ field: "email", message: "Email is required" }],
        message: "Request validation failed",
        path: "/api/v1/auth/login",
        requestId: "request-123",
        status: 400,
      },
      400,
    );

    expect(error.code).toBe("VALIDATION_FAILED");
    expect(error.fields).toEqual({ email: "Email is required" });
    expect(error.requestId).toBe("request-123");
  });
});
