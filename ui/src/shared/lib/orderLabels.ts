/** Human-readable labels retain unknown codes rather than inventing an explanation. */
export function orderStatus(code?: string): string {
  return (
    (
      {
        "0": "New",
        "1": "Partially Filled",
        "2": "Filled",
        "3": "Done for Day",
        "4": "Canceled",
        "5": "Replaced",
        "6": "Pending Cancel",
        "7": "Stopped",
        "8": "Rejected",
        "9": "Suspended",
        A: "Pending New",
        B: "Calculated",
        C: "Expired",
        D: "Accepted for Bidding",
        E: "Pending Replace",
      } as Record<string, string>
    )[code ?? ""] ??
    (code ? `Unknown Status (${code})` : "Cancel / Replace Rejected")
  );
}
/** Engine reason codes are distinct from FIX cancel-rejection codes. */
export function engineReason(code: number, responsibility = ""): string {
  if (code === 3 && responsibility.includes("PriceBand"))
    return "Order price or trigger price is outside the allowed price band";
  if (code === 3 && responsibility.includes("LotAndTick"))
    return "Quantity exceeds the limit, or price does not match the instrument tick size";
  return (
    (
      {
        1: "Unknown instrument",
        2: "Exchange is closed",
        3: "Order exceeds an exchange limit",
        4: "Too late to change the order",
        5: "Order was not found",
        6: "Duplicate order identity",
        8: "Unsupported order instruction",
        11: "Invalid or inconsistent order fields",
        13: "Incorrect quantity",
        15: "Unsupported FIX version",
        99: "Exchange could not accept this request",
      } as Record<number, string>
    )[code] ?? `Unrecognized exchange rejection (${code})`
  );
}
/** Replace numeric rejection reasons with explanations from the verification steps. */
export function readableError(
  message: string,
  steps: { reason: number; responsibility: string }[] = [],
): string {
  return message.replace(/reason (\d+)/gi, (_, value) => {
    const code = Number(value);
    return engineReason(
      code,
      steps.find((step) => step.reason === code)?.responsibility,
    );
  });
}
