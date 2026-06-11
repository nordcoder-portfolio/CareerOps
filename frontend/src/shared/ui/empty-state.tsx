import { Card } from "./card";

interface EmptyStateProps {
  description: string;
  title: string;
}

export function EmptyState({ description, title }: EmptyStateProps) {
  return (
    <Card className="flex min-h-72 items-center justify-center bg-[linear-gradient(145deg,_rgba(255,255,255,0.98),_rgba(244,239,232,0.95))] p-8 text-center">
      <div className="max-w-xl">
        <p className="text-xs font-semibold uppercase tracking-[0.28em] text-stone-500">
          Empty state
        </p>
        <h2 className="mt-4 text-3xl font-semibold tracking-tight">{title}</h2>
        <p className="mt-4 text-base leading-7 text-stone-600">{description}</p>
      </div>
    </Card>
  );
}
