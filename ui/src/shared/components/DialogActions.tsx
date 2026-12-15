import type { ReactNode } from "react";
/** Consistent wrapping action row. A single action is centered; multiple actions align to the end. */
export function DialogActions({ children }: { children: ReactNode }) {
  return <div className="dialog-actions">{children}</div>;
}
