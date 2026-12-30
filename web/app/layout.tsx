import type { Metadata } from "next";

export const metadata: Metadata = {
  title: "Tabletop Game Assistant",
  description: "Phase 0 foundations — Next.js landing page behind nginx",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
