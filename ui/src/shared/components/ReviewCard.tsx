import type { ReactNode } from "react";
/** Summary surface with consistent icon, value, unit and explanatory text spacing. */
export function ReviewCard({
  icon,
  title,
  value,
  unit,
}: {
  icon: ReactNode;
  title: string;
  value: ReactNode;
  unit?: string;
}) {
  return (
    <div className="panel review-card">
      {icon}
      <h2>{title}</h2>
      <strong className="review-number">
        {value}
        {unit && <span>{unit}</span>}
      </strong>
    </div>
  );
}
