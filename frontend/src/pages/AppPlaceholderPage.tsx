import { EmptyState } from "../shared/ui/empty-state";
import { PageHeader } from "../shared/ui/page-header";

interface AppPlaceholderPageProps {
  description: string;
  title: string;
}

export function AppPlaceholderPage({
  description,
  title,
}: AppPlaceholderPageProps) {
  return (
    <div className="flex flex-1 flex-col gap-5">
      <PageHeader description={description} title={title} />
      <EmptyState
        description="This route is wired into the authenticated shell and ready for feature-specific UI in the next phases."
        title={`${title} is intentionally empty`}
      />
    </div>
  );
}
