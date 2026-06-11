import { useAuth } from "../features/auth/auth-provider";
import { formatDate } from "../shared/lib/formatDate";
import { Card } from "../shared/ui/card";
import { PageHeader } from "../shared/ui/page-header";

export function SettingsPage() {
  const { currentUser } = useAuth();

  return (
    <div className="flex flex-1 flex-col gap-5">
      <PageHeader
        description="Minimal account information for the first release."
        title="Settings"
      />
      <Card className="p-6">
        <dl className="grid gap-6 sm:grid-cols-2">
          <div>
            <dt className="text-xs font-semibold uppercase tracking-[0.24em] text-stone-500">
              Display name
            </dt>
            <dd className="mt-2 text-lg font-semibold text-stone-900">
              {currentUser?.displayName ?? "Unknown user"}
            </dd>
          </div>
          <div>
            <dt className="text-xs font-semibold uppercase tracking-[0.24em] text-stone-500">
              Email
            </dt>
            <dd className="mt-2 text-lg font-semibold text-stone-900">
              {currentUser?.email ?? "Unknown email"}
            </dd>
          </div>
          <div>
            <dt className="text-xs font-semibold uppercase tracking-[0.24em] text-stone-500">
              Role
            </dt>
            <dd className="mt-2 text-lg font-semibold text-stone-900">
              {currentUser?.role ?? "Unknown role"}
            </dd>
          </div>
          <div>
            <dt className="text-xs font-semibold uppercase tracking-[0.24em] text-stone-500">
              Member since
            </dt>
            <dd className="mt-2 text-lg font-semibold text-stone-900">
              {currentUser ? formatDate(currentUser.createdAt) : "Unknown date"}
            </dd>
          </div>
        </dl>
      </Card>
    </div>
  );
}
