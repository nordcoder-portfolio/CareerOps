import { Navigate, RouterProvider, createBrowserRouter } from "react-router-dom";
import { useAuth } from "../features/auth/auth-provider";
import { AuthLayout } from "../features/auth/components/AuthLayout";
import { LoadingState } from "../shared/ui/loading-state";
import { AppShell } from "../widgets/app-shell/AppShell";
import { ProtectedRoute, PublicOnlyRoute } from "./route-guards";
import { ApplicationDetailsPage } from "../pages/ApplicationDetailsPage";
import { ApplicationsPage } from "../pages/ApplicationsPage";
import { CompaniesPage } from "../pages/CompaniesPage";
import { CompanyDetailsPage } from "../pages/CompanyDetailsPage";
import { ContactDetailsPage } from "../pages/ContactDetailsPage";
import { ContactsPage } from "../pages/ContactsPage";
import { DashboardPage } from "../pages/DashboardPage";
import { InterviewDetailsPage } from "../pages/InterviewDetailsPage";
import { InterviewsPage } from "../pages/InterviewsPage";
import { LoginPage } from "../pages/LoginPage";
import { NotFoundPage } from "../pages/NotFoundPage";
import { RegisterPage } from "../pages/RegisterPage";
import { SettingsPage } from "../pages/SettingsPage";
import { VacanciesPage } from "../pages/VacanciesPage";
import { VacancyDetailsPage } from "../pages/VacancyDetailsPage";

const router = createBrowserRouter([
  {
    path: "/",
    element: <RootRouteRedirect />,
  },
  {
    children: [
      {
        element: (
          <PublicOnlyRoute>
            <AuthLayout>
              <LoginPage />
            </AuthLayout>
          </PublicOnlyRoute>
        ),
        path: "/login",
      },
      {
        element: (
          <PublicOnlyRoute>
            <AuthLayout>
              <RegisterPage />
            </AuthLayout>
          </PublicOnlyRoute>
        ),
        path: "/register",
      },
    ],
  },
  {
    element: (
      <ProtectedRoute>
        <AppShell />
      </ProtectedRoute>
    ),
    children: [
      { element: <DashboardPage />, path: "/dashboard" },
      { element: <CompaniesPage />, path: "/companies" },
      { element: <CompanyDetailsPage />, path: "/companies/:id" },
      { element: <VacanciesPage />, path: "/vacancies" },
      { element: <VacancyDetailsPage />, path: "/vacancies/:id" },
      { element: <ApplicationsPage />, path: "/applications" },
      { element: <ApplicationDetailsPage />, path: "/applications/:id" },
      { element: <InterviewsPage />, path: "/interviews" },
      { element: <InterviewDetailsPage />, path: "/interviews/:id" },
      { element: <ContactsPage />, path: "/contacts" },
      { element: <ContactDetailsPage />, path: "/contacts/:id" },
      { element: <SettingsPage />, path: "/settings" },
    ],
  },
  {
    path: "*",
    element: <NotFoundPage />,
  },
]);

export function AppRouter() {
  return <RouterProvider router={router} />;
}

function RootRouteRedirect() {
  const { isAuthenticated, isLoading } = useAuth();

  if (isLoading) {
    return (
      <main className="flex min-h-screen items-center justify-center bg-[#f4efe8] px-6 py-12">
        <div className="w-full max-w-xl">
          <LoadingState
            description="Checking your current session before choosing the first route."
            title="Restoring session"
          />
        </div>
      </main>
    );
  }

  return <Navigate replace to={isAuthenticated ? "/dashboard" : "/login"} />;
}
