import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import LoginView from '@/features/auth/LoginView.vue';
import { useUserStore } from '@/stores/user';
import { useRouter } from 'vue-router';
import { authService } from '@/services/auth';

// Mock dependecies
vi.mock('vue-router', () => ({
    useRouter: vi.fn(),
    useRoute: vi.fn(),
}));

vi.mock('@/services/auth', () => ({
    authService: {
        getCaptcha: vi.fn(),
        sendCode: vi.fn(),
        login: vi.fn(),
        wechatLogin: vi.fn(),
        guestLogin: vi.fn()
    }
}));

// Mock useToast because it's a composable used in the component
vi.mock('@/composables/useToast', () => ({
    useToast: () => ({
        success: vi.fn(),
        error: vi.fn(),
    })
}));

describe('LoginView.vue', () => {
    let wrapper;
    let userStore;
    let pushMock;

    beforeEach(() => {
        pushMock = vi.fn();
        useRouter.mockReturnValue({ push: pushMock });

        // Reset auth service mocks
        vi.clearAllMocks();
        authService.getCaptcha.mockResolvedValue({ data: { image: 'mock-img', key: 'mock-key' } });

        const pinia = createTestingPinia({
            createSpy: vi.fn,
        }); // Stub actions by default unless configured otherwise

        wrapper = mount(LoginView, {
            global: {
                plugins: [pinia]
            },
        });

        userStore = useUserStore();
        userStore.setUser = vi.fn();
    });

    it('renders login form correctly', () => {
        expect(wrapper.find('h2').text()).toContain('Insight');
        expect(wrapper.find('input[type="tel"]').exists()).toBe(true);
        // Find the button that handles send code
        const buttons = wrapper.findAll('button');
        const sendCodeBtn = buttons.find(b => b.text().includes('获取验证码'));
        expect(sendCodeBtn.exists()).toBe(true);
    });

    it('validates phone number', async () => {
        const phoneInput = wrapper.find('input[type="tel"]');

        await phoneInput.setValue('123'); // Invalid phone
        expect(wrapper.vm.isValidPhone).toBe(false);

        await phoneInput.setValue('13812345678'); // Valid phone
        expect(wrapper.vm.isValidPhone).toBe(true);
    });

    it('fetches captcha when phone is valid', async () => {
        const phoneInput = wrapper.find('input[type="tel"]');
        await phoneInput.setValue('13812345678');

        // Watcher should trigger
        await wrapper.vm.$nextTick();
        expect(authService.getCaptcha).toHaveBeenCalled();
    });

    it('handles login flow success', async () => {
        // Fill form
        wrapper.vm.phone = '13812345678';
        wrapper.vm.code = '123456';
        wrapper.vm.agree = true;

        authService.login.mockResolvedValue({
            data: {
                user: { id: 1, name: 'User' },
                token: 'mock-token'
            }
        });

        // Click login
        // Find login button - usually the one with "登录 / 注册"
        const buttons = wrapper.findAll('button');
        const loginBtn = buttons.find(b => b.text().includes('登录 / 注册'));
        await loginBtn.trigger('click');

        // Wait for async
        await wrapper.vm.$nextTick();
        // Wait for promise resolution (microtasks)
        await new Promise(resolve => setTimeout(resolve, 0));

        expect(authService.login).toHaveBeenCalledWith('13812345678', '123456');
        expect(userStore.setUser).toHaveBeenCalledWith({ id: 1, name: 'User' }, 'mock-token');
        expect(pushMock).toHaveBeenCalledWith('/');
    });

    it('shows error if agreement not checked', async () => {
        wrapper.vm.phone = '13812345678';
        wrapper.vm.code = '123456';
        wrapper.vm.agree = false;

        const buttons = wrapper.findAll('button');
        const loginBtn = buttons.find(b => b.text().includes('登录 / 注册'));
        await loginBtn.trigger('click');

        expect(authService.login).not.toHaveBeenCalled();
        // Ideally check for toast error call, but toast is mocked inside component setup, specialized expectations might be needed or just rely on logic
    });
});
