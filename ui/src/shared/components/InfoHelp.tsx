import * as Popover from "@radix-ui/react-popover";
import { Info } from "lucide-react";

/** Consistent click/tap/keyboard help for chart rules and numerical parameters. */
export function InfoHelp({
  label,
  children,
}: {
  label: string;
  children: string;
}) {
  return (
    <Popover.Root>
      <Popover.Trigger asChild>
        <button type="button" className="info-help" aria-label={label}>
          <Info size={16} />
        </button>
      </Popover.Trigger>
      <Popover.Portal>
        <Popover.Content
          className="popover info-content"
          sideOffset={6}
          collisionPadding={12}
        >
          {children}
        </Popover.Content>
      </Popover.Portal>
    </Popover.Root>
  );
}
