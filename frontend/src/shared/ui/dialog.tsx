import type { PropsWithChildren } from "react";
import { Card } from "./card";
import { Button } from "./button";

interface DialogProps extends PropsWithChildren {
  description?: string;
  onClose: () => void;
  open: boolean;
  title: string;
}

export function Dialog({
  children,
  description,
  onClose,
  open,
  title,
}: DialogProps) {
  if (!open) {
    return null;
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-stone-950/30 px-4 py-8 backdrop-blur-sm">
      <Card className="w-full max-w-lg p-6">
        <div className="flex items-start justify-between gap-4">
          <div>
            <h2 className="text-2xl font-semibold tracking-tight">{title}</h2>
            {description ? (
              <p className="mt-2 text-sm leading-6 text-stone-600">{description}</p>
            ) : null}
          </div>
          <Button onClick={onClose} variant="ghost">
            Close
          </Button>
        </div>
        <div className="mt-6">{children}</div>
      </Card>
    </div>
  );
}
