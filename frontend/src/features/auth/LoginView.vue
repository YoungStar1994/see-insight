<script setup>
import { ref, computed, watch } from 'vue';
import { useRouter } from 'vue-router';
import { authService } from '@/services/auth';
import { useUserStore } from '@/stores/user';
import { useToast } from '@/composables/useToast';
import { useCountdown } from '@/composables/useCountdown';
import { useCaptcha } from '@/composables/useCaptcha';
import { Smartphone, Lock, ShieldCheck, MessageSquare } from 'lucide-vue-next';
import BaseButton from '@/components/ui/BaseButton.vue';
import BaseInput from '@/components/ui/BaseInput.vue';
import BaseCard from '@/components/ui/BaseCard.vue';

const router = useRouter();
const userStore = useUserStore();
const { success, error: toastError } = useToast();
const { countdown, startCountdown } = useCountdown();
const { captchaCode, captchaImage, captchaKey, refreshCaptcha } = useCaptcha();

const phone = ref('');
const code = ref('');
const agree = ref(false);
const loading = ref(false);

const isValidPhone = computed(() => {
  return /^1[3-9]\d{9}$/.test(phone.value);
});

// Fetch captcha when phone becomes valid
watch(isValidPhone, (newVal) => {
  if (newVal) {
    refreshCaptcha();
  }
});

