import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import LoginView from '@/features/auth/LoginView.vue';
import { useUserStore } from '@/stores/user';
import { useRouter, useRoute } from 'vue-router';
import { authService } from '@/services/auth';

vi.mock('vue-router', () => ({
  useRouter: vi.fn(),
  useRoute: vi.fn(),
}));

vi.mock('@/services/auth', () => ({
  authService: {
    getCaptcha: vi.fn(),
    sendCode: vi.fn(),
    login: vi.fn(),
    register: vi.fn(),
    refreshToken: vi.fn(),
    logout: vi.fn(),
    getCurrentUser: vi.fn(),
    loginByCode: vi.fn(),
    wechatLogin: vi.fn(),
    guestLogin: vi.fn(),
  },
}));

vi.mock('@/composables/useToast', () => ({
  useToast: () => ({
    success: vi.fn(),
    error: vi.fn(),
  }),
}));

const flushPromises = () => new Promise((resolve) => setTimeout(resolve, 0));

describe('LoginView.vue', () => {
  let wrapper;
  let userStore;
  let pushMock;

  beforeEach(() => {
    pushMock = vi.fn();
    useRouter.mockReturnValue({ push: pushMock });
    useRoute.mockReturnValue({ query: {} });
    vi.clearAllMocks();

    authService.getCaptcha.mockResolvedValue({
      data: { image: 'mock-img', key: 'mock-key' },
    });

    const pinia = createTestingPinia({
      createSpy: vi.fn,
    });

    wrapper = mount(LoginView, {
      global: {
        plugins: [pinia],
      },
    });

    userStore = useUserStore();
    userStore.setUser = vi.fn();
  });

  it('默认渲染登录模式', () => {
    expect(wrapper.find('h2').text()).toContain('Insight');
    expect(wrapper.find('input[type="tel"]').exists()).toBe(true);
    expect(wrapper.find('#password').exists()).toBe(true);
    expect(wrapper.text()).toContain('手机号登录');
    expect(wrapper.find('#username').exists()).toBe(false);
  });

  it('切换到注册模式后展示注册表单并拉取验证码', async () => {
    const registerTab = wrapper
      .findAll('button')
      .find((button) => button.text() === '注册');

    await registerTab.trigger('click');
    await wrapper.find('input[type="tel"]').setValue('13812345678');
    await flushPromises();

    expect(wrapper.find('#username').exists()).toBe(true);
    expect(wrapper.find('#confirmPassword').exists()).toBe(true);
    expect(authService.getCaptcha).toHaveBeenCalledWith(
      '13812345678',
      expect.stringContaining('dev-')
    );
  });

  it('登录成功后写入用户状态并跳转', async () => {
    authService.login.mockResolvedValue({
      data: {
        user: { id: 1, name: 'User', nickname: 'User' },
        accessToken: 'mock-token',
        refreshToken: 'mock-refresh-token',
      },
    });

    await wrapper.find('input[type="tel"]').setValue('13812345678');
    await wrapper.find('#password').setValue('12345678');
    await wrapper.find('#agreement').setValue(true);

    const submitButton = wrapper
      .findAll('button')
      .find((button) => button.text().includes('手机号登录'));

    await submitButton.trigger('click');
    await flushPromises();

    expect(authService.login).toHaveBeenCalledWith('13812345678', '12345678');
    expect(userStore.setUser).toHaveBeenCalledWith(
      { id: 1, name: 'User', nickname: 'User' },
      'mock-token',
      'mock-refresh-token'
    );
    expect(pushMock).toHaveBeenCalledWith('/');
  });

  it('注册成功后写入用户状态并跳转', async () => {
    authService.register.mockResolvedValue({
      data: {
        user: { id: 2, name: 'Tester', nickname: 'Tester' },
        accessToken: 'register-token',
        refreshToken: 'register-refresh-token',
      },
    });

    const registerTab = wrapper
      .findAll('button')
      .find((button) => button.text() === '注册');
    await registerTab.trigger('click');

    await wrapper.find('input[type="tel"]').setValue('13812345678');
    await flushPromises();
    await wrapper.find('#username').setValue('Tester');
    await wrapper.find('#password').setValue('12345678');
    await wrapper.find('#confirmPassword').setValue('12345678');
    await wrapper.find('#captcha').setValue('1234');
    await wrapper.find('#code').setValue('654321');
    await wrapper.find('#agreement').setValue(true);

    const submitButton = wrapper
      .findAll('button')
      .find((button) => button.text().includes('创建账户'));

    await submitButton.trigger('click');
    await flushPromises();

    expect(authService.register).toHaveBeenCalledWith(
      '13812345678',
      '654321',
      '12345678',
      'Tester'
    );
    expect(userStore.setUser).toHaveBeenCalledWith(
      { id: 2, name: 'Tester', nickname: 'Tester' },
      'register-token',
      'register-refresh-token'
    );
    expect(pushMock).toHaveBeenCalledWith('/');
  });
});
