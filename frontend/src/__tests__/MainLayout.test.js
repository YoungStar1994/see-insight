import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import MainLayout from '@/layouts/MainLayout.vue';
import { useUserStore } from '@/stores/user';
import { useAppStore } from '@/stores/app';
import { useRouter, useRoute } from 'vue-router';

// Mock vue-router
vi.mock('vue-router', () => ({
    useRouter: vi.fn(),
    useRoute: vi.fn(),
}));

describe('MainLayout.vue', () => {
    let wrapper;
    let userStore;
    let appStore;
    let pushMock;

    beforeEach(() => {
        pushMock = vi.fn();
        useRouter.mockReturnValue({ push: pushMock });
        useRoute.mockReturnValue({ path: '/decoder' });

        const pinia = createTestingPinia({
            createSpy: vi.fn,
            stubActions: false,
        }); // Stub actions if needed, but setters are simple

        wrapper = mount(MainLayout, {
            global: {
                plugins: [pinia],
                stubs: {
                    SettingsModal: true,
                    // Stubs icons to avoid rendering issues
                    BrainCircuit: true,
                    Shield: true,
                    LayoutDashboard: true,
                    Menu: true,
                    Settings: true,
                    X: true,
                    User: true
                }
            },
            slots: {
                default: '<div class="content">Test Content</div>'
            }
        });

        userStore = useUserStore();
        appStore = useAppStore();

        // Set initial state
        appStore.activeTab = 'decoder';
    });

    it('renders correctly', () => {
        expect(wrapper.find('aside').exists()).toBe(true);
        expect(wrapper.find('main').exists()).toBe(true);
        expect(wrapper.find('.content').text()).toBe('Test Content');
    });

    it('renders user profile in sidebar when authenticated', async () => {
        userStore.isAuthenticated = true;
        userStore.user = { nickname: 'Alice' };
        await wrapper.vm.$nextTick();

        const sidebar = wrapper.find('aside');
        expect(sidebar.text()).toContain('Alice');
    });

    it('renders login button in sidebar when not authenticated', async () => {
        userStore.isAuthenticated = false;
        userStore.user = null;
        await wrapper.vm.$nextTick();

        // Check for "登录 / 注册" text in sidebar
        const sidebar = wrapper.find('aside');
        expect(sidebar.text()).toContain('登录 / 注册');
    });

    it('navigates to profile when clicking user info (authenticated)', async () => {
        userStore.isAuthenticated = true;
        userStore.user = { nickname: 'Bob' };
        await wrapper.vm.$nextTick();

        // The button that contains the username
        const profileBtn = wrapper.findAll('aside button').find(b => b.text().includes('Bob'));
        await profileBtn.trigger('click');

        expect(pushMock).toHaveBeenCalledWith('/profile');
    });

    it('navigates to login when clicking login button (unauthenticated)', async () => {
        userStore.isAuthenticated = false;
        await wrapper.vm.$nextTick();

        // The login button
        const loginBtn = wrapper.findAll('aside button').find(b => b.text().includes('登录 / 注册'));
        await loginBtn.trigger('click');

        expect(pushMock).toHaveBeenCalledWith('/login');
    });
});
