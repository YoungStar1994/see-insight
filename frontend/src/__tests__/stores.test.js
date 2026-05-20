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
    getItem: vi.fn((key) => store[key] || null),
    setItem: vi.fn((key, value) => {
      store[key] = value.toString();
    }),
    removeItem: vi.fn((key) => {
      delete store[key];
    }),
    clear: vi.fn(() => {
      store = {};
    }),
  };
})();
Object.defineProperty(window, 'localStorage', { value: localStorageMock });

// Mock matchMedia
const matchMediaListeners = [];
Object.defineProperty(window, 'matchMedia', {
  writable: true,
  value: vi.fn().mockImplementation((query) => ({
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
    localStorageMock.getItem.mockImplementation((k) =>
      k === 'user' ? '!!' : null
    );
    const store = useUserStore();
    expect(store.user).toBeNull();
    expect(localStorageMock.removeItem).toHaveBeenCalledWith('user');

    // Test normal lifecycle
    store.setUser({ id: 1, nickname: 'N', name: 'ActualName' }, 'T', 'R');
    expect(store.token).toBe('T');
    expect(store.refreshToken).toBe('R');
    expect(store.user.nickname).toBe('N');
    expect(store.user.name).toBe('ActualName');

    // Test setUser fallback to default name and nickname when missing
    store.setUser({ id: 2 }, null, null);
    expect(store.token).toBeNull();
    expect(store.refreshToken).toBeNull();
    expect(store.user.nickname).toBe('用户');
    expect(store.user.name).toBe('用户');
    expect(localStorageMock.removeItem).toHaveBeenCalledWith('token');
    expect(localStorageMock.removeItem).toHaveBeenCalledWith('refreshToken');

    // Test normalizeUser with null
    store.setUser(null, null, null);
    expect(store.user).toBeNull();
    expect(localStorageMock.removeItem).toHaveBeenCalledWith('user');

    // Test updateAccessToken
    store.updateAccessToken('new_access_token');
    expect(store.token).toBe('new_access_token');
    expect(store.isAuthenticated).toBe(true);

    store.updateAccessToken(null);
    expect(store.token).toBeNull();
    expect(store.isAuthenticated).toBe(false);

    // Test logout
    store.logout();
    expect(store.user).toBeNull();
  });

  it('covers user store when localStorage is unsupported', () => {
    const originalSetItem = window.localStorage.setItem;
    const originalRemoveItem = window.localStorage.removeItem;
    
    window.localStorage.setItem = undefined;
    window.localStorage.removeItem = undefined;

    const store = useUserStore();
    store.setUser({ id: 1 }, 'token_without_localstorage');
    store.updateAccessToken('new_token');
    store.logout();

    window.localStorage.setItem = originalSetItem;
    window.localStorage.removeItem = originalRemoveItem;
  });

  it('covers app store themes and watchers', async () => {
    const store = useAppStore();
    store.setTab('dojo');
    await nextTick();
    expect(localStorageMock.setItem).toHaveBeenCalledWith(
      'see_insight_activeTab',
      'dojo'
    );
  });

  it('covers decoder and dojo basic ops', () => {
    localStorageMock.getItem.mockImplementation(() => null);
    const decoder = useDecoderStore();
    decoder.addToHistory({ originalContent: 'msg' });
    expect(decoder.history.length).toBe(1);

    // Test setHistory
    decoder.setHistory([{ id: 1, content: 'custom' }]);
    expect(decoder.history.length).toBe(1);
    expect(decoder.history[0].content).toBe('custom');

    // Test clearResult, setError, setAnalyzing
    decoder.clearResult();
    expect(decoder.currentResult).toBeNull();

    decoder.setAnalyzing(true);
    expect(decoder.isAnalyzing).toBe(true);

    decoder.setError('some error');
    expect(decoder.error).toBe('some error');

    decoder.clearHistory();
    expect(decoder.history.length).toBe(0);

    const dojo = useDojoStore();
    dojo.configureDojo({ opening: 'hi' });
    dojo.addMessage({ role: 'user', content: 'test' });
    dojo.exitDojo();
    expect(dojo.messages.length).toBe(0);
  });
});
