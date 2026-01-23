import { clsx } from "clsx";
import { twMerge } from "tailwind-merge";

/**
 * Combines multiple class names into a single string, efficiently merging Tailwind CSS classes.
 * 
 * @param  {...any} inputs - The class names to combine. Can be strings, objects, or arrays.
 * @returns {string} The combined class string with resolved Tailwind conflicts.
 */
export function cn(...inputs) {
    return twMerge(clsx(inputs));
}
