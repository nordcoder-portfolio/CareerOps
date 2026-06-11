import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { Link } from "react-router-dom";
import { isApiClientError } from "../../../shared/api/errors";
import { Button } from "../../../shared/ui/button";
import { Input } from "../../../shared/ui/input";
import { Label } from "../../../shared/ui/label";
import { AuthErrorAlert } from "./AuthErrorAlert";
import { PasswordInput } from "./PasswordInput";
import { registerSchema, type RegisterFormValues } from "../validation";

interface RegisterFormProps {
  onSubmit: (values: RegisterFormValues) => Promise<void>;
}

export function RegisterForm({ onSubmit }: RegisterFormProps) {
  const [submitError, setSubmitError] = useState<string | null>(null);
  const {
    formState: { errors, isSubmitting },
    handleSubmit,
    register,
    setError,
  } = useForm<RegisterFormValues>({
    defaultValues: {
      displayName: "",
      email: "",
      password: "",
    },
    resolver: zodResolver(registerSchema),
  });

  return (
    <form
      className="space-y-5"
      onSubmit={handleSubmit(async (values) => {
        setSubmitError(null);

        try {
          await onSubmit(values);
        } catch (error) {
          if (isApiClientError(error)) {
            for (const [field, message] of Object.entries(error.fields)) {
              if (
                field === "displayName" ||
                field === "email" ||
                field === "password"
              ) {
                setError(field, { message, type: "server" });
              }
            }

            setSubmitError(error.message);
            return;
          }

          setSubmitError("Unable to create the account right now.");
        }
      })}
    >
      <div className="space-y-2">
        <Label htmlFor="register-display-name">Display name</Label>
        <Input
          autoComplete="name"
          id="register-display-name"
          placeholder="Anna"
          {...register("displayName")}
        />
        {errors.displayName ? (
          <p className="text-sm text-rose-600">{errors.displayName.message}</p>
        ) : null}
      </div>

      <div className="space-y-2">
        <Label htmlFor="register-email">Email</Label>
        <Input
          autoComplete="email"
          id="register-email"
          placeholder="anna@example.com"
          {...register("email")}
        />
        {errors.email ? (
          <p className="text-sm text-rose-600">{errors.email.message}</p>
        ) : null}
      </div>

      <div className="space-y-2">
        <Label htmlFor="register-password">Password</Label>
        <PasswordInput
          autoComplete="new-password"
          id="register-password"
          placeholder="At least 8 characters"
          {...register("password")}
        />
        {errors.password ? (
          <p className="text-sm text-rose-600">{errors.password.message}</p>
        ) : null}
      </div>

      {submitError ? <AuthErrorAlert message={submitError} /> : null}

      <Button className="w-full" disabled={isSubmitting} type="submit">
        {isSubmitting ? "Creating account..." : "Create account"}
      </Button>

      <p className="text-sm text-stone-500">
        Already registered?{" "}
        <Link className="font-semibold text-stone-900 underline" to="/login">
          Sign in
        </Link>
      </p>
    </form>
  );
}
