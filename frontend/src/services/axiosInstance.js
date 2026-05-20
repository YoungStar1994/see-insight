import axios from 'axios';
import { getActivePinia } from 'pinia';
import { useUserStore } from '@/stores/user';

// Get base URL from environment variable, fallback to absolute path if needed,
// though proxy is usually preferred in dev.
// Note: In Vite, env variables are accessed via import.meta.env
const baseURL = import.meta.env.VITE_API_BASE_URL || '';

const axiosInstance = axios.create({
  baseURL,
  timeout: 0, // No client-side timeout, let the server/network decide
  headers: {
    'Content-Type': 'application/json',
  },
});

let isRefreshing = false;
let pendingRequests = [];

const flushPendingRequests = (error, nextToken = null) => {
  pendingRequests.forEach(({ resolve, reject }) => {
    if (error) {
      reject(error);
      return;
    }
    resolve(nextToken);
  });
  pendingRequests = [];
};

const getUserStoreSafely = () => {
  if (!getActivePinia()) {
    return null;
  }
  return useUserStore();
};

const clearAuthState = () => {
  const userStore = getUserStoreSafely();
  if (userStore) {
    userStore.logout();
    return;
  }

  localStorage.removeItem('token');
  localStorage.removeItem('refreshToken');
  localStorage.removeItem('user');
};

const redirectToLogin = async () => {
  const { default: router } = await import('@/router');
  const currentRoute = router.currentRoute.value;
  if (currentRoute?.name === 'login') {
    return;
  }

  const redirect =
    currentRoute?.fullPath && currentRoute.fullPath !== '/login'
      ? { redirect: currentRoute.fullPath }
      : undefined;

  await router.push({ name: 'login', query: redirect });
};

const forceLogout = async () => {
  clearAuthState();
  await redirectToLogin();
};

const requestTokenRefresh = async (refreshToken) => {
  const params = new URLSearchParams();
  params.append('refreshToken', refreshToken);

  const response = await axios.post('/api/users/refresh', params, {
    baseURL,
    timeout: 0,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
    },
  });

  const res = response.data;
  if (res.code && res.code !== '200') {
    throw new Error(res.message || '刷新 token 失败');
  }

  const data = res.data || {};
  if (!data.accessToken) {
    throw new Error('刷新 token 失败');
  }

  const userStore = getUserStoreSafely();
  if (userStore) {
    userStore.updateAccessToken(data.accessToken);
    if (data.refreshToken && data.refreshToken !== userStore.refreshToken) {
      userStore.setUser(userStore.user, data.accessToken, data.refreshToken);
    }
  } else {
    localStorage.setItem('token', data.accessToken);
    if (data.refreshToken) {
      localStorage.setItem('refreshToken', data.refreshToken);
    }
  }

  return data.accessToken;
};

// Request Interceptor
axiosInstance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

axiosInstance.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config || {};
    const responseStatus = error.response?.status;
    const refreshToken = localStorage.getItem('refreshToken');
    const isRefreshRequest =
      originalRequest.url?.includes('/api/users/refresh');

    if (responseStatus === 401) {
      if (isRefreshRequest || originalRequest._retry || !refreshToken) {
        await forceLogout();
        return Promise.reject(buildEnhancedError(error));
      }

      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          pendingRequests.push({
            resolve: (nextToken) => {
              originalRequest.headers = originalRequest.headers || {};
              originalRequest.headers.Authorization = `Bearer ${nextToken}`;
              resolve(axiosInstance(originalRequest));
            },
            reject: (refreshError) => reject(buildEnhancedError(refreshError)),
          });
        });
      }

      originalRequest._retry = true;
      isRefreshing = true;

      try {
        const nextToken = await requestTokenRefresh(refreshToken);
        flushPendingRequests(null, nextToken);
        originalRequest.headers = originalRequest.headers || {};
        originalRequest.headers.Authorization = `Bearer ${nextToken}`;
        return axiosInstance(originalRequest);
      } catch (refreshError) {
        flushPendingRequests(refreshError);
        await forceLogout();
        return Promise.reject(buildEnhancedError(refreshError));
      } finally {
        isRefreshing = false;
      }
    }

    return Promise.reject(buildEnhancedError(error));
  }
);

function buildEnhancedError(error) {
  let message = '请求失败';

  if (error.response) {
    const data = error.response.data;
    const status = error.response.status;

    message = data.message || data.error?.message || data.error;

    if (!message) {
      switch (status) {
        case 401:
          message = '登录失效，请重新登录';
          break;
        case 403:
          message = '拒绝访问，权限不足';
          break;
        case 404:
          message = '请求的资源未找到';
          break;
        case 429:
          message = '请求过于频繁，请稍后再试';
          break;
        case 500:
          message = '服务器内部错误，请稍后再试';
          break;
        case 502:
          message = '网关错误';
          break;
        case 503:
          message = '服务不可用，正在维护中';
          break;
        case 504:
          message = '网络请求超时';
          break;
        default:
          message = `请求失败: 服务器返回状态码 ${status}`;
      }
    }
  } else if (error.request) {
    message = '网络连接异常，请检查网络设置或稍后重试';
  } else {
    message = error.message || '未知错误';
  }

  console.error('API Error:', message);
  const enhancedError = new Error(message);
  enhancedError.originalError = error;
  enhancedError.status = error.response ? error.response.status : null;
  return enhancedError;
}

export default axiosInstance;
