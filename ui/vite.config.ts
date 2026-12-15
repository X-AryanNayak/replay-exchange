import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";
/** Route REST and socket traffic to its owning local service without browser CORS exceptions. */
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      "/api/trading": {
        target: process.env.VERIFICATION_URL ?? "http://127.0.0.1:8083",
      },
      "/api/verification": {
        target: process.env.VERIFICATION_URL ?? "http://127.0.0.1:8083",
      },
      "/api/gateway": {
        target: process.env.GATEWAY_URL ?? "http://127.0.0.1:8084",
      },
      "/api/inspection": {
        target: process.env.INSPECTION_URL ?? "http://127.0.0.1:8082",
      },
      "/api/fix": { target: process.env.MARKET_URL ?? "http://127.0.0.1:8081" },
      "/api": { target: process.env.CONTROL_URL ?? "http://127.0.0.1:8080" },
      "/ws": {
        target: process.env.MARKET_URL ?? "http://127.0.0.1:8081",
        ws: true,
      },
    },
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          react: ["react", "react-dom", "zustand"],
          charts: ["lightweight-charts"],
          calendar: ["date-fns"],
        },
      },
    },
  },
});
