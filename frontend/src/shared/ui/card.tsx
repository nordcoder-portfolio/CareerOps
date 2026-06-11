import type { HTMLAttributes, PropsWithChildren } from "react";
import { cn } from "../lib/cn";

export function Card({
  children,
  className,
  ...props
}: PropsWithChildren<HTMLAttributes<HTMLDivElement>>) {
  return (
    <div
      className={cn(
        "rounded-[2rem] border border-stone-900/10 bg-white shadow-[0_18px_60px_-45px_rgba(15,23,42,0.55)]",
        className,
      )}
      {...props}
    >
      {children}
    </div>
  );
}
