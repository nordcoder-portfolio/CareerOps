import type { LabelHTMLAttributes } from "react";
import { cn } from "../lib/cn";

export function Label(props: LabelHTMLAttributes<HTMLLabelElement>) {
  return (
    <label
      className={cn(
        "text-sm font-semibold text-stone-700",
        props.className,
      )}
      {...props}
    />
  );
}
