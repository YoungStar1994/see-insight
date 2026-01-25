import { describe, it, expect, beforeEach, vi } from 'vitest';
import { setActivePinia, createPinia } from 'pinia';
import { useUserStore } from '@/stores/user';
import { useAppStore } from '@/stores/app';
import { useDecoderStore } from '@/stores/decoder';
import { useDojoStore } from '@/stores/dojo';
import { nextTick } from 'vue';

// Mock localStorage
const localStorageMock = (() => {
    let store = {};
    return {
        getItem: vi.fn(key => store[key] || null),
        setItem: vi.fn((key, value) => { store[key] = value.toString(); }),
        removeItem: vi.fn(key => { delete store[key]; }),
        clear: vi.fn(() => { store = {}; })
    };
})();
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

describe('Store Isolation Tests', () => {
    beforeEach(() => {
        setActivePinia(createPinia());
        localStorageMock.clear();
        vi.clearAllMocks();
        matchMediaListeners.length = 0;
        document.documentElement.className = '';
    });

    it('covers user store actions and errors', () => {
        // Test corrupted JSON
        localStorageMock.getItem.mockImplementation(k => k === 'user' ? '!!' : null);
        const store = useUserStore();
        expect(store.user).toBeNull();
        expect(localStorageMock.removeItem).toHaveBeenCalledWith('user');

        // Test normal lifecycle
        store.setUser({ id: 1, nickname: 'N' }, 'T');
        expect(store.token).toBe('T');
        store.logout();
        expect(store.user).toBeNull();
    });

    it('covers app store themes and watchers', async () => {
        const store = useAppStore();
        store.setTab('dojo');
        await nextTick();
        expect(localStorageMock.setItem).toHaveBeenCalledWith('see_insight_activeTab', 'dojo');

        store.setTheme('dark');
        await nextTick();
        expect(document.documentElement.classList.contains('dark')).toBe(true);

        // System theme logic
        localStorageMock.getItem.mockImplementation(k => k === 'see_insight_theme' ? 'system' : null);
        useAppStore(); // re-init
        const listener = matchMediaListeners[0];
        if (listener) {
            listener({ matches: true });
            expect(document.documentElement.classList.contains('dark')).toBe(true);
            listener({ matches: false });
            expect(document.documentElement.classList.contains('dark')).toBe(false);
        }
    });

    it('covers decoder and dojo basic ops', () => {
        localStorageMock.getItem.mockImplementation(() => null);
        const decoder = useDecoderStore();
        decoder.addToHistory({ originalContent: 'msg' });
        expect(decoder.history.length).toBe(1);
        decoder.clearHistory();
        expect(decoder.history.length).toBe(0);

        const dojo = useDojoStore();
        dojo.configureDojo({ opening: 'hi' });
        dojo.addMessage({ role: 'user', content: 'test' });
        dojo.exitDojo();
        expect(dojo.messages.length).toBe(0);
    });
});
