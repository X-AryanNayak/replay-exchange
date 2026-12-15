import { forwardRef, type ComponentPropsWithoutRef } from "react";
import * as Tooltip from "@radix-ui/react-tooltip";
import { Button, cn } from "./ui";

/** Icon-only action with a required accessible name and a collision-aware hover/focus tooltip.
 * Forwards its ref so Radix dialog and popover triggers retain focus restoration.
 */
export const IconButton = forwardRef<
  HTMLButtonElement,
  ComponentPropsWithoutRef<typeof Button> & { label: string }
>(({ label, className, children, ...props }, ref) => (
  <Tooltip.Provider delayDuration={350}>
    <Tooltip.Root>
      <Tooltip.Trigger asChild>
        <Button
          type="button"
          {...props}
          ref={ref}
          aria-label={label}
          className={cn("icon-button", className)}
        >
          {children}
        </Button>
      </Tooltip.Trigger>
      <Tooltip.Portal>
        <Tooltip.Content
          className="control-tooltip"
          sideOffset={6}
          collisionPadding={12}
        >
          {label}
          <Tooltip.Arrow />
        </Tooltip.Content>
      </Tooltip.Portal>
    </Tooltip.Root>
  </Tooltip.Provider>
));
IconButton.displayName = "IconButton";
