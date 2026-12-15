import { expect, it } from "vitest";
import { orderStatus, readableError } from "./orderLabels";
it("explains price-band rejections using the rejecting validator", () => {
  expect(
    readableError("Exchange rejected the request: reason 3", [
      { reason: 3, responsibility: "PriceBandValidator" },
    ]),
  ).toBe(
    "Exchange rejected the request: Order price or trigger price is outside the allowed price band",
  );
  expect(orderStatus("1")).toBe("Partially Filled");
  expect(orderStatus("2")).toBe("Filled");
});
