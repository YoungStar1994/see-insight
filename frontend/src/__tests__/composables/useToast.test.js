import { describe, it, expect, vi, beforeEach } from 'vitest';
import { useToast } from '@/composables/useToast';

describe('useToast.js', () => {
    beforeEach(() => {
        vi.useFakeTimers();
        const { toasts } = useToast();
        toasts.value = []; // Reset shared state
    });

    it('adds and removes toasts correctly', () => {
        const { addToast, toasts, removeToast } = useToast();
        addToast('Test message', 'info', 0); // 0 duration means no auto-remove
        expect(toasts.value.length).toBe(1);
        expect(toasts.value[0].message).toBe('Test message');

        const id = toasts.value[0].id;
        removeToast(id);
        expect(toasts.value.length).toBe(0);
    });

    it('auto-removes toast after duration', () => {
        const { addToast, toasts } = useToast();
        addToast('Auto remove', 'success', 1000);
        expect(toasts.value.length).toBe(1);

        vi.advanceTimersByTime(1000);
        expect(toasts.value.length).toBe(0);
    });

    it('shortcut methods work correctly', () => {
        const { success, error, info, warning, toasts } = useToast();
        success('Success');
        error('Error');
        info('Info');
        warning('Warning');
        expect(toasts.value.length).toBe(4);
        expect(toasts.value[0].type).toBe('success');
        expect(toasts.value[1].type).toBe('error');
        expect(toasts.value[2].type).toBe('info');
        expect(toasts.value[3].type).toBe('warning');
    });
});
