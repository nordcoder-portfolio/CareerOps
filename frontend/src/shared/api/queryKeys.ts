export const queryKeys = {
  applications: {
    all: ["applications"] as const,
    detail: (id: string) => ["applications", "detail", id] as const,
    list: () => ["applications", "list"] as const,
  },
  auth: {
    me: () => ["auth", "me"] as const,
  },
  companies: {
    all: ["companies"] as const,
    detail: (id: string) => ["companies", "detail", id] as const,
    list: () => ["companies", "list"] as const,
  },
  contacts: {
    all: ["contacts"] as const,
    detail: (id: string) => ["contacts", "detail", id] as const,
    list: () => ["contacts", "list"] as const,
  },
  dashboard: {
    summary: () => ["dashboard", "summary"] as const,
  },
  interviews: {
    all: ["interviews"] as const,
    detail: (id: string) => ["interviews", "detail", id] as const,
    list: () => ["interviews", "list"] as const,
  },
  vacancies: {
    all: ["vacancies"] as const,
    detail: (id: string) => ["vacancies", "detail", id] as const,
    list: () => ["vacancies", "list"] as const,
  },
};
