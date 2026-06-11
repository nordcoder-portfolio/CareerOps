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
import { loginSchema, type LoginFormValues } from "../validation";

interface LoginFormProps {
  onSubmit: (values: LoginFormValues) => Promise<void>;
}

export function LoginForm({ onSubmit }: LoginFormProps) {
  const [submitError, setSubmitError] = useState<string | null>(null);
  const {
    formState: { errors, isSubmitting },
    handleSubmit,
    register,
    setError,
  } = useForm<LoginFormValues>({
    defaultValues: {
      email: "",
      password: "",
    },
    resolver: zodResolver(loginSchema),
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
              if (field === "email" || field === "password") {
                setError(field, { message, type: "server" });
              }
            }

            setSubmitError(error.message);
            return;
          }

          setSubmitError("Unable to sign in right now.");
        }
      })}
    >
      <div className="space-y-2">
        <Label htmlFor="login-email">Email</Label>
        <Input
          autoComplete="email"
          id="login-email"
          placeholder="anna@example.com"
          {...register("email")}
        />
        {errors.email ? (
          <p className="text-sm text-rose-600">{errors.email.message}</p>
        ) : null}
      </div>

      <div className="space-y-2">
        <Label htmlFor="login-password">Password</Label>
        <PasswordInput
          autoComplete="current-password"
          id="login-password"
          placeholder="Enter your password"
          {...register("password")}
        />
        {errors.password ? (
          <p className="text-sm text-rose-600">{errors.password.message}</p>
        ) : null}
      </div>

      {submitError ? <AuthErrorAlert message={submitError} /> : null}

      <Button className="w-full" disabled={isSubmitting} type="submit">
        {isSubmitting ? "Signing in..." : "Sign in"}
      </Button>

      <p className="text-sm text-stone-500">
        Need an account?{" "}
        <Link className="font-semibold text-stone-900 underline" to="/register">
          Create one
        </Link>
      </p>
    </form>
  );
}
