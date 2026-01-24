export const authMockService = {
    async getCaptcha() {
        console.log('Fetching captcha (MOCK)...');
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({
                    data: {
                        key: 'mock-captcha-key-' + Date.now(),
                        image: 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iNDAiPjxyZWN0IHdpZHRoPSIxMDAlIiBoZWlnaHQ9IjEwMCUiIGZpbGw9IiNmM2YzZjMiLz48dGV4dCB4PSI1MCUiIHk9IjUwJSIgZG9taW5hbnQtYmFzZWxpbmU9Im1pZGRsZSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1zaXplPSIyMCIgZmlsbD0iIzMzMyI+MTIzNDwvdGV4dD48L3N2Zz4='
                    }
                })
            }, 500)
        });
    },

    async sendCode(phone, captchaCode, captchaKey) {
        if (captchaCode !== '1234') {
            throw new Error('图形验证码错误');
        }
        console.log(`Sending code to ${phone} with captcha ${captchaCode} (MOCK)`);
        return new Promise((resolve) => setTimeout(resolve, 1000));
    },

    async login(phone, code) {
        console.log(`Logging in with ${phone} and ${code} (MOCK)`);
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({
                    data: {
                        token: 'mock-token-' + Date.now(),
                        user: {
                            id: 1,
                            name: `User ${phone.slice(-4)}`,
                            avatar: 'https://i.pravatar.cc/150?img=3'
                        }
                    }
                })
            }, 1000)
        });
    },

    async wechatLogin() {
        console.log('Initiating WeChat login (MOCK)...');
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({
                    data: {
                        token: 'mock-wechat-token-' + Date.now(),
                        user: {
                            id: 2,
                            name: 'WeChat User',
                            avatar: 'https://i.pravatar.cc/150?img=5'
                        }
                    }
                })
            }, 1500)
        });
    },

    async guestLogin() {
        console.log('Logging in as guest (MOCK)...');
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({
                    data: {
                        token: 'mock-guest-token-' + Date.now(),
                        user: {
                            id: 0,
                            name: 'Guest User',
                            avatar: 'https://i.pravatar.cc/150?img=8'
                        }
                    }
                })
            }, 800)
        });
    }
};
