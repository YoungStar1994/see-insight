import { describe, it, expect } from 'vitest';
import { cn } from '../utils/cn';

describe('cn utility', () => {
    it('merges class names correctly', () => {
        expect(cn('class1', 'class2')).toBe('class1 class2');
    });

    it('handles conditional classes', () => {
        expect(cn('class1', true && 'class2', false && 'class3')).toBe('class1 class2');
    });

    it('merges tailwind classes correctly', () => {
        expect(cn('p-4', 'p-2')).toBe('p-2'); // tailwind-merge should resolve this to p-2
        expect(cn('text-red-500', 'text-blue-500')).toBe('text-blue-500');
    });

    it('handles objects', () => {
        expect(cn({ 'class1': true, 'class2': false })).toBe('class1');
    });

    it('handles arrays', () => {
        expect(cn(['class1', 'class2'])).toBe('class1 class2');
    });
});
