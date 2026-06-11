import { matchPath } from "react-router-dom";

export interface RouteDefinition {
  description: string;
  label: string;
  path: string;
  title: string;
}

const publicRoutes: RouteDefinition[] = [
  {
    description: "Sign in with your CareerOps credentials and continue where you left off.",
    label: "Login",
    path: "/login",
    title: "Sign in",
  },
  {
    description: "Create an account and enter the protected workspace immediately.",
    label: "Register",
    path: "/register",
    title: "Create account",
  },
];

const protectedRoutes: RouteDefinition[] = [
  {
    description: "Track pipeline momentum once dashboard widgets are implemented.",
    label: "Dashboard",
    path: "/dashboard",
    title: "Dashboard",
  },
  {
    description: "Track organizations you are interested in.",
    label: "Companies",
    path: "/companies",
    title: "Companies",
  },
  {
    description: "Company detail view is reserved for the companies feature phase.",
    label: "Company detail",
    path: "/companies/:id",
    title: "Company details",
  },
  {
    description: "Manage job opportunities and pipeline.",
    label: "Vacancies",
    path: "/vacancies",
    title: "Vacancies",
  },
  {
    description: "Vacancy detail view is reserved for the vacancies feature phase.",
    label: "Vacancy detail",
    path: "/vacancies/:id",
    title: "Vacancy details",
  },
  {
    description: "Track submitted applications and next actions.",
    label: "Applications",
    path: "/applications",
    title: "Applications",
  },
  {
    description: "Application detail view is reserved for the applications feature phase.",
    label: "Application detail",
    path: "/applications/:id",
    title: "Application details",
  },
  {
    description: "Interview planning and outcomes live here in later phases.",
    label: "Interviews",
    path: "/interviews",
    title: "Interviews",
  },
  {
    description: "Interview detail view is reserved for the interviews feature phase.",
    label: "Interview detail",
    path: "/interviews/:id",
    title: "Interview details",
  },
  {
    description: "Contacts and relationship management land in later phases.",
    label: "Contacts",
    path: "/contacts",
    title: "Contacts",
  },
  {
    description: "Contact detail view is reserved for the contacts feature phase.",
    label: "Contact detail",
    path: "/contacts/:id",
    title: "Contact details",
  },
  {
    description: "Minimal account information for the first release.",
    label: "Settings",
    path: "/settings",
    title: "Settings",
  },
];

export const routeGroups = {
  protected: protectedRoutes,
  public: publicRoutes,
  sidebar: protectedRoutes.filter((route) => !route.path.includes("/:")),
} as const;

export function matchRouteDefinition(pathname: string) {
  return protectedRoutes.find((route) =>
    matchPath({ end: true, path: route.path }, pathname),
  );
}
