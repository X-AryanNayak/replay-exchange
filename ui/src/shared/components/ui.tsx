import { DialogActions } from "./DialogActions";
import {
  useState,
  forwardRef,
  type ButtonHTMLAttributes,
  type ReactNode,
} from "react";
import * as Dialog from "@radix-ui/react-dialog";
import * as AlertDialog from "@radix-ui/react-alert-dialog";
import * as ToggleGroup from "@radix-ui/react-toggle-group";
import { cva } from "class-variance-authority";
import { clsx, type ClassValue } from "clsx";
import { twMerge } from "tailwind-merge";
import { X, LoaderCircle, Inbox } from "lucide-react";
/** Merge shadcn-style variant classes without conflicting Tailwind utilities. */
export const cn = (...values: ClassValue[]) => twMerge(clsx(values));
const buttonVariants = cva("button", {
  variants: {
    variant: {
      primary: "button-primary",
      secondary: "button-secondary",
      ghost: "button-ghost",
      danger: "button-danger",
    },
  },
  defaultVariants: { variant: "secondary" },
});
/** Shared 44px button primitive; loading retains its label and width to avoid layout movement. */
export const Button = forwardRef<
  HTMLButtonElement,
  ButtonHTMLAttributes<HTMLButtonElement> & {
    variant?: "primary" | "secondary" | "ghost" | "danger";
    isLoading?: boolean;
  }
>(({ className, variant, isLoading, children, disabled, ...props }, ref) => (
  <button
    ref={ref}
    className={cn(buttonVariants({ variant }), className)}
    disabled={disabled || isLoading}
    {...props}
  >
    {isLoading && <LoaderCircle size={16} className="spin" />}
    {children}
  </button>
));
Button.displayName = "Button";
/** Accessible single-choice segmented control, reused for intervals and view-only toggles. */
export function Segmented({
  value,
  onChange,
  options,
  label,
}: {
  value: string;
  onChange: (value: string) => void;
  options: string[];
  label: string;
}) {
  return (
    <ToggleGroup.Root
      type="single"
      className="segmented"
      value={value}
      onValueChange={(next) => next && onChange(next)}
      aria-label={label}
    >
      {options.map((option) => (
        <ToggleGroup.Item key={option} value={option}>
          {option}
        </ToggleGroup.Item>
      ))}
    </ToggleGroup.Root>
  );
}
/** Labelled form field keeps units/help with the control rather than relying on placeholders. */
export function Field({
  label,
  hint,
  children,
}: {
  label: string;
  hint?: string;
  children: ReactNode;
}) {
  return (
    <label className="field">
      <span>{label}</span>
      {children}
      {hint && <small>{hint}</small>}
    </label>
  );
}
/** Passive state indicator never implies connectivity merely because configuration exists. */
export function Badge({
  children,
  tone = "neutral",
}: {
  children: ReactNode;
  tone?: "green" | "red" | "amber" | "blue" | "neutral";
}) {
  return <span className={`badge badge-${tone}`}>{children}</span>;
}
/** Local failures can be cleared by their owner. Persistent service failures stay effective while hidden. */
type ErrorNoticeProps = { message: string | null; onDismiss?: () => void };
export function ErrorNotice({ message, onDismiss }: ErrorNoticeProps) {
  return message ? (
    <VisibleError key={message} message={message} onDismiss={onDismiss} />
  ) : null;
}
function VisibleError({ message, onDismiss }: ErrorNoticeProps) {
  const [hidden, setHidden] = useState(false);
  if (hidden) return null;
  return (
    <div role="alert" className="error-notice">
      <span>{message}</span>
      <button
        type="button"
        aria-label="Dismiss error"
        onClick={() => {
          setHidden(true);
          onDismiss?.();
        }}
      >
        &times;
      </button>
    </div>
  );
}
/** Explain a genuinely empty view instead of fabricating market or execution data. */
export function EmptyState({
  title,
  description,
  children,
}: {
  title: string;
  description: string;
  children?: ReactNode;
}) {
  return (
    <div className="empty-state">
      <div className="empty-icon">
        <Inbox size={25} />
      </div>
      <h3>{title}</h3>
      <p>{description}</p>
      {children}
    </div>
  );
}
/** Focus-trapped right drawer preserves the instrument table context while editing metadata. */
export function Sheet({
  isOpen,
  onOpenChange,
  title,
  description,
  children,
}: {
  isOpen: boolean;
  onOpenChange: (open: boolean) => void;
  title: string;
  description: string;
  children: ReactNode;
}) {
  return (
    <Dialog.Root open={isOpen} onOpenChange={onOpenChange}>
      <Dialog.Portal>
        <Dialog.Overlay className="dialog-overlay" />
        <Dialog.Content className="sheet">
          <div className="panel-heading">
            <Dialog.Title>{title}</Dialog.Title>
            <Dialog.Close asChild>
              <Button variant="ghost" aria-label="Close panel">
                <X size={18} />
              </Button>
            </Dialog.Close>
          </div>
          <Dialog.Description className="muted">
            {description}
          </Dialog.Description>
          {children}
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  );
}
/** Confirm long-running market events with a keyboard-safe Radix alert dialog. */
export function ConfirmEvent({
  isOpen,
  onOpenChange,
  title,
  description,
  onConfirm,
  isBusy,
}: {
  isOpen: boolean;
  onOpenChange: (open: boolean) => void;
  title: string;
  description: string;
  onConfirm: () => void;
  isBusy: boolean;
}) {
  return (
    <AlertDialog.Root open={isOpen} onOpenChange={onOpenChange}>
      <AlertDialog.Portal>
        <AlertDialog.Overlay className="dialog-overlay" />
        <AlertDialog.Content className="modal">
          <AlertDialog.Title>{title}</AlertDialog.Title>
          <AlertDialog.Description>{description}</AlertDialog.Description>
          <AlertDialog.Cancel asChild>
            <Button
              className="modal-close icon-button"
              variant="ghost"
              aria-label="Close Confirmation"
              disabled={isBusy}
            >
              <X size={18} />
            </Button>
          </AlertDialog.Cancel>
          <DialogActions>
            <AlertDialog.Cancel asChild>
              <Button disabled={isBusy}>Cancel</Button>
            </AlertDialog.Cancel>
            <Button variant="primary" isLoading={isBusy} onClick={onConfirm}>
              {title.replace(/^Trigger /, "").replace(/\?$/, "")}
            </Button>
          </DialogActions>
        </AlertDialog.Content>
      </AlertDialog.Portal>
    </AlertDialog.Root>
  );
}
