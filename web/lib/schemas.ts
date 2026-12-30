import { z } from "zod";

// PLAN.md §4 validation pattern: Zod schemas are the single source of truth;
// TypeScript types are derived from them (z.infer), never hand-written twice.

export const helloSchema = z.object({
  name: z.string().min(1, "Name is required").max(64, "Name must be 64 characters or fewer"),
});

export type HelloInput = z.infer<typeof helloSchema>;

export const helloResponseSchema = z.object({
  greeting: z.string(),
  timestamp: z.string(),
});

export type HelloResponse = z.infer<typeof helloResponseSchema>;
