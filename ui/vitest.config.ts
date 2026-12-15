import { defineConfig } from "vitest/config";
import react from "@vitejs/plugin-react";
/** Run focused browser-state and interaction regressions without requiring live services. */
export default defineConfig({
  plugins: [react()],
  test: {
    environment: "jsdom",
    include: ["src/**/*.test.ts", "src/**/*.test.tsx"],
    setupFiles: ["src/test-setup.ts"],
  },
});
