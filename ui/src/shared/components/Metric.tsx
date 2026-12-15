/** Compact review metric with fixed-width numbers for comparable scan positions. */
export function Metric({ label, value }: { label: string; value: string }) {
  return (
    <div className="metric">
      <span>{label}</span>
      <strong className="numeric">{value}</strong>
    </div>
  );
}
