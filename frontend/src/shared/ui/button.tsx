import type { ButtonHTMLAttributes, PropsWithChildren } from "react";
import { cn } from "../lib/cn";

type ButtonVariant = "danger" | "ghost" | "primary" | "secondary";

interface ButtonProps
  extends PropsWithChildren<ButtonHTMLAttributes<HTMLButtonElement>> {
  variant?: ButtonVariant;
}

const buttonVariants: Record<ButtonVariant, string> = {
  danger:
    "bg-rose-600 text-white hover:bg-rose-700 focus-visible:ring-rose-300",
  ghost:
    "bg-transparent text-stone-700 hover:bg-stone-900/6 focus-visible:ring-stone-300",
  primary:
    "bg-[#13252b] text-stone-100 hover:bg-[#0b181d] focus-visible:ring-amber-300",
  secondary:
    "bg-[#eadfcf] text-stone-900 hover:bg-[#e0d0bb] focus-visible:ring-stone-300",
};

export function Button({
  children,
  className,
  type = "button",
  variant = "primary",
  ...props
}: ButtonProps) {
  return (
    <button
      className={cn(
        "inline-flex items-center justify-center rounded-full px-5 py-3 text-sm font-semibold transition focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-60",
        buttonVariants[variant],
        className,
      )}
      type={type}
      {...props}
    >
      {children}
    </button>
  );
}
