import type { HTMLAttributes } from "react";
import { cn } from "../lib/cn";

export function Skeleton(props: HTMLAttributes<HTMLDivElement>) {
  return (
    <div
      className={cn(
        "animate-pulse rounded-2xl bg-stone-200/80",
        props.className,
      )}
      {...props}
    />
  );
}
