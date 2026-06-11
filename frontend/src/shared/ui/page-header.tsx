import type { ReactNode } from "react";

interface PageHeaderProps {
  action?: ReactNode;
  description: string;
  title: string;
}

export function PageHeader({ action, description, title }: PageHeaderProps) {
  return (
    <header className="flex flex-col gap-4 rounded-[1.75rem] border border-stone-900/8 bg-[#f7f1e8] px-5 py-5 sm:flex-row sm:items-start sm:justify-between">
      <div>
        <p className="text-xs font-semibold uppercase tracking-[0.28em] text-stone-500">
          Page header
        </p>
        <h1 className="mt-2 text-3xl font-semibold tracking-tight">{title}</h1>
        <p className="mt-3 max-w-2xl text-sm leading-7 text-stone-600">
          {description}
        </p>
      </div>
      {action ? <div className="shrink-0">{action}</div> : null}
    </header>
  );
}
