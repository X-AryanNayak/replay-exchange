import { Activity } from "lucide-react";
import type { Notice } from "../../types";
import { Badge } from "../../shared/components/ui";
import { money, time } from "../../shared/lib/format";
import { DataTable } from "../../shared/components/DataTable";
/** Filter and sort the complete checkpoint history before showing a paginated view. */
export function AnchorMonitor({
  notices,
  hasFailure,
}: {
  notices: Notice[];
  hasFailure: boolean;
}) {
  const anchors = notices
    .filter((notice) => notice.kind.startsWith("ANCHOR_"))
    .slice()
    .reverse();
  const outcome = (notice: Notice) => {
    const target = /target=(\d+)/.exec(notice.detail);
    return `${notice.kind === "ANCHOR_HIT" ? "Hit" : "Miss"}${target ? ` · ₹${money(Number(target[1]) / 100)}` : ""}`;
  };
  return (
    <section className="panel anchor-monitor" aria-label="Anchor Monitoring">
      <div className="anchor-monitor-heading">
        <Badge tone={hasFailure ? "red" : "green"}>
          <Activity size={14} />
          {hasFailure ? "Checkpoint attention" : "Checkpoint outcomes"}
        </Badge>
      </div>
      <div className="anchor-table-scroll">
        <DataTable
          data={anchors}
          label="Anchor Outcomes"
          pageSize={10}
          showPagination={anchors.length > 10}
          columns={[
            {
              header: "Time",
              accessorFn: (row) => time(row.simTimeMs, true),
            },
            {
              header: "Symbol",
              accessorFn: (row) => row.detail.split(/\s+/)[0],
            },
            {
              header: "Anchor",
              accessorFn: outcome,
              cell: ({ row }) => (
                <span
                  className={
                    row.original.kind === "ANCHOR_HIT"
                      ? "text-green"
                      : "text-amber"
                  }
                >
                  {outcome(row.original)}
                </span>
              ),
            },
          ]}
        />
      </div>
    </section>
  );
}
