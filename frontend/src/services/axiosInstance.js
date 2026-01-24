import axios from 'axios';

// Get base URL from environment variable, fallback to absolute path if needed, 
// though proxy is usually preferred in dev.
// Note: In Vite, env variables are accessed via import.meta.env
const baseURL = import.meta.env.VITE_API_BASE_URL || '/insight';

const axiosInstance = axios.create({
    baseURL,
    timeout: 10000, // 10 seconds timeout
    headers: {
        'Content-Type': 'application/json',
    },
});

// Response Interceptor
axiosInstance.interceptors.response.use(
    (response) => {
        // If the backend returns a standard envelope { data: ... }, we can unwrap it here if we want.
        // However, adhering to the skill, services usually expect response.data.data.
        // Let's return the full response here and let the service layer handle specific unwrapping
        // OR we can unwrap here to simplify services.
        // The previous api.js did: return json.data.

        // Let's standardise: return the Axios response, but if the backend follows standard,
        // the actionable data is often nested.
        return response;
    },
    (error) => {
        let message = '请求失败';

        if (error.response) {
            // The request was made and the server responded with a status code
            // that falls out of the range of 2xx
            const data = error.response.data;
            message = data.error?.message || data.error || `请求失败 (${error.response.status})`;
        } else if (error.request) {
            // The request was made but no response was received
            message = '网络错误，请检查您的连接';
        } else {
            // Something happened in setting up the request that triggered an Error
            message = error.message;
        }

        // You could also add a global toast notification here if you have a toast service
        console.error('API Error:', message);

        // Reject with a standardized error object that includes the message and original response
        const enhancedError = new Error(message);
        enhancedError.originalError = error;
        enhancedError.status = error.response ? error.response.status : null;
        return Promise.reject(enhancedError);
    }
);

export default axiosInstance;
