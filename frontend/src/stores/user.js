import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useUserStore = defineStore('user', () => {
    const getUserFromStorage = () => {
        try {
            const stored = localStorage.getItem('user');
            return stored ? JSON.parse(stored) : null;
        } catch (e) {
            localStorage.removeItem('user');
            return null;
        }
    };

    const user = ref(getUserFromStorage());
    const token = ref(localStorage.getItem('token') || null);
    const isAuthenticated = ref(!!localStorage.getItem('token'));

    function setUser(userData, authToken) {
        user.value = userData;
        token.value = authToken;
        isAuthenticated.value = true;
        localStorage.setItem('token', authToken);
        localStorage.setItem('user', JSON.stringify(userData));
    }

    function logout() {
        user.value = null;
        token.value = null;
        isAuthenticated.value = false;
        localStorage.removeItem('token');
        localStorage.removeItem('user');
    }

    return {
        user,
        token,
        isAuthenticated,
        setUser,
        logout,
    };
});
