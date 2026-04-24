import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useUserStore = defineStore('user', () => {
  const readStorage = (key) => {
    if (typeof localStorage?.getItem !== 'function') {
      return null;
    }
    return localStorage.getItem(key);
  };

  const writeStorage = (key, value) => {
    if (typeof localStorage?.setItem !== 'function') {
      return;
    }
    localStorage.setItem(key, value);
  };

  const removeStorage = (key) => {
    if (typeof localStorage?.removeItem !== 'function') {
      return;
    }
    localStorage.removeItem(key);
  };

  const normalizeUser = (userData) => {
    if (!userData) {
      return null;
    }

    return {
      ...userData,
      nickname: userData.nickname || userData.name || '用户',
      name: userData.name || userData.nickname || '用户',
    };
  };

  const getUserFromStorage = () => {
    try {
      const stored = readStorage('user');
      return stored ? normalizeUser(JSON.parse(stored)) : null;
    } catch (e) {
      removeStorage('user');
      return null;
    }
  };

  const user = ref(getUserFromStorage());
  const token = ref(readStorage('token') || null);
  const refreshToken = ref(readStorage('refreshToken') || null);
  const isAuthenticated = ref(!!readStorage('token'));

  function setUser(userData, authToken, nextRefreshToken = null) {
    const normalizedUser = normalizeUser(userData);
    user.value = normalizedUser;
    token.value = authToken || null;
    refreshToken.value = nextRefreshToken || null;
    isAuthenticated.value = !!authToken;

    if (authToken) {
      writeStorage('token', authToken);
    } else {
      removeStorage('token');
    }

    if (nextRefreshToken) {
      writeStorage('refreshToken', nextRefreshToken);
    } else {
      removeStorage('refreshToken');
    }

    if (normalizedUser) {
      writeStorage('user', JSON.stringify(normalizedUser));
    } else {
      removeStorage('user');
    }
  }

  function updateAccessToken(nextAccessToken) {
    token.value = nextAccessToken || null;
    isAuthenticated.value = !!nextAccessToken;

    if (nextAccessToken) {
      writeStorage('token', nextAccessToken);
    } else {
      removeStorage('token');
    }
  }

  function logout() {
    user.value = null;
    token.value = null;
    refreshToken.value = null;
    isAuthenticated.value = false;
    removeStorage('token');
    removeStorage('refreshToken');
    removeStorage('user');
  }

  return {
    user,
    token,
    refreshToken,
    isAuthenticated,
    setUser,
    updateAccessToken,
    logout,
  };
});
