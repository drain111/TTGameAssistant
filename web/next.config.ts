import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  reactStrictMode: true,
  // Next.js dev blocks cross-origin dev-only requests for hostnames other
  // than localhost. Allow the loopback IPs and the WSL machine subnet so the
  // form works from 127.0.0.1 and the podman machine IP too (docs:
  // node_modules/next/dist/docs/app/api-reference/config/next-config-js/allowedDevOrigins.md).
  allowedDevOrigins: ["127.0.0.1", "0.0.0.0", "192.168.176.52", "*.176.52"],
  // Dev-mode API proxy so the browser only ever talks to one origin
  // (nginx in prod, Next.js rewrites in dev). Mirrors the nginx topology:
  // /api/ goes to identity-service in dev (nginx routes it in the compose
  // stack; P2-1 moves it behind the real Spring Cloud Gateway).
  async rewrites() {
    return [
      {
        source: "/api/:path*",
        destination: "http://identity:8081/api/:path*",
      },
    ];
  },
};

export default nextConfig;
