<script setup>
import { ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { authService } from '../services/auth';
import { useUserStore } from '../stores/user';
import { useToast } from '../composables/useToast';

const router = useRouter();
const userStore = useUserStore();

const phone = ref('');
const code = ref('');
const agree = ref(false);
const loading = ref(false);
const countdown = ref(0);
let timer = null;

const isValidPhone = computed(() => {
  return /^1[3-9]\d{9}$/.test(phone.value);
});

const startCountdown = () => {
  countdown.value = 60;
  timer = setInterval(() => {
    countdown.value--;
    if (countdown.value <= 0) {
      clearInterval(timer);
    }
  }, 1000);
};

const captchaCode = ref('');
const captchaImage = ref('');
const captchaKey = ref('');

// Fetch captcha when phone becomes valid
import { watch } from 'vue';
watch(isValidPhone, (newVal) => {
    if (newVal) {
        refreshCaptcha();
    }
});

const refreshCaptcha = async () => {
    try {
        const res = await authService.getCaptcha();
        captchaImage.value = res.data.image;
        captchaKey.value = res.data.key;
        captchaCode.value = ''; // clear input on refresh
    } catch (error) {
        console.error('Failed to fetch captcha', error);
    }
};

const { success, error: toastError } = useToast();

const handleSendCode = async () => {
  if (!isValidPhone.value) return;
  if (countdown.value > 0) return;
  if (!captchaCode.value) {
      toastError('请输入图形验证码');
      return;
  }
  
  try {
    await authService.sendCode(phone.value, captchaCode.value, captchaKey.value);
    success('验证码已发送');
    startCountdown();
  } catch (error) {
    toastError(error.message);
    refreshCaptcha(); // refresh on error
  }
};

const handleLogin = async () => {
  if (!agree.value) {
    toastError('请阅读并同意服务协议和隐私政策');
    return;
  }
  
  loading.value = true;
  try {
    const res = await authService.login(phone.value, code.value);
    userStore.setUser(res.data.user, res.data.token);
    success('登录成功');
    router.push('/');
  } catch (error) {
    toastError(error.message || '登录失败');
  } finally {
    loading.value = false;
  }
};

const handleWechatLogin = async () => {
    if (!agree.value) {
        toastError('请阅读并同意服务协议和隐私政策');
        return;
    }
    loading.value = true;
    try {
        const res = await authService.wechatLogin();
        userStore.setUser(res.data.user, res.data.token);
        success('登录成功');
        router.push('/');
    } catch (error) {
         toastError('微信登录失败');
    } finally {
        loading.value = false;
    }
};

const handleGuestLogin = async () => {
    if (!agree.value) {
        toastError('请阅读并同意服务协议和隐私政策');
        return;
    }
    loading.value = true;
    try {
        const res = await authService.guestLogin();
        userStore.setUser(res.data.user, res.data.token);
        success('登录成功');
        router.push('/');
    } catch (error) {
        toastError('游客登录失败');
    } finally {
        loading.value = false;
    }
};
</script>

<template>
  <div class="min-h-screen bg-slate-50 dark:bg-slate-900 text-slate-900 dark:text-white flex flex-col justify-center items-center p-4 transition-colors duration-300">
    <div class="w-full max-w-md space-y-8">
      <div class="text-center">
        <h2 class="mt-6 text-3xl font-extrabold text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-indigo-600 font-sans tracking-wide">
          Insight
        </h2>
        <p class="mt-2 text-sm text-slate-500 dark:text-gray-400">
          洞察一切的 AI 助手
        </p>
      </div>
      
      <div class="mt-8 space-y-6 bg-white dark:bg-gray-800 p-8 rounded-2xl shadow-xl border border-slate-200 dark:border-gray-700 transition-colors duration-300">
        <div class="space-y-4">
          <div>
            <label for="phone" class="sr-only">手机号</label>
            <input
              id="phone"
              v-model="phone"
              type="tel"
              placeholder="请输入手机号"
              class="appearance-none rounded-lg relative block w-full px-4 py-3 border border-slate-200 dark:border-gray-600 placeholder-slate-400 dark:placeholder-gray-500 text-slate-900 dark:text-white bg-white/40 dark:bg-gray-700 backdrop-blur-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 focus:z-10 sm:text-sm transition-colors duration-200 shadow-inner dark:shadow-none"
            />
          </div>
          <div class="flex gap-2">
            <input
              id="code"
              v-model="code"
              type="text"
              placeholder="验证码"
              class="appearance-none rounded-lg relative block w-full px-4 py-3 border border-slate-200 dark:border-gray-600 placeholder-slate-400 dark:placeholder-gray-500 text-slate-900 dark:text-white bg-white/40 dark:bg-gray-700 backdrop-blur-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 focus:z-10 sm:text-sm transition-colors duration-200 shadow-inner dark:shadow-none"
            />
            <button
              @click="handleSendCode"
              :disabled="!isValidPhone || !captchaCode || countdown > 0"
              class="w-32 flex justify-center py-3 px-4 border border-transparent text-sm font-medium rounded-lg text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50 disabled:cursor-not-allowed transition-colors duration-200"
            >
              {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
            </button>
          </div>

          <!-- Graphic Captcha -->
           <div v-if="isValidPhone" class="flex gap-2">
            <input
              id="captcha"
              v-model="captchaCode"
              type="text"
              placeholder="图形验证码"
              class="appearance-none rounded-lg relative block w-full px-4 py-3 border border-slate-200 dark:border-gray-600 placeholder-slate-400 dark:placeholder-gray-500 text-slate-900 dark:text-white bg-white/40 dark:bg-gray-700 backdrop-blur-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 focus:z-10 sm:text-sm transition-colors duration-200 shadow-inner dark:shadow-none"
            />
            <div 
                class="w-32 h-[46px] bg-white/40 dark:bg-gray-600 backdrop-blur-md rounded-lg flex items-center justify-center cursor-pointer overflow-hidden border border-slate-200 dark:border-gray-500 shadow-sm transition-colors"
                @click="refreshCaptcha"
                title="点击刷新"
            >
                <img v-if="captchaImage" :src="captchaImage" alt="captcha" class="w-full h-full object-cover" />
                <span v-else class="text-xs text-slate-500 dark:text-gray-400">加载中...</span>
            </div>
          </div>


        <div class="flex items-center">
          <input
            id="agreement"
            v-model="agree"
            type="checkbox"
            class="h-4 w-4 text-blue-600 focus:ring-blue-500 border-slate-300 dark:border-gray-600 rounded bg-slate-50 dark:bg-gray-700"
          />
          <label for="agreement" class="ml-2 block text-sm text-slate-500 dark:text-gray-400">
            我看阅读并同意 <a href="#" class="text-blue-600 dark:text-blue-400 hover:text-blue-500 dark:hover:text-blue-300">服务协议</a> 和 <a href="#" class="text-blue-600 dark:text-blue-400 hover:text-blue-500 dark:hover:text-blue-300">隐私政策</a>
          </label>
        </div>
        </div>

        <div>
          <button
            @click="handleLogin"
            :disabled="loading"
            class="group relative w-full flex justify-center py-3 px-4 border border-transparent text-sm font-medium rounded-lg text-white bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-700 hover:to-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 transition-all duration-200 shadow-lg hover:shadow-blue-500/30"
          >
            <span v-if="loading" class="animate-pulse">登录中...</span>
            <span v-else>登录 / 注册</span>
          </button>
        </div>

        <div class="relative">
          <div class="absolute inset-0 flex items-center">
            <div class="w-full border-t border-slate-200 dark:border-gray-600"></div>
          </div>
          <div class="relative flex justify-center text-sm">
            <span class="px-2 bg-white dark:bg-gray-800 text-slate-500 dark:text-gray-400 transition-colors duration-300">其他登录方式</span>
          </div>
        </div>

        <div class="grid grid-cols-2 gap-3">
          <button
            @click="handleWechatLogin"
            class="w-full inline-flex justify-center py-2 px-4 border border-slate-200 dark:border-gray-600 rounded-lg shadow-sm bg-white dark:bg-gray-700 text-sm font-medium text-slate-700 dark:text-gray-300 hover:bg-slate-50 dark:hover:bg-gray-600 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500 transition-colors duration-200"
          >
           <span class="mr-2 text-green-600 dark:text-green-500">
             <!-- WeChat Icon -->
             <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="currentColor"><path d="M8.696 15.864L7.042 18.069C6.98 18.151 6.861 18.182 6.764 18.14L3.845 16.92C1.658 15.688 0.134 13.565 0.134 11.077C0.134 6.839 4.397 3.385 10.088 3.385C15.779 3.385 20.042 6.839 20.042 11.077C20.042 11.455 19.998 11.82 19.929 12.181C19.866 12.508 19.78 12.822 19.67 13.125C19.982 13.082 20.306 13.061 20.634 13.061C26.155 13.061 30.634 16.591 30.634 20.931C30.634 22.828 29.816 24.569 28.435 25.962L27.086 28.508C27.027 28.618 26.892 28.666 26.777 28.613L24.498 27.568C23.337 28.324 21.996 28.799 20.635 28.799C20.485 28.799 20.334 28.795 20.187 28.791C19.518 29.742 18.258 30.435 16.805 30.435C16.805 30.435 16.805 30.435 16.805 30.435C15.856 30.435 15.009 30.144 14.332 29.664L14.331 29.664C13.251 28.895 12.571 27.702 12.571 26.377C12.571 24.453 14.288 22.846 16.805 22.846C19.323 22.846 21.039 24.453 21.039 26.377C21.039 28.169 19.467 29.646 17.228 29.882C17.087 29.897 16.948 29.905 16.805 29.905C15.827 29.905 14.908 29.626 14.125 29.135L8.696 15.864Z"/></svg>
           </span>
            微信登录
          </button>
          <button
            @click="handleGuestLogin"
            class="w-full inline-flex justify-center py-2 px-4 border border-slate-200 dark:border-gray-600 rounded-lg shadow-sm bg-white dark:bg-gray-700 text-sm font-medium text-slate-700 dark:text-gray-300 hover:bg-slate-50 dark:hover:bg-gray-600 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-gray-500 transition-colors duration-200"
          >
            游客登录
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
