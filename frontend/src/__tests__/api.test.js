import { describe, it, expect, vi, beforeEach } from 'vitest';
import api from '@/services/axiosInstance';
import { analyzeApi, dojoApi, healthApi } from '@/services/api';

vi.mock('@/services/axiosInstance', () => ({
    default: {
        get: vi.fn(),
        post: vi.fn(),
        put: vi.fn(),
        delete: vi.fn()
    }
}));

describe('API Services', () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    describe('analyzeApi', () => {
        it('calls /analyze and returns data', async () => {
            api.post.mockResolvedValue({ data: { data: { result: 'success' } } });
            const res = await analyzeApi.analyze('hello');
            expect(api.post).toHaveBeenCalledWith('/analyze', { content: 'hello' });
            expect(res).toEqual({ result: 'success' });
        });

        it('handles nullish response', async () => {
            api.post.mockResolvedValue({ data: null });
            const res = await analyzeApi.analyze('test');
            expect(res).toBeUndefined();
        });
    });

    describe('dojoApi', () => {
        it('calls /dojo/config', async () => {
            api.get.mockResolvedValue({ data: { data: 'config' } });
            const res = await dojoApi.getConfig();
            expect(res).toBe('config');
        });

        it('handles nullish config response', async () => {
            api.get.mockResolvedValue({});
            const res = await dojoApi.getConfig();
            expect(res).toBeUndefined();
        });

        it('calls /dojo/chat', async () => {
            api.post.mockResolvedValue({ data: { data: 'reply' } });
            const res = await dojoApi.sendMessage([], { characterId: 'c1' });
            expect(res).toBe('reply');
        });

        it('handles nullish chat response', async () => {
            api.post.mockResolvedValue({ data: {} });
            const res = await dojoApi.sendMessage([], {});
            expect(res).toBeUndefined();
        });
    });

    describe('healthApi', () => {
        it('calls /health', async () => {
            api.get.mockResolvedValue({ data: 'ok' });
            const res = await healthApi.check();
            expect(res).toBe('ok');
        });
    });
});