const handleSendCode = async () => {
  if (!isValidPhone.value) return;
  if (countdown.value > 0) return;
  if (!captchaCode.value) {
    toastError('请输入图形验证码');
    return;
  }

  try {
    await authService.sendCode(
      phone.value,
      captchaCode.value,
      captchaKey.value
    );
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
  <div
    class="min-h-screen flex flex-col justify-center items-center p-4 relative overflow-hidden"
  >
    <!-- Decorative Background Elements -->
    <div
      class="absolute top-0 left-0 w-full h-full overflow-hidden -z-10 pointer-events-none"
    >
      <div
        class="absolute top-[-10%] left-[-10%] w-[50%] h-[50%] bg-purple-600/20 rounded-full blur-[120px] animate-pulse-slow"
      ></div>
      <div
        class="absolute bottom-[-10%] right-[-10%] w-[50%] h-[50%] bg-indigo-600/20 rounded-full blur-[120px] animate-pulse-slow"
        style="animation-delay: 1.5s"
      ></div>
    </div>

    <div class="w-full max-w-md space-y-8 relative z-10">
      <div
        class="text-center animate-in fade-in slide-in-from-bottom-4 duration-700"
      >
        <div
          class="inline-flex items-center justify-center p-3 bg-gradient-to-br from-purple-500/20 to-indigo-500/20 rounded-2xl mb-4 backdrop-blur-sm border border-white/10 shadow-lg"
        >
          <MessageSquare class="text-purple-500 w-8 h-8" />
        </div>
        <h2
          class="text-4xl font-black text-transparent bg-clip-text bg-gradient-to-r from-purple-600 to-indigo-600 tracking-tight"
        >
          Insight
        </h2>
        <p class="mt-3 text-slate-500 dark:text-gray-400 font-medium">
          洞察一切的 AI 社交助手
        </p>
      </div>

      <BaseCard
        class="space-y-6 shadow-2xl border-white/40 dark:border-white/10 animate-in fade-in slide-in-from-bottom-8 duration-700 delay-100"
      >
        <div class="space-y-4">
          <BaseInput
            id="phone"
            v-model="phone"
            type="tel"
            placeholder="请输入手机号"
            :icon="Smartphone"
          />

          <div class="flex gap-3">
            <div class="flex-1">
              <BaseInput
                id="code"
                v-model="code"
                type="text"
                placeholder="验证码"
                :icon="Lock"
              />
            </div>
            <BaseButton
              @click="handleSendCode"
              :disabled="!isValidPhone || !captchaCode || countdown > 0"
              variant="secondary"
              class="w-32 whitespace-nowrap"
            >
              {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
            </BaseButton>
          </div>

          <!-- Graphic Captcha -->
          <div
            v-if="isValidPhone"
            class="flex gap-3 animate-in fade-in slide-in-from-top-2"
          >
            <div class="flex-1">
              <BaseInput
                id="captcha"
                v-model="captchaCode"
                type="text"
                placeholder="图形验证码"
                :icon="ShieldCheck"
              />
            </div>
            <div
              class="w-32 h-[50px] bg-white/50 dark:bg-white/5 backdrop-blur-md rounded-xl flex items-center justify-center cursor-pointer overflow-hidden border border-slate-200 dark:border-white/10 shadow-sm transition-all hover:border-purple-500/50"
              @click="refreshCaptcha"
              title="点击刷新"
            >
              <img
                v-if="captchaImage"
                :src="captchaImage"
                alt="captcha"
                class="w-full h-full object-cover"
              />
              <span
                v-else
                class="text-xs text-slate-500 dark:text-gray-400 animate-pulse"
                >加载中...</span
              >
            </div>
          </div>

          <div class="flex items-center pt-2">
            <input
              id="agreement"
              v-model="agree"
              type="checkbox"
              class="h-4 w-4 text-purple-600 focus:ring-purple-500 border-slate-300 dark:border-gray-600 rounded bg-slate-50 dark:bg-gray-700 cursor-pointer"
            />
            <label
              for="agreement"
              class="ml-2 block text-sm text-slate-500 dark:text-gray-400 cursor-pointer select-none"
            >
              我已阅读并同意
              <a
                href="#"
                class="text-purple-600 dark:text-purple-400 hover:text-purple-500 dark:hover:text-purple-300 font-semibold underline decoration-2 decoration-transparent hover:decoration-purple-400 transition-all"
                >服务协议</a
              >
              和
              <a
                href="#"
                class="text-purple-600 dark:text-purple-400 hover:text-purple-500 dark:hover:text-purple-300 font-semibold underline decoration-2 decoration-transparent hover:decoration-purple-400 transition-all"
                >隐私政策</a
              >
            </label>
          </div>
        </div>

        <div>
          <BaseButton
            @click="handleLogin"
            :loading="loading"
            block
            size="lg"
            variant="primary"
            class="font-bold text-lg shadow-purple-500/20"
          >
            登录 / 注册
          </BaseButton>
        </div>

        <div class="relative py-2">
          <div class="absolute inset-0 flex items-center">
            <div
              class="w-full border-t border-slate-200 dark:border-white/10"
            ></div>
          </div>
          <div class="relative flex justify-center text-sm">
            <span
              class="px-4 bg-white/80 dark:bg-slate-900/80 backdrop-blur text-slate-500 dark:text-slate-400 rounded-full"
              >其他登录方式</span
            >
          </div>
        </div>

        <div class="grid grid-cols-2 gap-4">
          <BaseButton
            @click="handleWechatLogin"
            variant="outline"
            class="hover:border-green-500 hover:text-green-600 hover:bg-green-50 dark:hover:bg-green-900/20 dark:hover:text-green-400 transition-colors"
          >
            <span class="mr-2 text-green-600 dark:text-green-500">
              <svg
                xmlns="http://www.w3.org/2000/svg"
                width="20"
                height="20"
                viewBox="0 0 24 24"
                fill="currentColor"
              >
                <path
                  d="M8.696 15.864L7.042 18.069C6.98 18.151 6.861 18.182 6.764 18.14L3.845 16.92C1.658 15.688 0.134 13.565 0.134 11.077C0.134 6.839 4.397 3.385 10.088 3.385C15.779 3.385 20.042 6.839 20.042 11.077C20.042 11.455 19.998 11.82 19.929 12.181C19.866 12.508 19.78 12.822 19.67 13.125C19.982 13.082 20.306 13.061 20.634 13.061C26.155 13.061 30.634 16.591 30.634 20.931C30.634 22.828 29.816 24.569 28.435 25.962L27.086 28.508C27.027 28.618 26.892 28.666 26.777 28.613L24.498 27.568C23.337 28.324 21.996 28.799 20.635 28.799C20.485 28.799 20.334 28.795 20.187 28.791C19.518 29.742 18.258 30.435 16.805 30.435C16.805 30.435 16.805 30.435 16.805 30.435C15.856 30.435 15.009 30.144 14.332 29.664L14.331 29.664C13.251 28.895 12.571 27.702 12.571 26.377C12.571 24.453 14.288 22.846 16.805 22.846C19.323 22.846 21.039 24.453 21.039 26.377C21.039 28.169 19.467 29.646 17.228 29.882C17.087 29.897 16.948 29.905 16.805 29.905C15.827 29.905 14.908 29.626 14.125 29.135L8.696 15.864Z"
                />
              </svg>
            </span>
            微信登录
          </BaseButton>
          <BaseButton
            @click="handleGuestLogin"
            variant="ghost"
            class="bg-slate-100/50 dark:bg-white/5 border border-transparent hover:border-slate-300 dark:hover:border-white/20"
          >
            游客登录
          </BaseButton>
        </div>
      </BaseCard>
    </div>
  </div>
</template>
