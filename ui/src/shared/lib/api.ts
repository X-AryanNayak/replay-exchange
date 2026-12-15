/** Fetch a same-origin API resource, preserving actionable server problem details.
 * @param path REST resource.
 * @param init Fetch options; FormData is sent without overriding its multipart boundary.
 * @returns Parsed JSON or undefined for an empty response.
 * @throws Error on transport or non-success HTTP responses.
 */
export async function request<T>(
  path: string,
  init: RequestInit = {},
): Promise<T> {
  const response = await fetch(path, {
    ...init,
    headers: {
      ...(init.body && !(init.body instanceof FormData)
        ? { "Content-Type": "application/json" }
        : {}),
      ...init.headers,
    },
  });
  const text = await response.text();
  let data: unknown;
  try {
    data = text ? JSON.parse(text) : undefined;
  } catch {
    data = undefined;
  }
  if (!response.ok)
    throw new Error(
      (data as { detail?: string; message?: string })?.detail ??
        (data as { message?: string })?.message ??
        `Service returned ${response.status}. Check that the backend is running.`,
    );
  return data as T;
}
/** Submit an explicit user action as JSON. @returns The server's accepted result. */
export function post<T>(path: string, body?: unknown) {
  return request<T>(path, {
    method: "POST",
    body: body === undefined ? undefined : JSON.stringify(body),
  });
}
/** Download a genuine server workbook; errors remain in the UI instead of opening a broken tab. */
export async function downloadReport() {
  const response = await fetch("/api/export.xlsx");
  if (!response.ok)
    throw new Error(
      "Report could not be downloaded. Check run status and try again.",
    );
  const url = URL.createObjectURL(await response.blob());
  const link = document.createElement("a");
  link.href = url;
  link.download = "replay-exchange-report.xlsx";
  link.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}
