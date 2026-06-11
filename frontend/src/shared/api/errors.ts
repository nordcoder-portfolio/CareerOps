export interface ApiFieldError {
  field: string;
  message: string;
}

export interface ApiErrorPayload {
  code: string;
  fields?: ApiFieldError[] | null;
  message: string;
  path?: string;
  requestId?: string | null;
  status: number;
}

export interface ApiClientError extends Error {
  code: string;
  fields: Record<string, string>;
  path: string | null;
  requestId: string | null;
  status: number;
}

export async function buildApiClientError(
  response: Response,
  fallbackMessage = "Request failed.",
) {
  const payload = await parseApiErrorPayload(response);
  return createApiClientError(payload, response.status, fallbackMessage);
}

export function createApiClientError(
  payload: ApiErrorPayload | null,
  status: number,
  fallbackMessage = "Request failed.",
): ApiClientError {
  const error = new Error(payload?.message ?? fallbackMessage) as ApiClientError;

  error.code = payload?.code ?? "REQUEST_FAILED";
  error.fields = normalizeFieldErrors(payload?.fields ?? []);
  error.path = payload?.path ?? null;
  error.requestId = payload?.requestId ?? null;
  error.status = payload?.status ?? status;

  return error;
}

export function normalizeFieldErrors(fields: ApiFieldError[]) {
  return fields.reduce<Record<string, string>>((accumulator, field) => {
    accumulator[field.field] = field.message;
    return accumulator;
  }, {});
}

export function isApiClientError(error: unknown): error is ApiClientError {
  return (
    error instanceof Error &&
    typeof (error as Partial<ApiClientError>).code === "string" &&
    typeof (error as Partial<ApiClientError>).status === "number"
  );
}

async function parseApiErrorPayload(response: Response) {
  const contentType = response.headers.get("content-type") ?? "";

  if (!contentType.includes("application/json")) {
    return null;
  }

  const payload = (await response.json()) as unknown;
  return isApiErrorPayload(payload) ? payload : null;
}

function isApiErrorPayload(value: unknown): value is ApiErrorPayload {
  if (!value || typeof value !== "object") {
    return false;
  }

  const candidate = value as Partial<ApiErrorPayload>;
  return (
    typeof candidate.code === "string" &&
    typeof candidate.message === "string" &&
    typeof candidate.status === "number"
  );
}
