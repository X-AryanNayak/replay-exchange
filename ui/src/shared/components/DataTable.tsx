import { Pagination } from "./Pagination";
import { useRef, useState, useEffect, type CSSProperties } from "react";
import {
  useReactTable,
  getCoreRowModel,
  getSortedRowModel,
  getFilteredRowModel,
  getPaginationRowModel,
  flexRender,
  type ColumnDef,
  type SortingState,
  type ColumnFiltersState,
} from "@tanstack/react-table";
import { useVirtualizer } from "@tanstack/react-virtual";
import * as Popover from "@radix-ui/react-popover";
import { ArrowUpDown, ArrowUp, ArrowDown, Filter } from "lucide-react";
import { SearchField } from "./SearchField";
import { Button } from "./ui";

/** Shared table: column filters and sorting run over all supplied rows before pagination or virtualization. */
export function DataTable<T>({
  data,
  columns,
  onRow,
  label = "Data",
  isVirtual = false,
  pageSize,
  emptyMessage,
  showPagination = true,
  compactHeaders = false,
  isRowDisabled,
  rowClassName,
  rowStyle,
}: {
  data: T[];
  columns: ColumnDef<T>[];
  onRow?: (row: T) => void;
  label?: string;
  isVirtual?: boolean;
  pageSize?: number;
  emptyMessage?: string;
  showPagination?: boolean;
  compactHeaders?: boolean;
  isRowDisabled?: (row: T) => boolean;
  rowClassName?: (row: T) => string;
  rowStyle?: (row: T) => CSSProperties;
}) {
  const scrollRef = useRef<HTMLDivElement>(null);
  const [sorting, setSorting] = useState<SortingState>([]);
  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([]);
  const table = useReactTable({
    data,
    columns,
    state: { sorting, columnFilters },
    onSortingChange: setSorting,
    onColumnFiltersChange: setColumnFilters,
    defaultColumn: { filterFn: "includesString" },
    getCoreRowModel: getCoreRowModel(),
    getSortedRowModel: getSortedRowModel(),
    getFilteredRowModel: getFilteredRowModel(),
    getPaginationRowModel: pageSize ? getPaginationRowModel() : undefined,
    autoResetPageIndex: false,
    initialState: { pagination: { pageIndex: 0, pageSize: pageSize ?? 100 } },
  });
  useEffect(() => {
    if (pageSize) table.setPageSize(pageSize);
  }, [pageSize]);
  const pageIndex = table.getState().pagination.pageIndex;
  const pageCount = table.getPageCount();
  useEffect(() => {
    if (pageSize) table.setPageIndex(0);
  }, [sorting, columnFilters, pageSize]);
  useEffect(() => {
    if (pageSize && pageIndex >= pageCount && pageIndex > 0)
      table.setPageIndex(Math.max(0, pageCount - 1));
  }, [pageIndex, pageCount, pageSize]);
  useEffect(() => {
    if (scrollRef.current) scrollRef.current.scrollTop = 0;
  }, [pageIndex, sorting, columnFilters]);
  const rows = table.getRowModel().rows;
  const virtualizer = useVirtualizer({
    count: rows.length,
    getScrollElement: () => scrollRef.current,
    estimateSize: () => 52,
    overscan: 8,
    enabled: isVirtual,
  });
  const virtualRows = virtualizer.getVirtualItems();
  const visible = isVirtual
    ? virtualRows.map((item) => rows[item.index])
    : rows;
  const before = isVirtual && virtualRows.length ? virtualRows[0].start : 0;
  const after =
    isVirtual && virtualRows.length
      ? virtualizer.getTotalSize() - virtualRows[virtualRows.length - 1].end
      : 0;
  return (
    <div className="data-table" data-table-label={label}>
      <div
        ref={scrollRef}
        className={`table-scroll ${isVirtual ? "table-virtual" : ""}`}
      >
        <table aria-label={label}>
          <thead>
            {table.getHeaderGroups().map((group) => (
              <tr key={group.id}>
                {group.headers.map((header) => {
                  const name =
                    typeof header.column.columnDef.header === "string"
                      ? header.column.columnDef.header
                      : header.column.id;
                  const sorted = header.column.getIsSorted();
                  const filtered = !!header.column.getFilterValue();
                  return (
                    <th
                      key={header.id}
                      aria-sort={
                        sorted === "asc"
                          ? "ascending"
                          : sorted === "desc"
                            ? "descending"
                            : undefined
                      }
                    >
                      {compactHeaders && header.column.getCanSort() ? (
                        <Popover.Root>
                          <Popover.Trigger asChild>
                            <button
                              type="button"
                              className="column-sort compact-column"
                              aria-label={`Sort or filter ${name}`}
                            >
                              <span>
                                {flexRender(
                                  header.column.columnDef.header,
                                  header.getContext(),
                                )}
                              </span>
                              {sorted === "asc" ? (
                                <ArrowUp size={10} />
                              ) : sorted === "desc" ? (
                                <ArrowDown size={10} />
                              ) : (
                                <Filter size={10} />
                              )}
                            </button>
                          </Popover.Trigger>
                          <Popover.Portal>
                            <Popover.Content
                              className="popover column-filter-popover"
                              sideOffset={6}
                              collisionPadding={12}
                            >
                              <div className="actions">
                                <Button
                                  type="button"
                                  onClick={() =>
                                    header.column.toggleSorting(false)
                                  }
                                >
                                  Ascending
                                </Button>
                                <Button
                                  type="button"
                                  onClick={() =>
                                    header.column.toggleSorting(true)
                                  }
                                >
                                  Descending
                                </Button>
                              </div>
                              <SearchField
                                label={`Filter ${name}`}
                                placeholder={`Filter ${name}`}
                                value={String(
                                  header.column.getFilterValue() ?? "",
                                )}
                                onChange={(event) =>
                                  header.column.setFilterValue(
                                    event.target.value,
                                  )
                                }
                              />
                              <Button
                                type="button"
                                variant="ghost"
                                onClick={() => {
                                  header.column.clearSorting();
                                  header.column.setFilterValue("");
                                }}
                              >
                                Clear
                              </Button>
                            </Popover.Content>
                          </Popover.Portal>
                        </Popover.Root>
                      ) : (
                        <div className="column-heading">
                          {header.column.getCanSort() ? (
                            <button
                              type="button"
                              className="column-sort"
                              aria-label={`Sort ${name}`}
                              onClick={header.column.getToggleSortingHandler()}
                            >
                              <span>
                                {flexRender(
                                  header.column.columnDef.header,
                                  header.getContext(),
                                )}
                              </span>
                              {sorted === "asc" ? (
                                <ArrowUp size={12} />
                              ) : sorted === "desc" ? (
                                <ArrowDown size={12} />
                              ) : (
                                <ArrowUpDown size={12} />
                              )}
                            </button>
                          ) : (
                            flexRender(
                              header.column.columnDef.header,
                              header.getContext(),
                            )
                          )}
                          {header.column.getCanFilter() && (
                            <Popover.Root>
                              <Popover.Trigger asChild>
                                <button
                                  type="button"
                                  className={`column-filter ${filtered ? "is-filtered" : ""}`}
                                  aria-label={`Filter ${name}`}
                                >
                                  <Filter size={12} />
                                </button>
                              </Popover.Trigger>
                              <Popover.Portal>
                                <Popover.Content
                                  className="popover column-filter-popover"
                                  sideOffset={6}
                                  collisionPadding={12}
                                >
                                  <SearchField
                                    label={`Filter ${name}`}
                                    placeholder={`Filter ${name}`}
                                    value={String(
                                      header.column.getFilterValue() ?? "",
                                    )}
                                    onChange={(event) =>
                                      header.column.setFilterValue(
                                        event.target.value,
                                      )
                                    }
                                  />
                                  {name === "Status" && (
                                    <div className="filter-options">
                                      {Array.from(
                                        new Set(
                                          table
                                            .getCoreRowModel()
                                            .rows.map((row) =>
                                              String(
                                                row.getValue(header.column.id),
                                              ),
                                            ),
                                        ),
                                      ).map((value) => (
                                        <Button
                                          key={value}
                                          type="button"
                                          onClick={() =>
                                            header.column.setFilterValue(value)
                                          }
                                        >
                                          {value}
                                        </Button>
                                      ))}
                                    </div>
                                  )}
                                  <Button
                                    type="button"
                                    variant="ghost"
                                    onClick={() =>
                                      header.column.setFilterValue("")
                                    }
                                  >
                                    Clear filter
                                  </Button>
                                </Popover.Content>
                              </Popover.Portal>
                            </Popover.Root>
                          )}
                        </div>
                      )}
                    </th>
                  );
                })}
              </tr>
            ))}
          </thead>
          <tbody>
            {before > 0 && (
              <tr aria-hidden="true">
                <td
                  colSpan={columns.length}
                  style={{ height: before, padding: 0 }}
                />
              </tr>
            )}
            {visible.map((row) => {
              const disabled = isRowDisabled?.(row.original) ?? false;
              return (
                <tr
                  key={row.id}
                  tabIndex={onRow && !disabled ? 0 : undefined}
                  aria-disabled={disabled || undefined}
                  className={[
                    onRow && !disabled ? "clickable-row" : "",
                    rowClassName?.(row.original) ?? "",
                  ].join(" ")}
                  style={rowStyle?.(row.original)}
                  onClick={() => {
                    if (!disabled) onRow?.(row.original);
                  }}
                  onKeyDown={(event) => {
                    if (event.key === "Enter" && !disabled)
                      onRow?.(row.original);
                  }}
                >
                  {row.getVisibleCells().map((cell) => (
                    <td key={cell.id}>
                      {flexRender(
                        cell.column.columnDef.cell,
                        cell.getContext(),
                      )}
                    </td>
                  ))}
                </tr>
              );
            })}
            {after > 0 && (
              <tr aria-hidden="true">
                <td
                  colSpan={columns.length}
                  style={{ height: after, padding: 0 }}
                />
              </tr>
            )}
          </tbody>
        </table>
        {!rows.length && (
          <div className="table-empty">
            {data.length
              ? "No records match the current filters."
              : label === "Anchor Outcomes"
                ? "No checkpoint has completed yet."
                : (emptyMessage ?? `No ${label.toLowerCase()} recorded yet.`)}
          </div>
        )}
      </div>
      {pageSize && showPagination && (
        <Pagination
          label={label}
          count={table.getFilteredRowModel().rows.length}
          index={pageIndex}
          pages={pageCount}
          onChange={(index) => table.setPageIndex(index)}
        />
      )}
    </div>
  );
}
