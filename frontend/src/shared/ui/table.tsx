import type { HTMLAttributes, PropsWithChildren, TableHTMLAttributes } from "react";
import { cn } from "../lib/cn";

export function Table({
  children,
  className,
  ...props
}: PropsWithChildren<TableHTMLAttributes<HTMLTableElement>>) {
  return (
    <div className="overflow-hidden rounded-[1.5rem] border border-stone-900/8">
      <table
        className={cn("min-w-full border-collapse bg-white text-left", className)}
        {...props}
      >
        {children}
      </table>
    </div>
  );
}

export function TableHead({
  children,
  className,
  ...props
}: PropsWithChildren<HTMLAttributes<HTMLTableSectionElement>>) {
  return (
    <thead className={cn("bg-stone-100 text-stone-600", className)} {...props}>
      {children}
    </thead>
  );
}

export function TableBody({
  children,
  className,
  ...props
}: PropsWithChildren<HTMLAttributes<HTMLTableSectionElement>>) {
  return (
    <tbody className={cn("divide-y divide-stone-200", className)} {...props}>
      {children}
    </tbody>
  );
}

export function TableRow({
  children,
  className,
  ...props
}: PropsWithChildren<HTMLAttributes<HTMLTableRowElement>>) {
  return (
    <tr className={cn("transition hover:bg-stone-50", className)} {...props}>
      {children}
    </tr>
  );
}

export function TableCell({
  children,
  className,
  ...props
}: PropsWithChildren<HTMLAttributes<HTMLTableCellElement>>) {
  return (
    <td className={cn("px-4 py-3 text-sm text-stone-700", className)} {...props}>
      {children}
    </td>
  );
}
