import { Card } from "./card";
import { Skeleton } from "./skeleton";

interface LoadingStateProps {
  description?: string;
  title?: string;
}

export function LoadingState({
  description = "The request is in flight.",
  title = "Loading",
}: LoadingStateProps) {
  return (
    <Card className="p-6">
      <p className="text-xs font-semibold uppercase tracking-[0.28em] text-stone-500">
        {title}
      </p>
      <p className="mt-3 text-sm text-stone-600">{description}</p>
      <div className="mt-6 space-y-3">
        <Skeleton className="h-4 w-2/5" />
        <Skeleton className="h-4 w-full" />
        <Skeleton className="h-4 w-4/5" />
      </div>
    </Card>
  );
}
