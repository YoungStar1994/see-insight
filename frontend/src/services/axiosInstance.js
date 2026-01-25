import axios from 'axios';

// Get base URL from environment variable, fallback to absolute path if needed, 
// though proxy is usually preferred in dev.
// Note: In Vite, env variables are accessed via import.meta.env
const baseURL = import.meta.env.VITE_API_BASE_URL || '/insight';

const axiosInstance = axios.create({
    baseURL,
    timeout: 0, // No client-side timeout, let the server/network decide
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
            const status = error.response.status;

            // Standard error extraction
            message = data.message || data.error?.message || data.error;

            if (!message) {
                // Fallback to status-based messages if no message is provided by the backend
                switch (status) {
                    case 401: message = '登录失效，请重新登录'; break;
                    case 403: message = '拒绝访问，权限不足'; break;
                    case 404: message = '请求的资源未找到'; break;
                    case 429: message = '请求过于频繁，请稍后再试'; break;
                    case 500: message = '服务器内部错误，请稍后再试'; break;
                    case 502: message = '网关错误'; break;
                    case 503: message = '服务不可用，正在维护中'; break;
                    case 504: message = '网络请求超时'; break;
                    default: message = `请求失败: 服务器返回状态码 ${status}`;
                }
            }
        } else if (error.request) {
            // The request was made but no response was received
            message = '网络连接异常，请检查网络设置或稍后重试';
        } else {
            // Something happened in setting up the request that triggered an Error
            message = error.message || '未知错误';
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
