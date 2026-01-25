import { createRouter, createWebHistory } from 'vue-router';

const routes = [
  {
    path: '/',
    redirect: '/decoder',
  },
  {
    path: '/decoder',
    name: 'decoder',
    component: () => import('@/features/decoder/DecoderView.vue'),
  },
  {
    path: '/dojo',
    name: 'dojo',
    component: () => import('@/features/dojo/DojoSimulator.vue'),
  },
  {
    path: '/dashboard',
    name: 'dashboard',
    component: () => import('@/features/dashboard/DashboardView.vue'),
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/features/auth/LoginView.vue'),
    meta: { hideLayout: true },
  },
  {
    path: '/profile',
    name: 'profile',
    component: () => import('@/features/profile/ProfileView.vue'),
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
