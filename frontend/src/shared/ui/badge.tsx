import type { HTMLAttributes, PropsWithChildren } from "react";
import { cn } from "../lib/cn";

export function Badge({
  children,
  className,
  ...props
}: PropsWithChildren<HTMLAttributes<HTMLSpanElement>>) {
  return (
    <span
      className={cn(
        "inline-flex items-center rounded-full bg-[#eadfcf] px-3 py-1 text-xs font-semibold uppercase tracking-[0.18em] text-stone-700",
        className,
      )}
      {...props}
    >
      {children}
    </span>
  );
}
