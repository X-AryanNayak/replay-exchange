import {
  forwardRef,
  type InputHTMLAttributes,
  type HTMLAttributes,
} from "react";
import { Search } from "lucide-react";
import { cn } from "./ui";

/** Shared search chrome also accepts specialized inputs such as cmdk without changing their behavior. */
export const SearchFrame = forwardRef<
  HTMLDivElement,
  HTMLAttributes<HTMLDivElement>
>(({ children, className, ...props }, ref) => (
  <div {...props} ref={ref} className={cn("search-field", className)}>
    <Search size={16} aria-hidden="true" />
    {children}
  </div>
));
SearchFrame.displayName = "SearchFrame";

/** Labelled search input with one calm focus boundary around the icon and control. */
export const SearchField = forwardRef<
  HTMLInputElement,
  InputHTMLAttributes<HTMLInputElement> & {
    label: string;
    containerClassName?: string;
  }
>(({ label, containerClassName, ...props }, ref) => (
  <SearchFrame className={containerClassName}>
    <input type="search" {...props} ref={ref} aria-label={label} />
  </SearchFrame>
));
SearchField.displayName = "SearchField";
