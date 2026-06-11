import { Button } from "./button";
import { Card } from "./card";

interface ErrorStateProps {
  actionLabel?: string;
  description: string;
  onRetry?: () => void;
  title?: string;
}

export function ErrorState({
  actionLabel = "Try again",
  description,
  onRetry,
  title = "Something went wrong",
}: ErrorStateProps) {
  return (
    <Card className="border-rose-200 bg-rose-50/70 p-6">
      <p className="text-xs font-semibold uppercase tracking-[0.28em] text-rose-700">
        Error state
      </p>
      <h2 className="mt-3 text-2xl font-semibold tracking-tight text-stone-900">
        {title}
      </h2>
      <p className="mt-3 text-sm leading-7 text-stone-700">{description}</p>
      {onRetry ? (
        <div className="mt-5">
          <Button onClick={onRetry} variant="danger">
            {actionLabel}
          </Button>
        </div>
      ) : null}
    </Card>
  );
}
