import { z } from "zod";

const PASSWORD_MIN_LENGTH = 8;
const DISPLAY_NAME_MAX_LENGTH = 120;
const EMAIL_MAX_LENGTH = 320;

export const loginSchema = z.object({
  email: z
    .string()
    .trim()
    .min(1, "Email is required.")
    .max(EMAIL_MAX_LENGTH, "Email is too long.")
    .email("Enter a valid email address."),
  password: z
    .string()
    .min(1, "Password is required.")
    .min(PASSWORD_MIN_LENGTH, "Password must be at least 8 characters."),
});

export const registerSchema = z.object({
  displayName: z
    .string()
    .trim()
    .min(1, "Display name is required.")
    .max(DISPLAY_NAME_MAX_LENGTH, "Display name is too long."),
  email: z
    .string()
    .trim()
    .min(1, "Email is required.")
    .max(EMAIL_MAX_LENGTH, "Email is too long.")
    .email("Enter a valid email address."),
  password: z
    .string()
    .min(1, "Password is required.")
    .min(PASSWORD_MIN_LENGTH, "Password must be at least 8 characters."),
});

export type LoginFormValues = z.infer<typeof loginSchema>;
export type RegisterFormValues = z.infer<typeof registerSchema>;
