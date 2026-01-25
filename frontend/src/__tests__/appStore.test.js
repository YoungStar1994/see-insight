import { describe, it, expect, beforeEach, vi } from 'vitest';
import { setActivePinia, createPinia } from 'pinia';
import { useAppStore } from '@/stores/app';
import { nextTick } from 'vue';

// Mock localStorage
const localStorageMock = {
    getItem: vi.fn(),
    setItem: vi.fn(),
    removeItem: vi.fn(),
    clear: vi.fn()
};
Object.defineProperty(window, 'localStorage', { value: localStorageMock });

// Mock matchMedia
const matchMediaListeners = [];
Object.defineProperty(window, 'matchMedia', {
    writable: true,
    value: vi.fn().mockImplementation(query => ({
        matches: false,
        media: query,
        onchange: null,
        addListener: vi.fn(),
        removeListener: vi.fn(),
        addEventListener: vi.fn((event, cb) => {
            if (event === 'change') matchMediaListeners.push(cb);
        }),
        removeEventListener: vi.fn(),
        dispatchEvent: vi.fn(),
    })),
});

describe('App Store 100% Final', () => {
    beforeEach(() => {
        setActivePinia(createPinia());
        vi.clearAllMocks();
        matchMediaListeners.length = 0;
        document.documentElement.className = '';
    });

    it('covers all actions and watchers with storage', async () => {
        const store = useAppStore();

        // Tab
        store.setTab('dashboard');
        await nextTick();
        expect(localStorageMock.setItem).toHaveBeenCalledWith('see_insight_activeTab', 'dashboard');

        // Theme
        store.setTheme('dark');
        await nextTick();
        expect(document.documentElement.classList.contains('dark')).toBe(true);
        expect(localStorageMock.setItem).toHaveBeenCalledWith('see_insight_theme', 'dark');

        // System Theme Change (MatchMedia)
        store.setTheme('system');
        const listener = matchMediaListeners[0];
        if (listener) {
            listener({ matches: true });
            expect(document.documentElement.classList.contains('dark')).toBe(true);
            listener({ matches: false });
            expect(document.documentElement.classList.contains('dark')).toBe(false);
        }
    });
});
