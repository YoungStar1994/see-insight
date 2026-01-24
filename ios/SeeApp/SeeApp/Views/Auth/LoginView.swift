import SwiftUI

struct LoginView: View {
    @State private var viewModel = AuthViewModel()
    @Environment(GlobalAuthManager.self) private var authManager
    @Environment(ToastManager.self) private var toastManager
    
    var body: some View {
        ZStack {
            // Background Elements
            Color(.systemBackground).ignoresSafeArea()
            
            // Decorative blobs
            GeometryReader { proxy in
                ZStack {
                    Circle()
                        .fill(Color.purple.opacity(0.2))
                        .frame(width: proxy.size.width * 0.8, height: proxy.size.width * 0.8)
                        .blur(radius: 60)
                        .offset(x: -proxy.size.width * 0.2, y: -proxy.size.height * 0.3)
                    
                    Circle()
                        .fill(Color.indigo.opacity(0.2))
                        .frame(width: proxy.size.width * 0.8, height: proxy.size.width * 0.8)
                        .blur(radius: 60)
                        .offset(x: proxy.size.width * 0.2, y: proxy.size.height * 0.3)
                }
            }
            .ignoresSafeArea()
            
            ScrollView {
                VStack(spacing: 32) {
                    // Header
                    VStack(spacing: 12) {
                        Image(systemName: "bubble.left.and.bubble.right.fill") // MessageSquare equiv
                            .font(.system(size: 32))
                            .foregroundColor(.purple)
                            .padding()
                            .background(
                                RoundedRectangle(cornerRadius: 16)
                                    .fill(LinearGradient(colors: [.purple.opacity(0.1), .indigo.opacity(0.1)], startPoint: .topLeading, endPoint: .bottomTrailing))
                                    .overlay(RoundedRectangle(cornerRadius: 16).stroke(Color.white.opacity(0.1), lineWidth: 1))
                            )
                        
                        Text("Insight")
                            .font(.system(size: 40, weight: .black))
                            .foregroundStyle(LinearGradient(colors: [.purple, .indigo], startPoint: .leading, endPoint: .trailing))
                        
                        Text("洞察一切的 AI 社交助手")
                            .font(.subheadline)
                            .fontWeight(.medium)
                            .foregroundColor(.secondary)
                    }
                    .padding(.top, 60)
                    
                    // Main Card
                    BaseCard(noPadding: false, hoverEffect: false) {
                        VStack(spacing: 24) {
                            BaseInput(text: $viewModel.phone, placeholder: "请输入手机号", icon: "iphone", type: .phonePad)
                            
                            HStack(spacing: 12) {
                                BaseInput(text: $viewModel.code, placeholder: "验证码", icon: "lock", type: .numberPad)
                                
                                BaseButton(
                                    title: viewModel.countdown > 0 ? "\(viewModel.countdown)s" : "获取验证码",
                                    variant: .secondary,
                                    size: .md,
                                    isDisabled: !viewModel.isValidPhone || viewModel.captchaCode.isEmpty || viewModel.countdown > 0,
                                    action: {
                                        viewModel.sendCode(toastManager: toastManager)
                                    }
                                )
                                .frame(width: 120)
                            }
                            
                            // Graphic Captcha
                            if viewModel.isValidPhone {
                                HStack(spacing: 12) {
                                    BaseInput(text: $viewModel.captchaCode, placeholder: "图形验证码", icon: "checkerboard.shield")
                                    
                                    Button(action: { viewModel.refreshCaptcha() }) {
                                        ZStack {
                                            if let _ = viewModel.captchaImage {
                                                // Placeholder for actual image rendering from URL/Data
                                                Color.gray.opacity(0.2)
                                                Text("Captcha")
                                                    .font(.caption)
                                                    .foregroundColor(.secondary)
                                            } else {
                                                ProgressView()
                                            }
                                        }
                                        .frame(width: 120, height: 50)
                                        .background(.thinMaterial)
                                        .cornerRadius(12)
                                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.gray.opacity(0.2), lineWidth: 1))
                                    }
                                }
                                .transition(.opacity.combined(with: .move(edge: .top)))
                            }
                            
                            // Agreement
                            HStack(alignment: .top) {
                                Toggle("", isOn: $viewModel.agree)
                                    .labelsHidden()
                                    .toggleStyle(CheckboxToggleStyle()) 
                                    .frame(width: 20, height: 20)
                                
                                Text("我已阅读并同意 ")
                                    .font(.footnote)
                                    .foregroundColor(.secondary)
                                + Text("服务协议")
                                    .font(.footnote)
                                    .fontWeight(.bold)
                                    .foregroundColor(.purple)
                                + Text(" 和 ")
                                    .font(.footnote)
                                    .foregroundColor(.secondary)
                                + Text("隐私政策")
                                    .font(.footnote)
                                    .fontWeight(.bold)
                                    .foregroundColor(.purple)
                            }
                            
                            // Main Action
                            BaseButton(
                                title: "登录 / 注册",
                                variant: .primary,
                                size: .lg,
                                isLoading: viewModel.isLoading,
                                isBlock: true,
                                action: {
                                    viewModel.isLoading = true
                                    // Use Global Auth Manager
                                    authManager.login(phone: viewModel.phone, code: viewModel.code, toastManager: toastManager) {
                                        viewModel.isLoading = false
                                    }
                                }
                            )
                            
                            Divider()
                                .overlay(
                                    Text("其他登录方式")
                                        .font(.caption)
                                        .foregroundColor(.secondary)
                                        .padding(.horizontal)
                                        .background(Color(.systemBackground).opacity(0.8))
                                )
                            
                            HStack(spacing: 16) {
                                BaseButton(title: "微信登录", variant: .outline, size: .md, isBlock: true, action: {
                                    // Mock
                                    authManager.login(phone: "WeChatUser", code: "mock", toastManager: toastManager) {}
                                })
                                
                                BaseButton(title: "游客登录", variant: .ghost, size: .md, isBlock: true, action: {
                                    authManager.login(phone: "Guest", code: "mock", toastManager: toastManager) {}
                                })
                            }
                        }
                    } // End BaseCard
                }
                .padding()
            }
        }
        .onTapGesture {
            UIApplication.shared.endEditing()
        }
    }
}

// Helper Extension for dismissing keyboard
extension UIApplication {
    func endEditing() {
        sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
    }
}

// Custom Checkbox Style
struct CheckboxToggleStyle: ToggleStyle {
    func makeBody(configuration: Configuration) -> some View {
        Button {
            configuration.isOn.toggle()
        } label: {
            Image(systemName: configuration.isOn ? "checkmark.square.fill" : "square")
                .foregroundColor(configuration.isOn ? .purple : .gray)
        }
    }
}
