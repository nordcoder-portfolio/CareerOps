import { Link } from "react-router-dom";
import { useAuth } from "../features/auth/auth-provider";
import { Card } from "../shared/ui/card";

export function NotFoundPage() {
  const { isAuthenticated } = useAuth();
  const returnPath = isAuthenticated ? "/dashboard" : "/login";

  return (
    <main className="flex min-h-screen items-center justify-center bg-[#f4efe8] px-6 py-12">
      <Card className="max-w-xl p-8">
        <p className="text-xs font-semibold uppercase tracking-[0.28em] text-stone-500">
          Not found
        </p>
        <h1 className="mt-4 text-4xl font-semibold tracking-tight">
          This route does not exist.
        </h1>
        <p className="mt-4 text-base leading-7 text-stone-600">
          The router is configured correctly, but this path is outside the first-release route map.
        </p>
        <div className="mt-8">
          <Link
            className="inline-flex items-center rounded-full bg-[#13252b] px-5 py-3 text-sm font-semibold text-stone-100 transition hover:bg-[#0b181d]"
            to={returnPath}
          >
            Return to workspace
          </Link>
        </div>
      </Card>
    </main>
  );
}
