<script setup>
import { computed, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { authService } from '@/services/auth';
import { useUserStore } from '@/stores/user';
import { useToast } from '@/composables/useToast';
import { useCountdown } from '@/composables/useCountdown';
import { useCaptcha } from '@/composables/useCaptcha';
import {
  Smartphone,
  Lock,
  ShieldCheck,
  MessageSquare,
  User,
} from 'lucide-vue-next';
import BaseButton from '@/components/ui/BaseButton.vue';
import BaseInput from '@/components/ui/BaseInput.vue';
import BaseCard from '@/components/ui/BaseCard.vue';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();
const { success, error: toastError } = useToast();
const { countdown, startCountdown } = useCountdown();
const { captchaCode, captchaImage, captchaKey, refreshCaptcha } = useCaptcha();

const mode = ref('login');
const phone = ref('');
const password = ref('');
const confirmPassword = ref('');
const username = ref('');
const code = ref('');
const agree = ref(false);
const loading = ref(false);

const readStorage = (key) =>
  typeof localStorage?.getItem === 'function'
    ? localStorage.getItem(key)
    : null;

const writeStorage = (key, value) => {
  if (typeof localStorage?.setItem === 'function') {
    localStorage.setItem(key, value);
  }
};

const deviceId =
  readStorage('device_id') ||
  (() => {
    const id = `dev-${Math.random().toString(36).slice(2, 13)}${Date.now()}`;
    writeStorage('device_id', id);
    return id;
  })();

const isRegisterMode = computed(() => mode.value === 'register');
const isValidPhone = computed(() => /^1[3-9]\d{9}$/.test(phone.value));
const redirectTarget = computed(() =>
  typeof route.query.redirect === 'string' ? route.query.redirect : '/'
);
const submitLabel = computed(() =>
  isRegisterMode.value ? '创建账户' : '手机号登录'
);

watch(
  () => [mode.value, isValidPhone.value],
  async ([nextMode, nextValid], [prevMode, prevValid] = []) => {
    if (nextMode !== 'register') {
      code.value = '';
      confirmPassword.value = '';
      username.value = '';
      captchaCode.value = '';
      return;
    }

    if (nextValid && (!prevValid || prevMode !== nextMode)) {
      await refreshCaptcha(phone.value, deviceId);
    }
  },
  { immediate: true }
);

const persistAuth = async (payload, successMessage) => {
  const accessToken = payload.accessToken || payload.token;
  userStore.setUser(payload.user, accessToken, payload.refreshToken || null);
  success(successMessage);
  await router.push(redirectTarget.value);
};

const switchMode = (nextMode) => {
  if (loading.value || mode.value === nextMode) {
    return;
  }

  mode.value = nextMode;
  password.value = '';
};

const handleSendCode = async () => {
  if (!isRegisterMode.value) {
    return;
  }

  if (!isValidPhone.value) {
    toastError('请输入正确的手机号');
    return;
  }

  if (countdown.value > 0) {
    return;
  }

  if (!captchaCode.value) {
    toastError('请输入图形验证码');
    return;
  }

  try {
    await authService.sendCode(
      phone.value,
      deviceId,
      captchaKey.value,
      captchaCode.value
    );
    success('验证码已发送');
    startCountdown();
  } catch (error) {
    toastError(error.message || '验证码发送失败');
    await refreshCaptcha(phone.value, deviceId);
  }
};

const handleLogin = async () => {
  if (!isValidPhone.value) {
    toastError('请输入正确的手机号');
    return;
  }

  if (!password.value || password.value.length < 6) {
    toastError('请输入至少 6 位密码');
    return;
  }

  const res = await authService.login(phone.value, password.value);
  await persistAuth(res.data, '登录成功');
};

const handleRegister = async () => {
  if (!isValidPhone.value) {
    toastError('请输入正确的手机号');
    return;
  }

  if (!username.value.trim()) {
    toastError('请输入用户名');
    return;
  }

  if (!captchaCode.value) {
    toastError('请输入图形验证码');
    return;
  }

  if (!code.value.trim()) {
    toastError('请输入短信验证码');
    return;
  }

  if (!password.value || password.value.length < 6) {
    toastError('密码长度不能少于 6 位');
    return;
  }

  if (password.value !== confirmPassword.value) {
    toastError('两次输入的密码不一致');
    return;
  }

  const res = await authService.register(
    phone.value,
    code.value,
    password.value,
    username.value.trim()
  );
  await persistAuth(res.data, '注册成功');
};

const handleSubmit = async () => {
  if (!agree.value) {
    toastError('请阅读并同意服务协议和隐私政策');
    return;
  }

  loading.value = true;
  try {
    if (isRegisterMode.value) {
      await handleRegister();
    } else {
      await handleLogin();
    }
  } catch (error) {
    toastError(
      error.message || (isRegisterMode.value ? '注册失败' : '登录失败')
    );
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
    await persistAuth(res.data, '登录成功');
  } catch (error) {
    toastError(error.message || '微信登录失败');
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
    await persistAuth(res.data, '登录成功');
  } catch (error) {
    toastError(error.message || '游客登录失败');
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <div
    class="min-h-screen flex flex-col justify-center items-center p-4 relative overflow-hidden"
  >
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
          {{
            isRegisterMode ? '创建你的 AI 社交账户' : '洞察一切的 AI 社交助手'
          }}
        </p>
      </div>

      <BaseCard
        class="space-y-6 shadow-2xl border-white/40 dark:border-white/10 animate-in fade-in slide-in-from-bottom-8 duration-700 delay-100"
      >
        <div
          class="grid grid-cols-2 gap-2 rounded-2xl bg-slate-100/80 dark:bg-white/5 p-1.5 border border-slate-200/70 dark:border-white/10"
        >
          <button
            type="button"
            class="rounded-xl px-4 py-2.5 text-sm font-semibold transition-all"
            :class="
              mode === 'login'
                ? 'bg-white dark:bg-slate-900 text-slate-900 dark:text-white shadow-sm'
                : 'text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white'
            "
            @click="switchMode('login')"
          >
            登录
          </button>
          <button
            type="button"
            class="rounded-xl px-4 py-2.5 text-sm font-semibold transition-all"
            :class="
              mode === 'register'
                ? 'bg-white dark:bg-slate-900 text-slate-900 dark:text-white shadow-sm'
                : 'text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white'
            "
            @click="switchMode('register')"
          >
            注册
          </button>
        </div>

        <div class="space-y-4">
          <BaseInput
            id="phone"
            v-model="phone"
            type="tel"
            placeholder="请输入手机号"
            :icon="Smartphone"
          />

          <BaseInput
            v-if="isRegisterMode"
            id="username"
            v-model="username"
            type="text"
            placeholder="请输入用户名"
            :icon="User"
          />

          <BaseInput
            id="password"
            v-model="password"
            type="password"
            :placeholder="isRegisterMode ? '设置登录密码' : '请输入密码'"
            :icon="Lock"
          />

          <BaseInput
            v-if="isRegisterMode"
            id="confirmPassword"
            v-model="confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            :icon="Lock"
          />

          <template v-if="isRegisterMode">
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
                title="点击刷新"
                @click="refreshCaptcha(phone, deviceId)"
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
                >
                  加载中...
                </span>
              </div>
            </div>

            <div class="flex gap-3">
              <div class="flex-1">
                <BaseInput
                  id="code"
                  v-model="code"
                  type="text"
                  placeholder="短信验证码"
                  :icon="ShieldCheck"
                />
              </div>
              <BaseButton
                :disabled="!isValidPhone || !captchaCode || countdown > 0"
                variant="secondary"
                class="w-32 whitespace-nowrap"
                @click="handleSendCode"
              >
                {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
              </BaseButton>
            </div>
          </template>

          <div
            class="rounded-2xl border border-slate-200/70 dark:border-white/10 bg-slate-50/80 dark:bg-white/5 px-4 py-3 text-sm text-slate-500 dark:text-slate-400"
          >
            {{
              isRegisterMode
                ? '注册将使用手机号 + 短信验证码创建账户。'
                : '请输入手机号和密码直接登录。'
            }}
          </div>

          <div class="flex items-center pt-1">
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

        <BaseButton
          block
          size="lg"
          variant="primary"
          class="font-bold text-lg shadow-purple-500/20"
          :loading="loading"
          @click="handleSubmit"
        >
          {{ submitLabel }}
        </BaseButton>

        <div class="relative py-2">
          <div class="absolute inset-0 flex items-center">
            <div
              class="w-full border-t border-slate-200 dark:border-white/10"
            ></div>
          </div>
          <div class="relative flex justify-center text-sm">
            <span
              class="px-4 bg-white/80 dark:bg-slate-900/80 backdrop-blur text-slate-500 dark:text-slate-400 rounded-full"
            >
              其他登录方式
            </span>
          </div>
        </div>

        <div class="grid grid-cols-2 gap-4">
          <BaseButton
            variant="outline"
            class="hover:border-green-500 hover:text-green-600 hover:bg-green-50 dark:hover:bg-green-900/20 dark:hover:text-green-400 transition-colors"
            @click="handleWechatLogin"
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
            variant="ghost"
            class="bg-slate-100/50 dark:bg-white/5 border border-transparent hover:border-slate-300 dark:hover:border-white/20"
            @click="handleGuestLogin"
          >
            游客登录
          </BaseButton>
        </div>
      </BaseCard>
    </div>
  </div>
</template>
