import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import ProfileView from '@/features/profile/ProfileView.vue';
import { useUserStore } from '@/stores/user';
import { useRouter } from 'vue-router';

// Mock vue-router
vi.mock('vue-router', () => ({
    useRouter: vi.fn(),
    useRoute: vi.fn(),
}));

describe('ProfileView.vue', () => {
    let wrapper;
    let userStore;
    let pushMock;

    beforeEach(() => {
        pushMock = vi.fn();
        useRouter.mockReturnValue({ push: pushMock });

        const pinia = createTestingPinia({
            createSpy: vi.fn,
            stubActions: false, // Don't stub actions, we want to call logout
        });

        wrapper = mount(ProfileView, {
            global: {
                plugins: [pinia],
                stubs: {
                    User: true,
                    LogOut: true,
                    Phone: true
                }
            },
        });

        userStore = useUserStore();
        // Default logged in state
        userStore.user = { id: 1, nickname: 'TestUser', phone: '13800000000', createdAt: '2023-01-01' };
        userStore.isAuthenticated = true;
    });

    it('renders user details when authenticated', async () => {
        // Wait for the next tick to ensure store state updates
        await wrapper.vm.$nextTick();

        expect(wrapper.text()).toContain('个人中心');
        expect(wrapper.text()).toContain('TestUser');
        expect(wrapper.text()).toContain('13800000000');
        expect(wrapper.text()).toContain('用户 ID');
    });

    it('shows not logged in state when no user', async () => {
        userStore.user = null;
        userStore.isAuthenticated = false;
        await wrapper.vm.$nextTick();

        expect(wrapper.text()).toContain('未登录');
        expect(wrapper.text()).toContain('请登录以查看个人信息');
        expect(wrapper.find('button').text()).toContain('去登录');
    });

    it('calls logout and redirects on logout button click', async () => {
        // Ensure we are in logged in state
        userStore.logout = vi.fn();
        await wrapper.vm.$nextTick();

        // Find the logout button. Assuming it's the one with text "退出登录"
        const buttons = wrapper.findAll('button');
        const logoutBtn = buttons.find(b => b.text().includes('退出登录'));

        expect(logoutBtn).toBeDefined();
        await logoutBtn.trigger('click');

        expect(userStore.logout).toHaveBeenCalled();
        expect(pushMock).toHaveBeenCalledWith('/login');
    });

    it('redirects to login when clicking login button in logged out state', async () => {
        userStore.isAuthenticated = false;
        userStore.user = null;
        await wrapper.vm.$nextTick();

        const loginBtn = wrapper.find('button');
        expect(loginBtn.text()).toContain('去登录');

        await loginBtn.trigger('click');
        expect(pushMock).toHaveBeenCalledWith('/login');
    });
});
