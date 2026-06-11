export interface FrontendEnv {
  apiBaseUrl: string;
}

export function readApiBaseUrl(value: string | undefined): string {
  const trimmedValue = value?.trim();
  if (!trimmedValue) {
    throw new Error("VITE_API_BASE_URL is required.");
  }

  return trimmedValue.replace(/\/+$/, "");
}

const viteApiBaseUrl =
  import.meta.env.VITE_API_BASE_URL ??
  (import.meta.env.MODE === "test" ? "http://localhost:8080" : undefined);

export const env: FrontendEnv = {
  apiBaseUrl: readApiBaseUrl(viteApiBaseUrl),
};
