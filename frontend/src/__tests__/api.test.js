import { describe, it, expect, vi, beforeEach } from 'vitest';
import api from '@/services/axiosInstance';
import { analyzeApi, dojoApi, healthApi } from '@/services/api';

vi.mock('@/services/axiosInstance', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
  },
}));

describe('API Services', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  describe('analyzeApi', () => {
    it('calls /insight/analyze and returns data', async () => {
      api.post.mockResolvedValue({
        data: {
          code: '200',
          data: { result: { atmosphere: 'sunny' } },
          message: 'success',
        },
      });
      const res = await analyzeApi.analyze('hello', '情侣关系');
      expect(api.post).toHaveBeenCalledWith('/insight/analyze', {
        content: 'hello',
        relationship: '情侣关系',
      });
      expect(res).toEqual({ result: { atmosphere: 'sunny' } });
    });

    it('uses default relationship when not provided', async () => {
      api.post.mockResolvedValue({
        data: { code: '200', data: { result: {} }, message: 'success' },
      });
      await analyzeApi.analyze('hello');
      expect(api.post).toHaveBeenCalledWith('/insight/analyze', {
        content: 'hello',
        relationship: '一般人际关系',
      });
    });

    it('throws error on non-200 code', async () => {
      api.post.mockResolvedValue({
        data: { code: '400', message: '内容不能为空' },
      });
      await expect(analyzeApi.analyze('')).rejects.toThrow('内容不能为空');
    });
  });

  describe('dojoApi', () => {
    it('calls /insight/dojo/config', async () => {
      api.get.mockResolvedValue({
        data: {
          code: '200',
          data: { characters: {}, scenarios: {} },
          message: 'success',
        },
      });
      const res = await dojoApi.getConfig();
      expect(api.get).toHaveBeenCalledWith('/insight/dojo/config');
      expect(res).toEqual({ characters: {}, scenarios: {} });
    });

    it('throws error on config fetch failure', async () => {
      api.get.mockResolvedValue({
        data: { code: '500', message: '获取配置失败' },
      });
      await expect(dojoApi.getConfig()).rejects.toThrow('获取配置失败');
    });

    it('calls /insight/dojo/chat with messages and config', async () => {
      api.post.mockResolvedValue({
        data: {
          code: '200',
          data: { reply: '哼', feedback: { score: 50 } },
          message: 'success',
        },
      });
      const messages = [{ role: 'user', content: 'hello' }];
      const res = await dojoApi.sendMessage(messages, {
        characterId: 'controller',
      });
      expect(api.post).toHaveBeenCalledWith('/insight/dojo/chat', {
        messages,
        characterId: 'controller',
        scenarioId: undefined,
      });
      expect(res).toEqual({ reply: '哼', feedback: { score: 50 } });
    });

    it('throws error on chat failure', async () => {
      api.post.mockResolvedValue({
        data: { code: '500', message: '对话失败' },
      });
      await expect(dojoApi.sendMessage([], {})).rejects.toThrow('对话失败');
    });
  });

  describe('healthApi', () => {
    it('calls /insight/health', async () => {
      api.get.mockResolvedValue({
        data: {
          code: '200',
          data: { status: 'ok', service: 'insight-java' },
          message: 'success',
        },
      });
      const res = await healthApi.check();
      expect(api.get).toHaveBeenCalledWith('/insight/health');
      expect(res).toEqual({ status: 'ok', service: 'insight-java' });
    });

    it('throws error on health check failure', async () => {
      api.get.mockResolvedValue({
        data: { code: '500', message: '服务不可用' },
      });
      await expect(healthApi.check()).rejects.toThrow('服务不可用');
    });
  });
});
