export const authMockService = {
  async getCaptcha(phone, deviceId) {
    console.log('Fetching captcha (MOCK)...', { phone, deviceId });
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          data: {
            key: 'mock-captcha-key-' + Date.now(),
            image:
              'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iNDAiPjxyZWN0IHdpZHRoPSIxMDAlIiBoZWlnaHQ9IjEwMCUiIGZpbGw9IiNmM2YzZjMiLz48dGV4dCB4PSI1MCUiIHk9IjUwJSIgZG9taW5hbnQtYmFzZWxpbmU9Im1pZGRsZSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1zaXplPSIyMCIgZmlsbD0iIzMzMyI+MTIzNDwvdGV4dD48L3N2Zz4=',
          },
        });
      }, 500);
    });
  },

  async sendCode(phone, deviceId, captchaKey, captchaCode) {
    if (captchaCode !== '1234') {
      throw new Error('图形验证码错误');
    }
    console.log(
      `Sending code to ${phone} with captcha ${captchaCode}, key ${captchaKey} (MOCK)`
    );
    return new Promise((resolve) => setTimeout(resolve, 1000));
  },

  async login(phone, code) {
    console.log(`Logging in with ${phone} and ${code} (MOCK)`);
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          data: {
            token: 'mock-token-' + Date.now(),
            accessToken: 'mock-token-' + Date.now(),
            refreshToken: 'mock-refresh-token-' + Date.now(),
            user: {
              id: 1,
              name: `User ${phone.slice(-4)}`,
              nickname: `User ${phone.slice(-4)}`,
              avatar: 'https://i.pravatar.cc/150?img=3',
            },
          },
        });
      }, 1000);
    });
  },

  async register(phone, code, password, name) {
    console.log(`Registering ${phone} with ${name} (MOCK)`);
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          data: {
            token: 'mock-register-token-' + Date.now(),
            accessToken: 'mock-register-token-' + Date.now(),
            refreshToken: 'mock-register-refresh-token-' + Date.now(),
            user: {
              id: 4,
              name,
              nickname: name,
              phone,
            },
          },
        });
      }, 1000);
    });
  },

  async refreshToken(refreshToken) {
    console.log(`Refreshing token ${refreshToken} (MOCK)`);
    return {
      data: {
        token: 'mock-refreshed-token-' + Date.now(),
        accessToken: 'mock-refreshed-token-' + Date.now(),
        refreshToken,
      },
    };
  },

  async logout() {
    return { data: null };
  },

  async getCurrentUser() {
    return {
      data: {
        id: 1,
        name: 'Mock User',
        nickname: 'Mock User',
        phone: '13800000000',
      },
    };
  },

  async wechatLogin() {
    console.log('Initiating WeChat login (MOCK)...');
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          data: {
            token: 'mock-wechat-token-' + Date.now(),
            accessToken: 'mock-wechat-token-' + Date.now(),
            refreshToken: 'mock-wechat-refresh-token-' + Date.now(),
            user: {
              id: 2,
              name: 'WeChat User',
              nickname: 'WeChat User',
              avatar: 'https://i.pravatar.cc/150?img=5',
            },
          },
        });
      }, 1500);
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
              nickname: 'Guest User',
              avatar: 'https://i.pravatar.cc/150?img=8',
            },
          },
        });
      }, 800);
    });
  },

  async loginByCode(phone, code) {
    console.log(`Logging in with ${phone} and code ${code} (MOCK)`);
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          data: {
            token: 'mock-sms-token-' + Date.now(),
            accessToken: 'mock-sms-token-' + Date.now(),
            refreshToken: 'mock-sms-refresh-token-' + Date.now(),
            user: {
              id: 3,
              name: `用户${phone.slice(-4)}`,
              nickname: `用户${phone.slice(-4)}`,
              avatar: 'https://i.pravatar.cc/150?img=7',
            },
          },
        });
      }, 1000);
    });
  },
};
