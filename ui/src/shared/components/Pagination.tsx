import { Button } from "./ui";
/** Number of matching records per dashboard page. */
export const dashboardPageSize = 25;

/** Display one-based page numbers while passing zero-based indices to the caller. */
export function Pagination({
  label,
  count,
  index,
  pages,
  onChange,
}: {
  label: string;
  count: number;
  index: number;
  pages: number;
  onChange: (index: number) => void;
}) {
  return (
    <div className="pagination">
      <span>
        {count} matching records · Page {index + 1} / {Math.max(1, pages)}
      </span>
      <div className="actions">
        <Button
          type="button"
          aria-label={`Previous ${label} page`}
          disabled={index === 0}
          onClick={() => onChange(index - 1)}
        >
          Previous
        </Button>
        <Button
          type="button"
          aria-label={`Next ${label} page`}
          disabled={index + 1 >= pages}
          onClick={() => onChange(index + 1)}
        >
          Next
        </Button>
      </div>
    </div>
  );
}
