import { describe, it, expect, vi, beforeEach } from 'vitest';
import { analyzeApi, dojoApi, healthApi } from '../services/api';
import api from '../services/axiosInstance';

// Mock the axios instance
vi.mock('../services/axiosInstance', () => ({
    default: {
        post: vi.fn(),
        get: vi.fn()
    }
}));

describe('api.js', () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    describe('analyzeApi.analyze', () => {
        it('calls /analyze with content and returns data', async () => {
            const mockResponse = { data: { data: { powerBalance: {} } } };
            api.post.mockResolvedValue(mockResponse);

            const result = await analyzeApi.analyze('some text');

            expect(api.post).toHaveBeenCalledWith('/analyze', { content: 'some text' });
            expect(result).toEqual(mockResponse.data.data);
        });

        it('propagates errors', async () => {
            const error = new Error('Network Error');
            api.post.mockRejectedValue(error);
            await expect(analyzeApi.analyze('text')).rejects.toThrow('Network Error');
        });
    });

    describe('dojoApi.sendMessage', () => {
        it('calls /dojo/chat with messages and returns data', async () => {
            const mockMessages = [{ role: 'user', content: 'hi' }];
            const mockResponse = { data: { data: { reply: 'hello' } } };
            api.post.mockResolvedValue(mockResponse);

            const result = await dojoApi.sendMessage(mockMessages);

            expect(api.post).toHaveBeenCalledWith('/dojo/chat', { messages: mockMessages });
            expect(result).toEqual(mockResponse.data.data);
        });
    });

    describe('healthApi.check', () => {
        it('calls /health and returns data', async () => {
            const mockResponse = { data: { status: 'ok' } };
            api.get.mockResolvedValue(mockResponse);

            const result = await healthApi.check();

            expect(api.get).toHaveBeenCalledWith('/health');
            expect(result).toEqual(mockResponse.data);
        });
    });
});
