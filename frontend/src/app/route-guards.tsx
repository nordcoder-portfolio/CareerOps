import type { PropsWithChildren } from "react";
import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../features/auth/auth-provider";
import { LoadingState } from "../shared/ui/loading-state";

export function ProtectedRoute({ children }: PropsWithChildren) {
  const location = useLocation();
  const { isAuthenticated, isLoading } = useAuth();

  if (isLoading) {
    return (
      <main className="flex min-h-screen items-center justify-center bg-[#f4efe8] px-6 py-12">
        <div className="w-full max-w-xl">
          <LoadingState
            description="Checking your current session before opening the workspace."
            title="Restoring session"
          />
        </div>
      </main>
    );
  }

  if (!isAuthenticated) {
    return <Navigate replace state={{ from: location }} to="/login" />;
  }

  return children;
}

export function PublicOnlyRoute({ children }: PropsWithChildren) {
  const { isAuthenticated, isLoading } = useAuth();

  if (isLoading) {
    return (
      <main className="flex min-h-screen items-center justify-center bg-[#f4efe8] px-6 py-12">
        <div className="w-full max-w-xl">
          <LoadingState
            description="Checking your current session before loading the auth pages."
            title="Restoring session"
          />
        </div>
      </main>
    );
  }

  if (isAuthenticated) {
    return <Navigate replace to="/dashboard" />;
  }

  return children;
}
