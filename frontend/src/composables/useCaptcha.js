import { ref } from 'vue';
import { authService } from '../services/auth';

export function useCaptcha() {
    const captchaCode = ref('');
    const captchaImage = ref('');
    const captchaKey = ref('');
    const loading = ref(false);

    const refreshCaptcha = async () => {
        loading.value = true;
        try {
            const res = await authService.getCaptcha();
            captchaImage.value = res.data.image;
            captchaKey.value = res.data.key;
            captchaCode.value = ''; // clear input on refresh
        } catch (error) {
            console.error('Failed to fetch captcha', error);
            // Optionally re-throw or handle error
        } finally {
            loading.value = false;
        }
    };

    return {
        captchaCode,
        captchaImage,
        captchaKey,
        refreshCaptcha,
        loading
    };
}
