import { ref, onUnmounted } from 'vue';

export function useCountdown() {
    const countdown = ref(0);
    let timer = null;

    const startCountdown = (seconds = 60) => {
        // Clear existing timer if any
        if (timer) clearInterval(timer);

        countdown.value = seconds;
        timer = setInterval(() => {
            countdown.value--;
            if (countdown.value <= 0) {
                clearInterval(timer);
                timer = null;
            }
        }, 1000);
    };

    const clearCountdown = () => {
        if (timer) {
            clearInterval(timer);
            timer = null;
        }
        countdown.value = 0;
    };

    onUnmounted(() => {
        if (timer) clearInterval(timer);
    });

    return {
        countdown,
        startCountdown,
        clearCountdown
    };
}
