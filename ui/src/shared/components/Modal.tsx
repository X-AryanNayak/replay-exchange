import { DialogActions } from "./DialogActions";
import type { ReactNode } from "react";
import * as Dialog from "@radix-ui/react-dialog";
import { X } from "lucide-react";
import { Button, cn } from "./ui";

/** Focus-managed modal shell; callers supply domain content and actions rather than duplicate dialog chrome. */
export function Modal({
  isOpen,
  onOpenChange,
  title,
  description,
  closeLabel = "Close dialog",
  children,
  actions,
  className,
}: {
  isOpen: boolean;
  onOpenChange: (isOpen: boolean) => void;
  title: string;
  description: ReactNode;
  closeLabel?: string;
  children?: ReactNode;
  actions?: ReactNode;
  className?: string;
}) {
  return (
    <Dialog.Root open={isOpen} onOpenChange={onOpenChange}>
      <Dialog.Portal>
        <Dialog.Overlay className="dialog-overlay" />
        <Dialog.Content className={cn("modal", className)}>
          <Dialog.Title>{title}</Dialog.Title>
          <Dialog.Description className="modal-description">
            {description}
          </Dialog.Description>
          <Dialog.Close asChild>
            <Button
              type="button"
              variant="ghost"
              className="modal-close icon-button"
              aria-label={closeLabel}
              title={closeLabel}
            >
              <X size={18} />
            </Button>
          </Dialog.Close>
          {children}
          {actions && <DialogActions>{actions}</DialogActions>}
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  );
}
