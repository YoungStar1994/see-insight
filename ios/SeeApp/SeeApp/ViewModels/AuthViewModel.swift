import SwiftUI
import Observation

@Observable
class AuthViewModel {
    var phone: String = ""
    var code: String = ""
    var captchaCode: String = ""
    var agree: Bool = false
    var isLoading: Bool = false
    
    // Captcha State
    var captchaImage: String? = nil // In a real app, this would be a URL or Data. Mocking for now.
    var captchaKey: String? = nil
    
    // Countdown State
    var countdown: Int = 0
    private var timer: Timer?
    
    init() {
        refreshCaptcha()
    }
    
    var isValidPhone: Bool {
        // Simple regex check for demo: 1[3-9]\d{9}
        let phoneRegex = "^1[3-9]\\d{9}$"
        return NSPredicate(format: "SELF MATCHES %@", phoneRegex).evaluate(with: phone)
    }
    
    func refreshCaptcha() {
        // Mock captcha refresh
        // In real app: call service
        print("Refreshing captcha...")
        // Simulate async load
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
            self.captchaImage = "mock_captcha_url" // placeholder
        }
    }
    
    func sendCode(toastManager: ToastManager) {
        guard isValidPhone else { return }
        guard countdown == 0 else { return }
        guard !captchaCode.isEmpty else {
            toastManager.error("请输入图形验证码")
            return
        }
        
        // Mock send code
        toastManager.success("验证码已发送")
        startCountdown()
    }
    
    func login(toastManager: ToastManager, onSuccess: @escaping () -> Void) {
        guard agree else {
            toastManager.error("请阅读并同意服务协议和隐私政策")
            return
        }
        
        isLoading = true
        // Mock login delay
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
            self.isLoading = false
            toastManager.success("登录成功")
            onSuccess()
        }
    }
    
    func wechatLogin(toastManager: ToastManager, onSuccess: @escaping () -> Void) {
        guard agree else {
            toastManager.error("请阅读并同意服务协议和隐私政策")
            return
        }
        isLoading = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            self.isLoading = false
            toastManager.success("微信登录成功")
            onSuccess()
        }
    }
    
    func guestLogin(toastManager: ToastManager, onSuccess: @escaping () -> Void) {
        guard agree else {
            toastManager.error("请阅读并同意服务协议和隐私政策")
            return
        }
        isLoading = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            self.isLoading = false
            toastManager.success("游客登录成功")
            onSuccess()
        }
    }
    
    private func startCountdown() {
        countdown = 60
        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { [weak self] _ in
            guard let self = self else { return }
            if self.countdown > 0 {
                self.countdown -= 1
            } else {
                self.timer?.invalidate()
            }
        }
    }
    
    deinit {
        timer?.invalidate()
    }
}
