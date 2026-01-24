// Replaces previous local AuthViewModel or extends it
import SwiftUI
import Observation

@Observable
class GlobalAuthManager {
    var isAuthenticated: Bool = false
    var user: UserProfile? = nil
    
    // Login Screen State (moved from local to here or kept local? Let's keep LoginView self-contained for UI state, but use this for session)
    // Actually, for simplicity in migration, let's make this the source of truth
    
    func login(phone: String, code: String, toastManager: ToastManager, onSuccess: @escaping () -> Void) {
        // Mock Login
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            self.isAuthenticated = true
            self.user = UserProfile(id: "888888", nickname: "User_\(String(phone.suffix(4)))", phone: phone, createdAt: Date())
            toastManager.success("登录成功")
            onSuccess()
        }
    }
    
    func logout(toastManager: ToastManager) {
        isAuthenticated = false
        user = nil
        toastManager.info("已退出登录")
    }
}
