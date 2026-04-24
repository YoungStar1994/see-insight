<script setup>
import { useRouter } from 'vue-router';
import { useUserStore } from '@/stores/user';
import { useToast } from '@/composables/useToast';
import { authService } from '@/services/auth';
import { User, LogOut, Phone } from 'lucide-vue-next';

// Use store
const userStore = useUserStore();
const router = useRouter();
const { success } = useToast();

const handleLogout = async () => {
  try {
    await authService.logout();
  } catch (error) {
    console.warn('Logout request failed', error);
  } finally {
    userStore.logout();
    success('已退出登录');
    router.push('/login');
  }
};
</script>

<template>
  <div class="space-y-6">
    <header>
      <h2
        class="text-3xl font-black text-slate-900 dark:text-white tracking-tight"
      >
        个人中心
      </h2>
      <p class="text-slate-500 dark:text-slate-400 mt-2">管理您的账户信息</p>
    </header>

    <div
      v-if="userStore.isAuthenticated && userStore.user"
      class="glass-card p-8 rounded-2xl border-slate-200 dark:border-white/10 space-y-6"
    >
      <div class="flex items-center gap-6">
        <div
          class="w-20 h-20 rounded-full bg-gradient-to-br from-blue-500 to-indigo-600 flex items-center justify-center shadow-lg"
        >
          <span class="text-3xl font-bold text-white">{{
            userStore.user.nickname
              ? userStore.user.nickname[0].toUpperCase()
              : 'U'
          }}</span>
        </div>
        <div>
          <h3 class="text-2xl font-bold text-slate-900 dark:text-white">
            {{ userStore.user.nickname || '用户' }}
          </h3>
          <div
            class="flex items-center gap-2 mt-1 text-slate-500 dark:text-slate-400"
          >
            <Phone :size="16" />
            <span>{{ userStore.user.phone || '未绑定手机号' }}</span>
          </div>
        </div>
      </div>

      <div class="border-t border-slate-200 dark:border-white/5 pt-6">
        <div class="grid gap-4">
          <div
            class="p-4 rounded-xl bg-slate-50 dark:bg-white/5 flex justify-between items-center"
          >
            <span class="text-slate-600 dark:text-slate-300">用户 ID</span>
            <span class="font-mono text-slate-900 dark:text-white">{{
              userStore.user.id || '-'
            }}</span>
          </div>
          <div
            class="p-4 rounded-xl bg-slate-50 dark:bg-white/5 flex justify-between items-center"
          >
            <span class="text-slate-600 dark:text-slate-300">注册时间</span>
            <span class="text-slate-900 dark:text-white">{{
              userStore.user.createdAt || '未知'
            }}</span>
          </div>
        </div>
      </div>

      <div class="pt-4">
        <button
          @click="handleLogout"
          class="w-full flex items-center justify-center gap-2 px-6 py-3 rounded-xl bg-red-500/10 text-red-600 dark:text-red-400 hover:bg-red-500 hover:text-white transition-all duration-300 font-medium"
        >
          <LogOut :size="20" />
          退出登录
        </button>
      </div>
    </div>

    <div v-else class="glass-card p-12 text-center space-y-4">
      <div
        class="w-16 h-16 mx-auto rounded-full bg-slate-100 dark:bg-slate-800 flex items-center justify-center text-slate-400"
      >
        <User :size="32" />
      </div>
      <h3 class="text-xl font-bold text-slate-900 dark:text-white">未登录</h3>
      <p class="text-slate-500 dark:text-slate-400">请登录以查看个人信息</p>
      <button
        @click="router.push('/login')"
        class="inline-flex items-center justify-center px-6 py-2.5 rounded-xl bg-blue-600 text-white hover:bg-blue-700 transition-colors shadow-lg shadow-blue-500/30"
      >
        去登录
      </button>
    </div>
  </div>
</template>
