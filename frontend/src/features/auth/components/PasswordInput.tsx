import { useState } from "react";
import type { InputHTMLAttributes } from "react";
import { Input } from "../../../shared/ui/input";

export function PasswordInput(props: InputHTMLAttributes<HTMLInputElement>) {
  const [isVisible, setIsVisible] = useState(false);

  return (
    <div className="relative">
      <Input
        {...props}
        className="pr-24"
        type={isVisible ? "text" : "password"}
      />
      <button
        className="absolute inset-y-2 right-2 rounded-full px-3 text-xs font-semibold text-stone-500 transition hover:bg-stone-100 hover:text-stone-900"
        onClick={() => {
          setIsVisible((value) => !value);
        }}
        type="button"
      >
        {isVisible ? "Hide" : "Show"}
      </button>
    </div>
  );
}
