import { useEffect, useState } from "react";
import { Copy, Check } from "lucide-react";
import { Button } from "./ui";
/** Clipboard feedback expires after four seconds and clears its timer when the row disappears. */
export function CopyFeedback({
  text,
  label,
  success = "Copied",
}: {
  text: string;
  label: string;
  success?: string;
}) {
  const [feedback, setFeedback] = useState("");
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    if (!feedback) return;
    const timeout = setTimeout(() => setFeedback(""), 4000);
    return () => clearTimeout(timeout);
  }, [feedback, attempt]);
  return (
    <span className="copy-feedback">
      <Button
        variant="ghost"
        aria-label={label}
        onClick={async () => {
          try {
            await navigator.clipboard.writeText(text);
            setFeedback(success);
          } catch {
            setFeedback("Copy unavailable");
          }
          setAttempt((value) => value + 1);
        }}
      >
        {feedback && feedback !== "Copy unavailable" ? (
          <Check size={14} />
        ) : (
          <Copy size={14} />
        )}
      </Button>
      <span role="status">{feedback}</span>
    </span>
  );
}
