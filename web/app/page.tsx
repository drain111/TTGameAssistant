"use client";

import { useState } from "react";
import { helloSchema, type HelloResponse } from "@/lib/schemas";
import { ZodSafeParseResult } from "zod";

export default function HomePage() {
  const [name, setName] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [greeting, setGreeting] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function onSubmit(e: React.SubmitEvent) {
    e.preventDefault();
    setError(null);
    setGreeting(null);

    const parsed = helloSchema.safeParse({ name });
    if (!parsed.success) {
      setError(parsed.error.issues[0]?.message ?? "Invalid input");
      return;
    }

    setLoading(true);
    try {
      const res = await fetch("/api/hello", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(parsed.data),
      });
      if (!res.ok) {
        setError(`Server responded ${res.status}`);
        return;
      }
      const data = (await res.json()) as HelloResponse;
      setGreeting(data.greeting);
    } catch {
      setError("Network error — is identity-service reachable through nginx?");
    } finally {
      setLoading(false);
    }
  }
  
  return (
    <main style={{ maxWidth: 480, margin: "4rem auto", fontFamily: "system-ui, sans-serif" }}>
      <h1>Tabletop Game Assistant</h1>
      <p>Phase 0 foundations. This form previews the PLAN.md §4 validation pattern: Zod schemas → types.</p>
      <form onSubmit={onSubmit} style={{ display: "grid", gap: "0.75rem" }}>
        <label>
          Your name
          <input value={name} onChange={(e) => setName(e.target.value)} maxLength={64} />
        </label>
        <button type="submit" disabled={loading}>
          {loading ? "Sending…" : "Say hello"}
        </button>
      </form>
      {error && <p role="alert" style={{ color: "crimson" }}>{error}</p>}
      {greeting && <p style={{ color: "green" }}>{greeting}</p>}
    </main>
  );
}
