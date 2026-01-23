import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useUserStore = defineStore('user', () => {
    const user = ref(null);
    const token = ref(localStorage.getItem('token') || null);
    const isAuthenticated = ref(!!localStorage.getItem('token'));

    function setUser(userData, authToken) {
        user.value = userData;
        token.value = authToken;
        isAuthenticated.value = true;
        localStorage.setItem('token', authToken);
        // 实际项目中可能还需要保存用户信息到 localStorage
    }

    function logout() {
        user.value = null;
        token.value = null;
        isAuthenticated.value = false;
        localStorage.removeItem('token');
    }

    return {
        user,
        token,
        isAuthenticated,
        setUser,
        logout,
    };
});
